package apiStellarBurgers.user;
import apiStellarBurgers.utils.ResponseValidator;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UserRegistrationTest {
    private UserClient client = new UserClient();
    private UserRandom createdUser;
    private String accessToken;

    @AfterEach
    @Step("Очистка тестовых данных")
    public void tearDown() {
        client.deletingUsersAfterTests(accessToken);
    }

    @Test
    @DisplayName("Успешная регистрация пользователя: заполнены почта, пароль и имя пользователя")
    @Description("ОР: код ответа - 200, возвращает -success:true, email, name, access и refresh токены")
    public void testSuccessfulRegistration() {
        createdUser = new UserRandom();
        Response response = client.registerUser(createdUser);

        accessToken = client.getAccessToken(response.then());

        // Базовая проверка статуса и success
        ResponseValidator.validateSuccessResponse(response);

        // Проверка соответствия возвращаемых данных почты и имени пользователя, используемым при создании
        assertThat(
                response.jsonPath().getString("user.email").toLowerCase(),
                equalTo(createdUser.getEmail().toLowerCase())
        );
        assertThat(response.jsonPath().getString("user.name"), equalTo(createdUser.getName()));

    }

    @Test
    @DisplayName("Регистрация существующего пользователя")
    @Description("ОР: код ответа - 403, возвращает - success:false, User already exists")
    public void testExistingUser() {
        createdUser = new UserRandom();

        // Первая успешная регистрация
        Response firstResponse = client.registerUser(createdUser);
        assertThat(firstResponse.statusCode(), equalTo(200));

        accessToken = client.getAccessToken(firstResponse.then());

        // Повторная попытка
        Response secondResponse = client.registerUser(createdUser);
        ResponseValidator.validateExistingUser(secondResponse);
    }

    @Test
    @DisplayName("Проверка обязательных полей при регистрации")
    @Description("Тестирование различных сценариев отсутствия обязательных полей")
    public void testMissingRequiredFields() {
        // Сценарий 1: отсутствует email
        testFieldAbsence("email", null);

        // Сценарий 2: отсутствует password
        testFieldAbsence("password", null);

        // Сценарий 3: отсутствует name
        testFieldAbsence("name", null);

        // Сценарий 4: email пустая строка
        testFieldAbsence("email", "");

        // Сценарий 5: password пустая строка
        testFieldAbsence("password", "");

        // Сценарий 6: name пустая строка
        testFieldAbsence("name", "");
    }

    @Step("Проверка отсутствия поля {0} со значением {1}")
    private void testFieldAbsence(String fieldName, String value) {
        UserRandom user = new UserRandom();

        switch (fieldName) {
            case "email":
                user.setEmail(value);
                break;
            case "password":
                user.setPassword(value);
                break;
            case "name":
                user.setName(value);
                break;
        }

        Response response = client.registerUser(user);
        ResponseValidator.validateMissingFields(response);
    }

    @Test
    @DisplayName("Регистрация без всех полей")
    @Description("Попытка регистрации без заполнения всех полей")
    public void testMissingAllFields() {
        UserRandom user = new UserRandom();
        user.setEmail(null);
        user.setPassword(null);
        user.setName(null);

        Response response = client.registerUser(user);
        ResponseValidator.validateMissingFields(response);
    }
}