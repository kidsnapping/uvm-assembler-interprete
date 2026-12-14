package uvm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public final class Assembler {
    private static final int MIN_ARGS = 2;
    private static final int MAX_ARGS = 3;
    private static final int ARG_INPUT = 0;
    private static final int ARG_OUTPUT = 1;
    private static final int ARG_TEST = 2;
    private static final int EXIT_ERROR = 1;

    private static final String FLAG_TEST_LONG = "--test";
    private static final String FLAG_TEST_SHORT = "-t";
    private static final String FLAG_TEST_WORD = "test";
    private static final String FLAG_TRUE = "true";
    private static final String FLAG_FALSE = "false";

    public static void main(String[] args) {
        if (args.length < MIN_ARGS || args.length > MAX_ARGS) {
            printUsage();
            System.exit(EXIT_ERROR);
        }
        run(args);
    }

    private static void run(String[] args) {
        try {
            Path inputPath = Paths.get(args[ARG_INPUT]);
            Path outputPath = Paths.get(args[ARG_OUTPUT]);
            boolean testMode = parseTestMode(args);
            byte[] binary = assembleToFile(inputPath, outputPath, testMode);
            System.out.println("Output size: " + binary.length + " bytes");
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
            System.exit(EXIT_ERROR);
        }
    }

    public static List<Instruction> assembleToIr(Path inputPath)
            throws IOException {
        List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
        Parser parser = new Parser();
        return parser.parseLines(lines);
    }

    public static byte[] assembleToFile(
            Path inputPath,
            Path outputPath,
            boolean testMode) throws IOException {
        List<Instruction> program = assembleToIr(inputPath);
        Encoder encoder = new Encoder();
        byte[] binary = encoder.encodeProgram(program);
        writeBytes(outputPath, binary);
        if (testMode) {
            printTestBytes(program, encoder);
        }
        return binary;
    }

    private static void writeBytes(Path outputPath, byte[] binary)
            throws IOException {
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(outputPath, binary);
    }

    private static void printTestBytes(
            List<Instruction> program,
            Encoder encoder) {
        for (Instruction instruction : program) {
            byte[] encoded = encoder.encodeInstruction(instruction);
            System.out.println(encoder.formatBytes(encoded));
        }
    }

    private static boolean parseTestMode(String[] args) {
        if (args.length < MAX_ARGS) {
            return false;
        }
        String flag = args[ARG_TEST].trim().toLowerCase();
        if (isTrueFlag(flag)) {
            return true;
        }
        if (FLAG_FALSE.equals(flag)) {
            return false;
        }
        throw new IllegalArgumentException("Unknown test mode flag: " + flag);
    }

    private static boolean isTrueFlag(String flag) {
        return FLAG_TEST_LONG.equals(flag)
                || FLAG_TEST_SHORT.equals(flag)
                || FLAG_TEST_WORD.equals(flag)
                || FLAG_TRUE.equals(flag);
    }

    private static void printUsage() {
        System.err.println(
                "Usage: assembler <source.uvm> <output.bin> [--test]"
        );
    }
}