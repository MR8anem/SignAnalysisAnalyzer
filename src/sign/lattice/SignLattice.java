package sign.lattice;

import sign.interpretation.SignValue;

/** A lattice for {@link SignValue}. */
public class SignLattice implements Lattice<SignValue> {

  /** {@inheritDoc} */
  @Override
  public SignValue top() {
    // The top element of our sign lattice is simply the TOP constant from the enum.
    return SignValue.TOP;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue bottom() {
    // The bottom element of our sign lattice is the BOTTOM constant from the enum.
    return SignValue.BOTTOM;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue join(final SignValue pFirst, final SignValue pSecond) {
    // We delegate the join operation to the method that already exists
    // in the SignValue enum itself.
    return pFirst.join(pSecond);
  }

  /** {@inheritDoc} */
  @Override
  public boolean isLessOrEqual(final SignValue pFirst, final SignValue pSecond) {
    // We delegate the comparison to the method that already exists
    // in the SignValue enum itself.
    return pFirst.isLessOrEqual(pSecond);
  }
}