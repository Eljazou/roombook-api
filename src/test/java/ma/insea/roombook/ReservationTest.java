package ma.insea.roombook;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservationTest {

    @Test
    void refuseUneFinAvantLeDebut() {
        Salle salle = new Salle("Salle 12", 40);
        LocalDateTime neufHeures = LocalDateTime.of(2026, 12, 14, 9, 0);

        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(salle, "Amine", neufHeures, neufHeures.minusHours(1), 10));
    }
}
