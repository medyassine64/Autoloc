package tn.esprit.yassinejouini4IET.WebController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.yassinejouini4IET.Domain.Client;
import tn.esprit.yassinejouini4IET.Service.IClientService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {

    private static final String JSON = "{\"nom\":\"Jouini\",\"prenom\":\"Yassine\",\"email\":\"a@test.tn\"}";

    @Mock
    private IClientService clientService;

    @InjectMocks
    private ClientController clientController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clientController).build();
    }

    private Client newClient() {
        Client c = new Client();
        c.setIdClient(1L);
        c.setNom("Jouini");
        c.setEmail("a@test.tn");
        return c;
    }

    @Test
    void addClient_retourne201() throws Exception {
        when(clientService.addClient(any(Client.class))).thenReturn(newClient());

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Jouini"));
    }

    @Test
    void updateClient_retourne200() throws Exception {
        when(clientService.updateClient(any(Long.class), any(Client.class))).thenReturn(newClient());

        mockMvc.perform(put("/clients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idClient").value(1));
    }

    @Test
    void getClientById_retourne200() throws Exception {
        when(clientService.getClientById(1L)).thenReturn(newClient());

        mockMvc.perform(get("/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("a@test.tn"));
    }

    @Test
    void getClientByEmail_retourne200() throws Exception {
        when(clientService.getClientByEmail("a@test.tn")).thenReturn(newClient());

        mockMvc.perform(get("/clients/email/a@test.tn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Jouini"));
    }

    @Test
    void getAllClients_retourneLaListe() throws Exception {
        when(clientService.getAllClients()).thenReturn(List.of(newClient(), newClient()));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void searchClientsByNom_retourneLaListe() throws Exception {
        when(clientService.searchClientsByNom("jou")).thenReturn(List.of(newClient()));

        mockMvc.perform(get("/clients/search").param("nom", "jou"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void deleteClient_retourne204() throws Exception {
        mockMvc.perform(delete("/clients/1"))
                .andExpect(status().isNoContent());

        verify(clientService).deleteClient(1L);
    }
}
