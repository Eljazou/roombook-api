package ma.insea.roombook;

/** Levée quand une réservation viole une règle métier. */
public class ReservationRefuseeException extends RuntimeException {

    public ReservationRefuseeException(String message) {
        super(message);
    }
}
