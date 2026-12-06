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
import tn.esprit.yassinejouini4IET.Domain.Employe;
import tn.esprit.yassinejouini4IET.Domain.RoleEmploye;
import tn.esprit.yassinejouini4IET.Service.IEmployeService;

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
class EmployeControllerTest {

    private static final String JSON = "{\"nom\":\"Ben Ali\",\"prenom\":\"Sami\"}";

    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private EmployeController employeController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(employeController).build();
    }

    private Employe newEmploye() {
        Employe e = new Employe();
        e.setIdEmploye(1L);
        e.setNom("Ben Ali");
        return e;
    }

    @Test
    void addEmploye_retourne201() throws Exception {
        when(employeService.addEmploye(any(Employe.class))).thenReturn(newEmploye());

        mockMvc.perform(post("/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Ben Ali"));
    }

    @Test
    void updateEmploye_retourne200() throws Exception {
        when(employeService.updateEmploye(any(Long.class), any(Employe.class))).thenReturn(newEmploye());

        mockMvc.perform(put("/employes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEmploye").value(1));
    }

    @Test
    void affecterEmployeAAgence_retourne200() throws Exception {
        when(employeService.affecterEmployeAAgence(1L, 2L)).thenReturn(newEmploye());

        mockMvc.perform(put("/employes/1/agence/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEmploye").value(1));
    }

    @Test
    void getEmployeById_retourne200() throws Exception {
        when(employeService.getEmployeById(1L)).thenReturn(newEmploye());

        mockMvc.perform(get("/employes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Ben Ali"));
    }

    @Test
    void getAllEmployes_retourneLaListe() throws Exception {
        when(employeService.getAllEmployes()).thenReturn(List.of(newEmploye(), newEmploye()));

        mockMvc.perform(get("/employes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getEmployesByRole_retourneLaListe() throws Exception {
        RoleEmploye role = RoleEmploye.values()[0];
        when(employeService.getEmployesByRole(role)).thenReturn(List.of(newEmploye()));

        mockMvc.perform(get("/employes/role/" + role.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getEmployesByAgence_retourneLaListe() throws Exception {
        when(employeService.getEmployesByAgence(2L)).thenReturn(List.of(newEmploye()));

        mockMvc.perform(get("/employes/agence/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void searchEmployesByNom_retourneLaListe() throws Exception {
        when(employeService.searchEmployesByNom("ben")).thenReturn(List.of(newEmploye()));

        mockMvc.perform(get("/employes/search").param("nom", "ben"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void deleteEmploye_retourne204() throws Exception {
        mockMvc.perform(delete("/employes/1"))
                .andExpect(status().isNoContent());

        verify(employeService).deleteEmploye(1L);
    }
}
