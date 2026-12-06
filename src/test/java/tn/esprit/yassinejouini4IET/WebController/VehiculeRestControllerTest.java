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
import tn.esprit.yassinejouini4IET.Domain.Vehicule;
import tn.esprit.yassinejouini4IET.Service.IVehiculeService;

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
class VehiculeRestControllerTest {

    private static final String JSON = "{\"immatriculation\":\"123 TUN 4567\",\"marque\":\"Peugeot\"}";

    @Mock
    private IVehiculeService vehiculeService;

    @InjectMocks
    private VehiculeRestController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Vehicule newVehicule() {
        Vehicule v = new Vehicule();
        v.setIdVehicule(1L);
        v.setMarque("Peugeot");
        return v;
    }

    @Test
    void create_retourne201() throws Exception {
        when(vehiculeService.add(any(Vehicule.class))).thenReturn(newVehicule());

        mockMvc.perform(post("/vehicules/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.marque").value("Peugeot"));
    }

    @Test
    void getAll_retourneLaListe() throws Exception {
        when(vehiculeService.findAll()).thenReturn(List.of(newVehicule(), newVehicule()));

        mockMvc.perform(get("/vehicules/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getById_retourneLeVehicule() throws Exception {
        when(vehiculeService.findById(1L)).thenReturn(newVehicule());

        mockMvc.perform(get("/vehicules/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule").value(1));
    }

    @Test
    void update_retourneLeVehicule() throws Exception {
        when(vehiculeService.update(any(Vehicule.class))).thenReturn(newVehicule());

        mockMvc.perform(put("/vehicules/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marque").value("Peugeot"));
    }

    @Test
    void delete_appelleLeService() throws Exception {
        mockMvc.perform(delete("/vehicules/delete/1"))
                .andExpect(status().isOk());

        verify(vehiculeService).delete(1L);
    }
}
