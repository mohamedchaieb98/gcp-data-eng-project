locals {
  load_tables = {
    stores    = { object = "full/stores/stores_full.csv", format = "CSV" }
    brands    = { object = "full/brands/brands_full.csv", format = "CSV" }
    employees = { object = "full/employees/employees_full.csv", format = "CSV" }
    products  = { object = "full/products/products_full.ndjson", format = "NEWLINE_DELIMITED_JSON" }
    sales     = { object = "full/sales/sales_full.ndjson", format = "NEWLINE_DELIMITED_JSON" }
  }

  raw = "${var.project_id}.${google_bigquery_dataset.raw.dataset_id}"

  sales_partitioned_sql = "CREATE OR REPLACE TABLE `${local.raw}.sales_partitioned` PARTITION BY date AS SELECT * FROM `${local.raw}.sales`"
  stores_clustered_sql  = "CREATE OR REPLACE TABLE `${local.raw}.stores_clustered` CLUSTER BY pays, region AS SELECT * FROM `${local.raw}.stores`"
}

resource "google_bigquery_dataset" "raw" {
  dataset_id                 = "sephora_raw_${var.name_prefix}_${var.environment}"
  location                   = var.region
  delete_contents_on_destroy = true
}

resource "google_bigquery_dataset" "dwh" {
  dataset_id                 = "sephora_dwh_${var.name_prefix}_${var.environment}"
  location                   = var.region
  delete_contents_on_destroy = true
}

resource "google_bigquery_dataset" "dm" {
  dataset_id                 = "sephora_dm_${var.name_prefix}_${var.environment}"
  location                   = var.region
  delete_contents_on_destroy = true
}

resource "google_bigquery_job" "load" {
  for_each = local.load_tables

  job_id   = "load-${each.key}-${var.environment}-${var.job_version}"
  location = var.region

  load {
    source_uris       = ["gs://${google_storage_bucket.raw_data.name}/${each.value.object}"]
    source_format     = each.value.format
    autodetect        = true
    skip_leading_rows = each.value.format == "CSV" ? 1 : null
    write_disposition = "WRITE_TRUNCATE"

    destination_table {
      project_id = var.project_id
      dataset_id = google_bigquery_dataset.raw.dataset_id
      table_id   = each.key
    }
  }

  depends_on = [google_storage_bucket_object.raw, google_storage_bucket_object.ndjson]
}

resource "google_bigquery_job" "sales_partitioned" {
  job_id   = "sales-partitioned-${substr(md5(local.sales_partitioned_sql), 0, 8)}-${var.environment}-${var.job_version}"
  location = var.region

  query {
    query              = local.sales_partitioned_sql
    use_legacy_sql     = false
    create_disposition = ""
    write_disposition  = ""
  }

  depends_on = [google_bigquery_job.load]
}

resource "google_bigquery_job" "stores_clustered" {
  job_id   = "stores-clustered-${substr(md5(local.stores_clustered_sql), 0, 8)}-${var.environment}-${var.job_version}"
  location = var.region

  query {
    query              = local.stores_clustered_sql
    use_legacy_sql     = false
    create_disposition = ""
    write_disposition  = ""
  }

  depends_on = [google_bigquery_job.load]
}

# STRUCT / ARRAY exercise, as a view in the dwh dataset
resource "google_bigquery_table" "brand_products" {
  dataset_id          = google_bigquery_dataset.dwh.dataset_id
  table_id            = "brand_products"
  deletion_protection = false

  view {
    use_legacy_sql = false
    query          = <<-SQL
      SELECT b.nom AS marque,
             ARRAY_AGG(STRUCT(p.nom, p.prix, p.categorie)) AS produits
      FROM `${local.raw}.products` p
      JOIN `${local.raw}.brands` b ON p.brand_id = b.id
      GROUP BY b.nom
    SQL
  }

  depends_on = [google_bigquery_job.load]
}