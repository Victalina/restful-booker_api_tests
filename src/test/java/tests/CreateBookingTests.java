package tests;

import com.herokuapp.restful_booker_tests.models.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.herokuapp.restful_booker_tests.spec.Spec.requestSpec;
import static com.herokuapp.restful_booker_tests.spec.Spec.responseSpecStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@DisplayName("Создание бронирования")
public class CreateBookingTests extends TestBase {

  @DisplayName("Успешное создание бронирования")
  @CsvSource(value = {"Tom, Smith, 0, true, 2026-06-23, 2026-07-23, Breakfast",
          "Jane, Yong, 99, false, 2026-02-28, 2026-03-05, ''",
          "John, White, 99000000, false, 2027-04-04, 2027-05-11, -"})
  @ParameterizedTest
  void successfulCreateBookingTest(String firstName, String lastName, Integer totalPrice, Boolean depositPaid, String checkIn, String checkOut, String additionNeeds) {

    BookingDatesRequest dates = new BookingDatesRequest(checkIn, checkOut);
    CreateBookingRequestModel bookingData = new CreateBookingRequestModel(firstName, lastName, totalPrice, depositPaid, dates, additionNeeds);

    CreateBookingResponseModel response = step("Создать бронирование", () ->
            given(requestSpec)
                    .body(bookingData)
                    .when().post("/booking")
                    .then()
                    .spec(responseSpecStatusCode(200))
                    .extract()
                    .as(CreateBookingResponseModel.class));

    id = response.getBookingId();

    step("Проверить данные созданного бронирования", () -> {
      assertThat(response.getBookingId(), is(notNullValue()));
      assertThat(response.getBookingId(), is(greaterThan(0)));
      assertThat(response.getBooking().getFirstName(), is(bookingData.getFirstName()));
      assertThat(response.getBooking().getLastName(), is(bookingData.getLastName()));
      assertThat(response.getBooking().getTotalPrice(), is(bookingData.getTotalPrice()));
      assertThat(response.getBooking().getDepositPaid(), is(bookingData.getDepositPaid()));
      assertThat(response.getBooking().getBookingDatesResponse().getCheckIn(), is(bookingData.getBookingDatesRequest().getCheckIn()));
      assertThat(response.getBooking().getBookingDatesResponse().getCheckOut(), is(bookingData.getBookingDatesRequest().getCheckOut()));
      assertThat(response.getBooking().getAdditionalNeeds(), is(bookingData.getAdditionalNeeds()));
    });
  }

  static Stream<Arguments> missingBookingData() {
    return Stream.of(Arguments.of("Отсутствует firstname", """
                    {
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Отсутствует lastname", """
                    {
                        "firstname": "Tom",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Отсутствует totalprice", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Отсутствует depositpaid", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Отсутствует bookingdates", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "depositpaid": true,
                        "totalprice": 500,
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Отсутствует checkin", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Отсутствует checkout", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """)
    );
  }

  @Disabled("BUG005: CREATE возвращает 500 при отсутствующим обязательном поле (кроме additionalneeds)")
  @DisplayName("Неуспешное создание бронирования - отсутствует обязательное поле (кроме additionalneeds)")
  @MethodSource("missingBookingData")
  @ParameterizedTest(name = "{0}")
  void unsuccessfulCreateBookingWithMissingFieldTest(String testCase, String requestBody) {

    step("Создать бронирование c отсутствующим обязательным полем: " + testCase, () ->
            given(requestSpec)
                    .body(requestBody)
                    .when()
                    .post("/booking")
                    .then()
                    .spec(responseSpecStatusCode(400)));
  }

  @Disabled("BUG006: CREATE возвращает 200 и бронирование создается при отсутствующим обязательном поле additionalneeds")
  @DisplayName("Неуспешное создание бронирования - отсутствует обязательное поле additionalneeds")
  @Test
  void unsuccessfulCreateBookingWithoutAdditionalNeedsTest() {
    String requestBody = """
            {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        }
            }
            """;
    Response response = step("Создать бронирование с отсутствующим полем additionalneeds", () ->
            given(requestSpec)
                    .body(requestBody)
                    .when()
                    .post("/booking")
                    .then()
                    .log().all()
                    .extract()
                    .response());

    if (response.getStatusCode() == 200) {
      id = response.path("bookingid");
    }

    assertThat(response.getStatusCode(), is(400));
  }

  static Stream<Arguments> incorrectBookingData() {
    return Stream.of(Arguments.of("Некорректный totalprice", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": "test",
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Некорректный depositpaid", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": "test",
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Некорректный checkin", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "test",
                            "checkout": "2026-07-23"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """),

            Arguments.of("Некорректный checkout", """
                    {
                        "firstname": "Tom",
                        "lastname": "Smith",
                        "totalprice": 500,
                        "depositpaid": true,
                        "bookingdates": {
                            "checkin": "2026-06-23",
                            "checkout": "test"
                        },
                        "additionalneeds": "Breakfast"
                    }
                    """));
  }

  @Disabled("BUG007: CREATE возвращает 200 вместо 400 и создает новое бронирование при некорректном формате поля")
  @DisplayName("Неуспешное создание бронирования - некорректный формат поля")
  @ParameterizedTest(name = "{0}")
  @MethodSource("incorrectBookingData")
  void unsuccessfulCreateBookingWithIncorrectFieldTest(String testCase, String requestBody) {

    Response response = step("Создать бронирование с некорректным форматом поля: " + testCase, () ->
            given(requestSpec)
                    .body(requestBody)
                    .when()
                    .post("/booking")
                    .then()
                    .log().all()
                    .extract()
                    .response());

    if (response.getStatusCode() == 200) {
      id = response.path("bookingid");
    }

    assertThat(response.getStatusCode(), is(400));
  }

  @Disabled("BUG008: CREATE возвращает 500 вместо 400 при создании бронирования с пустым телом запроса")
  @DisplayName("Неуспешное создание бронирования - пустое тело запроса")
  @Test
  void unsuccessfulCreateBookingEmptyBodyTest() {
    String emptyBody = "{}";

    step("Отправить запрос на создание бронирования с пустым телом запроса", () ->
            given(requestSpec)
                    .body(emptyBody)
                    .when()
                    .post("/booking")
                    .then()
                    .spec(responseSpecStatusCode(400)));
  }
}
