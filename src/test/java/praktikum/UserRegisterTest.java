package praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.UserClient;
import praktikum.model.User;
import praktikum.util.UserGenerator;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.CoreMatchers.equalTo;

public class UserRegisterTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешной регистрации с валидными данными")
    public void createUniqueUser() {
        Response response = userClient.create(user);
        if (response.statusCode() == SC_OK) {
            accessToken = response.path("accessToken");
        }
        response.then().assertThat().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Попытка зарегистрировать двух пользователей с одинаковым email")
    public void createExistingUser() {
        Response createResponse = userClient.create(user);
        accessToken = createResponse.path("accessToken");

        userClient.create(user)
                .then().assertThat().statusCode(SC_FORBIDDEN)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Негативный тест: регистрация с пустым полем email")
    public void createUserWithoutEmail() {
        user.setEmail(null);
        userClient.create(user)
                .then().assertThat().statusCode(SC_FORBIDDEN)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    @Description("Негативный тест: регистрация с пустым полем password")
    public void createUserWithoutPassword() {
        user.setPassword(null);
        userClient.create(user)
                .then().assertThat().statusCode(SC_FORBIDDEN)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    @Description("Негативный тест: регистрация с пустым полем name")
    public void createUserWithoutName() {
        user.setName(null);
        userClient.create(user)
                .then().assertThat().statusCode(SC_FORBIDDEN)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("Email, password and name are required fields"));
    }
}