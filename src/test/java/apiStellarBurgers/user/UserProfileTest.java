package apiStellarBurgers.user;

import apiStellarBurgers.utils.ResponseValidator;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

public class UserProfileTest {
    private static final UserClient client = new UserClient();
    private UserRandom createdUser;
    private static String accessToken;
    private String originalEmail;
    private String originalName;

    @BeforeEach
    @Step("Создание тестового пользователя")
    public void createTestUser() {
        createdUser = new UserRandom();
        Response registerResponse = client.registerUser(createdUser);

        accessToken = client.getAccessToken(registerResponse.then());

        // Сохраняем оригинальные данные
        originalEmail = registerResponse.jsonPath().getString("user.email");
        originalName = registerResponse.jsonPath().getString("user.name");
    }

    @AfterAll
    @Step("Очистка тестовых данных")
    public static void tearDown() {
        if (accessToken != null) {
            client.deletingUsersAfterTests(accessToken);
        }
    }

    @Test
    @DisplayName("Обновление данных пользователя с авторизацией")
    @Description("ОР: код ответа - 200, возвращает обновлённые имя и почту пользователя")
    public void testUpdateUserAuthorized() {

        // Получаем текущие данные
        Response getResponse = client.getUser(accessToken);
        String originalEmail = getResponse.jsonPath().getString("user.email");
        String originalName = getResponse.jsonPath().getString("user.name");

        // Формируем новые данные
        String newEmail = "new" + originalEmail;
        String newName = "new" + originalName;

        // Обновляем данные
        Response updateResponse = client.updateUserWithAuth(accessToken, newName, newEmail);

        // Проверяем результат
        ResponseValidator.validateAuthorizedResponse(updateResponse, newEmail, newName);
    }

    @Test
    @DisplayName("Обновление данных пользователя без авторизации")
    @Description("ОР: код ответа - 401, возвращается сообщение об отсутствии авторизации")
    public void testUpdateUserWithoutAuthorization() {
        // Формируем тестовые данные для обновления
        String newEmail = "test@email.com";
        String newName = "TestUser";

        // Выполняем запрос без токена авторизации
        Response response = client.updateUserWithoutAuth(newName, newEmail);

        // Проверяем ответ
        ResponseValidator.validateUnauthorizedResponse(response, "You should be authorised");
    }
}
