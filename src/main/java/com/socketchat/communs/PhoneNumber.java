package com.socketchat.communs;

import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class PhoneNumber {

    private String value;

    protected PhoneNumber() {} // JPA

    public PhoneNumber(String value) {
        this.value = normalize(value);
        validate(this.value);
    }

    public String getValue() {
        return value;
    }

    private String normalize(String input) {
        return input.replaceAll("\\D", "");
    }

    private void validate(String value) {
        if (value == null || !value.matches("\\d{11}")) {
            throw new IllegalArgumentException("Phone number must have exactly 11 digits");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PhoneNumber that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
