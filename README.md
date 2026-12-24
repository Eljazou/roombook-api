# RoomBook API

Projet fictif du TP « Automatisation du pipeline CI/CD » (module DevOps).
Gestion des réservations de salles : une salle ne peut pas être réservée deux fois
sur le même créneau, ni au-delà de sa capacité.

## Construire et tester

    mvn clean verify

Sans Maven installé : `./mvnw clean verify` (`mvnw.cmd clean verify` sous Windows).

## Lancer

    java -jar target/roombook-api-1.0.0-SNAPSHOT.jar
