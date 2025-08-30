package sign.interpretation;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.List;

public class SignTransferRelation implements TransferRelation {

  // This method is fine as is.
  @Override
  public SignValue evaluate(final int pValue) {
    if (pValue > 0) {
      return SignValue.PLUS;
    } else if (pValue < 0) {
      return SignValue.MINUS;
    } else {
      return SignValue.ZERO;
    }
  }

  // In SignTransferRelation.java
  @Override
  public SignValue evaluate(final Operation pOperation, final SignValue pValue) {
    Preconditions.checkState(pOperation == Operation.NEG);
    Preconditions.checkNotNull(pValue);

    switch (pValue) {
      case PLUS:
        return SignValue.MINUS;
      case MINUS:
        return SignValue.PLUS;
      case ZERO:
        return SignValue.ZERO;
      case ZERO_PLUS:
        return SignValue.ZERO_MINUS;
      case ZERO_MINUS:
        return SignValue.ZERO_PLUS;
      case PLUS_MINUS:
        return SignValue.PLUS_MINUS;
      case TOP:
        return SignValue.TOP;
      case UNINITIALIZED_VALUE:
        return SignValue.UNINITIALIZED_VALUE;

      case BOTTOM: // Fallthrough to default
      default:
        return SignValue.BOTTOM;
    }
  }



  @Override
  public SignValue evaluate(
          final Operation pOperation, final SignValue pLHS, final SignValue pRHS) {
    Preconditions.checkState(
            pOperation == Operation.ADD
                    || pOperation == Operation.SUB
                    || pOperation == Operation.MUL
                    || pOperation == Operation.DIV);
    Preconditions.checkNotNull(pLHS);
    Preconditions.checkNotNull(pRHS);

    // Priority 1: Unreachable code is always unreachable.
    if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) {
      return SignValue.BOTTOM;
    }

    // Add this new check for division by ZERO before the general UNINITIALIZED check.
    // Priority 2: Division by zero is a terminating event, regardless of the dividend.
    if (pOperation == Operation.DIV && pRHS == SignValue.ZERO) {
      return SignValue.BOTTOM;
    }

    // Priority 3: Special case for multiplication by zero (annihilation).
    if (pOperation == Operation.MUL && (pLHS == SignValue.ZERO || pRHS == SignValue.ZERO)) {
      return SignValue.ZERO;
    }

    // Priority 4: The general rule for non-integer arithmetic.
    if (pLHS == SignValue.UNINITIALIZED_VALUE || pRHS == SignValue.UNINITIALIZED_VALUE) {
      return SignValue.TOP;
    }

    // Priority 5: If all special cases are passed, proceed with standard arithmetic.
    switch (pOperation) {
      case ADD:
        return add(pLHS, pRHS);
      case SUB:
        return add(pLHS, evaluate(Operation.NEG, pRHS));
      case MUL:
        return multiply(pLHS, pRHS);
      case DIV:
        // By the time we get here, we know the divisor is not ZERO.
        // The 'divide' helper will handle complex cases like {0,-}.
        return divide(pLHS, pRHS);
      default:
        throw new IllegalStateException("Unsupported binary operation: " + pOperation);
    }
  }


  /**
   * NEW HELPER METHOD: A private helper to check for the PLUS sign,
   * since we cannot add it to the SignValue enum itself.
   */
  private static boolean isMaybePlus(final SignValue pValue) {
    return pValue != SignValue.BOTTOM && (pValue.ordinal() & SignValue.PLUS.ordinal()) != 0;
  }


  private List<SignValue> getBasicComponents(final SignValue pValue) {
    List<SignValue> components = new ArrayList<>();
    if (isMaybePlus(pValue)) { // This now works!
      components.add(SignValue.PLUS);
    }
    if (SignValue.isMaybeNegative(pValue)) {
      components.add(SignValue.MINUS);
    }
    if (SignValue.isMaybeZero(pValue)) {
      components.add(SignValue.ZERO);
    }
    return components;
  }


  // --- The rest of the helper methods are the same ---

  private SignValue add(final SignValue pLHS, final SignValue pRHS) {
    SignValue result = SignValue.BOTTOM;
    for (SignValue lhsComp : getBasicComponents(pLHS)) {
      for (SignValue rhsComp : getBasicComponents(pRHS)) {
        result = result.join(primitiveAdd(lhsComp, rhsComp));
      }
    }
    return result;
  }

  private SignValue multiply(final SignValue pLHS, final SignValue pRHS) {
    SignValue result = SignValue.BOTTOM;
    for (SignValue lhsComp : getBasicComponents(pLHS)) {
      for (SignValue rhsComp : getBasicComponents(pRHS)) {
        result = result.join(primitiveMultiply(lhsComp, rhsComp));
      }
    }
    return result;
  }

  /**
   * Performs division on SignValues. This method handles complex signs by breaking them
   * down and correctly managing division-by-zero paths.
   */
  private SignValue divide(final SignValue pLHS, final SignValue pRHS) {
    // The result starts at BOTTOM (the "nothing is possible yet" state).
    SignValue result = SignValue.BOTTOM;

    // Break down the left and right sides into their basic parts (e.g., ZERO_PLUS -> [ZERO, PLUS])
    for (SignValue lhsComp : getBasicComponents(pLHS)) {
      for (SignValue rhsComp : getBasicComponents(pRHS)) {

        // The key logic: Check for zero on a per-component basis.
        if (rhsComp == SignValue.ZERO) {
          // This specific combination (e.g., MINUS / ZERO) is a division by zero.
          // This path crashes and produces no value (BOTTOM). Joining with BOTTOM
          // doesn't change our result, so we can just skip to the next combination.
          continue;
        }

        // If the divisor component is valid (not ZERO), we perform the simple division
        // and join the outcome with our running result.
        result = result.join(primitiveDivide(lhsComp, rhsComp));
      }
    }
    return result;
  }


  private SignValue primitiveAdd(final SignValue lhs, final SignValue rhs) {
    if (lhs == SignValue.ZERO) return rhs;
    if (rhs == SignValue.ZERO) return lhs;
    if (lhs == rhs) return lhs;
    return SignValue.TOP;
  }

  private SignValue primitiveMultiply(final SignValue lhs, final SignValue rhs) {
    if (lhs == SignValue.ZERO || rhs == SignValue.ZERO) return SignValue.ZERO;
    if (rhs == SignValue.PLUS) return lhs;
    if (lhs == SignValue.PLUS) return rhs;
    return SignValue.PLUS;
  }

  /**
   * Performs division on primitive signs ONLY, assuming the divisor (rhs) is not ZERO.
   * This method contains the precise rules for integer division.
   */
  private SignValue primitiveDivide(final SignValue lhs, final SignValue rhs) {
    // Case 1: 0 / anything (non-zero) is always 0.
    if (lhs == SignValue.ZERO) {
      return SignValue.ZERO;
    }

    // Case 2: The signs of the operands are the same (e.g., MINUS / MINUS).
    // The result can be positive (e.g. -10/-2=5) or zero (e.g., -1/-2=0).
    // The combined result is {0, +}.
    if (lhs == rhs) {
      return SignValue.ZERO_PLUS;
    }

    // Case 3: The signs are different (e.g., MINUS / PLUS).
    // The result can be negative (e.g., 10/-2=-5) or zero (e.g., 1/-2=0).
    // The combined result is {0, -}.
    return SignValue.ZERO_MINUS;
  }

}