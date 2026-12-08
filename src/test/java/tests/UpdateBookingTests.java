package tests;

import com.herokuapp.restful_booker_tests.config.TestConfig;
import com.herokuapp.restful_booker_tests.models.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.herokuapp.restful_booker_tests.spec.Spec.requestSpec;
import static com.herokuapp.restful_booker_tests.spec.Spec.responseSpecStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

@DisplayName("Обновление бронирования")
public class UpdateBookingTests extends TestBase {

  @DisplayName("Успешное обновление бронирования с auth токеном")
  @Test
  void successfulUpdateBookingWithTokenTest() {
    TestData testData = new TestData();

    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(), testData.getDepositPaid(),
            testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    BookingDatesRequest dates = new BookingDatesRequest("2027-09-23", "2027-10-23");
    CreateBookingRequestModel bookingData = new CreateBookingRequestModel(
            "John", "White", 10, false, dates, "Breakfast");

    String token = api.createToken(TestConfig.get("admin.login"), TestConfig.get("admin.password"));

    BookingResponseModel response = step("Обновить бронирование с id = " + id, () ->
            given(requestSpec)
                    .header("Cookie", "token=" + token)
                    .body(bookingData)
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(200))
                    .extract().as(BookingResponseModel.class));
    step("Проверить данные обновленного бронирования", () -> {
      assertThat(response.getFirstName(), is(bookingData.getFirstName()));
      assertThat(response.getLastName(), is(bookingData.getLastName()));
      assertThat(response.getTotalPrice(), is(bookingData.getTotalPrice()));
      assertThat(response.getDepositPaid(), is(bookingData.getDepositPaid()));
      assertThat(response.getBookingDatesResponse().getCheckIn(),
              is(bookingData.getBookingDatesRequest().getCheckIn()));
      assertThat(response.getBookingDatesResponse().getCheckOut(),
              is(bookingData.getBookingDatesRequest().getCheckOut()));
      assertThat(response.getAdditionalNeeds(), is(bookingData.getAdditionalNeeds()));
    });
  }

  @DisplayName("Успешное обновление бронирования с basic auth")
  @Test
  void successfulUpdateBookingBasicAuthTest() {
    TestData testData = new TestData();

    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(), testData.getDepositPaid(),
            testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    BookingDatesRequest dates = new BookingDatesRequest("2027-09-02", "2027-10-04");
    CreateBookingRequestModel bookingData = new CreateBookingRequestModel(
            "Kate", "West", 5000, true, dates, "Lunch");

    BookingResponseModel response = step("Обновить бронирование с id = " + id, () ->
            given(requestSpec)
                    .auth().preemptive().basic(TestConfig.get("admin.login"), TestConfig.get("admin.password"))
                    .body(bookingData)
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(200))
                    .extract().as(BookingResponseModel.class));

    step("Проверить данные обновленного бронирования", () -> {
      assertThat(response.getFirstName(), is(bookingData.getFirstName()));
      assertThat(response.getLastName(), is(bookingData.getLastName()));
      assertThat(response.getTotalPrice(), is(bookingData.getTotalPrice()));
      assertThat(response.getDepositPaid(), is(bookingData.getDepositPaid()));
      assertThat(response.getBookingDatesResponse().getCheckIn(),
              is(bookingData.getBookingDatesRequest().getCheckIn()));
      assertThat(response.getBookingDatesResponse().getCheckOut(),
              is(bookingData.getBookingDatesRequest().getCheckOut()));
      assertThat(response.getAdditionalNeeds(), is(bookingData.getAdditionalNeeds()));
    });
  }

  @Disabled("BUG009: UPDATE возвращает 405 вместо ожидаемого 404 при обновлении несуществующего бронирования")
  @DisplayName("Неуспешное обновление несуществующего бронирования")
  @Test
  void unsuccessfulUpdateNonExistentBookingTest() {
    TestData testData = new TestData();

    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(),
            testData.getDepositPaid(), testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    api.deleteBooking(id);

    BookingDatesRequest dates = new BookingDatesRequest("2027-08-01", "2027-10-05");
    CreateBookingRequestModel bookingData = new CreateBookingRequestModel(
            "Kate", "West", 400, false, dates, "Lunch");

    step("Обновить несуществующее бронирование id = " + id, () ->
            given(requestSpec)
                    .auth().preemptive().basic(TestConfig.get("admin.login"), TestConfig.get("admin.password"))
                    .body(bookingData)
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(404)));
  }

  @DisplayName("Неуспешное обновление бронирования без auth токена и basic auth")
  @Test
  void unsuccessfulUpdateBookingWithoutAuthTest() {
    BookingDatesRequest dates = new BookingDatesRequest("2026-09-02", "2026-10-04");
    CreateBookingRequestModel bookingData = new CreateBookingRequestModel(
            "Kate", "West", 5000, true, dates, "Lunch");

    TestData testData = new TestData();
    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(),
            testData.getDepositPaid(), testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    step("Обновить бронирование id = " + id + " без auth токена и basic auth", () ->
            given(requestSpec)
                    .body(bookingData)
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(403)));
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

  @DisplayName("Неуспешное обновление бронирования - отсутствует обязательное поле (кроме additionalneeds)")
  @MethodSource("missingBookingData")
  @ParameterizedTest(name = "{0}")
  void unsuccessfulUpdateBookingWithMissingFieldTest(String testCase, String requestBody) {

    TestData testData = new TestData();
    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(),
            testData.getDepositPaid(), testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    step("Отправить запрос на обновление бронирования c отсутствующим обязательным полем: " + testCase, () ->
            given(requestSpec)
                    .auth().preemptive().basic(TestConfig.get("admin.login"), TestConfig.get("admin.password"))
                    .body(requestBody)
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(400)));
  }

  @Disabled("BUG010: UPDATE возвращает 200 и бронирование обновляется при отсутствующим обязательном поле additionalneeds")
  @DisplayName("Неуспешное обновление бронирования - отсутствует обязательное поле additionalneeds")
  @Test
  void unsuccessfulUpdateBookingWithoutAdditionalNeedsTest() {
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

    TestData testData = new TestData();
    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(),
            testData.getDepositPaid(), testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    step("Отправить запрос на обновление бронирования с отсутствующим полем additionalneeds", () ->
            given(requestSpec)
                    .auth().preemptive().basic(TestConfig.get("admin.login"), TestConfig.get("admin.password"))
                    .body(requestBody)
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(400)));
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

  @Disabled("BUG011: UPDATE возвращает 200 вместо 400 и обновляет бронирование при некорректном формате поля")
  @DisplayName("Неуспешное обновление бронирования - некорректный формат поля")
  @ParameterizedTest(name = "{0}")
  @MethodSource("incorrectBookingData")
  void unsuccessfulUpdateBookingWithIncorrectFieldTest(String testCase, String requestBody) {

    TestData testData = new TestData();
    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(),
            testData.getDepositPaid(), testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    step("Отправить запрос на обновление бронирования с некорректным форматом поля: " + testCase, () ->
            given(requestSpec)
                    .body(requestBody)
                    .auth().preemptive().basic(TestConfig.get("admin.login"), TestConfig.get("admin.password"))
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(400)));
  }

  @DisplayName("Неуспешное обновление бронирования - пустое тело запроса")
  @Test
  void unsuccessfulUpdateBookingEmptyBodyTest() {

    TestData testData = new TestData();
    id = api.createBooking(testData.getFirstName(), testData.getLastName(), testData.getTotalPrice(),
            testData.getDepositPaid(), testData.getCheckIn(), testData.getCheckOut(), testData.getAdditionalNeeds());

    String emptyBody = "{}";

    step("Отправить запрос на обновление бронирования с пустым телом запроса", () ->
            given(requestSpec)
                    .body(emptyBody)
                    .auth().preemptive().basic(TestConfig.get("admin.login"), TestConfig.get("admin.password"))
                    .when()
                    .put("/booking/" + id)
                    .then()
                    .spec(responseSpecStatusCode(400)));
  }
}
