package com.orangehrm.framework.utils;

import com.github.javafaker.Faker;

import java.util.Locale;

public class FakerUtils {

    private static final Faker faker = new Faker(Locale.ENGLISH);

    private FakerUtils() {}

    public static String firstName() {
        return faker.name().firstName();
    }

    public static String lastName() {
        return faker.name().lastName();
    }

    public static String fullName() {
        return faker.name().fullName();
    }

    public static String email() {
        return faker.internet().emailAddress();
    }

    public static String phoneNumber() {
        return faker.numerify("##########");
    }

    public static String employeeId() {
        return faker.numerify("EMP####");
    }

    public static String jobTitle() {
        return faker.job().title();
    }

    public static String username() {
        return faker.name().username();
    }

    public static String password() {
        return "Test@" + faker.number().digits(4);
    }

    public static String city() {
        return faker.address().city();
    }

    public static String zipCode() {
        return faker.address().zipCode();
    }

    public static String street() {
        return faker.address().streetAddress();
    }

    public static int randomNumber(int min, int max) {
        return faker.number().numberBetween(min, max);
    }
}
