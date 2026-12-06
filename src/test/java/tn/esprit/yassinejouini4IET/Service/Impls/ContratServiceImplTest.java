package tn.esprit.yassinejouini4IET.Service.Impls;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.yassinejouini4IET.Domain.Contrat;
import tn.esprit.yassinejouini4IET.Domain.Reservation;
import tn.esprit.yassinejouini4IET.Repository.ContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private ContratRepository contratRepository;

    @InjectMocks
    private ContratServiceImpl contratService;

    private Contrat newContrat() {
        Contrat c = new Contrat();
        c.setMontantTotal(new BigDecimal("300"));
        return c;
    }

    @Test
    void addContrat_dateNulle_metLaDateDuJour() {
        Contrat c = newContrat();
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));

        Contrat result = contratService.addContrat(c);

        assertEquals(LocalDate.now(), result.getDateSignature());
    }

    @Test
    void addContrat_dateRenseignee_laConserve() {
        Contrat c = newContrat();
        LocalDate date = LocalDate.of(2024, 5, 1);
        c.setDateSignature(date);
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(date, contratService.addContrat(c).getDateSignature());
    }

    @Test
    void updateContrat_avecReservation_modifieTout() {
        Contrat existing = newContrat();
        Contrat nouveau = newContrat();
        nouveau.setMontantTotal(new BigDecimal("500"));
        nouveau.setValide(true);
        nouveau.setDateSignature(LocalDate.of(2024, 6, 1));
        Reservation r = new Reservation();
        nouveau.setReservation(r);
        when(contratRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(contratRepository.save(existing)).thenReturn(existing);

        Contrat result = contratService.updateContrat(1L, nouveau);

        assertEquals(new BigDecimal("500"), result.getMontantTotal());
        assertTrue(result.isValide());
        assertSame(r, result.getReservation());
    }

    @Test
    void updateContrat_sansReservation_gardeLAncienne() {
        Contrat existing = newContrat();
        Reservation ancienne = new Reservation();
        existing.setReservation(ancienne);
        Contrat nouveau = newContrat();
        when(contratRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(contratRepository.save(existing)).thenReturn(existing);

        Contrat result = contratService.updateContrat(1L, nouveau);

        assertSame(ancienne, result.getReservation());
    }

    @Test
    void updateContrat_inexistant_leveException() {
        when(contratRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> contratService.updateContrat(9L, newContrat()));
        verify(contratRepository, never()).save(any());
    }

    @Test
    void getContratById_trouve_retourneLeContrat() {
        Contrat c = newContrat();
        when(contratRepository.findById(1L)).thenReturn(Optional.of(c));

        assertSame(c, contratService.getContratById(1L));
    }

    @Test
    void getContratById_introuvable_leveExceptionAvecMessage() {
        when(contratRepository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> contratService.getContratById(5L));
        assertTrue(ex.getMessage().contains("5"));
    }

    @Test
    void getAllContrats_retourneToutesLesLignes() {
        when(contratRepository.findAll()).thenReturn(List.of(newContrat(), newContrat()));

        assertEquals(2, contratService.getAllContrats().size());
    }

    @Test
    void getContratsByValide_delegueAuRepository() {
        when(contratRepository.findByValide(true)).thenReturn(List.of(newContrat()));

        assertEquals(1, contratService.getContratsByValide(true).size());
    }

    @Test
    void getContratsBetween_delegueAuRepository() {
        LocalDate debut = LocalDate.of(2024, 1, 1);
        LocalDate fin = LocalDate.of(2024, 12, 31);
        when(contratRepository.findByDateSignatureBetween(debut, fin))
                .thenReturn(List.of(newContrat()));

        assertEquals(1, contratService.getContratsBetween(debut, fin).size());
    }

    @Test
    void validerContrat_existant_metValideATrue() {
        Contrat c = newContrat();
        when(contratRepository.findById(1L)).thenReturn(Optional.of(c));
        when(contratRepository.save(c)).thenReturn(c);

        assertTrue(contratService.validerContrat(1L).isValide());
    }

    @Test
    void validerContrat_inexistant_leveException() {
        when(contratRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> contratService.validerContrat(9L));
    }

    @Test
    void deleteContrat_existant_supprime() {
        when(contratRepository.existsById(1L)).thenReturn(true);

        contratService.deleteContrat(1L);

        verify(contratRepository).deleteById(1L);
    }

    @Test
    void deleteContrat_inexistant_leveExceptionEtNeSupprimePas() {
        when(contratRepository.existsById(7L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> contratService.deleteContrat(7L));
        verify(contratRepository, never()).deleteById(any());
    }
}
