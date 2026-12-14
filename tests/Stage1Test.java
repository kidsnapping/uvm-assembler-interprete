package tests;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import uvm.Assembler;
import uvm.Instruction;
import uvm.Parser;

public final class Stage1Test {
    private static final int ZERO = 0;
    private static final int EXPECTED_SPEC_COUNT = 4;

    private static final String SPEC_FILE = "tests/spec_test.uvm";

    public static void main(String[] args) throws IOException {
        testSpecificationProgram();
        testReadWithoutOffset();
        testInvalidRegisterThrows();
        System.out.println("Stage 1 tests passed.");
    }

    private static void testSpecificationProgram() throws IOException {
        Path path = Paths.get(SPEC_FILE);
        List<Instruction> program = Assembler.assembleToIr(path);
        assertEquals(EXPECTED_SPEC_COUNT, program.size(), "instruction count");

        List<String> expected = Arrays.asList(
                "(A=33, B=1, C=885)",
                "(A=112, B=5, C=7, D=40)",
                "(A=92, B=2, C=1)",
                "(A=4, B=1, C=2)"
        );
        for (int i = ZERO; i < expected.size(); i++) {
            String actual = program.get(i).formatFields();
            assertEquals(expected.get(i), actual, "instruction " + i);
        }
    }

    private static void testReadWithoutOffset() {
        Parser parser = new Parser();
        List<Instruction> program = parser.parseLines(
                Collections.singletonList("r3 = mem[r2]")
        );
        assertEquals(
                "(A=112, B=2, C=3, D=0)",
                program.get(ZERO).formatFields(),
                "zero offset read"
        );
    }

    private static void testInvalidRegisterThrows() {
        Parser parser = new Parser();
        boolean failed = false;
        try {
            parser.parseLines(Collections.singletonList("r8 = 10"));
        } catch (IllegalArgumentException ex) {
            failed = true;
        }
        if (!failed) {
            throw new AssertionError("Expected exception for register r8");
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