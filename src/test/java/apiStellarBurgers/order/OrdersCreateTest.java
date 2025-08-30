package apiStellarBurgers.order;

import apiStellarBurgers.user.UserClient;
import apiStellarBurgers.user.UserRandom;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OrdersCreateTest {
    private OrdersData ordersClient = new OrdersData();
    private UserClient userClient = new UserClient();
    private UserRandom createdUser;
    private String accessToken;
    private IngredientsDto validIngredients;

    @BeforeEach
    void setUp() {
        // Создаем тестового пользователя
        createdUser = new UserRandom();
        Response registerResponse = userClient.registerUser(createdUser);
        accessToken = userClient.getAccessToken(registerResponse.then());

        // Получаем список ингредиентов
        validIngredients = ordersClient.getIngredients();

        // Проверяем, что ингредиенты получены
        assertThat(validIngredients.getIngredients().size(), greaterThan(0));
    }

    @AfterEach
    void tearDown() {
        userClient.deletingUsersAfterTests(accessToken);
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и валидными ингредиентами")
    @Description("ОР: код ответа 200, success: true, номер заказа")
    void testCreateOrderAuthorized() {
        Response response = ordersClient.createOrderAuthorized(accessToken, validIngredients);

        // Получаем номер заказа для вывода
        int orderNumber = response.jsonPath().getInt("order.number");

        // Выводим номер заказа в лог
        System.out.println("Создан заказ с номером: " + orderNumber);

        assertThat(response.statusCode(), equalTo(200));
        assertThat(response.jsonPath().getBoolean("success"), equalTo(true));
        assertThat(response.jsonPath().getInt("order.number"), greaterThan(0));
        assertThat(response.jsonPath().getList("order.ingredients"), notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("ОР: код ответа 401, success: false, сообщение об ошибке: You should be authorised")
        //тут ошибка в реализации метода апи - в постмане создаются заказы без авторизации
    void testCreateOrderUnauthorized() {
        Response response = ordersClient.createOrderUnauthorized(validIngredients);

        assertThat(response.statusCode(), equalTo(401));
        assertThat(response.jsonPath().getBoolean("success"), equalTo(false));
        assertThat(response.jsonPath().getString("message"), equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("ОР: код ответа 400, success: false, сообщение об ошибке: Ingredient ids must be provided")

    void testCreateOrderWithoutIngredients() {
        IngredientsDto emptyIngredients = new IngredientsDto();
        Response response = ordersClient.createOrderAuthorized(accessToken, emptyIngredients);

        assertThat(response.statusCode(), equalTo(400));
        assertThat(response.jsonPath().getBoolean("success"), equalTo(false));
        assertThat(response.jsonPath().getString("message"), equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("ОР: код ответа 500")
    void testCreateOrderWithInvalidIngredients() {
        IngredientsDto invalidIngredients = new IngredientsDto();
        invalidIngredients.add("invalidHash123");

        Response response = ordersClient.createOrderAuthorized(accessToken, invalidIngredients);

        assertThat(response.statusCode(), equalTo(500));
    }
}