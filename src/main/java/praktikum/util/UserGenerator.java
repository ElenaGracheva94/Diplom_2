package praktikum.util;

import com.github.javafaker.Faker;
import org.apache.commons.lang3.RandomStringUtils;
import praktikum.model.User;

public class UserGenerator {
    private static final Faker faker = new Faker();

    public static User getRandomUser() {
        String email = faker.name().username() + RandomStringUtils.randomAlphanumeric(5) + "@yandex.ru";
        return new User(
                email,
                faker.internet().password(6, 12),
                faker.name().username()
        );
    }
}