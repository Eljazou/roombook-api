package ma.insea.roombook;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Règles métier de la réservation des salles. */
public class ServiceReservation {

    private final List<Reservation> reservations = new ArrayList<>();

    public Reservation reserver(Salle salle, String demandeur, LocalDateTime debut, LocalDateTime fin, int participants) {
        if (participants > salle.capacite()) {
            throw new ReservationRefuseeException("Capacité dépassée : " + participants + " > " + salle.capacite());
        }
        Reservation demande = new Reservation(salle, demandeur, debut, fin, participants);
        for (Reservation existante : reservations) {
            if (existante.chevauche(demande)) {
                throw new ReservationRefuseeException("Salle déjà réservée par " + existante.demandeur());
            }
        }
        reservations.add(demande);
        return demande;
    }

    public boolean annuler(Reservation reservation) {
        return reservations.remove(reservation);
    }

    public List<Reservation> reservationsDe(Salle salle) {
        return reservations.stream().filter(r -> r.salle().equals(salle)).toList();
    }

    public int nombreDeReservations() {
        return reservations.size();
    }
}
