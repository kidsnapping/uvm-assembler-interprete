package uvm;

public enum OpCode {
    LOAD_CONST(OpCode.CODE_LOAD_CONST, OpCode.SIZE_LOAD_CONST),
    READ_MEM(OpCode.CODE_READ_MEM, OpCode.SIZE_READ_MEM),
    WRITE_MEM(OpCode.CODE_WRITE_MEM, OpCode.SIZE_WRITE_MEM),
    SQRT(OpCode.CODE_SQRT, OpCode.SIZE_SQRT);

    private static final int CODE_LOAD_CONST = 33;
    private static final int CODE_READ_MEM = 112;
    private static final int CODE_WRITE_MEM = 92;
    private static final int CODE_SQRT = 4;

    private static final int SIZE_LOAD_CONST = 6;
    private static final int SIZE_READ_MEM = 3;
    private static final int SIZE_WRITE_MEM = 2;
    private static final int SIZE_SQRT = 2;

    private final int code;
    private final int byteSize;

    OpCode(int code, int byteSize) {
        this.code = code;
        this.byteSize = byteSize;
    }

    public int getCode() {
        return code;
    }

    public int getByteSize() {
        return byteSize;
    }

    public static OpCode fromCode(int code) {
        for (OpCode opCode : values()) {
            if (opCode.code == code) {
                return opCode;
            }
        }
        throw new IllegalArgumentException("Unknown opcode: " + code);
    }
}