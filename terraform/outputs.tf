output "bucket_name" {
  value = google_storage_bucket.raw_data.name
}

output "bucket_url" {
  value = google_storage_bucket.raw_data.url
}

output "datasets" {
  value = [
    google_bigquery_dataset.raw.dataset_id,
    google_bigquery_dataset.dwh.dataset_id,
    google_bigquery_dataset.dm.dataset_id,
  ]
}

output "topics" {
  value = [
    google_pubsub_topic.ingestion_notifications.name,
    google_pubsub_topic.processing_logs.name,
  ]
}