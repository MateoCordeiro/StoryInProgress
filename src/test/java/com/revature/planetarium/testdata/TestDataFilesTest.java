package com.revature.planetarium.testdata;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.params.ArgumentCountValidationMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/**
 * KAN-87: Smoke test for the shared CSV test data in src/test/resources/test-data.
 * Each test only checks that every row of one file loads: three columns (STRICT
 * argument count), value not null and reason not blank. It does not test the app.
 */
class TestDataFilesTest {

    private static void assertRowLoads(String value, boolean valid, String reason) {
        assertNotNull(value, "value should not be null (empty values must be written as \"\")");
        assertNotNull(reason, "reason should not be null");
        assertFalse(reason.isBlank(), "reason should not be blank");
    }

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}", argumentCountValidation = ArgumentCountValidationMode.STRICT)
    @CsvFileSource(resources = "/test-data/usernames.csv", numLinesToSkip = 1, emptyValue = "")
    void usernamesCsvLoads(String value, boolean valid, String reason) {
        assertRowLoads(value, valid, reason);
    }

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}", argumentCountValidation = ArgumentCountValidationMode.STRICT)
    @CsvFileSource(resources = "/test-data/passwords.csv", numLinesToSkip = 1, emptyValue = "")
    void passwordsCsvLoads(String value, boolean valid, String reason) {
        assertRowLoads(value, valid, reason);
    }

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}", argumentCountValidation = ArgumentCountValidationMode.STRICT)
    @CsvFileSource(resources = "/test-data/planet-names.csv", numLinesToSkip = 1, emptyValue = "")
    void planetNamesCsvLoads(String value, boolean valid, String reason) {
        assertRowLoads(value, valid, reason);
    }

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}", argumentCountValidation = ArgumentCountValidationMode.STRICT)
    @CsvFileSource(resources = "/test-data/moon-names.csv", numLinesToSkip = 1, emptyValue = "")
    void moonNamesCsvLoads(String value, boolean valid, String reason) {
        assertRowLoads(value, valid, reason);
    }
}
