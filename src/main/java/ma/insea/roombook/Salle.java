package ma.insea.roombook;

/** Une salle réservable de l'école. */
public record Salle(String nom, int capacite) {

    public Salle {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la salle est obligatoire");
        }
        if (capacite <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive");
        }
    }
}
