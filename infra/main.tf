locals {
  env     = terraform.workspace == "default" ? var.environnement : terraform.workspace
  prefixe = "${local.env}-roombook"
}

# ---------- Réseau et stockage

resource "docker_network" "reseau" {
  name = "${local.prefixe}-net"
}

resource "docker_volume" "pgdata" {
  name = "${local.prefixe}-pgdata"
}

# ---------- Base de données et administration

resource "docker_image" "postgres" {
  name         = "postgres:16"
  keep_locally = true
}

resource "docker_image" "adminer" {
  name         = "adminer"
  keep_locally = true
}

resource "docker_container" "db" {
  name    = "${local.prefixe}-db"
  image   = docker_image.postgres.image_id
  restart = "unless-stopped"

  env = [
    "POSTGRES_USER=roombook",
    "POSTGRES_PASSWORD=${var.db_password}",
    "POSTGRES_DB=roombook",
  ]

  volumes {
    volume_name    = docker_volume.pgdata.name
    container_path = "/var/lib/postgresql/data"
  }

  networks_advanced {
    name    = docker_network.reseau.name
    aliases = ["db"]
  }
}

resource "docker_container" "adminer" {
  name    = "${local.prefixe}-adminer"
  image   = docker_image.adminer.image_id
  restart = "unless-stopped"

  ports {
    internal = 8080
    external = lookup(var.ports_adminer, local.env, 8080)
  }

  networks_advanced {
    name = docker_network.reseau.name
  }

  depends_on = [docker_container.db]
}

# ---------- Application RoomBook

resource "docker_image" "roombook" {
  name         = "roombook-api:${var.version_app}"
  keep_locally = true

  build {
    context = "${path.module}/.." # la racine du projet, où se trouve le Dockerfile
  }
}

resource "docker_container" "roombook" {
  name     = "${local.prefixe}-app"
  image    = docker_image.roombook.image_id
  must_run = false # l'application s'arrête après son traitement
  attach   = true  # Terraform attend la fin du conteneur
  logs     = true  # et récupère sa sortie

  env = [
    "DB_HOST=db",
    "DB_NAME=roombook",
  ]

  networks_advanced {
    name = docker_network.reseau.name
  }

  depends_on = [docker_container.db]
}
