package sign;

import com.google.common.collect.SortedSetMultimap;
import com.google.common.collect.TreeMultimap;
import sign.interpretation.SignInterpreter;
import sign.interpretation.SignTransferRelation;
import sign.interpretation.SignValue;
import sign.interpretation.TransferRelation;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Frame;

public class SignAnalysisImpl implements SignAnalysis {

  @Override
  public SortedSetMultimap<Integer, AnalysisResult> analyse(
          final String pClassName, final String pMethodName) throws AnalyzerException, IOException {

    // 1. Load the class bytecode using ASM
    String internalClassName = pClassName.replace('.', '/');
    ClassReader classReader = new ClassReader(internalClassName);
    ClassNode classNode = new ClassNode();
    classReader.accept(classNode, 0);

    // 2. Prepare for inter-procedural analysis by creating a map of all methods
    Map<String, MethodNode> methods = new HashMap<>();
    for (MethodNode mn : classNode.methods) {
      methods.put(mn.name + mn.desc, mn);
    }

    // 3. Find the specific method to be analyzed
    String[] methodParts = pMethodName.split(":", 2);
    if (methodParts.length != 2) {
      throw new IllegalArgumentException("Invalid method format. Expected <name>:<descriptor>");
    }
    String name = methodParts[0];
    String desc = methodParts[1];
    MethodNode targetMethod = null;
    for (MethodNode mn : classNode.methods) {
      if (mn.name.equals(name) && mn.desc.equals(desc)) {
        targetMethod = mn;
        break;
      }
    }

    if (targetMethod == null) {
      throw new AnalyzerException(null, "Method not found: " + pMethodName);
    }

    // 4. Instantiate all our analysis components
    TransferRelation transfer = new SignTransferRelation();
    SignInterpreter interpreter = new SignInterpreter(transfer, internalClassName, methods);
    Analyzer<SignValue> analyzer = new Analyzer<>(interpreter);

    // 5. Run the analysis!
    Frame<SignValue>[] frames = analyzer.analyze(internalClassName, targetMethod);

    // 6. Pair up instructions with their pre-execution frames for result extraction
    List<Pair<AbstractInsnNode, Frame<SignValue>>> pairs = new ArrayList<>();
    for (int i = 0; i < targetMethod.instructions.size(); i++) {
      pairs.add(new Pair<>(targetMethod.instructions.get(i), frames[i]));
    }

    // 7. Extract results and return
    return extractAnalysisResults(pairs);
  }

  /**
   * Extracts the analysis results from the given pairs of instructions and frames.
   *
   * <p>The result is a {@link SortedSetMultimap} that maps line numbers to the analysis results.
   * For each line number, there can be multiple analysis results. The method expects a list of
   * pairs of instructions and frames. The instructions are expected to be in the same order as they
   * are in the method. The frames are expected to be the frames that are computed for the
   * instructions. The method will extract the analysis results from the frames and map them to the
   * line numbers of the instructions.
   *
   * @param pPairs The pairs of instructions and frames.
   * @return The analysis results.
   */
  private SortedSetMultimap<Integer, AnalysisResult> extractAnalysisResults(
          final List<Pair<AbstractInsnNode, Frame<SignValue>>> pPairs) {
    final SortedSetMultimap<Integer, AnalysisResult> result = TreeMultimap.create();
    int lineNumber = -1;

    for (final Pair<AbstractInsnNode, Frame<SignValue>> pair : pPairs) {
      final AbstractInsnNode instruction = pair.key();
      final Frame<SignValue> frame = pair.value();
      if (instruction instanceof LineNumberNode lineNumberNode) {
        lineNumber = lineNumberNode.line;
      }

      // Note: The order of `if` and `else if` is important here.
      // We check for the definite ERROR case first, then the potential WARNING case.
      if (isDivByZero(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.DIVISION_BY_ZERO);
      } else if (isMaybeDivByZero(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.MAYBE_DIVISION_BY_ZERO);
      }

      if (isNegativeArrayIndex(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.NEGATIVE_ARRAY_INDEX);
      } else if (isMaybeNegativeArrayIndex(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX);
      }
    }

    return result;
  }

  private boolean isDivByZero(final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    if (pInstruction.getOpcode() != Opcodes.IDIV || pFrame == null) {
      return false;
    }
    SignValue divisor = pFrame.getStack(pFrame.getStackSize() - 1);
    return SignValue.isZero(divisor);
  }

  private boolean isMaybeDivByZero(
          final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    if (pInstruction.getOpcode() != Opcodes.IDIV || pFrame == null) {
      return false;
    }
    SignValue divisor = pFrame.getStack(pFrame.getStackSize() - 1);
    // This check is implicitly exclusive of the isDivByZero case because
    // of the if/else-if structure in extractAnalysisResults.
    return SignValue.isMaybeZero(divisor);
  }

  /** Helper to check if an instruction is one of the integer array access opcodes. */
  private boolean isIntArrayIndexInstruction(final AbstractInsnNode pInstruction) {
    int opcode = pInstruction.getOpcode();
    // Check for IALOAD, LALOAD, FALOAD, DALOAD, AALOAD, BALOAD, CALOAD, SALOAD
    // and the corresponding array store instructions.
    return (opcode >= Opcodes.IALOAD && opcode <= Opcodes.SALOAD)
            || (opcode >= Opcodes.IASTORE && opcode <= Opcodes.SASTORE);
  }

  private boolean isNegativeArrayIndex(
          final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    if (!isIntArrayIndexInstruction(pInstruction) || pFrame == null) {
      return false;
    }
    // For all array access instructions, the index is the value on top of the stack.
    SignValue index = pFrame.getStack(pFrame.getStackSize() - 1);
    return SignValue.isNegative(index);
  }

  private boolean isMaybeNegativeArrayIndex(
          final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    if (!isIntArrayIndexInstruction(pInstruction) || pFrame == null) {
      return false;
    }
    SignValue index = pFrame.getStack(pFrame.getStackSize() - 1);
    // This check is implicitly exclusive of the isNegativeArrayIndex case because
    // of the if/else-if structure in extractAnalysisResults.
    return SignValue.isMaybeNegative(index);
  }

  private record Pair<K, V>(K key, V value) {
    @Override
    public String toString() {
      return "Pair{key=" + key + ", value=" + value + '}';
    }
  }
}