package sign.interpretation;

import sign.interpretation.TransferRelation.Operation;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Frame;
import org.objectweb.asm.tree.analysis.Interpreter;

public class SignInterpreter extends Interpreter<SignValue> implements Opcodes {

  private final TransferRelation transfer; // <-- NEW: The calculator
  private final String pClassName;
  private final Map<String, MethodNode> methods;

  // NEW: The constructor now requires a TransferRelation
  public SignInterpreter(
          final TransferRelation transfer, final String pClassName, final Map<String, MethodNode> methods) {
    this(ASM9, transfer, pClassName, methods);
  }

  protected SignInterpreter(
          final int pAPI,
          final TransferRelation transfer,
          final String pClassName,
          final Map<String, MethodNode> methods) {
    super(pAPI);
    if (getClass() != SignInterpreter.class) {
      throw new IllegalStateException();
    }
    this.transfer = transfer; // <-- NEW: Store the calculator
    this.pClassName = pClassName;
    this.methods = methods;
  }

  @Override
  public SignValue newValue(final Type pType) {
    if (pType == null) return SignValue.UNINITIALIZED_VALUE;
    if (pType.getSort() == Type.VOID) return null;
    if (pType.getSort() == Type.INT) return SignValue.TOP;
    return SignValue.UNINITIALIZED_VALUE;
  }


  // back to this implementation becouse this function not used
  @Override
  public SignValue copyOperation(final AbstractInsnNode pInstruction, final SignValue pValue) {
    return pValue;
  }


  /**
   * Merges two SignValues. This method acts as a gatekeeper to handle
   * special cases like UNINITIALIZED_VALUE before calling the strict join
   * method on the SignValue enum.
   */
  @Override
  public SignValue merge(final SignValue pValue1, final SignValue pValue2) {
    // If the values are identical, no merge is needed.
    if (pValue1.equals(pValue2)) {
      return pValue1;
    }

    // Handle cases involving UNINITIALIZED_VALUE.
    if (pValue1 == SignValue.UNINITIALIZED_VALUE || pValue2 == SignValue.UNINITIALIZED_VALUE) {
      // BOTTOM is the identity element for join. The unreachable path contributes
      // nothing to the merge, so we return the other value.
      if (pValue1 == SignValue.BOTTOM) {
        return pValue2;
      }
      if (pValue2 == SignValue.BOTTOM) {
        return pValue1;
      }

      // If we merge a real sign with a non-integer type, the resulting sign is
      // unknown, which is represented by TOP.
      return SignValue.TOP;
    }

    // If neither value is UNINITIALIZED, it is now safe to call the real join method.
    return pValue1.join(pValue2);
  }


  @Override
  public SignValue newOperation(final AbstractInsnNode pInstruction) {
    switch (pInstruction.getOpcode()) {
      case ACONST_NULL:
        return SignValue.UNINITIALIZED_VALUE;
      case ICONST_M1:
        return SignValue.MINUS;
      case ICONST_0:
        return SignValue.ZERO;
      case ICONST_1:
      case ICONST_2:
      case ICONST_3:
      case ICONST_4:
      case ICONST_5:
        return SignValue.PLUS;
      case LDC:
        Object cst = ((LdcInsnNode) pInstruction).cst;
        if (cst instanceof Integer) {
          // DELEGATE: Ask the calculator to convert the int to a sign
          return this.transfer.evaluate((Integer) cst);
        }
      default:
        return SignValue.UNINITIALIZED_VALUE;
    }
  }

  @Override
  public SignValue unaryOperation(final AbstractInsnNode pInstruction, final SignValue pValue) {
    switch (pInstruction.getOpcode()) {
      case INEG:
        // DELEGATE: Ask the calculator to perform the negation
        return this.transfer.evaluate(Operation.NEG, pValue);
      case GETFIELD:
        return SignValue.TOP;
      default:
        return SignValue.UNINITIALIZED_VALUE;
    }
  }

  @Override
  public SignValue binaryOperation(
          final AbstractInsnNode pInstruction, final SignValue pValue1, final SignValue pValue2) {
    // DELEGATE: Ask the calculator to perform the correct binary operation
    switch (pInstruction.getOpcode()) {
      case IADD:
        return this.transfer.evaluate(Operation.ADD, pValue1, pValue2);
      case ISUB:
        return this.transfer.evaluate(Operation.SUB, pValue1, pValue2);
      case IMUL:
        return this.transfer.evaluate(Operation.MUL, pValue1, pValue2);
      case IDIV:
        return this.transfer.evaluate(Operation.DIV, pValue1, pValue2);
      default:
        return SignValue.UNINITIALIZED_VALUE;
    }
  }

  @Override
  public SignValue naryOperation(
          final AbstractInsnNode pInstruction, final List<? extends SignValue> pValues) {
    MethodInsnNode methodInsn = (MethodInsnNode) pInstruction;
    Type returnType = Type.getReturnType(methodInsn.desc);

    if (returnType.getSort() != Type.INT) {
      return SignValue.UNINITIALIZED_VALUE;
    }
    if (!methodInsn.owner.equals(this.pClassName)) {
      return SignValue.TOP;
    }

    String methodKey = methodInsn.name + methodInsn.desc;
    MethodNode calledMethodNode = this.methods.get(methodKey);
    if (calledMethodNode == null) {
      return SignValue.TOP;
    }

    try {
      // Pass the SAME calculator to the sub-interpreter
      SignInterpreter subInterpreter = new SignInterpreter(this.transfer, this.pClassName, this.methods);
      Analyzer<SignValue> subAnalyzer = new Analyzer<>(subInterpreter);
      Frame<SignValue>[] frames = subAnalyzer.analyze(this.pClassName, calledMethodNode);

      SignValue resultSign = SignValue.BOTTOM;
      for (int i = 0; i < calledMethodNode.instructions.size(); i++) {
        if (calledMethodNode.instructions.get(i).getOpcode() == IRETURN) {
          SignValue returnValue = frames[i].getStack(frames[i].getStackSize() - 1);
          resultSign = resultSign.join(returnValue);
        }
      }
      return resultSign;
    } catch (AnalyzerException e) {
      return SignValue.TOP;
    }
  }

  // -- Other methods are empty or simple --
  @Override
  public SignValue ternaryOperation(final AbstractInsnNode pInstruction, final SignValue pValue1,
                                    final SignValue pValue2, final SignValue pValue3) {
    return null;
  }

  @Override
  public void returnOperation(final AbstractInsnNode pInstruction, final SignValue pValue,
                              final SignValue pExpected) {}
}