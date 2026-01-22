package praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import praktikum.model.Ingredients;

import static io.restassured.RestAssured.given;

public class OrderClient extends RestClient {
    private static final String ORDERS_PATH = "/api/orders";
    private static final String INGREDIENTS_PATH = "/api/ingredients";

    @Step("Создание заказа")
    public Response createOrder(Ingredients ingredients, String accessToken) {
        return given().spec(getBaseSpec()).header("Authorization", accessToken).body(ingredients).when().post(ORDERS_PATH);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrderWithoutAuth(Ingredients ingredients) {
        return given().spec(getBaseSpec()).body(ingredients).when().post(ORDERS_PATH);
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given().spec(getBaseSpec()).when().get(INGREDIENTS_PATH);
    }
}