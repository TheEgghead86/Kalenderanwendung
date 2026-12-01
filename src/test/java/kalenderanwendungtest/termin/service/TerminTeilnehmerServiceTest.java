package kalenderanwendungtest.termin.service;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerEntity;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TerminTeilnehmerServiceTest {

    @Mock
    private UserRepository userRepository;

    private TerminTeilnehmerService service;
    private TerminEntity termin;
    private UserEntity anna;
    private UserEntity ben;

    @BeforeEach
    void setUp() {
        service = new TerminTeilnehmerService(userRepository);

        anna = new UserEntity();
        anna.setId(5);
        anna.setVorname("Anna");
        ben = new UserEntity();
        ben.setId(6);
        ben.setVorname("Ben");

        termin = new TerminEntity();
        termin.setId(100);
        termin.setTeilnehmerListe(new ArrayList<>());
    }

    private TerminTeilnehmerEntity teilnahme(UserEntity user) {
        TerminTeilnehmerEntity teilnahme = new TerminTeilnehmerEntity();
        teilnahme.setTerminEntity(termin);
        teilnahme.setUserEntity(user);
        return teilnahme;
    }

    @Test
    void pruefungVerhindertBesitzerAlsZusaetzlichenTeilnehmer() {
        when(userRepository.findByVorname("Anna")).thenReturn(anna);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.pruefeTeilnehmer(List.of("Anna"), anna.getId()));
        Assertions.assertDoesNotThrow(
                () -> service.pruefeTeilnehmer(List.of("Anna"), ben.getId()));
    }

    @Test
    void synchronisationVerhindertBesitzerAlsTeilnehmer() {
        KalenderEntity kalender = new KalenderEntity();
        kalender.setUserEntity(anna);
        termin.setKalenderEntity(kalender);
        when(userRepository.findByVorname("Anna")).thenReturn(anna);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.syncTeilnehmer(termin, List.of("Anna")));
        Assertions.assertTrue(termin.getTeilnehmerListe().isEmpty());
    }

    @Test
    void pruefungLehntUnbekannteTeilnehmerAb() {
        when(userRepository.findByVorname("Anna")).thenReturn(anna);
        when(userRepository.findByVorname("Unbekannt")).thenReturn(null);

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.pruefeTeilnehmer(List.of("Anna", "Unbekannt")));

        Assertions.assertEquals("Der Teilnehmer 'Unbekannt' wurde nicht gefunden.",
                exception.getMessage());
    }

    @Test
    void pruefungAkzeptiertBekannteUndLeereTeilnehmerlisten() {
        when(userRepository.findByVorname("Anna")).thenReturn(anna);

        Assertions.assertDoesNotThrow(() -> service.pruefeTeilnehmer(List.of("Anna")));
        Assertions.assertDoesNotThrow(() -> service.pruefeTeilnehmer(List.of()));
    }

    @Test
    void fuegtGewuenschteTeilnehmerHinzu() {
        when(userRepository.findByVorname("Anna")).thenReturn(anna);
        when(userRepository.findByVorname("Ben")).thenReturn(ben);

        service.syncTeilnehmer(termin, List.of("Anna", "Ben"));

        Assertions.assertEquals(2, termin.getTeilnehmerListe().size());
    }

    @Test
    void entferntNichtMehrGewuenschteTeilnehmer() {
        termin.getTeilnehmerListe().add(teilnahme(anna));
        when(userRepository.findByVorname("Ben")).thenReturn(ben);

        service.syncTeilnehmer(termin, List.of("Ben"));

        Assertions.assertAll(
                () -> Assertions.assertEquals(1, termin.getTeilnehmerListe().size()),
                () -> Assertions.assertEquals("Ben",
                        termin.getTeilnehmerListe().get(0).getUserEntity().getVorname()));
    }

    @Test
    void leereEingabeEntferntAlleTeilnehmer() {
        termin.getTeilnehmerListe().add(teilnahme(anna));

        service.syncTeilnehmer(termin, List.of());

        Assertions.assertEquals(0, termin.getTeilnehmerListe().size());
    }

    @Test
    void lehntUnbekanntenTeilnehmerAb() {
        when(userRepository.findByVorname("Unbekannt")).thenReturn(null);

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.syncTeilnehmer(termin, List.of("Unbekannt")));
        Assertions.assertEquals("Der Teilnehmer 'Unbekannt' wurde nicht gefunden.",
                exception.getMessage());
    }

    @Test
    void unbekannterTeilnehmerLaesstBestehendeListeUnveraendert() {
        TerminTeilnehmerEntity bisherigeTeilnahme = teilnahme(anna);
        termin.getTeilnehmerListe().add(bisherigeTeilnahme);
        when(userRepository.findByVorname("Ben")).thenReturn(ben);
        when(userRepository.findByVorname("Unbekannt")).thenReturn(null);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.syncTeilnehmer(termin, List.of("Ben", "Unbekannt")));

        Assertions.assertEquals(List.of(bisherigeTeilnahme), termin.getTeilnehmerListe());
    }
}
