package tests;

import java.io.IOException;

public final class AllTests {
    private static final int ZERO = 0;

    public static void main(String[] args) throws IOException {
        String[] emptyArgs = new String[ZERO];
        Stage1Test.main(emptyArgs);
        Stage2Test.main(emptyArgs);
        Stage3Test.main(emptyArgs);
        Stage4Test.main(emptyArgs);
        Stage5Test.main(emptyArgs);
        System.out.println("All stage tests passed.");
    }
}