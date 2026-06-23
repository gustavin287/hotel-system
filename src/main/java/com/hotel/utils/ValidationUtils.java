package com.hotel.utils;

public class ValidationUtils {

    public static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isValidDouble(String value) {
        if (isEmpty(value)) {
            return false;
        }

        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isPositiveDouble(String value) {
        if (!isValidDouble(value)) {
            return false;
        }

        return Double.parseDouble(value) > 0;
    }

    public static boolean isValidEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }

        return email.contains("@") && email.contains(".");
    }

    public static boolean isValidCpf(String cpf) {
        if (isEmpty(cpf)) {
            return false;
        }

        String onlyNumbers = cpf.replaceAll("[^0-9]", "");

        if (onlyNumbers.length() != 11) {
            return false;
        }

        if (onlyNumbers.matches("(\\d)\\1{10}")) {
            return false;
        }

        int firstDigit = calculateCpfDigit(onlyNumbers, 9);
        int secondDigit = calculateCpfDigit(onlyNumbers, 10);

        int actualFirstDigit = Character.getNumericValue(onlyNumbers.charAt(9));
        int actualSecondDigit = Character.getNumericValue(onlyNumbers.charAt(10));

        return firstDigit == actualFirstDigit && secondDigit == actualSecondDigit;
    }

    private static int calculateCpfDigit(String cpf, int length) {
        int sum = 0;
        int weight = length + 1;

        for (int i = 0; i < length; i++) {
            int number = Character.getNumericValue(cpf.charAt(i));
            sum += number * weight;
            weight--;
        }

        int remainder = sum % 11;

        if (remainder < 2) {
            return 0;
        }

        return 11 - remainder;
    }
}