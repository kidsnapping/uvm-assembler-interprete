package uvm;

import java.util.Arrays;

public final class Main {
    private static final int ZERO = 0;
    private static final int ONE = 1;
    private static final int EXIT_ERROR = 1;

    private static final String CMD_ASSEMBLE = "assemble";
    private static final String CMD_INTERPRET = "interpret";

    public static void main(String[] args) {
        if (args.length == ZERO) {
            printUsage();
            System.exit(EXIT_ERROR);
        }
        String command = args[ZERO];
        if (CMD_ASSEMBLE.equals(command)) {
            Assembler.main(sliceArgs(args));
            return;
        }
        if (CMD_INTERPRET.equals(command)) {
            Interpreter.main(sliceArgs(args));
            return;
        }
        Assembler.main(args);
    }

    private static String[] sliceArgs(String[] args) {
        return Arrays.copyOfRange(args, ONE, args.length);
    }

    private static void printUsage() {
        System.err.println("Usage:");
        System.err.println("  run assemble <source.uvm> <output.bin> [--test]");
        System.err.println(
                "  run interpret <program.bin> <dump.json> <start-end>"
        );
    }
}