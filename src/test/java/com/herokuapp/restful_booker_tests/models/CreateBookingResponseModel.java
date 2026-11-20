package com.herokuapp.restful_booker_tests.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreateBookingResponseModel {

  @JsonProperty("bookingid")
  private Integer bookingId;

  private BookingResponseModel booking;

}
