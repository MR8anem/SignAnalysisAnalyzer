package sign.interpretation;

import sign.interpretation.TransferRelation.Operation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Frame;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignInterpreter Tests")
class SignInterpreterTest {

    private SignInterpreter interpreter;
    private SignTransferRelation transferRelation;
    private Map<String, MethodNode> methods;

    @BeforeEach
    void setUp() {
        transferRelation = new SignTransferRelation();
        methods = new HashMap<>();
        interpreter = new SignInterpreter(transferRelation, "TestClass", methods);
    }

    @Test
    @DisplayName("Should create new value for INT type")
    void testNewValue_IntType() {
        // Act
        SignValue result = interpreter.newValue(Type.INT_TYPE);

        // Assert
        assertEquals(SignValue.TOP, result, "INT type should return TOP");
    }

    @Test
    @DisplayName("Should create new value for VOID type")
    void testNewValue_VoidType() {
        // Act
        SignValue result = interpreter.newValue(Type.VOID_TYPE);

        // Assert
        assertNull(result, "VOID type should return null");
    }

    @Test
    @DisplayName("Should create new value for null type")
    void testNewValue_NullType() {
        // Act
        SignValue result = interpreter.newValue(null);

        // Assert
        assertEquals(SignValue.UNINITIALIZED_VALUE, result, "Null type should return UNINITIALIZED_VALUE");
    }

    @Test
    @DisplayName("Should copy operation correctly")
    void testCopyOperation() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.NOP);
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result = interpreter.copyOperation(instruction, value);

        // Assert
        assertEquals(value, result, "Copy operation should return the same value");
    }

    @Test
    @DisplayName("Should merge identical values")
    void testMerge_IdenticalValues() {
        // Arrange
        SignValue value1 = SignValue.PLUS;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = interpreter.merge(value1, value2);

        // Assert
        assertEquals(SignValue.PLUS, result, "Merging identical values should return the same value");
    }

    @Test
    @DisplayName("Should merge BOTTOM with another value")
    void testMerge_BottomWithOther() {
        // Arrange
        SignValue value1 = SignValue.BOTTOM;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = interpreter.merge(value1, value2);

        // Assert
        assertEquals(SignValue.PLUS, result, "Merging BOTTOM with another value should return the other value");
    }

    @Test
    @DisplayName("Should merge UNINITIALIZED_VALUE with real value")
    void testMerge_UninitializedWithReal() {
        // Arrange
        SignValue value1 = SignValue.UNINITIALIZED_VALUE;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = interpreter.merge(value1, value2);

        // Assert
        assertEquals(SignValue.TOP, result, "Merging UNINITIALIZED_VALUE with real value should return TOP");
    }

    @Test
    @DisplayName("Should merge two real values using join")
    void testMerge_RealValues() {
        // Arrange
        SignValue value1 = SignValue.PLUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = interpreter.merge(value1, value2);

        // Assert
        assertEquals(SignValue.PLUS_MINUS, result, "Merging PLUS and MINUS should return PLUS_MINUS");
    }

    @Test
    @DisplayName("Should handle ICONST_M1 operation")
    void testNewOperation_ICONST_M1() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.ICONST_M1);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.MINUS, result, "ICONST_M1 should return MINUS");
    }

    @Test
    @DisplayName("Should handle ICONST_0 operation")
    void testNewOperation_ICONST_0() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.ICONST_0);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.ZERO, result, "ICONST_0 should return ZERO");
    }

    @Test
    @DisplayName("Should handle ICONST_1 operation")
    void testNewOperation_ICONST_1() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.ICONST_1);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.PLUS, result, "ICONST_1 should return PLUS");
    }

    @Test
    @DisplayName("Should handle LDC operation with integer")
    void testNewOperation_LDC_Integer() {
        // Arrange
        LdcInsnNode instruction = new LdcInsnNode(42);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.PLUS, result, "LDC with positive integer should return PLUS");
    }

    @Test
    @DisplayName("Should handle LDC operation with negative integer")
    void testNewOperation_LDC_NegativeInteger() {
        // Arrange
        LdcInsnNode instruction = new LdcInsnNode(-42);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.MINUS, result, "LDC with negative integer should return MINUS");
    }

    @Test
    @DisplayName("Should handle LDC operation with zero")
    void testNewOperation_LDC_Zero() {
        // Arrange
        LdcInsnNode instruction = new LdcInsnNode(0);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.ZERO, result, "LDC with zero should return ZERO");
    }

    @Test
    @DisplayName("Should handle ACONST_NULL operation")
    void testNewOperation_ACONST_NULL() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.ACONST_NULL);

        // Act
        SignValue result = interpreter.newOperation(instruction);

        // Assert
        assertEquals(SignValue.UNINITIALIZED_VALUE, result, "ACONST_NULL should return UNINITIALIZED_VALUE");
    }

    @Test
    @DisplayName("Should handle INEG operation")
    void testUnaryOperation_INEG() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.INEG);
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result = interpreter.unaryOperation(instruction, value);

        // Assert
        assertEquals(SignValue.MINUS, result, "INEG of PLUS should return MINUS");
    }

    @Test
    @DisplayName("Should handle GETFIELD operation")
    void testUnaryOperation_GETFIELD() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.GETFIELD);
        SignValue value = SignValue.PLUS;

        // Act
        SignValue result = interpreter.unaryOperation(instruction, value);

        // Assert
        assertEquals(SignValue.TOP, result, "GETFIELD should return TOP");
    }

    @Test
    @DisplayName("Should handle IADD operation")
    void testBinaryOperation_IADD() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.IADD);
        SignValue value1 = SignValue.PLUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = interpreter.binaryOperation(instruction, value1, value2);

        // Assert
        assertEquals(SignValue.TOP, result, "IADD of PLUS and MINUS should return TOP");
    }

    @Test
    @DisplayName("Should handle ISUB operation")
    void testBinaryOperation_ISUB() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.ISUB);
        SignValue value1 = SignValue.ZERO;
        SignValue value2 = SignValue.PLUS;

        // Act
        SignValue result = interpreter.binaryOperation(instruction, value1, value2);

        // Assert
        assertEquals(SignValue.MINUS, result, "ISUB of ZERO and PLUS should return MINUS");
    }

    @Test
    @DisplayName("Should handle IMUL operation")
    void testBinaryOperation_IMUL() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.IMUL);
        SignValue value1 = SignValue.MINUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = interpreter.binaryOperation(instruction, value1, value2);

        // Assert
        assertEquals(SignValue.PLUS, result, "IMUL of MINUS and MINUS should return PLUS");
    }

    @Test
    @DisplayName("Should handle IDIV operation")
    void testBinaryOperation_IDIV() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.IDIV);
        SignValue value1 = SignValue.PLUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = interpreter.binaryOperation(instruction, value1, value2);

        // Assert
        assertEquals(SignValue.ZERO_MINUS, result, "IDIV of PLUS and MINUS should return ZERO_MINUS");
    }

    @Test
    @DisplayName("Should handle unknown binary operation")
    void testBinaryOperation_Unknown() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.IAND);
        SignValue value1 = SignValue.PLUS;
        SignValue value2 = SignValue.MINUS;

        // Act
        SignValue result = interpreter.binaryOperation(instruction, value1, value2);

        // Assert
        assertEquals(SignValue.UNINITIALIZED_VALUE, result, "Unknown binary operation should return UNINITIALIZED_VALUE");
    }

    @Test
    @DisplayName("Should handle method call with non-INT return type")
    void testNaryOperation_NonIntReturnType() {
        // Arrange
        MethodInsnNode instruction = new MethodInsnNode(
            Opcodes.INVOKEVIRTUAL, "TestClass", "testMethod", "()V", false);

        // Act
        SignValue result = interpreter.naryOperation(instruction, null);

        // Assert
        assertEquals(SignValue.UNINITIALIZED_VALUE, result, "Non-INT return type should return UNINITIALIZED_VALUE");
    }

    @Test
    @DisplayName("Should handle method call with external class")
    void testNaryOperation_ExternalClass() {
        // Arrange
        MethodInsnNode instruction = new MethodInsnNode(
            Opcodes.INVOKEVIRTUAL, "ExternalClass", "testMethod", "()I", false);

        // Act
        SignValue result = interpreter.naryOperation(instruction, null);

        // Assert
        assertEquals(SignValue.TOP, result, "External class method call should return TOP");
    }

    @Test
    @DisplayName("Should handle method call with non-existent method")
    void testNaryOperation_NonExistentMethod() {
        // Arrange
        MethodInsnNode instruction = new MethodInsnNode(
            Opcodes.INVOKEVIRTUAL, "TestClass", "nonExistentMethod", "()I", false);

        // Act
        SignValue result = interpreter.naryOperation(instruction, null);

        // Assert
        assertEquals(SignValue.TOP, result, "Non-existent method should return TOP");
    }

    @Test
    @DisplayName("Should handle ternary operation")
    void testTernaryOperation() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.IASTORE);
        SignValue value1 = SignValue.PLUS;
        SignValue value2 = SignValue.MINUS;
        SignValue value3 = SignValue.ZERO;

        // Act
        SignValue result = interpreter.ternaryOperation(instruction, value1, value2, value3);

        // Assert
        assertNull(result, "Ternary operation should return null");
    }

    @Test
    @DisplayName("Should handle return operation")
    void testReturnOperation() {
        // Arrange
        AbstractInsnNode instruction = new InsnNode(Opcodes.IRETURN);
        SignValue value = SignValue.PLUS;
        SignValue expected = SignValue.PLUS;

        // Act & Assert - should not throw exception
        assertDoesNotThrow(() -> {
            interpreter.returnOperation(instruction, value, expected);
        }, "Return operation should not throw exception");
    }

    @Test
    @DisplayName("Should handle constructor with custom API version")
    void testConstructor_WithCustomAPI() {
        // Arrange & Act
        SignInterpreter customInterpreter = new SignInterpreter(
            Opcodes.ASM9, transferRelation, "TestClass", methods);

        // Assert
        assertNotNull(customInterpreter, "Custom interpreter should be created successfully");
    }

    @Test
    @DisplayName("Should throw exception when subclassing")
    void testConstructor_SubclassThrowsException() {
        // Arrange & Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            new SignInterpreterSubclass(transferRelation, "TestClass", methods);
        }, "Subclassing should throw IllegalStateException");
    }

    // Helper class for testing subclass restriction
    private static class SignInterpreterSubclass extends SignInterpreter {
        public SignInterpreterSubclass(TransferRelation transfer, String className, Map<String, MethodNode> methods) {
            super(transfer, className, methods);
        }
    }
}
