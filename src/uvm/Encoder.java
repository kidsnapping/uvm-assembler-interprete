package uvm;

import java.io.ByteArrayOutputStream;
import java.util.List;

public final class Encoder {
    private static final int ZERO = 0;
    private static final int BITS_PER_BYTE = 8;
    private static final int SHIFT_FIELD_B = 7;
    private static final int SHIFT_FIELD_C = 10;
    private static final int SHIFT_FIELD_D = 13;

    private static final long MASK_OPCODE = 0x7FL;
    private static final long MASK_REGISTER = 0x7L;
    private static final long MASK_OFFSET = 0xFFL;
    private static final long MASK_CONST = 0xFFFFFFFFL;
    private static final long MASK_BYTE = 0xFFL;
    private static final int INT_BYTE_MASK = 0xFF;

    private static final String HEX_FORMAT = "0x%02X";
    private static final String BYTE_SEPARATOR = ", ";

    public byte[] encodeProgram(List<Instruction> instructions) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (Instruction instruction : instructions) {
            byte[] encoded = encodeInstruction(instruction);
            output.write(encoded, ZERO, encoded.length);
        }
        return output.toByteArray();
    }

    public byte[] encodeInstruction(Instruction instruction) {
        OpCode opCode = instruction.getOpCode();
        switch (opCode) {
            case LOAD_CONST:
                return encodeLoadConst(instruction);
            case READ_MEM:
                return encodeReadMem(instruction);
            case WRITE_MEM:
                return encodeTwoRegOp(instruction);
            case SQRT:
                return encodeTwoRegOp(instruction);
            default:
                throw new IllegalArgumentException("Unsupported opcode: " + opCode);
        }
    }

    public String formatBytes(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (int i = ZERO; i < bytes.length; i++) {
            if (i > ZERO) {
                builder.append(BYTE_SEPARATOR);
            }
            builder.append(String.format(HEX_FORMAT, bytes[i] & INT_BYTE_MASK));
        }
        return builder.toString();
    }

    private byte[] encodeLoadConst(Instruction instruction) {
        long bits = packOpcodeAndB(instruction)
                | ((instruction.getFieldC() & MASK_CONST) << SHIFT_FIELD_C);
        return toLittleEndian(bits, instruction.getOpCode().getByteSize());
    }

    private byte[] encodeReadMem(Instruction instruction) {
        long bits = packOpcodeAndB(instruction)
                | ((instruction.getFieldC() & MASK_REGISTER) << SHIFT_FIELD_C)
                | ((instruction.getFieldD() & MASK_OFFSET) << SHIFT_FIELD_D);
        return toLittleEndian(bits, instruction.getOpCode().getByteSize());
    }

    private byte[] encodeTwoRegOp(Instruction instruction) {
        long bits = packOpcodeAndB(instruction)
                | ((instruction.getFieldC() & MASK_REGISTER) << SHIFT_FIELD_C);
        return toLittleEndian(bits, instruction.getOpCode().getByteSize());
    }

    private long packOpcodeAndB(Instruction instruction) {
        long opCodeBits = instruction.getOpCode().getCode() & MASK_OPCODE;
        long regBBits = (instruction.getFieldB() & MASK_REGISTER) << SHIFT_FIELD_B;
        return opCodeBits | regBBits;
    }

    private byte[] toLittleEndian(long bits, int byteCount) {
        byte[] result = new byte[byteCount];
        for (int i = ZERO; i < byteCount; i++) {
            result[i] = (byte) ((bits >>> (i * BITS_PER_BYTE)) & MASK_BYTE);
        }
        return result;
    }
}