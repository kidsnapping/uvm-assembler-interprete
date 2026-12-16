package tests;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import uvm.Assembler;
import uvm.Interpreter;
import uvm.VirtualMachine;

public final class Stage5Test {
    private static final int ZERO = 0;
    private static final int ONE = 1;
    private static final int BASE_ZERO = 0;
    private static final int BASE_TEN = 10;

    private static final int[] EXPECTED_VEC1 = {
            0, 1, 2, 3, 4, 5, 6, 7, 8
    };
    private static final int[] EXPECTED_VEC2 = {
            10, 12, 15, 20, 25, 31, 50, 100, 256
    };
    private static final int[] EXPECTED_VEC3 = {
            1, 1, 2, 3, 4, 9, 10, 31, 32
    };

    private static final String SRC_VEC1 = "tests/task_vec1.uvm";
    private static final String BIN_VEC1 = "out/task_vec1.bin";
    private static final String DUMP_VEC1 = "out/task_vec1.dump.json";

    private static final String SRC_VEC2 = "tests/task_vec2.uvm";
    private static final String BIN_VEC2 = "out/task_vec2.bin";
    private static final String DUMP_VEC2 = "out/task_vec2.dump.json";

    private static final String SRC_VEC3 = "tests/task_vec3.uvm";
    private static final String BIN_VEC3 = "out/task_vec3.bin";
    private static final String DUMP_VEC3 = "out/task_vec3.dump.json";

    public static void main(String[] args) throws IOException {
        runVectorCase(SRC_VEC1, BIN_VEC1, DUMP_VEC1, BASE_ZERO, EXPECTED_VEC1);
        runVectorCase(SRC_VEC2, BIN_VEC2, DUMP_VEC2, BASE_ZERO, EXPECTED_VEC2);
        runVectorCase(SRC_VEC3, BIN_VEC3, DUMP_VEC3, BASE_TEN, EXPECTED_VEC3);
        System.out.println("Stage 5 tests passed.");
    }

    private static void runVectorCase(
            String sourceFile,
            String binFile,
            String dumpFile,
            int baseAddress,
            int[] expected) throws IOException {
        Path binPath = Paths.get(binFile);
        Path dumpPath = Paths.get(dumpFile);
        int endAddress = baseAddress + expected.length - ONE;
        Assembler.assembleToFile(Paths.get(sourceFile), binPath, false);
        VirtualMachine vm = Interpreter.executeFile(
                binPath,
                dumpPath,
                baseAddress,
                endAddress
        );
        for (int i = ZERO; i < expected.length; i++) {
            int address = baseAddress + i;
            assertEquals(
                    expected[i],
                    vm.readDataCell(address),
                    sourceFile + " mem[" + address + "]"
            );
        }
        assertDumpMatches(dumpPath, baseAddress, expected);
    }

    private static void assertDumpMatches(
            Path dumpPath,
            int baseAddress,
            int[] expected) throws IOException {
        String content = new String(
                Files.readAllBytes(dumpPath),
                StandardCharsets.UTF_8
        );
        for (int i = ZERO; i < expected.length; i++) {
            int address = baseAddress + i;
            String entry = "\"" + address + "\": " + expected[i];
            if (!content.contains(entry)) {
                throw new AssertionError(
                        "Missing entry in " + dumpPath + ": " + entry
                );
            }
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