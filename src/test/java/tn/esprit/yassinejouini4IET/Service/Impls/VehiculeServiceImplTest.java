package tn.esprit.yassinejouini4IET.Service.Impls;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.yassinejouini4IET.Domain.Vehicule;
import tn.esprit.yassinejouini4IET.Repository.IVehiculeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    private Vehicule newVehicule() {
        Vehicule v = new Vehicule();
        v.setIdVehicule(1L);
        v.setImmatriculation("123 TUN 4567");
        v.setMarque("Peugeot");
        return v;
    }

    @Test
    void getById_trouve_retourneLeVehicule() {
        Vehicule v = newVehicule();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));

        assertSame(v, vehiculeService.getById(1L));
    }

    @Test
    void getById_introuvable_leveEntityNotFound() {
        when(vehiculeRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> vehiculeService.getById(9L));
    }

    @Test
    void add_sauvegardeEtRetourne() {
        Vehicule v = newVehicule();
        when(vehiculeRepository.save(v)).thenReturn(v);

        assertSame(v, vehiculeService.add(v));
        verify(vehiculeRepository).save(v);
    }

    @Test
    void update_sauvegardeEtRetourne() {
        Vehicule v = newVehicule();
        when(vehiculeRepository.save(v)).thenReturn(v);

        assertSame(v, vehiculeService.update(v));
    }

    @Test
    void deleteById_delegueAuRepository() {
        vehiculeService.deleteById(1L);

        verify(vehiculeRepository).deleteById(1L);
    }

    @Test
    void findAll_retourneLaListeDuRepository() {
        when(vehiculeRepository.findAll()).thenReturn(List.of(newVehicule(), newVehicule()));

        assertEquals(2, vehiculeService.findAll().size());
    }

    @Test
    void findById_trouve_retourneLeVehicule() {
        Vehicule v = newVehicule();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));

        assertSame(v, vehiculeService.findById(1L));
    }

    @Test
    void findById_introuvable_leveEntityNotFound() {
        when(vehiculeRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> vehiculeService.findById(9L));
    }

    @Test
    void delete_supprimeViaLeRepository() {
        vehiculeService.delete(3L);

        verify(vehiculeRepository).deleteById(3L);
    }
}
