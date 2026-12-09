package pe.intevex.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de humo: levanta la aplicación completa y llama a los endpoints como lo haría un cliente.
 * En la sesión 7 vemos pruebas más finas (@WebMvcTest, Mockito, Testcontainers).
 */
@SpringBootTest
@AutoConfigureMockMvc
class OrdersServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
        // Si la aplicación no arranca (un bean mal configurado, el CSV no existe...), esta prueba falla.
    }

    @Test
    void listaLosCuatroProductosDelCatalogo() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].sku").value("KB-001"));
    }

    @Test
    void buscaUnProductoPorSku() throws Exception {
        mockMvc.perform(get("/products/MS-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse inalámbrico"))
                .andExpect(jsonPath("$.price").value(79.90))
                .andExpect(jsonPath("$.stockLevel").value("LOW"));
    }

    @Test
    void responde404SiElSkuNoExiste() throws Exception {
        mockMvc.perform(get("/products/XX-999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actuatorHealthEstaArriba() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
