package uvm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MemoryDump {
    private static final int ZERO = 0;
    private static final String INDENT = "  ";
    private static final String LINE_END = "\n";
    private static final String COMMA = ",";

    public void writeJson(
            VirtualMachine vm,
            Path outputPath,
            int startAddress,
            int endAddress) throws IOException {
        validateRange(vm, startAddress, endAddress);
        String json = formatJson(vm, startAddress, endAddress);
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(outputPath, json.getBytes(StandardCharsets.UTF_8));
    }

    public String formatJson(
            VirtualMachine vm,
            int startAddress,
            int endAddress) {
        validateRange(vm, startAddress, endAddress);
        StringBuilder builder = new StringBuilder();
        builder.append("{").append(LINE_END);
        for (int address = startAddress; address <= endAddress; address++) {
            builder.append(INDENT)
                    .append("\"")
                    .append(address)
                    .append("\": ")
                    .append(vm.readDataCell(address));
            if (address < endAddress) {
                builder.append(COMMA);
            }
            builder.append(LINE_END);
        }
        builder.append("}").append(LINE_END);
        return builder.toString();
    }

    private void validateRange(
            VirtualMachine vm,
            int startAddress,
            int endAddress) {
        if (startAddress < ZERO
                || endAddress < startAddress
                || endAddress >= vm.getDataMemorySize()) {
            throw new IllegalArgumentException(
                    "Invalid memory range: " + startAddress + "-" + endAddress
            );
        }
    }
}