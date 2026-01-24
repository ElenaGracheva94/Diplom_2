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

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class UserLoginTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
        Response response = userClient.create(user);
        response.then().statusCode(SC_OK);
        accessToken = response.path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    @Description("Проверка авторизации с валидным логином и паролем")
    public void loginExistingUser() {
        userClient.login(user)
                .then().assertThat().statusCode(SC_OK)
                .and().body("success", equalTo(true))
                .and().body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Попытка входа с правильным email, но неверным паролем")
    public void loginWithWrongPassword() {
        User wrongUser = new User(user.getEmail(), "wrong_pass", user.getName());
        userClient.login(wrongUser)
                .then().assertThat().statusCode(SC_UNAUTHORIZED)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным email")
    @Description("Попытка входа с несуществующим email")
    public void loginWithWrongEmail() {
        User wrongUser = new User("err" + user.getEmail(), user.getPassword(), user.getName());
        userClient.login(wrongUser)
                .then().assertThat().statusCode(SC_UNAUTHORIZED)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("email or password are incorrect"));
    }
}