
package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import es.upm.grise.exceptions.IncorrectItemException;

/**
 * Tests de la clase Order según la especificación.
 * Frameworks: JUnit 5 (Jupiter) y Mockito.
 */
public class OrderTest {

    // ---- Helpers ----

    /**
     * Crea un mock de Item con respuestas programadas.
     * Importante: product es de tipo Product (coincide con la firma de Item#getProduct()).
     */
    private Item mockItem(Product product, double price, int quantity) {
        Item item = mock(Item.class);
        when(item.getProduct()).thenReturn(product);
        when(item.getPrice()).thenReturn(price);
        when(item.getQuantity()).thenReturn(quantity);
        // setQuantity es void; lo verificaremos por interacción con Mockito.
        return item;
    }

    // ---- Estado inicial ----

    @Test
    @DisplayName("Al crear una Order, la lista de items está vacía pero no es nula")
    void constructor_inicializaListaVaciaPeroNoNula() {
        Order order = new Order();
        Collection<Item> items = order.getItems();

        assertNotNull(items, "La colección de items no debe ser nula");
        assertTrue(items.isEmpty(), "La colección de items debe iniciar vacía");
    }

    // ---- Validaciones ----

    @Test
    @DisplayName("addItem lanza IncorrectItemException si el price < 0")
    void addItem_precioNegativo_lanzaExcepcion() {
        Order order = new Order();
        Product product = mock(Product.class);
        Item item = mockItem(product, -1.0, 1);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    @DisplayName("addItem lanza IncorrectItemException si la quantity == 0")
    void addItem_cantidadCero_lanzaExcepcion() {
        Order order = new Order();
        Product product = mock(Product.class);
        Item item = mockItem(product, 10.0, 0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    @DisplayName("addItem lanza IncorrectItemException si la quantity < 0")
    void addItem_cantidadNegativa_lanzaExcepcion() {
        Order order = new Order();
        Product product = mock(Product.class);
        Item item = mockItem(product, 10.0, -5);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    // ---- Casos funcionales básicos ----

    @Test
    @DisplayName("addItem permite price == 0 y añade el item")
    void addItem_precioCero_permitidoYAniade() throws Exception {
        Order order = new Order();
        Product product = mock(Product.class);
        Item item = mockItem(product, 0.0, 2);

        order.addItem(item);

        assertEquals(1, order.getItems().size(), "Debe haberse añadido un item");
        assertTrue(order.getItems().contains(item), "La colección debe contener el mismo item (mock)");
    }

    @Test
    @DisplayName("addItem con producto no existente añade una nueva línea")
    void addItem_productoNuevo_aniadeLinea() throws Exception {
        Order order = new Order();
        Product p1 = mock(Product.class);
        Item item1 = mockItem(p1, 10.0, 3);

        order.addItem(item1);

        assertEquals(1, order.getItems().size());
        assertTrue(order.getItems().contains(item1));
    }

    @Test
    @DisplayName("addItem con producto distinto (aunque mismo precio) añade línea")
    void addItem_productoDistintoMismoPrecio_aniadeLinea() throws Exception {
        Order order = new Order();
        Product p1 = mock(Product.class);
        Product p2 = mock(Product.class); // producto distinto
        Item item1 = mockItem(p1, 10.0, 3);
        Item item2 = mockItem(p2, 10.0, 2);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(2, order.getItems().size(), "Al ser productos distintos, deben ser dos líneas");
        assertTrue(order.getItems().contains(item1));
        assertTrue(order.getItems().contains(item2));
    }

    // ---- Reglas de combinación / duplicación ----

    @Test
    @DisplayName("Si existe el mismo producto y mismo precio, se incrementa la cantidad del item existente")
    void addItem_mismoProductoMismoPrecio_incrementaCantidad() throws Exception {
        Order order = new Order();
        Product product = mock(Product.class);

        // Item existente en la order
        Item existente = mockItem(product, 10.0, 3);
        order.getItems().add(existente); // usamos el getter (devuelve la colección real)

        // Item entrante
        Item entrante = mockItem(product, 10.0, 2);

        order.addItem(entrante);

        // Verificamos que NO se añadió una nueva línea
        assertEquals(1, order.getItems().size(), "No debe añadirse un nuevo item; se debe fusionar");

        // Verificamos que se llamó a setQuantity con la suma
        ArgumentCaptor<Integer> cantidadCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(existente, times(1)).setQuantity(cantidadCaptor.capture());
        assertEquals(3 + 2, cantidadCaptor.getValue());
    }

    @Test
    @DisplayName("Si existe el mismo producto pero diferente precio, se añade una nueva línea")
    void addItem_mismoProductoPrecioDiferente_aniadeNuevaLinea() throws Exception {
        Order order = new Order();
        Product product = mock(Product.class);

        Item existente = mockItem(product, 10.0, 3);
        Item entrante = mockItem(product, 12.5, 2);

        order.addItem(existente);
        order.addItem(entrante);

        assertEquals(2, order.getItems().size(), "Deben coexistir ambas líneas por distinto precio");
        assertTrue(order.getItems().contains(existente));
        assertTrue(order.getItems().contains(entrante));
    }

}
