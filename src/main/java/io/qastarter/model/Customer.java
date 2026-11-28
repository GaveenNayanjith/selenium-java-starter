package io.qastarter.model;

/** Checkout customer details. Test data only; never real personal data. */
public record Customer(String firstName, String lastName, String postalCode) {

    public static Customer sample() {
        return new Customer("Alex", "Tester", "10115");
    }

    public Customer withFirstName(String value) {
        return new Customer(value, lastName, postalCode);
    }

    public Customer withLastName(String value) {
        return new Customer(firstName, value, postalCode);
    }

    public Customer withPostalCode(String value) {
        return new Customer(firstName, lastName, value);
    }
}
