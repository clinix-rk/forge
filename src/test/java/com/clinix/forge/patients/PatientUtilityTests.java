package com.clinix.forge.patients;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

public class PatientUtilityTests {

    @Nested
    @DisplayName(value = "Method tests: generateCaseNo")
    class GenerateCaseNoTests {

        private static Stream<Arguments> generateCaseNo_ValidPrefixAndSerialProvider() {
            return Stream.of(
                    Arguments.of('z', 1, "Z00001"),
                    Arguments.of('A', 1, "A00001"),
                    Arguments.of('A', 1, "A00001"),
                    Arguments.of('A', Integer.MAX_VALUE, "A" + Integer.MAX_VALUE)
            );
        }

        @ParameterizedTest(name = "Run #{index}: {0} + {1} = {2}")
        @DisplayName(value = "Case number should generate for valid prefix and serial")
        @MethodSource(value = "generateCaseNo_ValidPrefixAndSerialProvider")
        public void generateCaseNo_ShouldReturnCaseNoGivenCharacterPrefixAndPositiveSerial(char prefix, int serial, String expectedCaseNo) {
            String caseNo = PatientUtility.generateCaseNo(prefix, serial);

            Assertions.assertEquals(expectedCaseNo, caseNo);
        }

        @ParameterizedTest(name = "Run #{index}: Should throw for prefix={0}")
        @DisplayName(value = "Should throw for invalid prefix character")
        @ValueSource(chars = {' ', '1', '!'})
        public void generateCaseNo_ShouldThrowOnInvalidCharacterPrefix(char prefix) {
            int serial = 1;

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> PatientUtility.generateCaseNo(prefix, serial)
            );
        }


        @ParameterizedTest(name = "Run #{index}: Should throw for serial={0}")
        @DisplayName(value = "Should throw for invalid serial")
        @ValueSource(ints = {-1, 0, Integer.MIN_VALUE})
        public void generateCaseNo_ShouldThrowOnNonPositiveSerial(int serial) {
            char prefix = 'R';

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> PatientUtility.generateCaseNo(prefix, serial)
            );
        }
    }
}
