package com.hcshin.ddd_architecture.global.others;

public interface ColumnDefinitions {
  String BINARY_16 = "BINARY(16)";
  String DATE = "DATE";
  String DATETIME = "DATETIME";
  
  String NAME_UUID = "c_uuid";
  String NAME_USER_UUID = "c_user_uuid";
  String NAME_CREATED_AT = "c_created_at";
  String NAME_UPDATED_AT = "c_updated_at";
  String NAME_DELETED_AT = "c_deleted_at";
  String NAME_DELETED = "c_is_deleted";

  String BIT_1 = "BIT(1)";

  String VARCHAR_5 = "VARCHAR(5)";
  String VARCHAR_10 = "VARCHAR(10)";
  String VARCHAR_20 = "VARCHAR(20)";
  String VARCHAR_30 = "VARCHAR(30)";
  String VARCHAR_50 = "VARCHAR(50)";
  String VARCHAR_100 = "VARCHAR(100)";
  String VARCHAR_200 = "VARCHAR(200)";
  String VARCHAR_500 = "VARCHAR(500)";
  String VARCHAR_1000 = "VARCHAR(1000)";

  String CHAR_1 = "CHAR(1)";
}
