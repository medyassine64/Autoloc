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
import tn.esprit.yassinejouini4IET.Domain.Agence;
import tn.esprit.yassinejouini4IET.Service.IAgenceService;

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
class AgenceControllerTest {

    private static final String JSON = "{\"nom\":\"Agence A\",\"ville\":\"Tunis\"}";

    @Mock
    private IAgenceService agenceService;

    @InjectMocks
    private AgenceController agenceController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(agenceController).build();
    }

    private Agence newAgence() {
        Agence a = new Agence();
        a.setIdAgence(1L);
        a.setNom("Agence A");
        a.setVille("Tunis");
        return a;
    }

    @Test
    void addAgence_retourne201() throws Exception {
        when(agenceService.addAgence(any(Agence.class))).thenReturn(newAgence());

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Agence A"));
    }

    @Test
    void updateAgence_retourne200() throws Exception {
        when(agenceService.updateAgence(any(Long.class), any(Agence.class))).thenReturn(newAgence());

        mockMvc.perform(put("/agences/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(1));
    }

    @Test
    void getAgenceById_retourne200() throws Exception {
        when(agenceService.getAgenceById(1L)).thenReturn(newAgence());

        mockMvc.perform(get("/agences/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Tunis"));
    }

    @Test
    void getAllAgences_retourneLaListe() throws Exception {
        when(agenceService.getAllAgences()).thenReturn(List.of(newAgence(), newAgence()));

        mockMvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAgencesByVille_retourneLaListe() throws Exception {
        when(agenceService.getAgencesByVille("Tunis")).thenReturn(List.of(newAgence()));

        mockMvc.perform(get("/agences/ville/Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void deleteAgence_retourne204() throws Exception {
        mockMvc.perform(delete("/agences/1"))
                .andExpect(status().isNoContent());

        verify(agenceService).deleteAgence(1L);
    }
}
