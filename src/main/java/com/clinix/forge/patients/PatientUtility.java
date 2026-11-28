package com.clinix.forge.patients;

/**
 * Provides utility methods for patient related tasks
 */
public final class PatientUtility {

    private PatientUtility() {
        // Prevent instantiation
    }

    /**
     * Generates a case number using the given prefix and serial number.
     *
     * <p>The serial number is zero-padded to a minimum width of five digits.
     *
     * @param prefix the prefix for the case number
     * @param serial the serial to attach to the prefix
     * @return the generated case number
     * @throws IllegalArgumentException if the prefix is blank, non-alphabetical or
     *                                  the serial number is not positive
     */
    public static String generateCaseNo(char prefix, int serial) {
        if (!Character.isAlphabetic(prefix)) {
            throw new IllegalArgumentException("Prefix must be an alphabet");
        }

        if (Character.isWhitespace(prefix)) {
            throw new IllegalArgumentException("Prefix must not be empty");
        }

        if (serial <= 0) {
            throw new IllegalArgumentException("Serial must be positive");
        }


        return Character.toUpperCase(prefix) + String.format("%05d", serial);
    }
}
