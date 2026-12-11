package com.dalogax.similarproducts.domain;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductDetailTest {
    @Test void preservesOpaqueIdentity() {
        assertEquals(" Ab C ", new ProductId(" Ab C ").value());
        assertEquals("0007", new ProductId("0007").value());
    }
    @Test void preservesDecimalAndUnavailableProduct() {
        var price = new BigDecimal("-1.2300");
        var detail = new ProductDetail(new ProductId("alpha"), " ", price, false);
        assertEquals(price, detail.price());
        assertEquals(4, detail.price().scale());
        assertFalse(detail.availability());
        assertEquals(" ", detail.name());
    }
    @Test void rejectsMissingOrEmptyRequiredValues() {
        assertThrows(NullPointerException.class, () -> new ProductId(null));
        assertThrows(IllegalArgumentException.class, () -> new ProductId(""));
        var id = new ProductId("1");
        assertThrows(NullPointerException.class, () -> new ProductDetail(null, "name", BigDecimal.ONE, true));
        assertThrows(NullPointerException.class, () -> new ProductDetail(id, null, BigDecimal.ONE, true));
        assertThrows(IllegalArgumentException.class, () -> new ProductDetail(id, "", BigDecimal.ONE, true));
        assertThrows(NullPointerException.class, () -> new ProductDetail(id, "name", null, true));
    }
}
