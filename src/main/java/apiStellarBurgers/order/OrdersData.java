package apiStellarBurgers.order;

import io.qameta.allure.Step;
import static io.restassured.RestAssured.given;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

public class OrdersData {
    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site";
    private static final String ORDER_URI = "/api/orders";
    private static final String INGREDIENTS_URI = "/api/ingredients";

    @Step("Получение списка ингредиентов")
    public IngredientsDto getIngredients() {
        IngredientsDto dto = new IngredientsDto();
        Response response = given()
                .baseUri(BASE_URL)
                .log().all()
                .when()
                .get(INGREDIENTS_URI);

        List<Map<String, Object>> data = response.jsonPath().getList("data");
        for (Map<String, Object> item : data) {
            dto.add((String) item.get("_id"));
        }

        return dto;
    }

    @Step("Создание заказа с авторизацией")
    public Response createOrderAuthorized(String authorizationToken, IngredientsDto ingredients) {
        return given()
                .baseUri(BASE_URL)
                .header("Authorization", authorizationToken)
                .header("Content-Type", "application/json")
                .body(ingredients)
                .log().all()
                .when()
                .post(ORDER_URI);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrderUnauthorized(IngredientsDto ingredients) {
        return given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json")
                .body(ingredients)
                .log().all()
                .when()
                .post(ORDER_URI);
    }

    @Step("Получение всех заказов пользователя с авторизацией")
    public Response getUserOrdersAuthorized(String authorizationToken) {
        return given()
                .baseUri(BASE_URL)
                .header("Authorization", authorizationToken)
                .log().all()
                .when()
                .get(ORDER_URI);
    }

    @Step("Получение всех заказов без авторизации")
    public Response getUserOrdersUnauthorized() {
        return given()
                .baseUri(BASE_URL)
                .log().all()
                .when()
                .get(ORDER_URI);
    }

//    @Step("Получение всех заказов (без авторизации)")
//    public Response getAllOrders() {
//        return given()
//                .baseUri(BASE_URL)
//                .log().all()
//                .when()
//                .get(ORDER_URI + "/all");
//    }

}
