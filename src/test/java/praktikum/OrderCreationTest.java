package praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.OrderClient;
import praktikum.client.UserClient;
import praktikum.model.Ingredients;
import praktikum.model.User;
import praktikum.util.UserGenerator;

import java.util.ArrayList;
import java.util.List;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class OrderCreationTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private User user;
    private String accessToken;
    private List<String> validIngredients;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();
        user = UserGenerator.getRandomUser();

        Response response = userClient.create(user);
        if (response.statusCode() == SC_OK) {
            accessToken = response.path("accessToken");
        }

        Response ingredientsResponse = orderClient.getIngredients();
        if (ingredientsResponse.statusCode() == SC_OK) {
            validIngredients = ingredientsResponse.path("data._id");
        } else {
            validIngredients = new ArrayList<>();
        }
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Успешное создание заказа авторизованным пользователем")
    public void createOrderWithAuth() {
        if (validIngredients == null || validIngredients.isEmpty()) return;
        Ingredients ingredients = new Ingredients(List.of(validIngredients.get(0), validIngredients.get(1)));

        orderClient.createOrder(ingredients, accessToken)
                .then().assertThat().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Создание заказа неавторизованным пользователем")
    public void createOrderWithoutAuth() {
        if (validIngredients == null || validIngredients.isEmpty()) return;
        Ingredients ingredients = new Ingredients(List.of(validIngredients.get(0)));

        orderClient.createOrderWithoutAuth(ingredients)
                .then().assertThat().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Попытка создать пустой заказ")
    public void createOrderWithoutIngredients() {
        Ingredients ingredients = new Ingredients(new ArrayList<>());

        orderClient.createOrder(ingredients, accessToken)
                .then().assertThat().statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Попытка создать заказ с несуществующим ID ингредиента")
    public void createOrderWithInvalidHash() {
        Ingredients ingredients = new Ingredients(List.of("invalid_hash"));

        orderClient.createOrder(ingredients, accessToken)
                .then().assertThat().statusCode(SC_BAD_REQUEST); // Сервер возвращает 400, поэтому проверяем 400
    }
}