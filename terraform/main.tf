terraform {
  required_version = ">= 1.5"

  required_providers {
    google = {
      source  = "hashicorp/google"
      version = "~> 5.0"
    }
  }

  # Local state for now. A remote GCS backend is a later step, because the
  # bucket that stores the state must exist before Terraform can use it.
}

provider "google" {
  project = var.project_id
  region  = var.region
}