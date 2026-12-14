package tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import uvm.Assembler;
import uvm.Encoder;
import uvm.Instruction;

public final class Stage2Test {
    private static final int ZERO = 0;
    private static final int EXPECTED_TOTAL_BYTES = 13;

    private static final String SPEC_FILE = "tests/spec_test.uvm";
    private static final String OUTPUT_BIN = "out/stage2_spec.bin";

    public static void main(String[] args) throws IOException {
        testSpecByteFormatting();
        testBinaryFileOutput();
        System.out.println("Stage 2 tests passed.");
    }

    private static void testSpecByteFormatting() throws IOException {
        List<Instruction> program = Assembler.assembleToIr(Paths.get(SPEC_FILE));
        Encoder encoder = new Encoder();
        List<String> expected = Arrays.asList(
                "0xA1, 0xD4, 0x0D, 0x00, 0x00, 0x00",
                "0xF0, 0x1E, 0x05",
                "0x5C, 0x05",
                "0x84, 0x08"
        );
        assertEquals(expected.size(), program.size(), "instruction count");
        for (int i = ZERO; i < expected.size(); i++) {
            String actual = encoder.formatBytes(
                    encoder.encodeInstruction(program.get(i))
            );
            assertEquals(expected.get(i), actual, "bytes for instruction " + i);
        }
    }

    private static void testBinaryFileOutput() throws IOException {
        Path inputPath = Paths.get(SPEC_FILE);
        Path outputPath = Paths.get(OUTPUT_BIN);
        Assembler.assembleToFile(inputPath, outputPath, false);
        byte[] actual = Files.readAllBytes(outputPath);
        byte[] expected = expectedSpecBytes();
        assertEquals(EXPECTED_TOTAL_BYTES, actual.length, "binary size");
        assertBytesEqual(expected, actual);
    }

    private static byte[] expectedSpecBytes() {
        return new byte[] {
                (byte) 0xA1, (byte) 0xD4, (byte) 0x0D,
                (byte) 0x00, (byte) 0x00, (byte) 0x00,
                (byte) 0xF0, (byte) 0x1E, (byte) 0x05,
                (byte) 0x5C, (byte) 0x05,
                (byte) 0x84, (byte) 0x08
        };
    }

    private static void assertBytesEqual(byte[] expected, byte[] actual) {
        assertEquals(expected.length, actual.length, "byte array length");
        for (int i = ZERO; i < expected.length; i++) {
            if (expected[i] != actual[i]) {
                throw new AssertionError(
                        "Byte mismatch at index " + i
                                + ": expected " + expected[i]
                                + ", got " + actual[i]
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