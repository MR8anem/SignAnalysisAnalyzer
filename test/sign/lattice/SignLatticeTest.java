package sign.lattice;

import sign.interpretation.SignValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignLattice Tests")
class SignLatticeTest {

    private SignLattice signLattice;

    @BeforeEach
    void setUp() {
        signLattice = new SignLattice();
    }

    /**
     * Tests for the join method in the SignLattice class.
     * The join method combines two SignValue elements and returns their least upper bound.
     */

    @Test
    @DisplayName("Should join BOTTOM with BOTTOM")
    public void testJoin_BottomAndBottom() {
        // Act
        SignValue result = signLattice.join(SignValue.BOTTOM, SignValue.BOTTOM);

        // Assert
        assertEquals(SignValue.BOTTOM, result, "Joining BOTTOM with BOTTOM should return BOTTOM.");
    }

    /**
     * Tests for the top method in the Lattice class.
     * The top method should return the topmost element of the lattice.
     */
    @Test
    @DisplayName("Should return TOP value")
    public void testTop_ReturnsTopValue() {
        // Act
        SignValue result = signLattice.top();

        // Assert
        assertEquals(SignValue.TOP, result, "The top method should return TOP.");
    }

    @Test
    @DisplayName("Should return consistent TOP value across calls")
    public void testTop_ConsistentAcrossCalls() {
        // Act
        SignValue topFirstCall = signLattice.top();
        SignValue topSecondCall = signLattice.top();

        // Assert
        assertEquals(topFirstCall, topSecondCall,
                "Multiple calls to the top method should consistently return the same value.");
    }

    @Test
    @DisplayName("Should join BOTTOM with MINUS")
    public void testJoin_BottomAndMinus() {
        // Act
        SignValue result = signLattice.join(SignValue.BOTTOM, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.MINUS, result, "Joining BOTTOM with MINUS should return MINUS.");
    }

    @Test
    @DisplayName("Should join MINUS with MINUS")
    public void testJoin_MinusAndMinus() {
        // Act
        SignValue result = signLattice.join(SignValue.MINUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.MINUS, result, "Joining MINUS with MINUS should return MINUS.");
    }

    @Test
    @DisplayName("Should join MINUS with ZERO")
    public void testJoin_MinusAndZero() {
        // Act
        SignValue result = signLattice.join(SignValue.MINUS, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result, "Joining MINUS with ZERO should return ZERO_MINUS.");
    }

    @Test
    @DisplayName("Should join ZERO_MINUS with PLUS")
    public void testJoin_ZeroMinusAndPlus() {
        // Act
        SignValue result = signLattice.join(SignValue.ZERO_MINUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining ZERO_MINUS with PLUS should return TOP.");
    }

    @Test
    @DisplayName("Should join ZERO with PLUS")
    public void testJoin_ZeroAndPlus() {
        // Act
        SignValue result = signLattice.join(SignValue.ZERO, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.ZERO_PLUS, result, "Joining ZERO with PLUS should return ZERO_PLUS.");
    }

    @Test
    @DisplayName("Should join TOP with any value")
    public void testJoin_TopAndAnyValue() {
        // Act
        SignValue result = signLattice.join(SignValue.TOP, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining TOP with any value should return TOP.");
    }

    @Test
    @DisplayName("Should have symmetric join operation")
    public void testJoin_SymmetricJoin() {
        // Act
        SignValue resultA = signLattice.join(SignValue.MINUS, SignValue.PLUS);
        SignValue resultB = signLattice.join(SignValue.PLUS, SignValue.MINUS);

        // Assert
        assertEquals(resultA, resultB, "The join operation should be symmetric.");
    }

    @Test
    @DisplayName("Should join BOTTOM with PLUS")
    public void testJoin_BottomAndPlus() {
        // Act
        SignValue result = signLattice.join(SignValue.BOTTOM, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.PLUS, result, "Joining BOTTOM with PLUS should return PLUS.");
    }

    @Test
    @DisplayName("Should join BOTTOM with ZERO")
    public void testJoin_BottomAndZero() {
        // Act
        SignValue result = signLattice.join(SignValue.BOTTOM, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO, result, "Joining BOTTOM with ZERO should return ZERO.");
    }

    @Test
    @DisplayName("Should join BOTTOM with TOP")
    public void testJoin_BottomAndTop() {
        // Act
        SignValue result = signLattice.join(SignValue.BOTTOM, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining BOTTOM with TOP should return TOP.");
    }

    @Test
    @DisplayName("Should join PLUS with PLUS")
    public void testJoin_PlusAndPlus() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.PLUS, result, "Joining PLUS with PLUS should return PLUS.");
    }

    @Test
    @DisplayName("Should join ZERO with ZERO")
    public void testJoin_ZeroAndZero() {
        // Act
        SignValue result = signLattice.join(SignValue.ZERO, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO, result, "Joining ZERO with ZERO should return ZERO.");
    }

    @Test
    @DisplayName("Should join ZERO_PLUS with MINUS")
    public void testJoin_ZeroPlusAndMinus() {
        // Act
        SignValue result = signLattice.join(SignValue.ZERO_PLUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining ZERO_PLUS with MINUS should return TOP.");
    }




    @Test
    @DisplayName("Should join ZERO_MINUS with ZERO")
    public void testJoin_ZeroMinusAndZero() {
        // Act
        SignValue result = signLattice.join(SignValue.ZERO_MINUS, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result, "Joining ZERO_MINUS with ZERO should return ZERO_MINUS.");
    }

    @Test
    @DisplayName("Should join ZERO_PLUS with ZERO")
    public void testJoin_ZeroPlusAndZero() {
        // Act
        SignValue result = signLattice.join(SignValue.ZERO_PLUS, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO_PLUS, result, "Joining ZERO_PLUS with ZERO should return ZERO_PLUS.");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS with MINUS")
    public void testJoin_PlusMinusAndMinus() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS_MINUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.PLUS_MINUS, result, "Joining PLUS_MINUS with MINUS should return PLUS_MINUS.");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS with PLUS")
    public void testJoin_PlusMinusAndPlus() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS_MINUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.PLUS_MINUS, result, "Joining PLUS_MINUS with PLUS should return PLUS_MINUS.");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS with ZERO")
    public void testJoin_PlusMinusAndZero() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS_MINUS, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining PLUS_MINUS with ZERO should return TOP.");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS with ZERO_MINUS")
    public void testJoin_PlusMinusAndZeroMinus() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS_MINUS, SignValue.ZERO_MINUS);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining PLUS_MINUS with ZERO_MINUS should return TOP.");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS with ZERO_PLUS")
    public void testJoin_PlusMinusAndZeroPlus() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS_MINUS, SignValue.ZERO_PLUS);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining PLUS_MINUS with ZERO_PLUS should return TOP.");
    }

    @Test
    @DisplayName("Should join PLUS_MINUS with TOP")
    public void testJoin_PlusMinusAndTop() {
        // Act
        SignValue result = signLattice.join(SignValue.PLUS_MINUS, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining PLUS_MINUS with TOP should return TOP.");
    }

    @Test
    @DisplayName("Should join TOP with TOP")
    public void testJoin_TopAndTop() {
        // Act
        SignValue result = signLattice.join(SignValue.TOP, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result, "Joining TOP with TOP should return TOP.");
    }

    @Test
    @DisplayName("Should test join associativity")
    public void testJoin_Associativity() {
        // Arrange
        SignValue a = SignValue.MINUS;
        SignValue b = SignValue.ZERO;
        SignValue c = SignValue.PLUS;

        // Act
        SignValue result1 = signLattice.join(signLattice.join(a, b), c);
        SignValue result2 = signLattice.join(a, signLattice.join(b, c));

        // Assert
        assertEquals(result1, result2, "Join operation should be associative.");
    }

    @Test
    @DisplayName("Should test join idempotency")
    public void testJoin_Idempotency() {
        // Arrange
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result = signLattice.join(value, value);

        // Assert
        assertEquals(value, result, "Join operation should be idempotent.");
    }

    @Test
    @DisplayName("Should test join with BOTTOM as identity")
    public void testJoin_BottomAsIdentity() {
        // Arrange
        SignValue value = SignValue.MINUS;

        // Act
        SignValue result1 = signLattice.join(SignValue.BOTTOM, value);
        SignValue result2 = signLattice.join(value, SignValue.BOTTOM);

        // Assert
        assertEquals(value, result1, "BOTTOM should be identity element for join.");
        assertEquals(value, result2, "BOTTOM should be identity element for join.");
    }

    @Test
    @DisplayName("Should test join with TOP as absorbing element")
    public void testJoin_TopAsAbsorbing() {
        // Arrange
        SignValue value = SignValue.MINUS;

        // Act
        SignValue result1 = signLattice.join(SignValue.TOP, value);
        SignValue result2 = signLattice.join(value, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result1, "TOP should be absorbing element for join.");
        assertEquals(SignValue.TOP, result2, "TOP should be absorbing element for join.");
    }

    @Test
    @DisplayName("Should test all lattice relationships")
    public void testAllLatticeRelationships() {
        // Test that BOTTOM is the least element
        assertTrue(signLattice.join(SignValue.BOTTOM, SignValue.MINUS) == SignValue.MINUS);
        assertTrue(signLattice.join(SignValue.BOTTOM, SignValue.ZERO) == SignValue.ZERO);
        assertTrue(signLattice.join(SignValue.BOTTOM, SignValue.PLUS) == SignValue.PLUS);
        assertTrue(signLattice.join(SignValue.BOTTOM, SignValue.TOP) == SignValue.TOP);

        // Test that TOP is the greatest element
        assertTrue(signLattice.join(SignValue.MINUS, SignValue.TOP) == SignValue.TOP);
        assertTrue(signLattice.join(SignValue.ZERO, SignValue.TOP) == SignValue.TOP);
        assertTrue(signLattice.join(SignValue.PLUS, SignValue.TOP) == SignValue.TOP);
        assertTrue(signLattice.join(SignValue.ZERO_MINUS, SignValue.TOP) == SignValue.TOP);
        assertTrue(signLattice.join(SignValue.ZERO_PLUS, SignValue.TOP) == SignValue.TOP);
        assertTrue(signLattice.join(SignValue.PLUS_MINUS, SignValue.TOP) == SignValue.TOP);
    }



    @Test
    @DisplayName("Should test multiple lattice instances")
    public void testMultipleLatticeInstances() {
        // Arrange
        SignLattice lattice1 = new SignLattice();
        SignLattice lattice2 = new SignLattice();

        // Act
        SignValue result1 = lattice1.join(SignValue.MINUS, SignValue.PLUS);
        SignValue result2 = lattice2.join(SignValue.MINUS, SignValue.PLUS);

        // Assert
        assertEquals(result1, result2, "Multiple lattice instances should behave identically.");
        assertEquals(SignValue.PLUS_MINUS, result1, "MINUS join PLUS should return PLUS_MINUS.");
    }


}