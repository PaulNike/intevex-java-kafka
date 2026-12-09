package pe.intevex.orders;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de la API completa.
 *
 * @DirtiesContext: los datos viven en memoria y estas pruebas los modifican (crean, borran).
 * Con esta anotación Spring levanta un contexto nuevo antes de cada prueba, así ninguna depende de otra.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrdersServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    // ---------------- Productos ----------------

    @Test
    void listaLosCuatroProductosDelCatalogo() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void productoInexistenteRespondeProblemDetail404() throws Exception {
        mockMvc.perform(get("/products/XX-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.detail").value("No existe un producto con SKU XX-999"))
                .andExpect(jsonPath("$.instance").value("/products/XX-999"));
    }

    @Test
    void creaUnProducto() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("""
                        { "sku": "PD-005", "name": "Pad mouse XL", "price": 49.90, "stock": 20 }
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/products/PD-005"))
                .andExpect(jsonPath("$.stockLevel").value("AVAILABLE"));
    }

    @Test
    void rechazaUnProductoConDatosInvalidos() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("""
                        { "sku": "PD-005", "name": "", "price": 0, "stock": 20 }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    @Test
    void rechazaUnSkuRepetido() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("""
                        { "sku": "KB-001", "name": "Otro teclado", "price": 99.90, "stock": 1 }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Producto duplicado"));
    }

    @Test
    void actualizaUnProducto() throws Exception {
        mockMvc.perform(put("/products/MS-002").contentType(MediaType.APPLICATION_JSON).content("""
                        { "name": "Mouse inalámbrico Pro", "price": 89.90, "stock": 10 }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse inalámbrico Pro"))
                .andExpect(jsonPath("$.stockLevel").value("AVAILABLE"));
    }

    @Test
    void eliminaUnProducto() throws Exception {
        mockMvc.perform(delete("/products/HS-004")).andExpect(status().isNoContent());
        mockMvc.perform(get("/products/HS-004")).andExpect(status().isNotFound());
    }

    // ---------------- Pedidos ----------------

    @Test
    void creaUnPedidoConDescuentoVip() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        { "customerId": "C-1", "items": [ { "sku": "KB-001", "quantity": 1 }, { "sku": "MS-002", "quantity": 2 } ] }
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.subtotal").value(359.70))
                .andExpect(jsonPath("$.discount").value(35.97))
                .andExpect(jsonPath("$.total").value(323.73));
    }

    @Test
    void rechazaUnPedidoSinStock() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        { "customerId": "C-1", "items": [ { "sku": "MS-002", "quantity": 5 } ] }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Stock insuficiente"))
                .andExpect(jsonPath("$.available").value(3));
    }

    @Test
    void rechazaUnPedidoSinItems() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        { "customerId": "C-1", "items": [] }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("items"));
    }

    @Test
    void rechazaUnPedidoDeUnClienteInexistente() throws Exception {
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        { "customerId": "C-99", "items": [ { "sku": "KB-001", "quantity": 1 } ] }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void confirmaYNoPermiteVolverACancelarUnPedidoCancelado() throws Exception {
        String body = mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        { "customerId": "C-2", "items": [ { "sku": "KB-001", "quantity": 1 } ] }
                        """))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post("/orders/{id}/confirm", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
        mockMvc.perform(post("/orders/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mockMvc.perform(post("/orders/{id}/cancel", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Operación no permitida"));
    }

    @Test
    void pedidoInexistenteResponde404() throws Exception {
        mockMvc.perform(get("/orders/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
