package es.upm.grise.profundizacion.order;


import es.upm.grise.exceptions.IncorrectItemException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderTest {

    // ---- Casos de validación (excepciones) ----

    @Test
    void addItem_throws_if_price_is_negative() {
        Order order = new Order();

        Item item = mock(Item.class);
        when(item.getPrice()).thenReturn(-1.0); // precio negativo
        // No hace falta stub de quantity/product: se lanza antes

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
        assertTrue(order.getItems().isEmpty()); // no se añadió nada
    }

    @Test
    void addItem_throws_if_quantity_is_non_positive() {
        Order order = new Order();

        Item item = mock(Item.class);
        when(item.getPrice()).thenReturn(0.0);  // válido para la primera comprobación
        when(item.getQuantity()).thenReturn(0); // cantidad no positiva

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
        assertTrue(order.getItems().isEmpty());
    }

    // ---- Ramas con producto ya existente ----

    @Test
    void addItem_merges_quantities_when_same_product_and_same_price() throws IncorrectItemException {
        Order order = new Order();

        Product p = mock(Product.class);

        Item i1 = mock(Item.class);
        when(i1.getProduct()).thenReturn(p);
        when(i1.getPrice()).thenReturn(10.0);
        when(i1.getQuantity()).thenReturn(2);

        Item i2 = mock(Item.class);
        when(i2.getProduct()).thenReturn(p);  // mismo producto
        when(i2.getPrice()).thenReturn(10.0); // mismo precio
        when(i2.getQuantity()).thenReturn(3);

        // Añadimos el primer item (queda en la colección)
        order.addItem(i1);

        // Al añadir el segundo, debe fusionar cantidades en i1 y NO añadir un nuevo elemento
        order.addItem(i2);

        // Se espera que i1.setQuantity(2 + 3) haya sido llamado
        verify(i1).setQuantity(5);
        // La colección sigue con un único elemento (i1)
        assertEquals(1, order.getItems().size());
        assertTrue(order.getItems().contains(i1));
    }

    @Test
    void addItem_adds_new_item_when_same_product_but_different_price() throws IncorrectItemException {
        Order order = new Order();

        Product p = mock(Product.class);

        Item i1 = mock(Item.class);
        when(i1.getProduct()).thenReturn(p);
        when(i1.getPrice()).thenReturn(10.0);
        when(i1.getQuantity()).thenReturn(2);

        Item i2 = mock(Item.class);
        when(i2.getProduct()).thenReturn(p);   // mismo producto
        when(i2.getPrice()).thenReturn(12.0);  // distinto precio
        when(i2.getQuantity()).thenReturn(1);

        order.addItem(i1);
        order.addItem(i2);

        // Debe haber dos elementos y NO debe haberse fusionado cantidad
        verify(i1, never()).setQuantity(anyInt());
        assertEquals(2, order.getItems().size());
        assertTrue(order.getItems().contains(i1));
        assertTrue(order.getItems().contains(i2));
    }

    // ---- Ramas con producto nuevo ----

    @Test
    void addItem_adds_item_when_product_is_new() throws IncorrectItemException {
        Order order = new Order();

        Product p1 = mock(Product.class);
        Product p2 = mock(Product.class);

        Item i1 = mock(Item.class);
        when(i1.getProduct()).thenReturn(p1);
        when(i1.getPrice()).thenReturn(5.0);
        when(i1.getQuantity()).thenReturn(1);

        Item i2 = mock(Item.class);
        when(i2.getProduct()).thenReturn(p2); // producto distinto
        when(i2.getPrice()).thenReturn(7.5);
        when(i2.getQuantity()).thenReturn(4);

        order.addItem(i1);
        order.addItem(i2);

        assertEquals(2, order.getItems().size());
        assertTrue(order.getItems().contains(i1));
        assertTrue(order.getItems().contains(i2));
    }

    // ---- Getter (cobertura explícita del método getItems) ----

    @Test
    void getItems_returns_internal_collection_reference() {
        Order order = new Order();
        assertTrue(order.getItems().isEmpty()); // cobertura del constructor y del getter
        // Podemos comprobar que es la misma colección entre llamadas
        var ref = order.getItems();
        assertSame(ref, order.getItems());
    }
}

