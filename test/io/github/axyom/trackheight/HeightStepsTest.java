package io.github.axyom.trackheight;

/** Checks the step sizes; run by tools/build.sh. */
public final class HeightStepsTest {
    public static void main(String[] args) {
        same(20, HeightSteps.clicks(-1), "one click up is taller");
        same(-40, HeightSteps.clicks(2), "two clicks down is shorter");
        long sum = 0;
        for (int i = 0; i < 16; i++) sum += HeightSteps.pixels(-1);
        same(4, sum, "small smooth steps add up");
        HeightSteps.clicks(0);
        HeightSteps.pixels(-3);
        sum = 0;
        for (int i = 0; i < 4; i++) sum += HeightSteps.pixels(1);
        same(-1, sum, "turning round drops the leftover");
        System.out.println("TEST_OK");
    }

    private static void same(long expected, long actual, String what) {
        if (expected != actual) throw new AssertionError(what + ": expected " + expected + ", got " + actual);
    }
}
