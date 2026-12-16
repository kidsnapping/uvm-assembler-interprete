package tests;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import uvm.Assembler;
import uvm.Encoder;
import uvm.Instruction;
import uvm.Interpreter;
import uvm.Parser;
import uvm.VirtualMachine;

public final class Stage4Test {
    private static final int ZERO = 0;
    private static final int DUMP_START = 0;
    private static final int DUMP_END = 7;

    private static final int EXP_ZERO = 0;
    private static final int EXP_ONE = 1;
    private static final int EXP_FOUR = 4;
    private static final int EXP_NINE = 9;
    private static final int EXP_TWELVE = 12;
    private static final int EXP_FIFTEEN = 15;
    private static final int EXP_HUNDRED = 100;
    private static final int EXP_TWENTY_FIVE = 25;

    private static final String SQRT_SRC = "tests/sqrt_test.uvm";
    private static final String SQRT_BIN = "out/sqrt_test.bin";
    private static final String SQRT_DUMP = "out/sqrt_test.dump.json";

    public static void main(String[] args) throws IOException {
        testSqrtProgram();
        testNegativeSqrtThrows();
        System.out.println("Stage 4 tests passed.");
    }

    private static void testSqrtProgram() throws IOException {
        Path binPath = Paths.get(SQRT_BIN);
        Path dumpPath = Paths.get(SQRT_DUMP);
        Assembler.assembleToFile(Paths.get(SQRT_SRC), binPath, false);
        VirtualMachine vm = Interpreter.executeFile(
                binPath,
                dumpPath,
                DUMP_START,
                DUMP_END
        );

        int[] expected = new int[] {
                EXP_ZERO, EXP_ONE, EXP_FOUR, EXP_NINE,
                EXP_TWELVE, EXP_FIFTEEN, EXP_HUNDRED, EXP_TWENTY_FIVE
        };
        for (int i = ZERO; i < expected.length; i++) {
            assertEquals(expected[i], vm.readDataCell(i), "mem[" + i + "]");
        }
        assertDumpContents(dumpPath);
    }

    private static void testNegativeSqrtThrows() {
        Parser parser = new Parser();
        List<Instruction> program = parser.parseLines(
                Arrays.asList("r1 = 0", "r2 = -9", "mem[r1] = sqrt(r2)")
        );
        Encoder encoder = new Encoder();
        VirtualMachine vm = new VirtualMachine(encoder.encodeProgram(program));
        boolean failed = false;
        try {
            vm.run();
        } catch (IllegalArgumentException ex) {
            failed = true;
        }
        if (!failed) {
            throw new AssertionError("Expected exception for negative sqrt");
        }
    }

    private static void assertDumpContents(Path dumpPath) throws IOException {
        String content = new String(
                Files.readAllBytes(dumpPath),
                StandardCharsets.UTF_8
        );
        assertContains(content, "\"0\": 0");
        assertContains(content, "\"2\": 4");
        assertContains(content, "\"5\": 15");
        assertContains(content, "\"6\": 100");
        assertContains(content, "\"7\": 25");
    }

    private static void assertContains(String text, String fragment) {
        if (!text.contains(fragment)) {
            throw new AssertionError("Missing fragment in dump: " + fragment);
        }
    }

    private static void assertEquals(
            Object expected,
            Object actual,
            String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(
                    label + ": expected " + expected + ", got " + actual
            );
        }
    }
}