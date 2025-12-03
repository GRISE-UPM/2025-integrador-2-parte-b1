package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order();
    }

    @Test
    void constructor_inicializaListaVaciaYNoNula() {
        Collection<Item> items = order.getItems();

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    @Test
    void addItem_precioNegativo_lanzaIncorrectItemException() {
        TestItem item = new TestItem(new TestProduct(1L), 1, -0.01);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    void addItem_cantidadCero_lanzaIncorrectItemException() {
        TestItem item = new TestItem(new TestProduct(2L), 0, 5.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    void addItem_cantidadNegativa_lanzaIncorrectItemException() {
        TestItem item = new TestItem(new TestProduct(3L), -2, 5.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    void addItem_productoNuevo_seAñadeALaLista() throws IncorrectItemException {
        TestItem item = new TestItem(new TestProduct(4L), 2, 12.5);

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        assertTrue(order.getItems().contains(item));
    }

    @Test
    void addItem_mismoProductoMismoPrecio_acumulaCantidad() throws IncorrectItemException {
        TestProduct product = new TestProduct(5L);
        TestItem primero = new TestItem(product, 2, 10.0);
        TestItem segundo = new TestItem(product, 3, 10.0);

        order.addItem(primero);
        order.addItem(segundo);

        assertEquals(1, order.getItems().size());
        assertEquals(5, primero.getQuantity());
    }

    @Test
    void addItem_mismoProductoPrecioDistinto_creaNuevoItem() throws IncorrectItemException {
        TestProduct product = new TestProduct(6L);
        TestItem barato = new TestItem(product, 1, 8.0);
        TestItem caro = new TestItem(product, 1, 9.5);

        order.addItem(barato);
        order.addItem(caro);

        assertEquals(2, order.getItems().size());
        assertTrue(order.getItems().contains(barato));
        assertTrue(order.getItems().contains(caro));
    }

    private static class TestProduct implements Product {

        private final long id;

        TestProduct(long id) {
            this.id = id;
        }

        @Override
        public long getId() {
            return id;
        }
    }

    private static class TestItem implements Item {

        private final Product product;
        private int quantity;
        private final double price;

        TestItem(Product product, int quantity, double price) {
            this.product = product;
            this.quantity = quantity;
            this.price = price;
        }

        @Override
        public Product getProduct() {
            return product;
        }

        @Override
        public int getQuantity() {
            return quantity;
        }

        @Override
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        @Override
        public double getPrice() {
            return price;
        }
    }
}