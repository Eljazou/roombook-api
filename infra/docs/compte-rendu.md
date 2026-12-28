# TP 9 : Infrastructure as Code avec Terraform

Objectif : décrire avec Terraform l'infrastructure Docker de RoomBook (réseau, volume, PostgreSQL, Adminer, application).

Versions utilisées : Terraform 1.17.3, provider `kreuzwerker/docker` 3.9.0, Docker 29.10.2, sous Linux.

## Fichiers

| Fichier | Rôle |
|---|---|
| `infra/versions.tf` | version de Terraform et du provider |
| `infra/variables.tf` | environnement, ports d'Adminer, tag de l'image, mot de passe |
| `infra/main.tf` | les huit ressources |
| `infra/outputs.tf` | environnement, réseau, URL d'Adminer, sortie de l'application |
| `infra/terraform.tfvars` | valeurs non secrètes |
| `infra/.terraform.lock.hcl` | version exacte du provider, à versionner |
| `infra/.gitignore` | exclut le state et `.terraform/` |

## Exercice 2 : premier conteneur nginx

- `init` crée `.terraform/` et `.terraform.lock.hcl`. Après `apply`, `terraform.tfstate` apparaît.
- Premier plan : `Plan: 2 to add, 0 to change, 0 to destroy.` La page d'accueil de nginx répond sur le port 8080.
- **Second `apply` : que propose Terraform ?** Rien : `No changes. Your infrastructure matches the configuration.` Terraform est idempotent, il n'agit que sur les écarts.
- **Port 8080 changé en 8090 :** le symbole est `-/+`. Docker ne sait pas changer le port d'un conteneur existant, il faut donc le recréer.

```
-/+ resource "docker_container" "web" {
      ~ ports {
          ~ external = 8080 -> 8090 # forces replacement
Plan: 1 to add, 0 to change, 1 to destroy.
```

- `terraform destroy` supprime les deux ressources.

## Exercice 3 : réseau, volume, PostgreSQL et Adminer

- **Combien de ressources ?** Six : un réseau, un volume, deux images, deux conteneurs.
- **Ordre de création :** le réseau, le volume et les deux images démarrent en parallèle, car ils ne dépendent de rien. Vient ensuite `db`, qui les référence, puis `adminer`, à cause de `depends_on`.
- La connexion à Adminer (serveur `db`, utilisateur et base `roombook`) réussit et la base est vide.

```mermaid
graph RL
  adminer[docker_container.adminer] --> db[docker_container.db]
  adminer --> img_adminer[docker_image.adminer]
  db --> img_postgres[docker_image.postgres]
  db --> reseau[docker_network.reseau]
  db --> pgdata[docker_volume.pgdata]
```

Une flèche signifie « dépend de ». L'arête `adminer` vers `db` vient du `depends_on` ; les autres viennent des références entre ressources. `adminer` utilise aussi le réseau, mais `terraform graph` omet cette arête car elle est déjà impliquée par `db`.

## Exercice 4 : variables, sorties et secret

- Les noms ne changent pas, mais le mot de passe change : seul `db` est remplacé.

```
  # docker_container.db must be replaced
      ~ env = (sensitive value) # forces replacement
Plan: 1 to add, 0 to change, 1 to destroy.
```

- Après cet `apply`, Adminer refuse le nouveau mot de passe et accepte encore l'ancien : PostgreSQL ne lit `POSTGRES_PASSWORD` qu'à la création du volume. Après `destroy` puis `apply`, le nouveau mot de passe fonctionne.
- `terraform plan -var environnement=test` est refusé :

```
Error: Invalid value for variable
L'environnement doit être dev, recette ou prod.
```

- Le mot de passe est masqué à l'écran, mais il figure en clair dans `terraform.tfstate`. Le state ne doit donc jamais aller dans Git.

## Exercice 5 : image roombook-api

```
RoomBook 1.0.0-SNAPSHOT : 1 reservation(s) enregistree(s).
```

- L'énoncé annonce 0 réservation. Le code fourni en crée une dans `App.java` avant l'affichage, d'où le 1.
- Quelques caractères parasites peuvent précéder la ligne. C'est sans doute l'en-tête que Docker ajoute à chaque ligne de log.
- **`App.java` modifié : l'image est-elle reconstruite ?** Non. Le plan répond `No changes`. Terraform compare les attributs de la ressource (nom, tag, chemin du contexte), pas le contenu des fichiers sources.

Pour déclencher la reconstruction, on peut changer `version_app`, utiliser `terraform apply -replace=docker_image.roombook`, ou ajouter une empreinte des sources à `docker_image.roombook` :

```hcl
triggers = {
  sources = sha1(join("", [for f in fileset("${path.module}/../src", "**") : filesha1("${path.module}/../src/${f}")]))
}
```

Avec ce bloc, la modification donne `Plan: 2 to add, 0 to change, 2 to destroy.` et le nouveau message s'affiche. Seule cette troisième solution a été essayée. Elle n'est pas dans `infra/`, qui suit l'énoncé.

## Exercice 6 : drift et changements

- **Adminer supprimé à la main :** `Plan: 1 to add, 0 to change, 0 to destroy.` Seul Adminer est recréé. Une table témoin créée avant la suppression est toujours là : les données sont dans le volume.
- **Port d'Adminer passé à 8090 : quel symbole ?** `-/+`, avec `external = 8080 -> 8090 # forces replacement`. Adminer répond sur 8090 et `url_adminer` suit. La ligne retirée, on revient à 8080.
- **State :** huit ressources. `terraform state show docker_container.db` affiche `env = (sensitive value)`.

## Exercice 7 : workspaces

- `recette` et `prod` créent chacun huit ressources. Les trois environnements coexistent et Adminer répond sur les trois ports :

| Workspace | Préfixe | Adminer |
|---|---|---|
| `default` | `dev-roombook` | 8080 |
| `recette` | `recette-roombook` | 8081 |
| `prod` | `prod-roombook` | 8082 |

- Les bases sont isolées : la table témoin de `dev` n'existe ni dans `recette` ni dans `prod`.
- `terraform.tfstate.d/` contient un state par workspace. Celui de `default` reste dans `terraform.tfstate`.
- Détruire `recette` n'a pas touché `dev` ni `prod`.

## Nettoyage

Les trois environnements ont été détruits (`Destroy complete! Resources: 8 destroyed.` à chaque fois). Après `git add infra/`, sept fichiers sont suivis, sans aucun `.tfstate` ni `.terraform/`.

## Conditions d'exécution

Les exercices 2 à 7 ont été exécutés sur une machine Linux, avec deux adaptations locales absentes des fichiers rendus : Adminer écoutait en IPv4 seulement, car la machine n'a pas d'IPv6, et l'image Maven contenait déjà les dépendances, car le build n'avait pas accès à Internet. Le provider venait de sa page de versions GitHub et non de registry.terraform.io.

La partie réseau, volume, PostgreSQL et Adminer a aussi été vérifiée sous Windows (Terraform 1.17.3, Docker 29.9.2) avec le provider téléchargé depuis registry.terraform.io : 6 ressources créées, Adminer répond (HTTP 200, port 8095), second plan sans changement, puis `destroy`. La ligne `host` n'a pas été nécessaire. La construction de l'image Java n'a pas été testée sous Windows.

## Relancer sous Windows (PowerShell)

```powershell
winget install Hashicorp.Terraform
cd roombook-api\infra
$env:TF_VAR_db_password = 'Un-Mot-De-Passe-Solide'
terraform init
terraform plan
terraform apply
terraform output
```

Si Terraform ne joint pas Docker, décommenter la ligne `host` dans `versions.tf`. Si le port 8080 est occupé, ajouter `ports_adminer = { dev = 8090, recette = 8081, prod = 8082 }` dans `terraform.tfvars`.
