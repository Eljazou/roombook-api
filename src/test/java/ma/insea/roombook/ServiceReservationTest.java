package ma.insea.roombook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceReservationTest {

    private ServiceReservation service;
    private Salle salle12;
    private LocalDateTime neufHeures;

    @BeforeEach
    void preparer() {
        service = new ServiceReservation();
        salle12 = new Salle("Salle 12", 40);
        neufHeures = LocalDateTime.of(2026, 12, 14, 9, 0);
    }

    @Test
    void reserveUneSalleLibre() {
        service.reserver(salle12, "Amine", neufHeures, neufHeures.plusHours(2), 30);
        assertEquals(1, service.nombreDeReservations());
    }

    @Test
    void refuseUnCreneauQuiChevauche() {
        service.reserver(salle12, "Amine", neufHeures, neufHeures.plusHours(2), 30);
        assertThrows(ReservationRefuseeException.class,
                () -> service.reserver(salle12, "Salma", neufHeures.plusHours(1), neufHeures.plusHours(3), 10));
    }

    @Test
    void accepteDeuxCreneauxQuiSeSuivent() {
        service.reserver(salle12, "Amine", neufHeures, neufHeures.plusHours(2), 30);
        service.reserver(salle12, "Salma", neufHeures.plusHours(2), neufHeures.plusHours(3), 10);
        assertEquals(2, service.nombreDeReservations());
    }

    @Test
    void refuseSiLaCapaciteEstDepassee() {
        assertThrows(ReservationRefuseeException.class,
                () -> service.reserver(salle12, "Amine", neufHeures, neufHeures.plusHours(1), 41));
    }

    @Test
    void annuleUneReservation() {
        Reservation r = service.reserver(salle12, "Amine", neufHeures, neufHeures.plusHours(1), 20);
        assertTrue(service.annuler(r));
        assertTrue(service.reservationsDe(salle12).isEmpty());
    }

    @Test
    void listeLesReservationsDUneSalle() {
        Salle amphi = new Salle("Amphi A", 200);
        service.reserver(salle12, "Amine", neufHeures, neufHeures.plusHours(1), 10);
        service.reserver(amphi, "Salma", neufHeures, neufHeures.plusHours(1), 150);

        assertThat(service.reservationsDe(salle12))
                .hasSize(1)
                .extracting(Reservation::demandeur)
                .containsExactly("Amine");
    }

    @Test
    void accepteUnCreneauQuiPrecedeUneReservation() {
        service.reserver(salle12, "Amine", neufHeures.plusHours(2), neufHeures.plusHours(3), 30);
        service.reserver(salle12, "Salma", neufHeures, neufHeures.plusHours(2), 10);
        assertEquals(2, service.nombreDeReservations());
    }
}
