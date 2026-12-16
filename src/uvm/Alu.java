package uvm;

public final class Alu {
    private static final int ZERO = 0;

    public int sqrt(int operand) {
        if (operand < ZERO) {
            throw new IllegalArgumentException(
                    "Square root of negative number: " + operand
            );
        }
        return (int) Math.sqrt(operand);
    }
}