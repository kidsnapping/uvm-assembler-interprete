package uvm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class Interpreter {
    private static final int MIN_ARGS = 3;
    private static final int MAX_ARGS = 4;
    private static final int ARG_BINARY = 0;
    private static final int ARG_DUMP = 1;
    private static final int ARG_RANGE_START = 2;
    private static final int ARG_RANGE_END = 3;
    private static final int RANGE_PARTS = 2;
    private static final int INDEX_START = 0;
    private static final int INDEX_END = 1;
    private static final int EXIT_ERROR = 1;

    private static final String RANGE_SEPARATOR_REGEX = "[-:]";

    public static void main(String[] args) {
        if (args.length < MIN_ARGS || args.length > MAX_ARGS) {
            printUsage();
            System.exit(EXIT_ERROR);
        }
        run(args);
    }

    private static void run(String[] args) {
        try {
            Path binaryPath = Paths.get(args[ARG_BINARY]);
            Path dumpPath = Paths.get(args[ARG_DUMP]);
            int[] range = parseRange(args);
            executeFile(
                    binaryPath,
                    dumpPath,
                    range[INDEX_START],
                    range[INDEX_END]
            );
            System.out.println("Memory dump saved to " + dumpPath);
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
            System.exit(EXIT_ERROR);
        }
    }

    public static VirtualMachine executeFile(
            Path binaryPath,
            Path dumpPath,
            int startAddress,
            int endAddress) throws IOException {
        byte[] codeMemory = Files.readAllBytes(binaryPath);
        VirtualMachine vm = new VirtualMachine(codeMemory);
        vm.run();
        MemoryDump memoryDump = new MemoryDump();
        memoryDump.writeJson(vm, dumpPath, startAddress, endAddress);
        return vm;
    }

    private static int[] parseRange(String[] args) {
        if (args.length == MAX_ARGS) {
            int start = Integer.parseInt(args[ARG_RANGE_START]);
            int end = Integer.parseInt(args[ARG_RANGE_END]);
            return new int[] {start, end};
        }
        return parseSingleRangeArg(args[ARG_RANGE_START]);
    }

    private static int[] parseSingleRangeArg(String rawRange) {
        String[] parts = rawRange.trim().split(RANGE_SEPARATOR_REGEX);
        if (parts.length != RANGE_PARTS) {
            throw new IllegalArgumentException(
                    "Invalid range format (expected start-end): " + rawRange
            );
        }
        int start = Integer.parseInt(parts[INDEX_START].trim());
        int end = Integer.parseInt(parts[INDEX_END].trim());
        return new int[] {start, end};
    }

    private static void printUsage() {
        System.err.println(
                "Usage: interpreter <program.bin> <dump.json> <start-end>"
        );
    }
}