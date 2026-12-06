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
import tn.esprit.yassinejouini4IET.Domain.Contrat;
import tn.esprit.yassinejouini4IET.Service.IContratService;

import java.time.LocalDate;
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
class ContratControllerTest {

    private static final String JSON = "{\"montantTotal\":300,\"valide\":false}";

    @Mock
    private IContratService contratService;

    @InjectMocks
    private ContratController contratController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(contratController).build();
    }

    private Contrat newContrat() {
        Contrat c = new Contrat();
        c.setIdContrat(1L);
        c.setValide(true);
        return c;
    }

    @Test
    void addContrat_retourne201() throws Exception {
        when(contratService.addContrat(any(Contrat.class))).thenReturn(newContrat());

        mockMvc.perform(post("/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idContrat").value(1));
    }

    @Test
    void updateContrat_retourne200() throws Exception {
        when(contratService.updateContrat(any(Long.class), any(Contrat.class))).thenReturn(newContrat());

        mockMvc.perform(put("/contrats/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").value(1));
    }

    @Test
    void validerContrat_retourne200() throws Exception {
        when(contratService.validerContrat(1L)).thenReturn(newContrat());

        mockMvc.perform(put("/contrats/1/valider"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valide").value(true));
    }

    @Test
    void getContratById_retourne200() throws Exception {
        when(contratService.getContratById(1L)).thenReturn(newContrat());

        mockMvc.perform(get("/contrats/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").value(1));
    }

    @Test
    void getAllContrats_retourneLaListe() throws Exception {
        when(contratService.getAllContrats()).thenReturn(List.of(newContrat(), newContrat()));

        mockMvc.perform(get("/contrats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getContratsByValide_retourneLaListe() throws Exception {
        when(contratService.getContratsByValide(true)).thenReturn(List.of(newContrat()));

        mockMvc.perform(get("/contrats/valide/true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getContratsBetween_retourneLaListe() throws Exception {
        when(contratService.getContratsBetween(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)))
                .thenReturn(List.of(newContrat()));

        mockMvc.perform(get("/contrats/periode")
                        .param("debut", "2024-01-01")
                        .param("fin", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void deleteContrat_retourne204() throws Exception {
        mockMvc.perform(delete("/contrats/1"))
                .andExpect(status().isNoContent());

        verify(contratService).deleteContrat(1L);
    }
}
