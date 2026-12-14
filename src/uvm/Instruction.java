package uvm;

public final class Instruction {
    private static final long UNUSED_FIELD = 0L;

    private final OpCode opCode;
    private final long fieldB;
    private final long fieldC;
    private final long fieldD;
    private final boolean hasFieldD;

    public Instruction(OpCode opCode, long fieldB, long fieldC) {
        this.opCode = opCode;
        this.fieldB = fieldB;
        this.fieldC = fieldC;
        this.fieldD = UNUSED_FIELD;
        this.hasFieldD = false;
    }

    public Instruction(OpCode opCode, long fieldB, long fieldC, long fieldD) {
        this.opCode = opCode;
        this.fieldB = fieldB;
        this.fieldC = fieldC;
        this.fieldD = fieldD;
        this.hasFieldD = true;
    }

    public OpCode getOpCode() {
        return opCode;
    }

    public long getFieldB() {
        return fieldB;
    }

    public long getFieldC() {
        return fieldC;
    }

    public long getFieldD() {
        return fieldD;
    }

    public boolean hasFieldD() {
        return hasFieldD;
    }

    public String formatFields() {
        if (hasFieldD) {
            return String.format(
                    "(A=%d, B=%d, C=%d, D=%d)",
                    opCode.getCode(),
                    fieldB,
                    fieldC,
                    fieldD
            );
        }
        return String.format(
                "(A=%d, B=%d, C=%d)",
                opCode.getCode(),
                fieldB,
                fieldC
        );
    }
}