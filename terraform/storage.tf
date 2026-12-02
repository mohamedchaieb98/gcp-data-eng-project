locals {
  raw_files = {
    "full/stores/stores_full.csv"       = "${path.module}/../data/stores_full.csv"
    "full/brands/brands_full.csv"       = "${path.module}/../data/brands_full.csv"
    "full/products/products_full.json"  = "${path.module}/../data/products_full.json"
    "full/materials/materials_full.xml" = "${path.module}/../data/materials_full.xml"
    "full/sales/sales_full.json"        = "${path.module}/../data/sales_full.json"
    "full/employees/employees_full.csv" = "${path.module}/../data/employees_full.csv"
  }
  ndjson_files = {
    "full/products/products_full.ndjson" = "${path.module}/../data/products_full.json"
    "full/sales/sales_full.ndjson"       = "${path.module}/../data/sales_full.json"
  }
}

resource "google_storage_bucket" "raw_data" {
  name          = "sephora-raw-data-${var.name_prefix}-${var.environment}"
  location      = var.region
  force_destroy = true

  uniform_bucket_level_access = true

  labels = {
    environment = var.environment
  }
}

resource "google_storage_bucket_object" "raw" {
  for_each = local.raw_files

  name   = each.key
  bucket = google_storage_bucket.raw_data.name
  source = each.value
}

resource "google_storage_bucket_object" "ndjson" {
  for_each = local.ndjson_files

  name    = each.key
  bucket  = google_storage_bucket.raw_data.name
  content = join("\n", [for row in jsondecode(file(each.value)) : jsonencode(row)])
}