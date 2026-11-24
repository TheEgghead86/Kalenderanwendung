package kalenderanwendung.domaenen.terminteilnehmerentity;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    void fuegtGewuenschteTeilnehmerHinzu() {
        when(userRepository.findByVorname("Anna")).thenReturn(anna);
        when(userRepository.findByVorname("Ben")).thenReturn(ben);

        service.syncTeilnehmer(termin, List.of("Anna", "Ben"));

        assertEquals(2, termin.getTeilnehmerListe().size());
    }

    @Test
    void entferntNichtMehrGewuenschteTeilnehmer() {
        termin.getTeilnehmerListe().add(teilnahme(anna));
        when(userRepository.findByVorname("Ben")).thenReturn(ben);

        service.syncTeilnehmer(termin, List.of("Ben"));

        assertAll(
                () -> assertEquals(1, termin.getTeilnehmerListe().size()),
                () -> assertEquals("Ben",
                        termin.getTeilnehmerListe().get(0).getUserEntity().getVorname()));
    }

    @Test
    void leereEingabeEntferntAlleTeilnehmer() {
        termin.getTeilnehmerListe().add(teilnahme(anna));

        service.syncTeilnehmer(termin, List.of());

        assertEquals(0, termin.getTeilnehmerListe().size());
    }

    @Test
    void lehntUnbekanntenTeilnehmerAb() {
        when(userRepository.findByVorname("Unbekannt")).thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.syncTeilnehmer(termin, List.of("Unbekannt")));
        assertEquals("Der Teilnehmer 'Unbekannt' wurde nicht gefunden.",
                exception.getMessage());
    }
}
