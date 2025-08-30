package sign.interpretation;

import sign.interpretation.TransferRelation.Operation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignTransferRelation Tests")
class SignTransferRelationTest {

    private SignTransferRelation transferRelation;

    @BeforeEach
    void setUp() {
        transferRelation = new SignTransferRelation();
    }

    @Test
    @DisplayName("Should evaluate positive integer correctly")
    void testEvaluateWithPositiveValue() {
        // Act
        SignValue result = transferRelation.evaluate(5);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate negative integer correctly")
    void testEvaluateWithNegativeValue() {
        // Act
        SignValue result = transferRelation.evaluate(-3);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate zero correctly")
    void testEvaluateWithZeroValue() {
        // Act
        SignValue result = transferRelation.evaluate(0);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate large positive integer correctly")
    void testEvaluateWithLargePositiveValue() {
        // Act
        SignValue result = transferRelation.evaluate(Integer.MAX_VALUE);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate large negative integer correctly")
    void testEvaluateWithLargeNegativeValue() {
        // Act
        SignValue result = transferRelation.evaluate(Integer.MIN_VALUE);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with PLUS value")
    void testEvaluateNegOperationWithPlusValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with MINUS value")
    void testEvaluateNegOperationWithMinusValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with ZERO value")
    void testEvaluateNegOperationWithZeroValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with TOP value")
    void testEvaluateNegOperationWithTopValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with BOTTOM value")
    void testEvaluateNegOperationWithBottomValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.BOTTOM);

        // Assert
        assertEquals(SignValue.BOTTOM, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with ZERO_PLUS value")
    void testEvaluateNegOperationWithZeroPlusValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.ZERO_PLUS);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with ZERO_MINUS value")
    void testEvaluateNegOperationWithZeroMinusValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.ZERO_MINUS);

        // Assert
        assertEquals(SignValue.ZERO_PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with PLUS_MINUS value")
    void testEvaluateNegOperationWithPlusMinusValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.PLUS_MINUS);

        // Assert
        assertEquals(SignValue.PLUS_MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate NEG operation with UNINITIALIZED_VALUE")
    void testEvaluateNegOperationWithUninitializedValue() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.NEG, SignValue.UNINITIALIZED_VALUE);

        // Assert
        assertEquals(SignValue.UNINITIALIZED_VALUE, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with PLUS and PLUS")
    void testEvaluateAdditionWithPlusAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.ADD, SignValue.PLUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with MINUS and MINUS")
    void testEvaluateAdditionWithMinusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.ADD, SignValue.MINUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with PLUS and MINUS")
    void testEvaluateAdditionWithPlusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.ADD, SignValue.PLUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.TOP, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with ZERO and PLUS")
    void testEvaluateAdditionWithZeroAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.ADD, SignValue.ZERO, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with ZERO and MINUS")
    void testEvaluateAdditionWithZeroAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.ADD, SignValue.ZERO, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with ZERO and ZERO")
    void testEvaluateAdditionWithZeroAndZero() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.ADD, SignValue.ZERO, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with TOP and any value")
    void testEvaluateAdditionWithTopAndAnyValue() {
        // Act
        SignValue result1 = transferRelation.evaluate(Operation.ADD, SignValue.TOP, SignValue.PLUS);
        SignValue result2 = transferRelation.evaluate(Operation.ADD, SignValue.PLUS, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result1);
        assertEquals(SignValue.TOP, result2);
    }

    @Test
    @DisplayName("Should evaluate ADD operation with BOTTOM and any value")
    void testEvaluateAdditionWithBottomAndAnyValue() {
        // Act
        SignValue result1 = transferRelation.evaluate(Operation.ADD, SignValue.BOTTOM, SignValue.PLUS);
        SignValue result2 = transferRelation.evaluate(Operation.ADD, SignValue.PLUS, SignValue.BOTTOM);

        // Assert
        assertEquals(SignValue.BOTTOM, result1);
        assertEquals(SignValue.BOTTOM, result2);
    }

    @Test
    @DisplayName("Should evaluate SUB operation with PLUS and MINUS")
    void testEvaluateSubtractionWithPlusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.SUB, SignValue.PLUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate SUB operation with MINUS and PLUS")
    void testEvaluateSubtractionWithMinusAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.SUB, SignValue.MINUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate SUB operation with ZERO and PLUS")
    void testEvaluateSubtractionWithZeroAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.SUB, SignValue.ZERO, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate SUB operation with ZERO and MINUS")
    void testEvaluateSubtractionWithZeroAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.SUB, SignValue.ZERO, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate SUB operation with PLUS and PLUS")
    void testEvaluateSubtractionWithPlusAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.SUB, SignValue.PLUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.TOP, result);
    }

    @Test
    @DisplayName("Should evaluate SUB operation with MINUS and MINUS")
    void testEvaluateSubtractionWithMinusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.SUB, SignValue.MINUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.TOP, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with PLUS and PLUS")
    void testEvaluateMultiplicationWithPlusAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.MUL, SignValue.PLUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with MINUS and MINUS")
    void testEvaluateMultiplicationWithMinusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.MUL, SignValue.MINUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with PLUS and MINUS")
    void testEvaluateMultiplicationWithPlusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.MUL, SignValue.PLUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with ZERO and PLUS")
    void testEvaluateMultiplicationWithZeroAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.MUL, SignValue.ZERO, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with ZERO and MINUS")
    void testEvaluateMultiplicationWithZeroAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.MUL, SignValue.ZERO, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with ZERO and ZERO")
    void testEvaluateMultiplicationWithZeroAndZero() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.MUL, SignValue.ZERO, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with TOP and any value")
    void testEvaluateMultiplicationWithTopAndAnyValue() {
        // Act
        SignValue result1 = transferRelation.evaluate(Operation.MUL, SignValue.TOP, SignValue.PLUS);
        SignValue result2 = transferRelation.evaluate(Operation.MUL, SignValue.PLUS, SignValue.TOP);

        // Assert
        assertEquals(SignValue.TOP, result1);
        assertEquals(SignValue.TOP, result2);
    }

    @Test
    @DisplayName("Should evaluate MUL operation with BOTTOM and any value")
    void testEvaluateMultiplicationWithBottomAndAnyValue() {
        // Act
        SignValue result1 = transferRelation.evaluate(Operation.MUL, SignValue.BOTTOM, SignValue.PLUS);
        SignValue result2 = transferRelation.evaluate(Operation.MUL, SignValue.PLUS, SignValue.BOTTOM);

        // Assert
        assertEquals(SignValue.BOTTOM, result1);
        assertEquals(SignValue.BOTTOM, result2);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with PLUS and PLUS")
    void testEvaluateDivisionWithPlusAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.PLUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.ZERO_PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with PLUS and MINUS")
    void testEvaluateDivisionWithPlusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.PLUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with MINUS and PLUS")
    void testEvaluateDivisionWithMinusAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.MINUS, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with MINUS and MINUS")
    void testEvaluateDivisionWithMinusAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.MINUS, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.ZERO_PLUS, result);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with ZERO and PLUS")
    void testEvaluateDivisionWithZeroAndPlus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.ZERO, SignValue.PLUS);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with ZERO and MINUS")
    void testEvaluateDivisionWithZeroAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.ZERO, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.ZERO, result);
    }

    @Test
    @DisplayName("Should evaluate DIV operation with TOP and MINUS")
    void testEvaluateDivisionWithTopAndMinus() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.TOP, SignValue.MINUS);

        // Assert
        assertEquals(SignValue.TOP, result);
    }



    @Test
    @DisplayName("Should evaluate DIV operation by ZERO")
    void testEvaluateDivisionByZero() {
        // Act
        SignValue result = transferRelation.evaluate(Operation.DIV, SignValue.PLUS, SignValue.ZERO);

        // Assert
        assertEquals(SignValue.BOTTOM, result);
    }



    @Test
    @DisplayName("Should handle edge cases for all operations")
    void testEdgeCasesForAllOperations() {
        // Test all operations with UNINITIALIZED_VALUE
        assertEquals(SignValue.UNINITIALIZED_VALUE, 
            transferRelation.evaluate(Operation.NEG, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(Operation.ADD, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(Operation.SUB, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(Operation.MUL, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(Operation.DIV, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
    }
}




