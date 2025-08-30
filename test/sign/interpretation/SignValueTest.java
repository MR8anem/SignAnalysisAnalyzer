package sign.interpretation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignValue Tests")
class SignValueTest {

    /**
     * Test for join() method of SignValue.
     * This method combines (joins) two SignValue instances based on their ordinal values.
     */

    @Test
    @DisplayName("Should join two distinct values correctly")
    void join_TwoDistinctValues_ReturnsCorrectJoinValue() {
        // Arrange
        SignValue value1 = SignValue.MINUS;
        SignValue value2 = SignValue.PLUS_MINUS;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.PLUS_MINUS, result, "Joining {–} and {+,–} should result in {+,–}");
    }

    @Test
    @DisplayName("Should join two same values correctly")
    void join_TwoSameValues_ReturnsSameValue() {
        // Arrange
        SignValue value1 = SignValue.MINUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.MINUS, result, "Joining two identical values should return the same value.");
    }

    @Test
    @DisplayName("Should join BOTTOM with another value correctly")
    void join_BottomAndAnotherValue_ReturnsOtherValue() {
        // Arrange
        SignValue value1 = SignValue.BOTTOM;
        SignValue value2 = SignValue.ZERO;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.ZERO, result, "Joining ⊥ and {0} should result in {0}");
    }

    @Test
    @DisplayName("Should join TOP with another value correctly")
    void join_TopAndAnotherValue_ReturnsTop() {
        // Arrange
        SignValue value1 = SignValue.TOP;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining ⊤ and any value should result in ⊤");
    }

    @Test
    @DisplayName("Should throw exception when joining with UNINITIALIZED_VALUE")
    void join_UninitializedValue_ThrowsIllegalStateException() {
        // Arrange
        SignValue value1 = SignValue.UNINITIALIZED_VALUE;
        SignValue value2 = SignValue.PLUS;

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> value1.join(value2), "Joining with ∅ should throw an exception.");
        assertThrows(IllegalStateException.class, () -> value2.join(value1), "Joining with ∅ should throw an exception.");
    }

    @Test
    @DisplayName("Should join MINUS and ZERO correctly")
    void join_MinusAndZero_ReturnsZeroMinus() {
        // Arrange
        SignValue value1 = SignValue.MINUS;
        SignValue value2 = SignValue.ZERO;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result, "Joining MINUS and ZERO should return ZERO_MINUS");
    }

    @Test
    @DisplayName("Should join ZERO and PLUS correctly")
    void join_ZeroAndPlus_ReturnsZeroPlus() {
        // Arrange
        SignValue value1 = SignValue.ZERO;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.ZERO_PLUS, result, "Joining ZERO and PLUS should return ZERO_PLUS");
    }

    @Test
    @DisplayName("Should join ZERO_MINUS and PLUS correctly")
    void join_ZeroMinusAndPlus_ReturnsTop() {
        // Arrange
        SignValue value1 = SignValue.ZERO_MINUS;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining ZERO_MINUS and PLUS should return TOP");
    }

    @Test
    @DisplayName("Should join ZERO_PLUS and MINUS correctly")
    void join_ZeroPlusAndMinus_ReturnsTop() {
        // Arrange
        SignValue value1 = SignValue.ZERO_PLUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining ZERO_PLUS and MINUS should return TOP");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS and ZERO correctly")
    void join_PlusMinusAndZero_ReturnsTop() {
        // Arrange
        SignValue value1 = SignValue.PLUS_MINUS;
        SignValue value2 = SignValue.ZERO;

        // Act
        SignValue result = value1.join(value2);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining PLUS_MINUS and ZERO should return TOP");
    }

    @Test
    @DisplayName("Should test isZero method for all values")
    void testIsZero() {
        // Assert
        assertTrue(SignValue.isZero(SignValue.ZERO), "ZERO should be identified as zero");
        assertFalse(SignValue.isZero(SignValue.PLUS), "PLUS should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.MINUS), "MINUS should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.TOP), "TOP should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.BOTTOM), "BOTTOM should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.ZERO_PLUS), "ZERO_PLUS should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.ZERO_MINUS), "ZERO_MINUS should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.PLUS_MINUS), "PLUS_MINUS should not be identified as zero");
        assertFalse(SignValue.isZero(SignValue.UNINITIALIZED_VALUE), "UNINITIALIZED_VALUE should not be identified as zero");
    }

    @Test
    @DisplayName("Should test isMaybeZero method for all values")
    void testIsMaybeZero() {
        // Assert
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO), "ZERO should be identified as maybe zero");
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO_PLUS), "ZERO_PLUS should be identified as maybe zero");
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO_MINUS), "ZERO_MINUS should be identified as maybe zero");
        assertTrue(SignValue.isMaybeZero(SignValue.TOP), "TOP should be identified as maybe zero");
        assertFalse(SignValue.isMaybeZero(SignValue.PLUS), "PLUS should not be identified as maybe zero");
        assertFalse(SignValue.isMaybeZero(SignValue.MINUS), "MINUS should not be identified as maybe zero");
        assertFalse(SignValue.isMaybeZero(SignValue.BOTTOM), "BOTTOM should not be identified as maybe zero");
        assertFalse(SignValue.isMaybeZero(SignValue.PLUS_MINUS), "PLUS_MINUS should not be identified as maybe zero");
        assertFalse(SignValue.isMaybeZero(SignValue.UNINITIALIZED_VALUE), "UNINITIALIZED_VALUE should not be identified as maybe zero");
    }

    @Test
    @DisplayName("Should test isNegative method for all values")
    void testIsNegative() {
        // Assert
        assertTrue(SignValue.isNegative(SignValue.MINUS), "MINUS should be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.PLUS), "PLUS should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.ZERO), "ZERO should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.ZERO_PLUS), "ZERO_PLUS should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.ZERO_MINUS), "ZERO_MINUS should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.TOP), "TOP should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.BOTTOM), "BOTTOM should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.PLUS_MINUS), "PLUS_MINUS should not be identified as negative");
        assertFalse(SignValue.isNegative(SignValue.UNINITIALIZED_VALUE), "UNINITIALIZED_VALUE should not be identified as negative");
    }

    @Test
    @DisplayName("Should test isMaybeNegative method for all values")
    void testIsMaybeNegative() {
        // Assert
        assertTrue(SignValue.isMaybeNegative(SignValue.MINUS), "MINUS should be identified as maybe negative");
        assertTrue(SignValue.isMaybeNegative(SignValue.ZERO_MINUS), "ZERO_MINUS should be identified as maybe negative");
        assertTrue(SignValue.isMaybeNegative(SignValue.TOP), "TOP should be identified as maybe negative");
        assertTrue(SignValue.isMaybeNegative(SignValue.PLUS_MINUS), "PLUS_MINUS should be identified as maybe negative");
        assertFalse(SignValue.isMaybeNegative(SignValue.PLUS), "PLUS should not be identified as maybe negative");
        assertFalse(SignValue.isMaybeNegative(SignValue.ZERO), "ZERO should not be identified as maybe negative");
        assertFalse(SignValue.isMaybeNegative(SignValue.ZERO_PLUS), "ZERO_PLUS should not be identified as maybe negative");
        assertFalse(SignValue.isMaybeNegative(SignValue.BOTTOM), "BOTTOM should not be identified as maybe negative");
        assertFalse(SignValue.isMaybeNegative(SignValue.UNINITIALIZED_VALUE), "UNINITIALIZED_VALUE should not be identified as maybe negative");
    }

    @Test
    @DisplayName("Should test join commutativity")
    void testJoinCommutativity() {
        // Arrange
        SignValue value1 = SignValue.MINUS;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result1 = value1.join(value2);
        SignValue result2 = value2.join(value1);

        // Assert
        assertEquals(result1, result2, "Join operation should be commutative");
    }

    @Test
    @DisplayName("Should test join associativity")
    void testJoinAssociativity() {
        // Arrange
        SignValue value1 = SignValue.MINUS;
        SignValue value2 = SignValue.ZERO;
        SignValue value3 = SignValue.PLUS;

        // Act
        SignValue result1 = (value1.join(value2)).join(value3);
        SignValue result2 = value1.join(value2.join(value3));

        // Assert
        assertEquals(result1, result2, "Join operation should be associative");
    }

    @Test
    @DisplayName("Should test join idempotency")
    void testJoinIdempotency() {
        // Arrange
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result = value.join(value);

        // Assert
        assertEquals(value, result, "Join operation should be idempotent");
    }

    @Test
    @DisplayName("Should test join with BOTTOM as identity")
    void testJoinWithBottomAsIdentity() {
        // Arrange
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result1 = SignValue.BOTTOM.join(value);
        SignValue result2 = value.join(SignValue.BOTTOM);

        // Assert
        assertEquals(value, result1, "BOTTOM should be identity element for join");
        assertEquals(value, result2, "BOTTOM should be identity element for join");
    }

    @Test
    @DisplayName("Should test join with TOP as absorbing element")
    void testJoinWithTopAsAbsorbing() {
        // Arrange
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result1 = SignValue.TOP.join(value);
        SignValue result2 = value.join(SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result1, "TOP should be absorbing element for join");
        assertEquals(SignValue.TOP, result2, "TOP should be absorbing element for join");
    }

    @Test
    @DisplayName("Should test all enum values exist")
    void testAllEnumValuesExist() {
        // Assert
        assertEquals(9, SignValue.values().length, "Should have exactly 9 enum values");
        
        assertNotNull(SignValue.valueOf("BOTTOM"));
        assertNotNull(SignValue.valueOf("MINUS"));
        assertNotNull(SignValue.valueOf("ZERO"));
        assertNotNull(SignValue.valueOf("ZERO_MINUS"));
        assertNotNull(SignValue.valueOf("PLUS"));
        assertNotNull(SignValue.valueOf("PLUS_MINUS"));
        assertNotNull(SignValue.valueOf("ZERO_PLUS"));
        assertNotNull(SignValue.valueOf("TOP"));
        assertNotNull(SignValue.valueOf("UNINITIALIZED_VALUE"));
    }

    @Test
    @DisplayName("Should test ordinal values are correct")
    void testOrdinalValues() {
        // Assert - based on actual implementation
        assertEquals(0, SignValue.BOTTOM.ordinal());
        assertEquals(1, SignValue.MINUS.ordinal());
        assertEquals(2, SignValue.ZERO.ordinal());
        assertEquals(3, SignValue.ZERO_MINUS.ordinal());
        assertEquals(4, SignValue.PLUS.ordinal());
        assertEquals(5, SignValue.PLUS_MINUS.ordinal());
        assertEquals(6, SignValue.ZERO_PLUS.ordinal());
        assertEquals(7, SignValue.TOP.ordinal());
        assertEquals(8, SignValue.UNINITIALIZED_VALUE.ordinal());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        // Assert
        assertEquals("⊥", SignValue.BOTTOM.toString());
        assertEquals("{–}", SignValue.MINUS.toString());
        assertEquals("{0}", SignValue.ZERO.toString());
        assertEquals("{0,–}", SignValue.ZERO_MINUS.toString());
        assertEquals("{+}", SignValue.PLUS.toString());
        assertEquals("{+,–}", SignValue.PLUS_MINUS.toString());
        assertEquals("{0,+}", SignValue.ZERO_PLUS.toString());
        assertEquals("⊤", SignValue.TOP.toString());
        assertEquals("∅", SignValue.UNINITIALIZED_VALUE.toString());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        // Assert
        assertEquals(SignValue.PLUS, SignValue.PLUS);
        assertEquals(SignValue.MINUS, SignValue.MINUS);
        assertEquals(SignValue.ZERO, SignValue.ZERO);
        assertEquals(SignValue.TOP, SignValue.TOP);
        assertEquals(SignValue.BOTTOM, SignValue.BOTTOM);
        
        assertNotEquals(SignValue.PLUS, SignValue.MINUS);
        assertNotEquals(SignValue.ZERO, SignValue.PLUS);
        assertNotEquals(SignValue.TOP, SignValue.BOTTOM);
        
        assertEquals(SignValue.PLUS.hashCode(), SignValue.PLUS.hashCode());
        assertEquals(SignValue.MINUS.hashCode(), SignValue.MINUS.hashCode());
        assertEquals(SignValue.ZERO.hashCode(), SignValue.ZERO.hashCode());
    }

    @Test
    @DisplayName("Should test compareTo method")
    void testCompareTo() {
        // Assert
        assertEquals(0, SignValue.PLUS.compareTo(SignValue.PLUS));
        assertEquals(0, SignValue.MINUS.compareTo(SignValue.MINUS));
        assertEquals(0, SignValue.ZERO.compareTo(SignValue.ZERO));
        
        assertTrue(SignValue.BOTTOM.compareTo(SignValue.MINUS) < 0);
        assertTrue(SignValue.MINUS.compareTo(SignValue.ZERO) < 0);
        assertTrue(SignValue.ZERO.compareTo(SignValue.PLUS) < 0);
        assertTrue(SignValue.PLUS.compareTo(SignValue.TOP) < 0);
        
        assertTrue(SignValue.TOP.compareTo(SignValue.PLUS) > 0);
        assertTrue(SignValue.PLUS.compareTo(SignValue.ZERO) > 0);
        assertTrue(SignValue.ZERO.compareTo(SignValue.MINUS) > 0);
        assertTrue(SignValue.MINUS.compareTo(SignValue.BOTTOM) > 0);
    }

    @Test
    @DisplayName("Should test isLessOrEqual method")
    void testIsLessOrEqual() {
        // Assert
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.MINUS));
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.ZERO));
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.PLUS));
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.TOP));
        
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.MINUS));
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.ZERO_MINUS));
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.PLUS_MINUS));
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.TOP));
        
        assertTrue(SignValue.ZERO.isLessOrEqual(SignValue.ZERO));
        assertTrue(SignValue.ZERO.isLessOrEqual(SignValue.ZERO_MINUS));
        assertTrue(SignValue.ZERO.isLessOrEqual(SignValue.ZERO_PLUS));
        assertTrue(SignValue.ZERO.isLessOrEqual(SignValue.TOP));
        
        assertTrue(SignValue.PLUS.isLessOrEqual(SignValue.PLUS));
        assertTrue(SignValue.PLUS.isLessOrEqual(SignValue.ZERO_PLUS));
        assertTrue(SignValue.PLUS.isLessOrEqual(SignValue.PLUS_MINUS));
        assertTrue(SignValue.PLUS.isLessOrEqual(SignValue.TOP));
        
        assertFalse(SignValue.PLUS.isLessOrEqual(SignValue.MINUS));
        assertFalse(SignValue.MINUS.isLessOrEqual(SignValue.PLUS));
        assertFalse(SignValue.ZERO.isLessOrEqual(SignValue.MINUS));
        assertFalse(SignValue.ZERO.isLessOrEqual(SignValue.PLUS));
    }

    @Test
    @DisplayName("Should test getSize method")
    void testGetSize() {
        // Assert
        assertEquals(1, SignValue.BOTTOM.getSize());
        assertEquals(1, SignValue.MINUS.getSize());
        assertEquals(1, SignValue.ZERO.getSize());
        assertEquals(1, SignValue.PLUS.getSize());
        assertEquals(1, SignValue.TOP.getSize());
        assertEquals(1, SignValue.UNINITIALIZED_VALUE.getSize());
    }
}