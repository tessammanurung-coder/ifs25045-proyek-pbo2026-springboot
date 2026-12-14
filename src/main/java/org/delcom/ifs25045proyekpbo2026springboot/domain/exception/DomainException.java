package org.delcom.ifs25045proyekpbo2026springboot.domain.exception;

/**
 * Checked exception dasar untuk hierarki domain model aplikasi Pet Care.
 */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
