package sign;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignAnalysisMain CLI Tests")
class SignAnalysisMainTest {

    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;
    private CommandLine cli;

    @BeforeEach
    void setUp() {
        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
        cli = new CommandLine(new SignAnalysisMain());
    }

    @Test
    @DisplayName("CLI: Successful analysis returns exit code 0 and no errors")
    void testCli_SuccessfulAnalysis() {
        int exitCode = cli.execute(
                "-c", "examples.PublicFunctional",
                "-m", "add:()I");
        String output = outputStream.toString();
        assertEquals(0, exitCode, "Successful analysis should return exit code 0");
        assertTrue(output.contains("No warnings or errors found"),
                "Output should indicate no warnings or errors");
    }

    @Test
    @DisplayName("CLI: Analysis with division by zero prints error and returns 0")
    void testCli_AnalysisWithDivisionByZero() {
        int exitCode = cli.execute(
                "-c", "examples.PublicFunctional",
                "-m", "div:()I");
        String output = outputStream.toString();
        assertEquals(0, exitCode, "Analysis with errors should return exit code 0");
        assertTrue(output.contains("Division by Zero"),
                "Output should contain 'Division by Zero'");
        assertTrue(output.contains("Line "),
                "Output should contain line numbers");
    }

    @Test
    @DisplayName("CLI: Analysis with multiple errors prints all errors")
    void testCli_AnalysisWithMultipleErrors() {
        int exitCode = cli.execute(
                "-c", "examples.PublicFunctional",
                "-m", "twoErrors:()V");
        String output = outputStream.toString();
        assertEquals(0, exitCode);
        assertTrue(output.contains("Division by Zero") || output.contains("Negative Array Index"),
                "Output should contain error messages");
    }






    @Test
    @DisplayName("CLI: Invalid class name returns non-zero exit code")
    void testCli_InvalidClassName() {
        int exitCode = cli.execute("-c", "NonExistentClass", "-m", "add:()I");
        String output = outputStream.toString();
        assertNotEquals(0, exitCode, "Invalid class name should return non-zero exit code");
        // Output may contain a stack trace or error message
    }

    @Test
    @DisplayName("CLI: Invalid method name returns non-zero exit code")
    void testCli_InvalidMethodName() {
        int exitCode = cli.execute(
                "-c", "examples.PublicFunctional",
                "-m", "nonExistentMethod:()V");
        String output = outputStream.toString();
        assertNotEquals(0, exitCode, "Invalid method name should return non-zero exit code");
    }



    @Test
    @DisplayName("CLI: Safe method produces no errors or warnings")
    void testCli_SafeMethodNoErrors() {
        int exitCode = cli.execute(
                "-c", "examples.PublicFunctional",
                "-m", "add:()I");
        String output = outputStream.toString();
        assertTrue(output.contains("No warnings or errors found"),
                "Safe method should print 'No warnings or errors found'");
    }
} 