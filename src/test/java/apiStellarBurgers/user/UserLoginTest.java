package apiStellarBurgers.user;

import apiStellarBurgers.utils.ResponseValidator;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UserLoginTest {
    private UserClient client = new UserClient();
    private UserRandom createdUser;
    private String accessToken;

    @BeforeEach
    @Step("Создание тестового пользователя")
    public void testUserCreate() {
        createdUser = new UserRandom();
        Response registerResponse = client.registerUser(createdUser);
        ResponseValidator.validateSuccessResponse(registerResponse);

        // Получаем токен сразу при регистрации
        accessToken = client.getAccessToken(registerResponse.then());
    }

    @AfterEach
    @Step("Очистка тестовых данных")
    public void tearDown() {
        client.deletingUsersAfterTests(accessToken);
    }

    @Test
    @DisplayName("Успешный логин существующего пользователя")
    @Description("ОР: код ответа - 200, возвращает -success:true, access и refresh токены, email и name")
    public void testSuccessfulLogin() {

        // Выполняем логин
        Response loginResponse = client.loginUser(createdUser);
        accessToken = client.getAccessToken(loginResponse.then());

        // Валидируем успешный ответ
        ResponseValidator.validateSuccessResponse(loginResponse);

        // Проверяем соответствие email и имени
        assertThat(
                loginResponse.jsonPath().getString("user.email").toLowerCase(),
                equalTo(createdUser.getEmail().toLowerCase())
        );
        assertThat(loginResponse.jsonPath().getString("user.name"), equalTo(createdUser.getName()));
    }

    @Test
    @DisplayName("Неверный пароль при логине")
    @Description("ОР: код ответа - 401, возвращает - success:false, email or password are incorrect")
    public void testInvalidPassword() {

        // Меняем пароль для теста при логине
        UserRandom invalidUser = new UserRandom(createdUser.getEmail(), "wrongPassword", createdUser.getName());

        Response response = client.loginUser(invalidUser);
        ResponseValidator.validateInvalidCredentials(response);

    }

    @Test
    @DisplayName("Неверный email при логине")
    @Description("ОР: код ответа - 401, возвращает - success:false, email or password are incorrect")
    public void testInvalidEmail() {

        // Используем несуществующий email для логина
        UserRandom invalidUser = new UserRandom("nonexistent@email.com", createdUser.getPassword(), createdUser.getName());

        Response response = client.loginUser(invalidUser);
        ResponseValidator.validateInvalidCredentials(response);

    }
}