terraform {
  required_version = ">= 1.6"

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0"
    }
  }
}

provider "docker" {
  # Sous Windows, décommenter la ligne suivante si nécessaire :
  # host = "npipe:////./pipe/docker_engine"
}
