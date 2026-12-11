package com.dalogax.similarproducts.architecture;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Approved structural constraints; existing behavior tests remain the regression baseline. */
class ApplicationStructureTest {
    @Test void inputPortHasApprovedNameAndPackage() throws Exception {
        var type = Class.forName("com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase");
        assertTrue(type.isInterface());
    }

    @Test void outboundPortsAreSeparateCapabilities() throws Exception {
        var similar = Class.forName("com.dalogax.similarproducts.application.port.out.SimilarProductsPort");
        var details = Class.forName("com.dalogax.similarproducts.application.port.out.ProductDetailsPort");
        assertTrue(similar.isInterface());
        assertTrue(details.isInterface());
        assertNotEquals(similar, details);
    }

    @Test void serviceImplementsTheInputPort() throws Exception {
        var input = Class.forName("com.dalogax.similarproducts.application.port.in.GetSimilarProductsUseCase");
        var service = Class.forName("com.dalogax.similarproducts.application.service.GetSimilarProductsService");
        assertTrue(input.isAssignableFrom(service));
        assertFalse(service.isInterface());
    }

    @Test void clientsImplementOnlyTheirOwnOutboundPort() throws Exception {
        var similarPort = Class.forName("com.dalogax.similarproducts.application.port.out.SimilarProductsPort");
        var detailsPort = Class.forName("com.dalogax.similarproducts.application.port.out.ProductDetailsPort");
        var similarClient = Class.forName("com.dalogax.similarproducts.infrastructure.adapter.out.http.SimilarProductsClient");
        var detailsClient = Class.forName("com.dalogax.similarproducts.infrastructure.adapter.out.http.ProductDetailsClient");
        assertTrue(similarPort.isAssignableFrom(similarClient));
        assertFalse(detailsPort.isAssignableFrom(similarClient));
        assertTrue(detailsPort.isAssignableFrom(detailsClient));
        assertFalse(similarPort.isAssignableFrom(detailsClient));
    }

    @Test void restSeparatesControllerAdviceAndDtos() throws Exception {
        var controller = Class.forName("com.dalogax.similarproducts.infrastructure.adapter.in.rest.SimilarProductsController");
        for (var method : controller.getDeclaredMethods()) {
            assertFalse(method.isAnnotationPresent(org.springframework.web.bind.annotation.ExceptionHandler.class));
        }
        assertEquals(0, controller.getDeclaredClasses().length);
        var advice = Class.forName("com.dalogax.similarproducts.infrastructure.adapter.in.rest.ApiExceptionHandler");
        assertTrue(advice.isAnnotationPresent(org.springframework.web.bind.annotation.RestControllerAdvice.class));
        assertTrue(Class.forName("com.dalogax.similarproducts.infrastructure.adapter.in.rest.dto.ProductResponse").isRecord());
        assertTrue(Class.forName("com.dalogax.similarproducts.infrastructure.adapter.in.rest.dto.ErrorResponse").isRecord());
    }
}
