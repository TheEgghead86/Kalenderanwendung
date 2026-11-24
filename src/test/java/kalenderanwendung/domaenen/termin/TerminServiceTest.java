package kalenderanwendung.domaenen.termin;

import jakarta.persistence.EntityManager;
import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.user.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TerminServiceTest {

    private static final LocalDateTime BEGINN =
            LocalDateTime.of(2026, 11, 12, 10, 0);
    private static final LocalDateTime ENDE = BEGINN.plusHours(1);
    private static final LocalDateTime NEUER_BEGINN =
            LocalDateTime.of(2026, 11, 13, 12, 0);
    private static final LocalDateTime NEUES_ENDE =
            LocalDateTime.of(2026, 11, 13, 13, 0);

    @Mock
    private TerminRepository terminRepository;
    @Mock
    private KalenderRepository kalenderRepository;
    @Mock
    private TerminTeilnehmerService terminTeilnehmerService;
    @Mock
    private EntityManager entityManager;

    private TerminService service;
    private UserEntity owner;
    private KalenderEntity kalender;
    private TerminEntity entity;

    @BeforeEach
    void setUp() {
        owner = new UserEntity();
        owner.setId(10);
        owner.setVorname("Razputin");

        kalender = new KalenderEntity();
        kalender.setId(1);
        kalender.setUserEntity(owner);
        kalender.setIstgeloescht(false);

        entity = new TerminEntity();
        entity.setId(100);
        entity.setKalenderEntity(kalender);
        entity.setTitel("Alter Titel");
        entity.setBeschreibung("Alte Notiz");
        entity.setAnfang(Timestamp.valueOf(BEGINN));
        entity.setEnde(Timestamp.valueOf(ENDE));
        entity.setTeilnehmerListe(new ArrayList<>());

        service = spy(new TerminService(terminRepository, kalenderRepository,
                terminTeilnehmerService));
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
    }

    private void stubGefundenerTermin() {
        when(terminRepository.findById(100)).thenReturn(Optional.of(entity));
        when(kalenderRepository.findKalenderByUserId(10)).thenReturn(kalender);
    }

    private Termin aenderung() {
        Termin aenderung = new Termin("Ein anderer Owner", "Neuer Titel",
                NEUER_BEGINN, NEUES_ENDE, "Neue Notiz", List.of("Anna"));
        aenderung.setGanztaegig(true);
        return aenderung;
    }

    @Test
    void speichereTerminLegtNeuenTerminAn() {
        when(kalenderRepository.findById(1)).thenReturn(Optional.of(kalender));
        when(terminRepository.save(any(TerminEntity.class))).thenAnswer(invocation -> {
            TerminEntity gespeichert = invocation.getArgument(0);
            gespeichert.setId(100);
            return gespeichert;
        });
        Termin neu = new Termin("Razputin", "Neuer Termin",
                BEGINN, ENDE, "Notiz", List.of("Anna"));
        neu.setGanztaegig(true);

        TerminEntity gespeichert = service.speichereTermin(1, neu);

        ArgumentCaptor<TerminEntity> captor = ArgumentCaptor.forClass(TerminEntity.class);
        verify(terminRepository).save(captor.capture());
        TerminEntity uebergeben = captor.getValue();
        assertAll(
                () -> assertEquals(100, gespeichert.getId()),
                () -> assertSame(kalender, uebergeben.getKalenderEntity()),
                () -> assertEquals("Neuer Termin", uebergeben.getTitel()),
                () -> assertEquals("Notiz", uebergeben.getBeschreibung()),
                () -> assertEquals(Timestamp.valueOf(BEGINN), uebergeben.getAnfang()),
                () -> assertEquals(Timestamp.valueOf(ENDE), uebergeben.getEnde()),
                () -> assertTrue(uebergeben.getIstGanztaegig()));
    }

    @Test
    void speichereTerminWeistUngueltigeDatenZurueck() {
        Termin ohneTitel = new Termin("Razputin", " ", BEGINN, ENDE, "", List.of());
        Termin falscherZeitraum = new Termin("Razputin", "Titel", ENDE, BEGINN, "", List.of());

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.speichereTermin(1, ohneTitel)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.speichereTermin(1, falscherZeitraum)));
        verify(terminRepository, never()).save(any(TerminEntity.class));
    }

    @Test
    void speichereTerminVerweigertGeloeschtenKalender() {
        kalender.setIstgeloescht(true);
        when(kalenderRepository.findById(1)).thenReturn(Optional.of(kalender));

        assertThrows(IllegalArgumentException.class,
                () -> service.speichereTermin(1,
                        new Termin("Razputin", "Titel", BEGINN, ENDE, "", List.of())));
        verify(terminRepository, never()).save(any(TerminEntity.class));
    }

    @Test
    void aendereTerminUebernimmtNurErlaubteFelder() {
        stubGefundenerTermin();
        when(terminRepository.saveAndFlush(entity)).thenReturn(entity);

        service.aendereTermin(10, 100, aenderung());

        assertAll(
                () -> assertEquals("Neuer Titel", entity.getTitel()),
                () -> assertEquals("Neue Notiz", entity.getBeschreibung()),
                () -> assertEquals(Timestamp.valueOf(NEUER_BEGINN), entity.getAnfang()),
                () -> assertEquals(Timestamp.valueOf(NEUES_ENDE), entity.getEnde()),
                () -> assertTrue(entity.getIstGanztaegig()),
                () -> assertSame(kalender, entity.getKalenderEntity()),
                () -> assertEquals("Razputin", owner.getVorname()));
        verify(terminTeilnehmerService).syncTeilnehmer(entity, List.of("Anna"));
        verify(terminRepository).saveAndFlush(entity);
        verify(service, never()).markRollback();
    }

    @Test
    void aendereTerminSetztBeiDatenbankfehlerRollbackUndWirft() {
        stubGefundenerTermin();
        when(terminRepository.saveAndFlush(entity))
                .thenThrow(new DataIntegrityViolationException("DB-Fehler"));

        TerminUpdateException exception = assertThrows(TerminUpdateException.class,
                () -> service.aendereTermin(10, 100, aenderung()));

        assertTrue(exception.getMessage().contains("nicht aktualisiert"));
        assertTrue(exception.getCause() instanceof DataIntegrityViolationException);
        verify(service).markRollback();
        verify(entityManager).refresh(entity);
    }

    @Test
    void aendereTerminRollbackAuchBeiFehlerInDerTeilnehmerSynchronisation() {
        stubGefundenerTermin();
        doThrow(new IllegalArgumentException("Teilnehmer nicht gefunden"))
                .when(terminTeilnehmerService)
                .syncTeilnehmer(entity, List.of("Anna"));

        TerminUpdateException exception = assertThrows(TerminUpdateException.class,
                () -> service.aendereTermin(10, 100, aenderung()));

        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        verify(service).markRollback();
        verify(entityManager).refresh(entity);
        verify(terminRepository, never()).saveAndFlush(entity);
    }

    @Test
    void aendereTerminFängtUngueltigeEingabenAbOhneZuSpeichern() {
        stubGefundenerTermin();
        Termin ungueltig = new Termin("Owner", "", BEGINN, ENDE, "", List.of());

        TerminUpdateException exception = assertThrows(TerminUpdateException.class,
                () -> service.aendereTermin(10, 100, ungueltig));

        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        verify(service).markRollback();
        verify(terminRepository, never()).saveAndFlush(entity);
    }

    @Test
    void aendereTerminVerhindertZugriffAufFremdenKalender() {
        when(terminRepository.findById(100)).thenReturn(Optional.of(entity));
        KalenderEntity fremd = new KalenderEntity();
        fremd.setId(2);
        fremd.setUserEntity(owner);
        when(kalenderRepository.findKalenderByUserId(10)).thenReturn(fremd);

        TerminUpdateException exception = assertThrows(TerminUpdateException.class,
                () -> service.aendereTermin(10, 100, aenderung()));

        assertTrue(exception.getCause().getMessage().contains("gehört nicht"));
        verify(terminRepository, never()).saveAndFlush(entity);
    }

    @Test
    void findeTermineMapptOwnerUndZeitraum() {
        when(kalenderRepository.findKalenderByUserId(10)).thenReturn(kalender);
        when(terminRepository.findByKalenderEntity_IdOrderByAnfangAsc(1))
                .thenReturn(List.of(entity));

        List<Termin> termine = service.findeTermine(10);

        assertEquals(1, termine.size());
        assertAll(
                () -> assertEquals(100, termine.get(0).getId()),
                () -> assertEquals("Alter Titel", termine.get(0).getTitel()),
                () -> assertEquals("Razputin", termine.get(0).getTerminOwner()),
                () -> assertEquals(BEGINN, termine.get(0).getBegin()),
                () -> assertEquals(ENDE, termine.get(0).getEnd()));
    }

    @Test
    void findeTerminMeldetFehlendenTermin() {
        when(terminRepository.findById(404)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class, () -> service.findeTermin(404, 10));
        assertEquals("Der Termin wurde nicht gefunden.", exception.getMessage());
    }
}
