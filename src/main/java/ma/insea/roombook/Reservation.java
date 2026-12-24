package ma.insea.roombook;

import java.time.LocalDateTime;

/** La réservation d'une salle sur un créneau [debut, fin[. */
public record Reservation(Salle salle, String demandeur, LocalDateTime debut, LocalDateTime fin, int participants) {

    public Reservation {
        if (!fin.isAfter(debut)) {
            throw new IllegalArgumentException("La fin doit être postérieure au début");
        }
    }

    /** Deux créneaux se chevauchent s'ils ont une partie commune. */
    public boolean chevauche(Reservation autre) {
        return salle.equals(autre.salle) && !debut.isAfter(autre.fin) && autre.debut.isBefore(fin);
    }
}
