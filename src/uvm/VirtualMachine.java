package uvm;

public final class VirtualMachine {
    private static final int ZERO = 0;
    private static final int REGISTER_COUNT = 8;
    private static final int DEFAULT_DATA_MEMORY_SIZE = 4096;

    private final byte[] codeMemory;
    private final int[] dataMemory;
    private final int[] registers;
    private final Decoder decoder;
    private final Alu alu;

    public VirtualMachine(byte[] codeMemory) {
        this(codeMemory, DEFAULT_DATA_MEMORY_SIZE);
    }

    public VirtualMachine(byte[] codeMemory, int dataMemorySize) {
        if (dataMemorySize <= ZERO) {
            throw new IllegalArgumentException(
                    "Invalid data memory size: " + dataMemorySize
            );
        }
        this.codeMemory = codeMemory.clone();
        this.dataMemory = new int[dataMemorySize];
        this.registers = new int[REGISTER_COUNT];
        this.decoder = new Decoder();
        this.alu = new Alu();
    }

    public void run() {
        int pc = ZERO;
        while (pc < codeMemory.length) {
            Instruction instruction = decoder.decodeAt(codeMemory, pc);
            execute(instruction);
            pc += instruction.getOpCode().getByteSize();
        }
    }

    public int readDataCell(int address) {
        checkDataAddress(address);
        return dataMemory[address];
    }

    public int getRegister(int index) {
        if (index < ZERO || index >= registers.length) {
            throw new IllegalArgumentException("Invalid register: " + index);
        }
        return registers[index];
    }

    public int getDataMemorySize() {
        return dataMemory.length;
    }

    private void execute(Instruction instruction) {
        switch (instruction.getOpCode()) {
            case LOAD_CONST:
                executeLoadConst(instruction);
                break;
            case READ_MEM:
                executeReadMem(instruction);
                break;
            case WRITE_MEM:
                executeWriteMem(instruction);
                break;
            case SQRT:
                executeSqrt(instruction);
                break;
            default:
                throw new IllegalArgumentException(
                        "Unsupported opcode: " + instruction.getOpCode()
                );
        }
    }

    private void executeLoadConst(Instruction instruction) {
        int regB = (int) instruction.getFieldB();
        registers[regB] = (int) instruction.getFieldC();
    }

    private void executeReadMem(Instruction instruction) {
        int regB = (int) instruction.getFieldB();
        int regC = (int) instruction.getFieldC();
        int offset = (int) instruction.getFieldD();
        int address = registers[regB] + offset;
        checkDataAddress(address);
        registers[regC] = dataMemory[address];
    }

    private void executeWriteMem(Instruction instruction) {
        int regB = (int) instruction.getFieldB();
        int regC = (int) instruction.getFieldC();
        int address = registers[regC];
        checkDataAddress(address);
        dataMemory[address] = registers[regB];
    }

    private void executeSqrt(Instruction instruction) {
        int regB = (int) instruction.getFieldB();
        int regC = (int) instruction.getFieldC();
        int address = registers[regB];
        checkDataAddress(address);
        dataMemory[address] = alu.sqrt(registers[regC]);
    }

    private void checkDataAddress(int address) {
        if (address < ZERO || address >= dataMemory.length) {
            throw new IllegalArgumentException(
                    "Data memory address out of bounds: " + address
            );
        }
    }
}