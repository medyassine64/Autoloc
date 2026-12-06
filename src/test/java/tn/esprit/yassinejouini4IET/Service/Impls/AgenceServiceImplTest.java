package tn.esprit.yassinejouini4IET.Service.Impls;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.yassinejouini4IET.Domain.Agence;
import tn.esprit.yassinejouini4IET.Repository.AgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private AgenceRepository agenceRepository;

    @InjectMocks
    private AgenceServiceImpl agenceService;

    private Agence newAgence(String nom, String ville) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(ville);
        a.setAdresse("Rue 1");
        a.setTelephone("71000000");
        return a;
    }

    @Test
    void addAgence_sauvegardeEtRetourne() {
        Agence agence = newAgence("Agence A", "Tunis");
        when(agenceRepository.save(agence)).thenReturn(agence);

        assertSame(agence, agenceService.addAgence(agence));
        verify(agenceRepository).save(agence);
    }

    @Test
    void updateAgence_existante_modifieLesChamps() {
        Agence existing = newAgence("Ancienne", "Sfax");
        Agence nouvelle = newAgence("Nouvelle", "Tunis");
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agenceRepository.save(existing)).thenReturn(existing);

        Agence result = agenceService.updateAgence(1L, nouvelle);

        assertEquals("Nouvelle", result.getNom());
        assertEquals("Tunis", result.getVille());
        verify(agenceRepository).save(existing);
    }

    @Test
    void updateAgence_inexistante_leveException() {
        when(agenceRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> agenceService.updateAgence(9L, newAgence("X", "Y")));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void getAgenceById_trouvee_retourneLAgence() {
        Agence agence = newAgence("A", "Tunis");
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));

        assertSame(agence, agenceService.getAgenceById(1L));
    }

    @Test
    void getAgenceById_introuvable_leveExceptionAvecMessage() {
        when(agenceRepository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> agenceService.getAgenceById(5L));
        assertTrue(ex.getMessage().contains("5"));
    }

    @Test
    void getAllAgences_retourneToutesLesLignes() {
        when(agenceRepository.findAll())
                .thenReturn(List.of(newAgence("A", "Tunis"), newAgence("B", "Sfax")));

        assertEquals(2, agenceService.getAllAgences().size());
    }

    @Test
    void getAgencesByVille_delegueAuRepository() {
        when(agenceRepository.findByVille("Tunis"))
                .thenReturn(List.of(newAgence("A", "Tunis")));

        assertEquals(1, agenceService.getAgencesByVille("Tunis").size());
    }

    @Test
    void deleteAgence_existante_supprime() {
        when(agenceRepository.existsById(1L)).thenReturn(true);

        agenceService.deleteAgence(1L);

        verify(agenceRepository).deleteById(1L);
    }

    @Test
    void deleteAgence_inexistante_leveExceptionEtNeSupprimePas() {
        when(agenceRepository.existsById(7L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> agenceService.deleteAgence(7L));
        verify(agenceRepository, never()).deleteById(any());
    }
}
