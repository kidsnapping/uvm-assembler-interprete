package tests;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import uvm.Assembler;
import uvm.Decoder;
import uvm.Encoder;
import uvm.Instruction;
import uvm.Interpreter;
import uvm.VirtualMachine;

public final class Stage3Test {
    private static final int ZERO = 0;
    private static final int DEST_OFFSET = 10;
    private static final int GAP_START = 5;
    private static final int GAP_END = 9;
    private static final int DUMP_START = 0;
    private static final int DUMP_END = 14;

    private static final int VAL_ZERO = 10;
    private static final int VAL_ONE = 20;
    private static final int VAL_TWO = 30;
    private static final int VAL_THREE = 40;
    private static final int VAL_FOUR = 50;

    private static final String SPEC_FILE = "tests/spec_test.uvm";
    private static final String COPY_SRC = "tests/copy_array.uvm";
    private static final String COPY_BIN = "out/copy_array.bin";
    private static final String COPY_DUMP = "out/copy_array.dump.json";

    public static void main(String[] args) throws IOException {
        testDecoderRoundTrip();
        testCopyArrayProgram();
        System.out.println("Stage 3 tests passed.");
    }

    private static void testDecoderRoundTrip() throws IOException {
        List<Instruction> expected = Assembler.assembleToIr(Paths.get(SPEC_FILE));
        Encoder encoder = new Encoder();
        Decoder decoder = new Decoder();
        byte[] binary = encoder.encodeProgram(expected);

        int offset = ZERO;
        for (int i = ZERO; i < expected.size(); i++) {
            Instruction decoded = decoder.decodeAt(binary, offset);
            assertEquals(
                    expected.get(i).formatFields(),
                    decoded.formatFields(),
                    "decoded instruction " + i
            );
            offset += decoded.getOpCode().getByteSize();
        }
        assertEquals(binary.length, offset, "consumed bytes");
    }

    private static void testCopyArrayProgram() throws IOException {
        Path binPath = Paths.get(COPY_BIN);
        Path dumpPath = Paths.get(COPY_DUMP);
        Assembler.assembleToFile(Paths.get(COPY_SRC), binPath, false);
        VirtualMachine vm = Interpreter.executeFile(
                binPath,
                dumpPath,
                DUMP_START,
                DUMP_END
        );

        int[] expected = new int[] {
                VAL_ZERO, VAL_ONE, VAL_TWO, VAL_THREE, VAL_FOUR
        };
        assertArrayMatches(vm, ZERO, expected, "source");
        assertArrayMatches(vm, DEST_OFFSET, expected, "destination");
        assertGapZeroed(vm);
        assertJsonDumpValid(dumpPath);
    }

    private static void assertArrayMatches(
            VirtualMachine vm,
            int baseAddress,
            int[] expected,
            String label) {
        for (int i = ZERO; i < expected.length; i++) {
            int actual = vm.readDataCell(baseAddress + i);
            assertEquals(expected[i], actual, label + "[" + i + "]");
        }
    }

    private static void assertGapZeroed(VirtualMachine vm) {
        for (int addr = GAP_START; addr <= GAP_END; addr++) {
            assertEquals(ZERO, vm.readDataCell(addr), "gap[" + addr + "]");
        }
    }

    private static void assertJsonDumpValid(Path dumpPath) throws IOException {
        String content = new String(
                Files.readAllBytes(dumpPath),
                StandardCharsets.UTF_8
        );
        assertContains(content, "\"0\": 10");
        assertContains(content, "\"4\": 50");
        assertContains(content, "\"10\": 10");
        assertContains(content, "\"14\": 50");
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