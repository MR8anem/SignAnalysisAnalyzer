# Sign Analysis Analyzer

A Java-based static analysis tool that performs interprocedural sign analysis to detect potential runtime errors such as division by zero and negative array index access.

## 🎯 Overview

This project implements a sign analysis framework that analyzes Java bytecode to identify potential runtime errors before they occur. It uses abstract interpretation techniques to track the sign of integer values throughout program execution and detect:

- **Division by Zero**: When a variable with value 0 is used as a divisor
- **Negative Array Index Access**: When a negative value is used to access array elements
- **Interprocedural Analysis**: Analyzes method calls across different methods in the same class

## 🏗️ Architecture

The project is organized into several key components:

### Core Analysis Components
- **`sign.SignAnalysis`**: Main analysis interface
- **`sign.SignAnalysisImpl`**: Implementation of the sign analysis algorithm
- **`sign.AnalysisResult`**: Enum representing different types of analysis results

### Interpretation Layer
- **`sign.interpretation.SignInterpreter`**: Interprets bytecode instructions and tracks value signs
- **`sign.interpretation.SignTransferRelation`**: Defines how signs change during arithmetic operations
- **`sign.interpretation.SignValue`**: Represents abstract sign values (POSITIVE, NEGATIVE, ZERO, TOP, BOTTOM)
- **`sign.interpretation.TransferRelation`**: Base interface for transfer relations

### Lattice Implementation
- **`sign.lattice.Lattice`**: Abstract lattice interface
- **`sign.lattice.SignLattice`**: Concrete implementation of the sign lattice

### Example Code
- **`examples.PublicFunctional`**: Sample Java class with various scenarios for testing the analysis

The `PublicFunctional` class contains methods demonstrating different analysis scenarios:

- **`div:()I`** - Division by zero (definite error)
- **`foo:()I`** - Negative array index access (definite error)  
- **`bar:()I`** - Potential negative array index (warning)
- **`twoErrors:()V`** - Multiple errors in one method
- **`add:()I`** - Safe method with no errors
- **`ifelse:()I`** - Conditional division by zero
- **`loop0:()V`** - Loop with potential division by zero
- **`allCases:()I`** - Comprehensive test of all sign analysis features

## 🚀 Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.6 or higher

### Building the Project
```bash
# Clone the repository
git clone <repository-url>
cd SignAnalysisAnalyzer

# Build the project
mvn clean package

# Run tests
mvn test

# Create JAR file
mvn package

**Note**: The generated JAR file will be named `sign-analysis.jar` in the `target/` directory.

# Run the analysis tool
java -cp target/sign-analysis.jar sign.SignAnalysisMain -c examples.PublicFunctional -m "div:()I"

### Running the Analysis

The tool can be used via command line with the following syntax:

```bash
java -cp target/sign-analysis.jar sign.SignAnalysisMain \
  -c <fully-qualified-class-name> \
  -m <method-name>:<descriptor>
```

**Note**: The class name must be the fully qualified class name (including package), and the method must include its descriptor (signature).

#### Example Usage

```bash
# Analyze the 'div' method in PublicFunctional class
java -cp target/sign-analysis.jar sign.SignAnalysisMain \
  -c examples.PublicFunctional \
  -m "div:()I"

# Analyze the 'twoErrors' method
java -cp target/sign-analysis.jar sign.SignAnalysisMain \
  -c examples.PublicFunctional \
  -m "twoErrors:()V"

# Analyze the 'add' method
java -cp target/sign-analysis.jar sign.SignAnalysisMain \
  -c examples.PublicFunctional \
  -m "add:()I"

# Analyze the 'foo' method
java -cp target/sign-analysis.jar sign.SignAnalysisMain \
  -c examples.PublicFunctional \
  -m "foo:()I"
```

#### Method Descriptors

The method descriptor format follows JVM specification:
- `()I` - method with no parameters returning int
- `()V` - method with no parameters returning void
- `(I)I` - method taking one int parameter and returning int

## 📊 Analysis Results

The tool provides detailed analysis results showing potential issues found:

### Division by Zero Detection
- **ERROR**: Definite division by zero detected
- **WARNING**: Potential division by zero (when sign cannot be determined)

### Negative Array Index Detection
- **ERROR**: Definite negative array index access
- **WARNING**: Potential negative array index access

### Example Output

Based on the `PublicFunctional` example class:

```bash
# Analyzing div() method (division by zero)
$ java -cp target/sign-analysis.jar sign.SignAnalysisMain -c examples.PublicFunctional -m "div:()I"
Line 73: ERROR: Division by Zero detected

# Analyzing foo() method (negative array index)
$ java -cp target/sign-analysis.jar sign.SignAnalysisMain -c examples.PublicFunctional -m "foo:()I"
Line 80: ERROR: Negative Array Index detected

# Analyzing add() method (no errors)
$ java -cp target/sign-analysis.jar sign.SignAnalysisMain -c examples.PublicFunctional -m "add:()I"
No warnings or errors found
```


## 📁 Project Structure

```
SignAnalysisAnalyzer/
├── src/
│   ├── sign/                    # Core analysis implementation
│   │   ├── interpretation/      # Bytecode interpretation
│   │   ├── lattice/            # Lattice implementation
│   │   └── *.java             # Main analysis classes
│   └── examples/               # Example Java classes
├── test/                       # Test source code
│   └── sign/                   # Test classes matching source structure
├── expected-results/           # Expected analysis outputs
├── target/                     # Build output
├── pom.xml                     # Maven configuration
└── README.md                   # This file
```

## 🔍 How It Works

1. **Bytecode Loading**: Uses ASM to load and parse Java bytecode
2. **Control Flow Analysis**: Analyzes the control flow graph of the target method
3. **Sign Tracking**: Tracks the sign of integer values through abstract interpretation
4. **Error Detection**: Identifies potential runtime errors based on sign analysis
5. **Result Reporting**: Generates detailed reports of detected issues

### Analysis Process
1. Parse the target class and method
2. Build control flow graph
3. Initialize abstract state (sign values)
4. Propagate signs through the control flow
5. Detect potential errors at each instruction
6. Generate analysis report




## 📚 Further Reading

- [ASM Documentation](https://asm.ow2.io/)
- [Abstract Interpretation](https://en.wikipedia.org/wiki/Abstract_interpretation)
- [Static Program Analysis](https://en.wikipedia.org/wiki/Static_program_analysis)
- [Sign Analysis](https://en.wikipedia.org/wiki/Sign_analysis)

---

For questions or issues, please refer to the project's issue tracker or contact the maintainers. 