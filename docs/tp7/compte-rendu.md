# TP 7 : pipeline CI/CD avec Maven et Azure Pipelines

Projet : `roombook-api` (Java 17, Maven, JUnit 5).

| Exercices | État |
|---|---|
| 1 à 6, Maven | Faits et exécutés sous Linux ; build final vérifié aussi sous Windows |
| 7 à 12, Azure | Faits et exécutés dans Azure DevOps |
| 13, bonus Docker | Stage écrit ci-dessous, **pas exécuté** |
| Partie 5, GitHub Actions | Traitée dans le TP 8 |

## Partie 2 : Maven

### Ex. 1 et 2 : environnement et cycle de vie
Exécuté avec JDK 21 et Maven 3.9.11, puis avec JDK 17 et le wrapper (ex. 6).

| Commande | Effet observé |
|---|---|
| `mvn compile` | `BUILD SUCCESS`, classes dans `target/classes` |
| `mvn test` | 7 tests, 0 échec |
| `mvn package` | JAR `target/roombook-api-1.0.0-SNAPSHOT.jar` |
| `java -jar …` | `RoomBook 1.0.0-SNAPSHOT : 1 reservation(s) enregistree(s).` |
| `mvn clean` | `target/` supprimé |

Chaque phase relance celles qui la précèdent : `package` compile et teste avant de créer le JAR.

### Ex. 3 : casser un test
**La modification imprimée dans l'énoncé ne casse aucun des 7 tests fournis.** Le service appelle `existante.chevauche(demande)`. Pour 9h-11h puis 11h-12h, la condition qui sépare les deux créneaux est la troisième (`autre.debut.isBefore(fin)`), pas la deuxième.

| Bug introduit dans `chevauche` | Tests fournis (7) | Tests finaux (10) |
|---|---|---|
| 2e condition, celle de l'énoncé : `!debut.isAfter(autre.fin)` | 7 réussis | **1 erreur** |
| 3e condition : `!autre.debut.isAfter(fin)` | **1 erreur**, comme dans l'énoncé | non lancé |

Avec la 3e condition modifiée, `accepteDeuxCreneauxQuiSeSuivent` lève `ReservationRefuseeException`, `mvn package` finit en `BUILD FAILURE` et aucun JAR n'est produit. Le code d'origine a ensuite été remis.

Le test ajouté `accepteUnCreneauQuiPrecedeUneReservation` réserve les créneaux dans l'ordre inverse (11h-12h, puis 9h-11h). Il détecte le bug de l'énoncé, ce qui est nécessaire pour l'exercice 10.

### Ex. 4 : dépendances
`mvn dependency:tree` montre **8 bibliothèques** : `junit-jupiter` et 7 dépendances transitives.

    org.junit.jupiter:junit-jupiter:5.10.2
    ├─ junit-jupiter-api:5.10.2
    │  ├─ opentest4j:1.3.0
    │  ├─ junit-platform-commons:1.10.2
    │  └─ apiguardian-api:1.1.2
    ├─ junit-jupiter-params:5.10.2
    └─ junit-jupiter-engine:5.10.2
       └─ junit-platform-engine:1.10.2

AssertJ 3.26.0 est ajouté en portée `test`, avec le test `listeLesReservationsDUneSalle`.

### Ex. 5 : couverture JaCoCo
Test ajouté : `ReservationTest.refuseUneFinAvantLeDebut`. Les chiffres « après » incluent les trois tests ajoutés.

| Classe | Branches avant | Branches après | Lignes avant | Lignes après |
|---|---|---|---|---|
| `Reservation` | 5/8 | 8/8 | 4/5 | 5/5 |
| `ServiceReservation` | 6/6 | 6/6 | 14/14 | 14/14 |
| `Salle` | 5/6 | 5/6 | 6/6 | 6/6 |
| `App` | 0/2 | 0/2 | 0/10 | 0/10 |

`App` reste à 0 : aucun test ne lance le programme de démonstration.

### Ex. 6 : wrapper
`mvn wrapper:wrapper -Dmaven=3.9.9` crée `mvnw`, `mvnw.cmd` et `.mvn/`. `mvnw` est enregistré exécutable dans Git. `./mvnw -v` affiche Maven 3.9.9, et `./mvnw clean verify` passe avec JDK 17 : 10 tests, 0 échec.

Sur le PC Windows (Java 17.0.12, sans Maven installé), `.\mvnw.cmd -B -ntp clean verify` donne aussi 10 tests, 0 échec, `BUILD SUCCESS` en 15,8 s, et le JAR se lance. Le wrapper télécharge Maven tout seul.

## Partie 3 : Azure Repos (ex. 7)
Dépôt privé : [roombook-api](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_git/roombook-api).

Le `git push` vers Azure a été refusé pour le compte de l'école (`AADSTS135011`, appareil désactivé). Le dépôt a donc été créé avec **Import repository**, à partir du [dépôt GitHub](https://github.com/Eljazou/roombook-api). `main` a ensuite été recréée à partir de l'étiquette `tp7-ex08`, pour avancer exercice par exercice.

## Partie 4 : Azure Pipelines

| Run | Origine | Résultat |
|---|---|---|
| [20261228.1](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=1) | Ex. 8, lancé à la main | Réussi, 14 s |
| [20261228.2](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=2) | Ex. 9, `main` | Réussi, 10 tests |
| [20261228.10](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=10) | Ex. 9, `script` au lieu de `Maven@4` | Réussi, pas d'onglet Tests |
| [20261228.3](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=3) | Ex. 10, PR 3 avec le bug | **Échec voulu**, 1 test sur 10 |
| [20261228.6](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=6) | Ex. 10, PR 3 corrigée | Réussi |
| [20261228.4](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=4) | Ex. 11, PR 4 | Réussi |
| [20261228.7](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=7) | Ex. 11, `main`, cache vide | Réussi |
| [20261228.8](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=8) | Ex. 11, `main`, cache rempli | Réussi |
| [20261228.5](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=5) | Ex. 12, PR 5 | Réussi, Build seul |
| [20261228.9](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_build/results?buildId=9) | Ex. 12, `main` | Réussi, déployé après approbation |

Les agents hébergés par Microsoft fonctionnent sans demande particulière, car l'organisation est liée à l'abonnement Azure for Students. Un seul job gratuit tourne à la fois : chaque run attend quelques minutes dans la file.

### Ex. 8 : pipeline minimal
Agent `ubuntu-latest`, avec Java 25 (Temurin) et Maven 3.9.15 par défaut.

![Premier run](captures/ex08-run.jpg)
![Versions des outils](captures/ex08-outils.jpg)

### Ex. 9 : tests
Avec `Maven@4` et le JDK 17, l'onglet Tests affiche 10 tests réussis sur 10.

![Onglet Tests](captures/ex09-tests.jpg)

Avec un simple `script: mvn -B -ntp clean verify` (branche `test/script-sans-rapport`), les 10 tests passent aussi, mais **l'onglet Tests n'apparaît pas**. `Maven@4` publie les fichiers XML de Surefire ; un script ne publie rien.

![Run avec script, sans onglet Tests](captures/ex09-script-sans-onglet.jpg)

### Ex. 10 : PR bloquée
`main` exige un relecteur (l'auteur peut approuver) et un build réussi.

![Relecteur](captures/ex10-relecteur.jpg)
![Build Validation](captures/ex10-build-validation.jpg)

La [PR 3](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_git/roombook-api/pullrequest/3) contient le bug de l'énoncé. `accepteUnCreneauQuiPrecedeUneReservation` échoue, et la PR reste bloquée malgré l'approbation.

![Bug](captures/ex10-bug.jpg)
![Test en échec](captures/ex10-test-en-echec.jpg)
![PR bloquée](captures/ex10-pr-bloquee.jpg)

Après le commit « Rétablit la détection de chevauchement », le build passe et la PR est fusionnée. La fusion est normale, sans squash, pour garder le bug et sa correction dans l'historique.

![PR fusionnée](captures/ex10-pr-fusionnee.jpg)

### Ex. 11 : cache, couverture, artefact
L'énoncé demande de pousser sur `main`, mais l'exercice 10 vient de le bloquer. Les exercices 11 et 12 passent donc par les [PR 4](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_git/roombook-api/pullrequest/4) et [5](https://dev.azure.com/AbdessamadEljazouly/devops-tps/_git/roombook-api/pullrequest/5).

**Couverture : 72,97 % des lignes (27 sur 37).** Les 10 lignes non couvertes sont toutes dans `App`. Le détail est dans Code Coverage → Details ; l'onglet Files reste vide.

![Couverture](captures/ex11-couverture.jpg)

**Artefact :** `app`, 8 Ko, contient le JAR.

![Artefact](captures/ex11-artefact.jpg)

**Cache :**

| Run de `main` | Journal du cache | Étape Maven | Job complet |
|---|---|---|---|
| 20261228.7 | `There is a cache miss` | 21 s | 53 s |
| 20261228.8 | `There is a cache hit`, 30,3 Mo restaurés | 13 s | 41 s |

Ici, le cache fait gagner 8 s sur l'étape Maven. C'est une seule mesure par cas, et la durée varie d'un run à l'autre : sans cache, elle était de 17 s dans la PR 4. Le premier run de `main` n'a pas pu utiliser le cache de la PR 4 : le cache d'une PR n'est pas visible depuis `main`.

![Durées avec cache vide](captures/ex11-durees-cache-vide.jpg)
![Durées avec cache rempli](captures/ex11-durees-cache-rempli.jpg)
![Cache trouvé](captures/ex11-cache-trouve.jpg)

### Ex. 12 : stages et approbation
L'environnement `recette` demande une approbation avant tout déploiement.

![Approbation configurée](captures/ex12-approbation-config.jpg)

Dans la PR, seul Build s'exécute ; DeployRecette est ignoré par sa condition sur `main`.

![Run de la PR](captures/ex12-pr-build-seul.jpg)

Après la fusion, le run de `main` s'arrête avant DeployRecette. Au premier passage, il faut aussi autoriser le pipeline à utiliser `recette` (**Permit**), puis approuver.

![Attente d'approbation](captures/ex12-attente-approbation.jpg)

Le déploiement télécharge l'artefact `app` et lance le JAR : `RoomBook 1.0.0-SNAPSHOT : 1 reservation(s) enregistree(s).`

![Sortie du déploiement](captures/ex12-sortie-deploiement.jpg)
![Historique de recette](captures/ex12-historique-recette.jpg)

### Ex. 13 (bonus) : image Docker
Créer la connexion de service `dockerhub-connexion` avec un jeton Docker Hub, puis ajouter ce stage à la fin du fichier, en remplaçant `etudiant-x`. Il n'est pas dans la version finale, car un pipeline qui cite une connexion inexistante est refusé.

```yaml
  - stage: Image
    dependsOn: Build
    condition: and(succeeded(), eq(variables['Build.SourceBranch'], 'refs/heads/main'))
    jobs:
      - job: Docker
        steps:
          - task: Docker@2
            inputs:
              command: buildAndPush
              containerRegistry: dockerhub-connexion
              repository: etudiant-x/roombook-api
              tags: |
                $(Build.BuildId)
                latest
```
