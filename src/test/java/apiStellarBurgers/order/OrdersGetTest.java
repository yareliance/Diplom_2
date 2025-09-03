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

public class OrdersGetTest {
    private OrdersData ordersClient = new OrdersData();
    private UserClient userClient = new UserClient();
    private UserRandom createdUser;
    private String accessToken;
    private IngredientsDto validIngredients;
    private int createdOrderNumber;

    @BeforeEach
    void setUp() {
        // Создаем тестового пользователя
        createdUser = new UserRandom();
        Response registerResponse = userClient.registerUser(createdUser);
        accessToken = userClient.getAccessToken(registerResponse.then());

        // Получаем список ингредиентов
        validIngredients = ordersClient.getIngredients();

        // Создаем заказ
        Response createResponse = ordersClient.createOrderAuthorized(accessToken, validIngredients);
        createdOrderNumber = createResponse.jsonPath().getInt("order.number");
    }

    @AfterEach
    void tearDown() {
        userClient.deletingUsersAfterTests(accessToken);
    }

    @Test
    @DisplayName("Получение заказов авторизованным пользователем")
    @Description("ОР: код ответа 200, success: true, список заказов содержит созданный заказ")
    void testGetUserOrdersAuthorized() {
        Response response = ordersClient.getUserOrdersAuthorized(accessToken);

        assertThat(response.statusCode(), equalTo(200));
        assertThat(response.jsonPath().getBoolean("success"), equalTo(true));
        assertThat(response.jsonPath().getList("orders"), notNullValue());
        assertThat(response.jsonPath().getInt("total"), greaterThanOrEqualTo(1));
        assertThat(response.jsonPath().getInt("totalToday"), greaterThanOrEqualTo(1));

        // Проверяем, что созданный заказ присутствует в списке
        assertThat(response.jsonPath().getInt("orders.find { it.number == " + createdOrderNumber + "}.number"),
                equalTo(createdOrderNumber));
    }

    @Test
    @DisplayName("Получение заказов неавторизованным пользователем")
    @Description("ОР: код ответа 401, success: false, сообщение об ошибке")
    void testGetUserOrdersUnauthorized() {
        Response response = ordersClient.getUserOrdersUnauthorized();

        assertThat(response.statusCode(), equalTo(401));
        assertThat(response.jsonPath().getBoolean("success"), equalTo(false));
        assertThat(response.jsonPath().getString("message"), equalTo("You should be authorised"));
    }
}

