package uvm;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Parser {
    private static final int ZERO = 0;
    private static final int NOT_FOUND = -1;
    private static final int FIRST_LINE = 1;

    private static final int GROUP_ONE = 1;
    private static final int GROUP_TWO = 2;
    private static final int GROUP_THREE = 3;

    private static final long MIN_REGISTER = 0L;
    private static final long MAX_REGISTER = 7L;
    private static final long MIN_OFFSET = 0L;
    private static final long MAX_OFFSET = 255L;
    private static final long MIN_CONST = Integer.MIN_VALUE;
    private static final long MAX_CONST = 0xFFFFFFFFL;

    private static final String COMMENT_MARK = "#";

    private static final Pattern LOAD_CONST_PATTERN = Pattern.compile(
            "^r(\\d+)\\s*=\\s*(-?\\d+)$"
    );
    private static final Pattern READ_MEM_OFFSET_PATTERN = Pattern.compile(
            "^r(\\d+)\\s*=\\s*mem\\[r(\\d+)\\s*\\+\\s*(\\d+)\\]$"
    );
    private static final Pattern READ_MEM_BASE_PATTERN = Pattern.compile(
            "^r(\\d+)\\s*=\\s*mem\\[r(\\d+)\\]$"
    );
    private static final Pattern WRITE_MEM_PATTERN = Pattern.compile(
            "^mem\\[r(\\d+)\\]\\s*=\\s*r(\\d+)$"
    );
    private static final Pattern SQRT_PATTERN = Pattern.compile(
            "^mem\\[r(\\d+)\\]\\s*=\\s*sqrt\\(r(\\d+)\\)$"
    );

    public List<Instruction> parseLines(List<String> lines) {
        List<Instruction> instructions = new ArrayList<>();
        int lineNumber = FIRST_LINE;
        for (String rawLine : lines) {
            String line = stripComment(rawLine);
            if (!line.isEmpty()) {
                instructions.add(parseLine(line, lineNumber));
            }
            lineNumber++;
        }
        return instructions;
    }

    private String stripComment(String line) {
        int commentIndex = line.indexOf(COMMENT_MARK);
        String clean = commentIndex == NOT_FOUND
                ? line
                : line.substring(ZERO, commentIndex);
        return clean.trim();
    }

    private Instruction parseLine(String line, int lineNumber) {
        Matcher loadMatcher = LOAD_CONST_PATTERN.matcher(line);
        if (loadMatcher.matches()) {
            return buildLoadConst(loadMatcher, lineNumber);
        }
        Matcher readOffsetMatcher = READ_MEM_OFFSET_PATTERN.matcher(line);
        if (readOffsetMatcher.matches()) {
            return buildReadMemOffset(readOffsetMatcher, lineNumber);
        }
        Matcher readBaseMatcher = READ_MEM_BASE_PATTERN.matcher(line);
        if (readBaseMatcher.matches()) {
            return buildReadMemBase(readBaseMatcher, lineNumber);
        }
        return parseMemoryStoreOrAlu(line, lineNumber);
    }

    private Instruction parseMemoryStoreOrAlu(String line, int lineNumber) {
        Matcher writeMatcher = WRITE_MEM_PATTERN.matcher(line);
        if (writeMatcher.matches()) {
            return buildWriteMem(writeMatcher, lineNumber);
        }
        Matcher sqrtMatcher = SQRT_PATTERN.matcher(line);
        if (sqrtMatcher.matches()) {
            return buildSqrt(sqrtMatcher, lineNumber);
        }
        throw new IllegalArgumentException(
                "Syntax error at line " + lineNumber + ": " + line
        );
    }

    private Instruction buildLoadConst(Matcher matcher, int lineNumber) {
        long regB = parseRegister(matcher.group(GROUP_ONE), lineNumber);
        long valueC = parseConstant(matcher.group(GROUP_TWO), lineNumber);
        return new Instruction(OpCode.LOAD_CONST, regB, valueC);
    }

    private Instruction buildReadMemOffset(Matcher matcher, int lineNumber) {
        long regC = parseRegister(matcher.group(GROUP_ONE), lineNumber);
        long regB = parseRegister(matcher.group(GROUP_TWO), lineNumber);
        long offsetD = parseOffset(matcher.group(GROUP_THREE), lineNumber);
        return new Instruction(OpCode.READ_MEM, regB, regC, offsetD);
    }

    private Instruction buildReadMemBase(Matcher matcher, int lineNumber) {
        long regC = parseRegister(matcher.group(GROUP_ONE), lineNumber);
        long regB = parseRegister(matcher.group(GROUP_TWO), lineNumber);
        return new Instruction(OpCode.READ_MEM, regB, regC, ZERO);
    }

    private Instruction buildWriteMem(Matcher matcher, int lineNumber) {
        long regC = parseRegister(matcher.group(GROUP_ONE), lineNumber);
        long regB = parseRegister(matcher.group(GROUP_TWO), lineNumber);
        return new Instruction(OpCode.WRITE_MEM, regB, regC);
    }

    private Instruction buildSqrt(Matcher matcher, int lineNumber) {
        long regB = parseRegister(matcher.group(GROUP_ONE), lineNumber);
        long regC = parseRegister(matcher.group(GROUP_TWO), lineNumber);
        return new Instruction(OpCode.SQRT, regB, regC);
    }

    private long parseRegister(String token, int lineNumber) {
        long value = Long.parseLong(token);
        if (value < MIN_REGISTER || value > MAX_REGISTER) {
            throw new IllegalArgumentException(
                    "Register out of range at line " + lineNumber + ": r" + value
            );
        }
        return value;
    }

    private long parseOffset(String token, int lineNumber) {
        long value = Long.parseLong(token);
        if (value < MIN_OFFSET || value > MAX_OFFSET) {
            throw new IllegalArgumentException(
                    "Offset out of range at line " + lineNumber + ": " + value
            );
        }
        return value;
    }

    private long parseConstant(String token, int lineNumber) {
        long value = Long.parseLong(token);
        if (value < MIN_CONST || value > MAX_CONST) {
            throw new IllegalArgumentException(
                    "Constant out of range at line " + lineNumber + ": " + value
            );
        }
        return value;
    }
}