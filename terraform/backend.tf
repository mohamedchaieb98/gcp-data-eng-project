terraform {
  backend "gcs" {
    bucket = "sephora-tfstate-mchaieb"
    prefix = "sephora/dev"
  }
}