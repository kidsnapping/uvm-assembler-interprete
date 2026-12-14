package uvm;

public final class Decoder {
    private static final int ZERO = 0;
    private static final long ZERO_LONG = 0L;
    private static final int BITS_PER_BYTE = 8;
    private static final int SHIFT_FIELD_B = 7;
    private static final int SHIFT_FIELD_C = 10;
    private static final int SHIFT_FIELD_D = 13;

    private static final int MASK_OPCODE_INT = 0x7F;
    private static final long MASK_BYTE_LONG = 0xFFL;
    private static final long MASK_REGISTER = 0x7L;
    private static final long MASK_OFFSET = 0xFFL;
    private static final long MASK_CONST = 0xFFFFFFFFL;

    public Instruction decodeAt(byte[] codeMemory, int offset) {
        if (offset < ZERO || offset >= codeMemory.length) {
            throw new IllegalArgumentException(
                    "Instruction pointer out of bounds: " + offset
            );
        }
        int opCodeValue = codeMemory[offset] & MASK_OPCODE_INT;
        OpCode opCode = OpCode.fromCode(opCodeValue);
        int size = opCode.getByteSize();
        if (offset + size > codeMemory.length) {
            throw new IllegalArgumentException(
                    "Truncated instruction at offset " + offset
            );
        }
        long bits = readLittleEndian(codeMemory, offset, size);
        return decodeByOpCode(opCode, bits);
    }

    private Instruction decodeByOpCode(OpCode opCode, long bits) {
        long fieldB = extractBits(bits, SHIFT_FIELD_B, MASK_REGISTER);
        switch (opCode) {
            case LOAD_CONST:
                long fieldCConst = extractBits(bits, SHIFT_FIELD_C, MASK_CONST);
                return new Instruction(opCode, fieldB, fieldCConst);
            case READ_MEM:
                long fieldCRead = extractBits(bits, SHIFT_FIELD_C, MASK_REGISTER);
                long fieldD = extractBits(bits, SHIFT_FIELD_D, MASK_OFFSET);
                return new Instruction(opCode, fieldB, fieldCRead, fieldD);
            case WRITE_MEM:
            case SQRT:
                long fieldCReg = extractBits(bits, SHIFT_FIELD_C, MASK_REGISTER);
                return new Instruction(opCode, fieldB, fieldCReg);
            default:
                throw new IllegalArgumentException("Unsupported opcode: " + opCode);
        }
    }

    private long readLittleEndian(byte[] codeMemory, int offset, int size) {
        long bits = ZERO_LONG;
        for (int i = ZERO; i < size; i++) {
            long unsignedByte = codeMemory[offset + i] & MASK_BYTE_LONG;
            bits |= unsignedByte << (i * BITS_PER_BYTE);
        }
        return bits;
    }

    private long extractBits(long bits, int shift, long mask) {
        return (bits >>> shift) & mask;
    }
}
