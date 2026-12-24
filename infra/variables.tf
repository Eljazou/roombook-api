variable "environnement" {
  description = "Nom de l'environnement (dev, recette, prod)"
  type        = string
  default     = "dev"

  validation {
    condition     = contains(["dev", "recette", "prod"], var.environnement)
    error_message = "L'environnement doit être dev, recette ou prod."
  }
}

variable "ports_adminer" {
  description = "Port de l'hôte publié pour Adminer, selon l'environnement"
  type        = map(number)
  default = {
    dev     = 8080
    recette = 8081
    prod    = 8082
  }
}

variable "db_password" {
  description = "Mot de passe PostgreSQL"
  type        = string
  sensitive   = true
}

variable "version_app" {
  description = "Tag de l'image roombook-api"
  type        = string
  default     = "1.0.0"
}
