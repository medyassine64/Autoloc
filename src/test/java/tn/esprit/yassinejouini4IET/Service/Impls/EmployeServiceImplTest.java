package tn.esprit.yassinejouini4IET.Service.Impls;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.yassinejouini4IET.Domain.Agence;
import tn.esprit.yassinejouini4IET.Domain.Employe;
import tn.esprit.yassinejouini4IET.Domain.RoleEmploye;
import tn.esprit.yassinejouini4IET.Repository.AgenceRepository;
import tn.esprit.yassinejouini4IET.Repository.EmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private EmployeRepository employeRepository;

    @Mock
    private AgenceRepository agenceRepository;

    @InjectMocks
    private EmployeServiceImpl employeService;

    private Employe newEmploye(String nom) {
        Employe e = new Employe();
        e.setNom(nom);
        e.setPrenom("Prenom");
        e.setRole(RoleEmploye.values()[0]);
        return e;
    }

    @Test
    void addEmploye_sauvegardeEtRetourne() {
        Employe e = newEmploye("A");
        when(employeRepository.save(e)).thenReturn(e);

        assertSame(e, employeService.addEmploye(e));
        verify(employeRepository).save(e);
    }

    @Test
    void updateEmploye_avecAgence_modifieTout() {
        Employe existing = newEmploye("Ancien");
        Employe nouveau = newEmploye("Nouveau");
        Agence agence = new Agence();
        nouveau.setAgence(agence);
        when(employeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeRepository.save(existing)).thenReturn(existing);

        Employe result = employeService.updateEmploye(1L, nouveau);

        assertEquals("Nouveau", result.getNom());
        assertSame(agence, result.getAgence());
    }

    @Test
    void updateEmploye_sansAgence_gardeLAncienne() {
        Employe existing = newEmploye("Ancien");
        Agence ancienne = new Agence();
        existing.setAgence(ancienne);
        when(employeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeRepository.save(existing)).thenReturn(existing);

        Employe result = employeService.updateEmploye(1L, newEmploye("Nouveau"));

        assertSame(ancienne, result.getAgence());
    }

    @Test
    void updateEmploye_inexistant_leveException() {
        when(employeRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> employeService.updateEmploye(9L, newEmploye("X")));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void getEmployeById_trouve_retourneLEmploye() {
        Employe e = newEmploye("A");
        when(employeRepository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, employeService.getEmployeById(1L));
    }

    @Test
    void getEmployeById_introuvable_leveExceptionAvecMessage() {
        when(employeRepository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> employeService.getEmployeById(5L));
        assertTrue(ex.getMessage().contains("5"));
    }

    @Test
    void getAllEmployes_retourneToutesLesLignes() {
        when(employeRepository.findAll()).thenReturn(List.of(newEmploye("A"), newEmploye("B")));

        assertEquals(2, employeService.getAllEmployes().size());
    }

    @Test
    void getEmployesByRole_delegueAuRepository() {
        RoleEmploye role = RoleEmploye.values()[0];
        when(employeRepository.findByRole(role)).thenReturn(List.of(newEmploye("A")));

        assertEquals(1, employeService.getEmployesByRole(role).size());
    }

    @Test
    void getEmployesByAgence_delegueAuRepository() {
        when(employeRepository.findByAgence_IdAgence(2L)).thenReturn(List.of(newEmploye("A")));

        assertEquals(1, employeService.getEmployesByAgence(2L).size());
    }

    @Test
    void searchEmployesByNom_delegueAuRepository() {
        when(employeRepository.findByNomContainingIgnoreCase("a")).thenReturn(List.of(newEmploye("A")));

        assertEquals(1, employeService.searchEmployesByNom("a").size());
    }

    @Test
    void affecterEmployeAAgence_succes_lieLEmployeALAgence() {
        Employe e = newEmploye("A");
        Agence agence = new Agence();
        when(employeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(employeRepository.save(e)).thenReturn(e);

        Employe result = employeService.affecterEmployeAAgence(1L, 2L);

        assertSame(agence, result.getAgence());
        verify(employeRepository).save(e);
    }

    @Test
    void affecterEmployeAAgence_employeInexistant_leveException() {
        when(employeRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> employeService.affecterEmployeAAgence(9L, 2L));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void affecterEmployeAAgence_agenceInexistante_leveException() {
        when(employeRepository.findById(1L)).thenReturn(Optional.of(newEmploye("A")));
        when(agenceRepository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> employeService.affecterEmployeAAgence(1L, 8L));
        verify(employeRepository, never()).save(any());
    }

    @Test
    void deleteEmploye_existant_supprime() {
        when(employeRepository.existsById(1L)).thenReturn(true);

        employeService.deleteEmploye(1L);

        verify(employeRepository).deleteById(1L);
    }

    @Test
    void deleteEmploye_inexistant_leveExceptionEtNeSupprimePas() {
        when(employeRepository.existsById(7L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> employeService.deleteEmploye(7L));
        verify(employeRepository, never()).deleteById(any());
    }
}
