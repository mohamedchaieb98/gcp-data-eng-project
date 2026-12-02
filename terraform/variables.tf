variable "project_id" {
  description = "Google Cloud project ID"
  type        = string
}

variable "region" {
  description = "Region for all resources"
  type        = string
  default     = "europe-west1"
}

variable "environment" {
  description = "Deployment environment (dev, test, prod)"
  type        = string
  default     = "dev"
}

variable "name_prefix" {
  description = "Personal prefix so names do not collide in the shared project"
  type        = string
  default     = "mchaieb"
}

variable "job_version" {
  description = "Bump to re-run BigQuery load/query jobs (job IDs cannot be reused)"
  type        = string
  default     = "v1"
}