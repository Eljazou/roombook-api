output "environnement" {
  value = local.env
}

output "reseau" {
  value = docker_network.reseau.name
}

output "url_adminer" {
  value = "http://localhost:${lookup(var.ports_adminer, local.env, 8080)}"
}

output "sortie_roombook" {
  value = docker_container.roombook.container_logs
}
