package com.hcshin.ddd_architecture.global.utils;

import lombok.Getter;
import lombok.NoArgsConstructor;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class ResponseWrapper<T> {
  private int code;
  private T data;
  private String message;


  public T getData() {
    return data;
  }

  public String getMessage() {
    return message;
  }
  

  public static <T> ResponseWrapper<T> data(T data) {
    return new ResponseWrapper<>(HttpStatus.OK.value(), data, null);
  }


  public static <T> ResponseWrapper<T> message(HttpStatus status, String message) {
    return new ResponseWrapper<>(status.value(), null, message);
  }


  public static <T> ResponseWrapper<T> of(T data, String message) {
    return new ResponseWrapper<>(HttpStatus.OK.value(), data, message);
  }


  public static <T> ResponseWrapper<T> empty() {
    return new ResponseWrapper<>(HttpStatus.OK.value(), null, null);
  }
}
