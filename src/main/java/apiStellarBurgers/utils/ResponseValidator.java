package apiStellarBurgers.utils;

import io.restassured.response.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


public class ResponseValidator {
    public static void validateSuccessResponse(Response response) {
        try {
            assertThat(response.statusCode(), equalTo(200));
            assertThat(response.jsonPath().getBoolean("success"), equalTo(true));

            // Проверка типов данных
            assertThat(response.jsonPath().getString("user.email"), notNullValue());
            assertThat(response.jsonPath().getString("user.name"), notNullValue());
            assertThat(response.jsonPath().getString("accessToken"), notNullValue());
            assertThat(response.jsonPath().getString("refreshToken"), notNullValue());

            // Проверка формата токенов
            String accessToken = response.jsonPath().getString("accessToken");
            assertThat(accessToken, startsWith("Bearer "));

            String refreshToken = response.jsonPath().getString("refreshToken");
            assertThat(refreshToken.length(), greaterThan(0));
            assertThat(refreshToken, matchesPattern("[a-zA-Z0-9_-]+"));
        } catch (AssertionError e) {
            System.out.println("Ошибка при успешной регистрации: " + response.asString());
            throw e;
        }
    }

    public static void validateExistingUser(Response response) {
        try {
            assertThat(response.statusCode(), equalTo(403));
            assertThat(response.jsonPath().getBoolean("success"), equalTo(false));
            assertThat(response.jsonPath().getString("message"), equalTo("User already exists"));
        } catch (AssertionError e) {
            System.out.println("Ошибка при проверке существующего пользователя: " + response.asString());
            throw e;
        }
    }

    public static void validateMissingFields(Response response) {
        try {
            assertThat(response.statusCode(), equalTo(403));
            assertThat(response.jsonPath().getBoolean("success"), equalTo(false));
            assertThat(response.jsonPath().getString("message"),
                    equalTo("Email, password and name are required fields"));
        } catch (AssertionError e) {
            System.out.println("Ошибка при проверке обязательных полей: " + response.asString());
            throw e;
        }
    }

    public static void validateInvalidCredentials(Response response) {
        try {
            assertThat(response.statusCode(), equalTo(401));
            assertThat(response.jsonPath().getBoolean("success"), equalTo(false));
            assertThat(response.jsonPath().getString("message"), equalTo("email or password are incorrect"));
        } catch (AssertionError e) {
            System.out.println("Ошибка при проверке неверных учетных данных: " + response.asString());
            throw e;
        }
    }

    public static void validateAuthorizedResponse(Response response, String expectedEmail, String expectedName) {
        try {
            assertThat(response.statusCode(), equalTo(200));
            assertThat(response.jsonPath().getString("user.email"), equalTo(expectedEmail));
            assertThat(response.jsonPath().getString("user.name"), equalTo(expectedName));
        } catch (AssertionError e) {
            System.out.println("Ошибка при проверке авторизованного ответа: " + response.asString());
            throw e;
        }
    }

    public static void validateUnauthorizedResponse(Response response, String expectedMessage) {
        try {
            assertThat(response.statusCode(), equalTo(401));
            assertThat(response.jsonPath().getBoolean("success"), is(false));
            assertThat(response.jsonPath().getString("message"), equalTo(expectedMessage));
        } catch (AssertionError e) {
            System.out.println("Ошибка при проверке НЕавторизованного ответа: " + response.asString());
            throw e;
        }
    }

   }
