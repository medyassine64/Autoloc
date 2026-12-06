package tn.esprit.yassinejouini4IET.Service.Impls;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.yassinejouini4IET.Domain.Client;
import tn.esprit.yassinejouini4IET.Repository.ClientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client newClient(String nom, String email) {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom("Prenom");
        c.setEmail(email);
        c.setTelephone("12345678");
        c.setNumPermis("P-001");
        return c;
    }

    @Test
    void addClient_dateNulle_metLaDateDuJour() {
        Client client = newClient("Jouini", "a@test.tn");
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.addClient(client);

        assertEquals(LocalDate.now(), result.getDateInscription());
        verify(clientRepository).save(client);
    }

    @Test
    void addClient_dateDejaRenseignee_laConserve() {
        Client client = newClient("Jouini", "a@test.tn");
        LocalDate date = LocalDate.of(2024, 1, 15);
        client.setDateInscription(date);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.addClient(client);

        assertEquals(date, result.getDateInscription());
    }

    @Test
    void updateClient_clientExistant_modifieLesChamps() {
        Client existing = newClient("Ancien", "ancien@test.tn");
        Client nouveau = newClient("Nouveau", "nouveau@test.tn");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clientRepository.save(existing)).thenReturn(existing);

        Client result = clientService.updateClient(1L, nouveau);

        assertEquals("Nouveau", result.getNom());
        assertEquals("nouveau@test.tn", result.getEmail());
        verify(clientRepository).save(existing);
    }

    @Test
    void updateClient_clientInexistant_leveException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> clientService.updateClient(99L, newClient("X", "x@test.tn")));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void getClientById_trouve_retourneLeClient() {
        Client client = newClient("Jouini", "a@test.tn");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        assertSame(client, clientService.getClientById(1L));
    }

    @Test
    void getClientById_introuvable_leveExceptionAvecMessage() {
        when(clientRepository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> clientService.getClientById(5L));
        assertTrue(ex.getMessage().contains("5"));
    }

    @Test
    void getClientByEmail_trouve_retourneLeClient() {
        Client client = newClient("Jouini", "a@test.tn");
        when(clientRepository.findByEmail("a@test.tn")).thenReturn(Optional.of(client));

        assertSame(client, clientService.getClientByEmail("a@test.tn"));
    }

    @Test
    void getClientByEmail_introuvable_leveException() {
        when(clientRepository.findByEmail("zz@test.tn")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> clientService.getClientByEmail("zz@test.tn"));
    }

    @Test
    void getAllClients_retourneToutesLesLignes() {
        List<Client> liste = List.of(newClient("A", "a@t.tn"), newClient("B", "b@t.tn"));
        when(clientRepository.findAll()).thenReturn(liste);

        assertEquals(2, clientService.getAllClients().size());
    }

    @Test
    void searchClientsByNom_delegueAuRepository() {
        List<Client> liste = List.of(newClient("Jouini", "a@t.tn"));
        when(clientRepository.findByNomContainingIgnoreCase("jou")).thenReturn(liste);

        assertEquals(1, clientService.searchClientsByNom("jou").size());
    }

    @Test
    void deleteClient_existant_supprime() {
        when(clientRepository.existsById(1L)).thenReturn(true);

        clientService.deleteClient(1L);

        verify(clientRepository).deleteById(1L);
    }

    @Test
    void deleteClient_inexistant_leveExceptionEtNeSupprimePas() {
        when(clientRepository.existsById(7L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> clientService.deleteClient(7L));
        verify(clientRepository, never()).deleteById(any());
    }
}
