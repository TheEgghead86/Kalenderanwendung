package kalenderanwendung.domaenen.terminteilnehmerentity;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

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
        Mockito.when(userRepository.findByVorname("Anna")).thenReturn(anna);
        Mockito.when(userRepository.findByVorname("Ben")).thenReturn(ben);

        service.syncTeilnehmer(termin, List.of("Anna", "Ben"));

        Assertions.assertAll(
                () -> Assertions.assertEquals(2, termin.getTeilnehmerListe().size()),
                () -> Assertions.assertEquals(anna,
                        termin.getTeilnehmerListe().get(0).getUserEntity()),
                () -> Assertions.assertEquals(ben,
                        termin.getTeilnehmerListe().get(1).getUserEntity()));
    }

    @Test
    void entferntNichtMehrGewuenschteTeilnehmer() {
        termin.getTeilnehmerListe().add(teilnahme(anna));
        Mockito.when(userRepository.findByVorname("Ben")).thenReturn(ben);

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
        Mockito.when(userRepository.findByVorname("Unbekannt")).thenReturn(null);

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.syncTeilnehmer(termin, List.of("Unbekannt")));
        Assertions.assertEquals("Der Teilnehmer 'Unbekannt' wurde nicht gefunden.",
                exception.getMessage());
    }
}