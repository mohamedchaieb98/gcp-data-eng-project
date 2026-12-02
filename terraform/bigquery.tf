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