package sign;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AnalysisResult Tests")
class AnalysisResultTest {

    @Test
    @DisplayName("Should have correct values for all enum constants")
    void testEnumValues() {
        // Assert
        assertEquals(4, AnalysisResult.values().length, "Should have exactly 4 enum values");
        
        assertNotNull(AnalysisResult.valueOf("DIVISION_BY_ZERO"), "DIVISION_BY_ZERO should exist");
        assertNotNull(AnalysisResult.valueOf("MAYBE_DIVISION_BY_ZERO"), "MAYBE_DIVISION_BY_ZERO should exist");
        assertNotNull(AnalysisResult.valueOf("NEGATIVE_ARRAY_INDEX"), "NEGATIVE_ARRAY_INDEX should exist");
        assertNotNull(AnalysisResult.valueOf("MAYBE_NEGATIVE_ARRAY_INDEX"), "MAYBE_NEGATIVE_ARRAY_INDEX should exist");
    }

    @Test
    @DisplayName("Should return correct string value for DIVISION_BY_ZERO")
    void testGetValue_DivisionByZero() {
        // Act
        String result = AnalysisResult.DIVISION_BY_ZERO.getValue();

        // Assert
        assertEquals("ERROR: Division by Zero detected", result, 
            "DIVISION_BY_ZERO should return correct error message");
    }

    @Test
    @DisplayName("Should return correct string value for MAYBE_DIVISION_BY_ZERO")
    void testGetValue_MaybeDivisionByZero() {
        // Act
        String result = AnalysisResult.MAYBE_DIVISION_BY_ZERO.getValue();

        // Assert
        assertEquals("WARNING: Division by Zero detected", result, 
            "MAYBE_DIVISION_BY_ZERO should return correct warning message");
    }

    @Test
    @DisplayName("Should return correct string value for NEGATIVE_ARRAY_INDEX")
    void testGetValue_NegativeArrayIndex() {
        // Act
        String result = AnalysisResult.NEGATIVE_ARRAY_INDEX.getValue();

        // Assert
        assertEquals("ERROR: Negative Array Index detected", result, 
            "NEGATIVE_ARRAY_INDEX should return correct error message");
    }

    @Test
    @DisplayName("Should return correct string value for MAYBE_NEGATIVE_ARRAY_INDEX")
    void testGetValue_MaybeNegativeArrayIndex() {
        // Act
        String result = AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.getValue();

        // Assert
        assertEquals("WARNING: Negative Array Index detected", result, 
            "MAYBE_NEGATIVE_ARRAY_INDEX should return correct warning message");
    }

    @Test
    @DisplayName("Should distinguish between ERROR and WARNING types")
    void testErrorVsWarningTypes() {
        // Assert
        assertTrue(AnalysisResult.DIVISION_BY_ZERO.getValue().startsWith("ERROR:"), 
            "DIVISION_BY_ZERO should be an ERROR type");
        assertTrue(AnalysisResult.MAYBE_DIVISION_BY_ZERO.getValue().startsWith("WARNING:"), 
            "MAYBE_DIVISION_BY_ZERO should be a WARNING type");
        assertTrue(AnalysisResult.NEGATIVE_ARRAY_INDEX.getValue().startsWith("ERROR:"), 
            "NEGATIVE_ARRAY_INDEX should be an ERROR type");
        assertTrue(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.getValue().startsWith("WARNING:"), 
            "MAYBE_NEGATIVE_ARRAY_INDEX should be a WARNING type");
    }

    @Test
    @DisplayName("Should distinguish between division and array index issues")
    void testDivisionVsArrayIndexIssues() {
        // Assert
        assertTrue(AnalysisResult.DIVISION_BY_ZERO.getValue().contains("Division by Zero"), 
            "DIVISION_BY_ZERO should mention division");
        assertTrue(AnalysisResult.MAYBE_DIVISION_BY_ZERO.getValue().contains("Division by Zero"), 
            "MAYBE_DIVISION_BY_ZERO should mention division");
        assertTrue(AnalysisResult.NEGATIVE_ARRAY_INDEX.getValue().contains("Negative Array Index"), 
            "NEGATIVE_ARRAY_INDEX should mention array index");
        assertTrue(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.getValue().contains("Negative Array Index"), 
            "MAYBE_NEGATIVE_ARRAY_INDEX should mention array index");
    }

    @Test
    @DisplayName("Should have consistent string values across multiple calls")
    void testGetValue_Consistency() {
        // Act
        String firstCall = AnalysisResult.DIVISION_BY_ZERO.getValue();
        String secondCall = AnalysisResult.DIVISION_BY_ZERO.getValue();
        String thirdCall = AnalysisResult.DIVISION_BY_ZERO.getValue();

        // Assert
        assertEquals(firstCall, secondCall, "Multiple calls should return the same value");
        assertEquals(secondCall, thirdCall, "Multiple calls should return the same value");
        assertEquals(firstCall, thirdCall, "Multiple calls should return the same value");
    }

    @Test
    @DisplayName("Should have different values for different enum constants")
    void testGetValue_Uniqueness() {
        // Act
        String divByZero = AnalysisResult.DIVISION_BY_ZERO.getValue();
        String maybeDivByZero = AnalysisResult.MAYBE_DIVISION_BY_ZERO.getValue();
        String negArrayIndex = AnalysisResult.NEGATIVE_ARRAY_INDEX.getValue();
        String maybeNegArrayIndex = AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.getValue();

        // Assert
        assertNotEquals(divByZero, maybeDivByZero, "Different enum values should have different strings");
        assertNotEquals(divByZero, negArrayIndex, "Different enum values should have different strings");
        assertNotEquals(divByZero, maybeNegArrayIndex, "Different enum values should have different strings");
        assertNotEquals(maybeDivByZero, negArrayIndex, "Different enum values should have different strings");
        assertNotEquals(maybeDivByZero, maybeNegArrayIndex, "Different enum values should have different strings");
        assertNotEquals(negArrayIndex, maybeNegArrayIndex, "Different enum values should have different strings");
    }

    @Test
    @DisplayName("Should handle valueOf with valid enum names")
    void testValueOf_ValidNames() {
        // Act & Assert
        assertEquals(AnalysisResult.DIVISION_BY_ZERO, AnalysisResult.valueOf("DIVISION_BY_ZERO"));
        assertEquals(AnalysisResult.MAYBE_DIVISION_BY_ZERO, AnalysisResult.valueOf("MAYBE_DIVISION_BY_ZERO"));
        assertEquals(AnalysisResult.NEGATIVE_ARRAY_INDEX, AnalysisResult.valueOf("NEGATIVE_ARRAY_INDEX"));
        assertEquals(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX, AnalysisResult.valueOf("MAYBE_NEGATIVE_ARRAY_INDEX"));
    }

    @Test
    @DisplayName("Should throw exception for valueOf with invalid enum name")
    void testValueOf_InvalidName() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            AnalysisResult.valueOf("INVALID_NAME");
        }, "valueOf with invalid name should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Should handle valueOf with null name")
    void testValueOf_NullName() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            AnalysisResult.valueOf(null);
        }, "valueOf with null name should throw NullPointerException");
    }

    @Test
    @DisplayName("Should return all enum values in values() array")
    void testValues_ContainsAll() {
        // Act
        AnalysisResult[] values = AnalysisResult.values();

        // Assert
        assertEquals(4, values.length, "Should have exactly 4 values");
        
        boolean hasDivByZero = false;
        boolean hasMaybeDivByZero = false;
        boolean hasNegArrayIndex = false;
        boolean hasMaybeNegArrayIndex = false;
        
        for (AnalysisResult value : values) {
            switch (value) {
                case DIVISION_BY_ZERO:
                    hasDivByZero = true;
                    break;
                case MAYBE_DIVISION_BY_ZERO:
                    hasMaybeDivByZero = true;
                    break;
                case NEGATIVE_ARRAY_INDEX:
                    hasNegArrayIndex = true;
                    break;
                case MAYBE_NEGATIVE_ARRAY_INDEX:
                    hasMaybeNegArrayIndex = true;
                    break;
            }
        }
        
        assertTrue(hasDivByZero, "Should contain DIVISION_BY_ZERO");
        assertTrue(hasMaybeDivByZero, "Should contain MAYBE_DIVISION_BY_ZERO");
        assertTrue(hasNegArrayIndex, "Should contain NEGATIVE_ARRAY_INDEX");
        assertTrue(hasMaybeNegArrayIndex, "Should contain MAYBE_NEGATIVE_ARRAY_INDEX");
    }

    @Test
    @DisplayName("Should have correct ordinal values")
    void testOrdinalValues() {
        // Act & Assert
        assertEquals(0, AnalysisResult.DIVISION_BY_ZERO.ordinal(), "DIVISION_BY_ZERO should have ordinal 0");
        assertEquals(1, AnalysisResult.MAYBE_DIVISION_BY_ZERO.ordinal(), "MAYBE_DIVISION_BY_ZERO should have ordinal 1");
        assertEquals(2, AnalysisResult.NEGATIVE_ARRAY_INDEX.ordinal(), "NEGATIVE_ARRAY_INDEX should have ordinal 2");
        assertEquals(3, AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.ordinal(), "MAYBE_NEGATIVE_ARRAY_INDEX should have ordinal 3");
    }

    @Test
    @DisplayName("Should have correct name values")
    void testNameValues() {
        // Act & Assert
        assertEquals("DIVISION_BY_ZERO", AnalysisResult.DIVISION_BY_ZERO.name());
        assertEquals("MAYBE_DIVISION_BY_ZERO", AnalysisResult.MAYBE_DIVISION_BY_ZERO.name());
        assertEquals("NEGATIVE_ARRAY_INDEX", AnalysisResult.NEGATIVE_ARRAY_INDEX.name());
        assertEquals("MAYBE_NEGATIVE_ARRAY_INDEX", AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.name());
    }

    @Test
    @DisplayName("Should handle toString method")
    void testToString() {
        // Act & Assert
        assertEquals("DIVISION_BY_ZERO", AnalysisResult.DIVISION_BY_ZERO.toString());
        assertEquals("MAYBE_DIVISION_BY_ZERO", AnalysisResult.MAYBE_DIVISION_BY_ZERO.toString());
        assertEquals("NEGATIVE_ARRAY_INDEX", AnalysisResult.NEGATIVE_ARRAY_INDEX.toString());
        assertEquals("MAYBE_NEGATIVE_ARRAY_INDEX", AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.toString());
    }

    @Test
    @DisplayName("Should handle equals and hashCode correctly")
    void testEqualsAndHashCode() {
        // Act & Assert
        assertEquals(AnalysisResult.DIVISION_BY_ZERO, AnalysisResult.DIVISION_BY_ZERO);
        assertEquals(AnalysisResult.MAYBE_DIVISION_BY_ZERO, AnalysisResult.MAYBE_DIVISION_BY_ZERO);
        assertEquals(AnalysisResult.NEGATIVE_ARRAY_INDEX, AnalysisResult.NEGATIVE_ARRAY_INDEX);
        assertEquals(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX, AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX);
        
        assertNotEquals(AnalysisResult.DIVISION_BY_ZERO, AnalysisResult.MAYBE_DIVISION_BY_ZERO);
        assertNotEquals(AnalysisResult.DIVISION_BY_ZERO, AnalysisResult.NEGATIVE_ARRAY_INDEX);
        assertNotEquals(AnalysisResult.DIVISION_BY_ZERO, AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX);
        
        assertEquals(AnalysisResult.DIVISION_BY_ZERO.hashCode(), AnalysisResult.DIVISION_BY_ZERO.hashCode());
        assertEquals(AnalysisResult.MAYBE_DIVISION_BY_ZERO.hashCode(), AnalysisResult.MAYBE_DIVISION_BY_ZERO.hashCode());
        assertEquals(AnalysisResult.NEGATIVE_ARRAY_INDEX.hashCode(), AnalysisResult.NEGATIVE_ARRAY_INDEX.hashCode());
        assertEquals(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.hashCode(), AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.hashCode());
    }

    @Test
    @DisplayName("Should handle compareTo method correctly")
    void testCompareTo() {
        // Act & Assert
        assertEquals(0, AnalysisResult.DIVISION_BY_ZERO.compareTo(AnalysisResult.DIVISION_BY_ZERO));
        assertEquals(0, AnalysisResult.MAYBE_DIVISION_BY_ZERO.compareTo(AnalysisResult.MAYBE_DIVISION_BY_ZERO));
        assertEquals(0, AnalysisResult.NEGATIVE_ARRAY_INDEX.compareTo(AnalysisResult.NEGATIVE_ARRAY_INDEX));
        assertEquals(0, AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.compareTo(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX));
        
        assertTrue(AnalysisResult.DIVISION_BY_ZERO.compareTo(AnalysisResult.MAYBE_DIVISION_BY_ZERO) < 0);
        assertTrue(AnalysisResult.MAYBE_DIVISION_BY_ZERO.compareTo(AnalysisResult.NEGATIVE_ARRAY_INDEX) < 0);
        assertTrue(AnalysisResult.NEGATIVE_ARRAY_INDEX.compareTo(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX) < 0);
        
        assertTrue(AnalysisResult.MAYBE_DIVISION_BY_ZERO.compareTo(AnalysisResult.DIVISION_BY_ZERO) > 0);
        assertTrue(AnalysisResult.NEGATIVE_ARRAY_INDEX.compareTo(AnalysisResult.MAYBE_DIVISION_BY_ZERO) > 0);
        assertTrue(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX.compareTo(AnalysisResult.NEGATIVE_ARRAY_INDEX) > 0);
    }
} 