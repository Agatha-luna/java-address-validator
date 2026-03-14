package com.beldex;

import java.util.Map;

public class App {

    public static void main(String[] args) {

        final String address = "9ANCCNMCL8QP9kokCvQjGVL6gQcorfyNjGYw9x5DqXwU6T8UuugXEca1oycihrCMESGKQF2QkbzYjfYqAW5JHWuFA6EijaK";

        Map<String, String> result = AddressValidator.ValidateBeldexAddress(address);

        if ("true".equals(result.get("valid"))) {
            System.out.println("Address is valid.");
            System.out.println("Network: " + result.get("network"));
            System.out.println("Type: " + result.get("type"));
        } else {
            System.out.println("Address is invalid. Reason: " + result.get("reason"));
        }
    }
}