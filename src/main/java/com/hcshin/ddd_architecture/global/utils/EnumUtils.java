package com.hcshin.ddd_architecture.global.utils;

public class EnumUtils {
  public static <T extends Enum<T> & NamedEnum> T ofName(Class<T> enumClass, String name) {
    if (name == null) {
      throw new IllegalArgumentException(enumClass.getSimpleName() + " name cannot be null");
    }

    for (T enumConstant : enumClass.getEnumConstants()) {
      if (enumConstant.name().replace("_", "").equalsIgnoreCase(name)) {
        return enumConstant;
      }
    }
    throw new IllegalArgumentException("Invalid " + enumClass.getSimpleName() + " name: " + name);
  }


  public static <T extends Enum<T> & NamedEnum> T ofExactName(Class<T> enumClass, String name) {
    if (name == null) {
      throw new IllegalArgumentException(enumClass.getSimpleName() + " name cannot be null");
    }

    for (T enumConstant : enumClass.getEnumConstants()) {
      if (enumConstant.name().equalsIgnoreCase(name)) {
          return enumConstant;
      }
    }
    throw new IllegalArgumentException("Invalid " + enumClass.getSimpleName() + " name: " + name);
  }
}
