package org.acme.products;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

@QuarkusTest
class ProductResourceTest {

    @Test
    void shouldPersistFindSearchAndDeleteAProduct() {
        String id = UUID.randomUUID().toString();
        String name = "Keyboard-" + id;
        Product product = new Product(id, name);

        try {
            given()
                    .contentType("application/json")
                    .body(product)
                    .when().post("/products")
                    .then().statusCode(201)
                    .body("id", equalTo(id))
                    .body("name", equalTo(name));

            given()
                    .when().get("/products/{id}", id)
                    .then().statusCode(200)
                    .body("name", equalTo(name));

            given()
                    .when().get("/products")
                    .then().statusCode(200)
                    .body("id", hasItem(id));

            given()
                    .queryParam("name", name)
                    .when().get("/products/search")
                    .then().statusCode(200)
                    .body("id", hasItem(id));

            given()
                    .when().delete("/products/{id}", id)
                    .then().statusCode(204);

            given()
                    .when().get("/products/{id}", id)
                    .then().statusCode(404);
        } finally {
            given().when().delete("/products/{id}", id);
        }
    }
}
