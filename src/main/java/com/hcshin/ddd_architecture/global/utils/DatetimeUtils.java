package com.hcshin.ddd_architecture.global.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DatetimeUtils {
  public static final ZoneId ZONE_SEOUL = ZoneId.of("Asia/Seoul");
  public static final ZoneOffset OFFSET_SEOUL = ZoneOffset.of("+09:00");


  public static String formatBasic(LocalDate date) {
    return DateTimeFormatter.BASIC_ISO_DATE.format(date);
  }


  public static LocalDate today() {
    return LocalDate.now(ZONE_SEOUL);
  }


  public static LocalDateTime now() {
    return LocalDateTime.now(ZONE_SEOUL);
  }


  public static YearMonth yearMonth() {
    return YearMonth.now(ZONE_SEOUL);
  }


  public static int year() {
    return LocalDate.now(ZONE_SEOUL).getYear();
  }


  public static int month() {
    return LocalDate.now(ZONE_SEOUL).getMonthValue();
  }


  public static long betweenDays(LocalDate from, LocalDate to) {
    return ChronoUnit.DAYS.between(from, to);
  }


  public static long betweenMonths(LocalDate from, LocalDate to) {
    return ChronoUnit.MONTHS.between(from, to);
  }


  public static long betweenYears(LocalDate from, LocalDate to) {
    return ChronoUnit.YEARS.between(from, to);
  }


  /**
   * 계산결과가 0이면 같은날짜, 1이면 이후 날짜이므로 0보다 크거나 같으면 true 이다.
   * <p> 기준일보다 비교일이 크거나 같으면 true 아니면 false
   * 
   * @param date : 기준일
   * @param compare : 비교일
   * 
   * <p> 예시: date(기준일) 2023-10-01, compare(비교일) 2023-10-01 => true
   * <p> 예시: date(기준일) 2023-10-01, compare(비교일) 2023-10-02 => true
   * <p> 예시: date(기준일) 2023-10-01, compare(비교일) 2023-09-30 => false
  */
  public static boolean goe(LocalDate date, LocalDate compare) {
    return !compare.isBefore(date);
  }


  /**
   * 계산결과가 0이면 같은날짜, -1이면 이전 날짜이므로 0보다 작거나 같으면 true 이다.
   * <p> 기준일보다 비교일이 작거나 같으면 true 아니면 false
   * @param date : 기준일
   * @param compare : 비교일
   * 
   * <p> 예시: date(기준일) 2023-10-01, compare(비교일) 2023-10-01 => true
   * <p> 예시: date(기준일) 2023-10-01, compare(비교일) 2023-10-02 => false
   * <p> 예시: date(기준일) 2023-10-01, compare(비교일) 2023-09-30 => true
  */
  public static boolean loe(LocalDate date, LocalDate compare) {
    return !compare.isAfter(date);
  }


  public static boolean goeFromToday(LocalDate date) {
    return goe(today(), date);
  }


  public static boolean loeFromToday(LocalDate date) {
    return loe(today(), date);
  }
}
