package sign;

import com.google.common.collect.SortedSetMultimap;
import examples.PublicFunctional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.objectweb.asm.tree.analysis.AnalyzerException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignAnalysisImpl Tests")
class SignAnalysisImplTest {

    private SignAnalysisImpl signAnalysis;

    @BeforeEach
    void setUp() {
        signAnalysis = new SignAnalysisImpl();
    }

    @Test
    @DisplayName("Should detect division by zero in div method")
    void testAnalyse_DivMethod_DivisionByZero() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "div:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Results should not be empty");
        
        // Check that we have division by zero results
        boolean hasDivisionByZero = false;
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.DIVISION_BY_ZERO) {
                hasDivisionByZero = true;
                break;
            }
        }
        assertTrue(hasDivisionByZero, "Should detect division by zero");
    }

    @Test
    @DisplayName("Should detect maybe division by zero in divMaybeZeroCall method")
    void testAnalyse_DivMaybeZeroCallMethod_MaybeDivisionByZero() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "divMaybeZeroCall:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Results should not be empty");
        
        // Check that we have maybe division by zero results
        boolean hasMaybeDivisionByZero = false;
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.MAYBE_DIVISION_BY_ZERO) {
                hasMaybeDivisionByZero = true;
                break;
            }
        }
        assertTrue(hasMaybeDivisionByZero, "Should detect maybe division by zero");
    }

    @Test
    @DisplayName("Should detect negative array index in negativeArrayAccessCall method")
    void testAnalyse_NegativeArrayAccessCallMethod_NegativeArrayIndex() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "negativeArrayAccessCall:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Results should not be empty");
        
        // Check that we have negative array index results
        boolean hasNegativeArrayIndex = false;
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.NEGATIVE_ARRAY_INDEX) {
                hasNegativeArrayIndex = true;
                break;
            }
        }
        assertTrue(hasNegativeArrayIndex, "Should detect negative array index");
    }

    @Test
    @DisplayName("Should detect maybe negative array index in bar method")
    void testAnalyse_BarMethod_MaybeNegativeArrayIndex() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "bar:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Results should not be empty");
        
        // Check that we have maybe negative array index results
        boolean hasMaybeNegativeArrayIndex = false;
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX) {
                hasMaybeNegativeArrayIndex = true;
                break;
            }
        }
        assertTrue(hasMaybeNegativeArrayIndex, "Should detect maybe negative array index");
    }

    @Test
    @DisplayName("Should detect multiple errors in twoErrors method")
    void testAnalyse_TwoErrorsMethod_MultipleErrors() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "twoErrors:()V");

        // Assert
        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Results should not be empty");
        
        // Check that we have multiple types of errors
        boolean hasDivisionByZero = false;
        boolean hasNegativeArrayIndex = false;
        
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.DIVISION_BY_ZERO) {
                hasDivisionByZero = true;
            }
            if (result == AnalysisResult.NEGATIVE_ARRAY_INDEX) {
                hasNegativeArrayIndex = true;
            }
        }
        
        assertTrue(hasDivisionByZero, "Should detect division by zero");
        assertTrue(hasNegativeArrayIndex, "Should detect negative array index");
    }

    @Test
    @DisplayName("Should handle safe operations in add method")
    void testAnalyse_AddMethod_SafeOperations() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "add:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        // Safe operations might still have some results, but should not have errors
        boolean hasErrors = false;
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.DIVISION_BY_ZERO || 
                result == AnalysisResult.MAYBE_DIVISION_BY_ZERO ||
                result == AnalysisResult.NEGATIVE_ARRAY_INDEX ||
                result == AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX) {
                hasErrors = true;
                break;
            }
        }
        assertFalse(hasErrors, "Safe operations should not have errors");
    }

    @Test
    @DisplayName("Should handle conditional errors in ifelse method")
    void testAnalyse_IfelseMethod_ConditionalErrors() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "ifelse:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        // Conditional errors should be detected as maybe errors
        boolean hasMaybeErrors = false;
        for (AnalysisResult result : results.values()) {
            if (result == AnalysisResult.MAYBE_DIVISION_BY_ZERO ||
                result == AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX) {
                hasMaybeErrors = true;
                break;
            }
        }
        assertTrue(hasMaybeErrors, "Should detect conditional errors as maybe errors");
    }

    @Test
    @DisplayName("Should handle interprocedural calls in divZeroIndirectCall method")
    void testAnalyse_DivZeroIndirectCallMethod_InterproceduralCalls() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "divZeroIndirectCall:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        // Interprocedural calls should be analyzed
        assertFalse(results.isEmpty(), "Should analyze interprocedural calls");
    }

    @Test
    @DisplayName("Should handle loop operations in loop0 method")
    void testAnalyse_Loop0Method_LoopOperations() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "loop0:()V");

        // Assert
        assertNotNull(results, "Results should not be null");
        // Loop operations should be analyzed
        assertFalse(results.isEmpty(), "Should analyze loop operations");
    }

    @Test
    @DisplayName("Should handle invalid method format")
    void testAnalyse_InvalidMethodFormat_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            try {
                signAnalysis.analyse("examples.PublicFunctional", "invalidMethod");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw IllegalArgumentException for invalid method format");
    }

    @Test
    @DisplayName("Should handle non-existent class")
    void testAnalyse_NonExistentClass_ThrowsException() {
        // Act & Assert
        assertThrows(IOException.class, () -> {
            try {
                signAnalysis.analyse("NonExistentClass", "method:()V");
            } catch (AnalyzerException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw IOException for non-existent class");
    }

    @Test
    @DisplayName("Should handle non-existent method")
    void testAnalyse_NonExistentMethod_ThrowsException() {
        // Act & Assert
        assertThrows(AnalyzerException.class, () -> {
            try {
                signAnalysis.analyse("examples.PublicFunctional", "nonExistentMethod:()V");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw AnalyzerException for non-existent method");
    }

    @Test
    @DisplayName("Should handle null class name")
    void testAnalyse_NullClassName_ThrowsException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            try {
                signAnalysis.analyse(null, "method:()V");
            } catch (IOException | AnalyzerException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw NullPointerException for null class name");
    }

    @Test
    @DisplayName("Should handle null method name")
    void testAnalyse_NullMethodName_ThrowsException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            try {
                signAnalysis.analyse("examples.PublicFunctional", null);
            } catch (IOException | AnalyzerException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw NullPointerException for null method name");
    }

    @Test
    @DisplayName("Should handle empty class name")
    void testAnalyse_EmptyClassName_ThrowsException() {
        // Act & Assert
        assertThrows(IOException.class, () -> {
            try {
                signAnalysis.analyse("", "method:()V");
            } catch (AnalyzerException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw IOException for empty class name");
    }

    @Test
    @DisplayName("Should handle empty method name")
    void testAnalyse_EmptyMethodName_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            try {
                signAnalysis.analyse("examples.PublicFunctional", "");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, "Should throw IllegalArgumentException for empty method name");
    }

    @Test
    @DisplayName("Should test foo method")
    void testAnalyse_FooMethod() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "foo:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        // foo method should be analyzed
        assertFalse(results.isEmpty(), "Should analyze foo method");
    }



    @Test
    @DisplayName("Should test allCases method")
    void testAnalyse_AllCasesMethod() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "allCases:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        // allCases method should be analyzed
        assertFalse(results.isEmpty(), "Should analyze allCases method");
    }

    @Test
    @DisplayName("Should test divZeroCall method")
    void testAnalyse_DivZeroCallMethod() throws AnalyzerException, IOException {
        // Act
        SortedSetMultimap<Integer, AnalysisResult> results = signAnalysis.analyse(
                "examples.PublicFunctional", "divZeroCall:()I");

        // Assert
        assertNotNull(results, "Results should not be null");
        // divZeroCall method should be analyzed
        assertFalse(results.isEmpty(), "Should analyze divZeroCall method");
    }
}
