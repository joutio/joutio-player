package com.joutio.player.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CountryCodesTest {

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {"FR, true", "BE, true", "fr, false", "ZZ, false", "France, false",
            "NULL, false"})
    void onlyUppercaseIsoCodesAreValid(String code, boolean valid) {
        assertEquals(valid, CountryCodes.isValid(code));
    }
}
