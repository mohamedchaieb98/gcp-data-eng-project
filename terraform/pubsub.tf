resource "google_pubsub_topic" "ingestion_notifications" {
  name = "sephora-ingestion-notifications-${var.name_prefix}-${var.environment}"
}

resource "google_pubsub_topic" "processing_logs" {
  name = "sephora-processing-logs-${var.name_prefix}-${var.environment}"
}