package io.github.axyom.trackheight;

/** How far a wheel event changes a height, in Bitwig's units (pixels at 100% scaling). No Bitwig classes here. */
final class HeightSteps {
    /** One click: the step of Bitwig's own track height commands. */
    static final int CLICK = 20;
    /** One pixel of smooth scrolling. */
    static final double PIXEL = 0.25;

    private static double rest; // the part of a unit smooth scrolling hasn't used yet

    private HeightSteps() {
    }

    /** Clicks, positive downwards, to a height change. */
    static long clicks(int down) {
        rest = 0;
        return -(long) down * CLICK;
    }

    /** Pixels, positive downwards, to a height change in whole units; the rest waits for the next event. */
    static long pixels(int down) {
        double change = -down * PIXEL;
        if (change * rest < 0) rest = 0; // the direction turned
        rest += change;
        long whole = (long) rest;
        rest -= whole;
        return whole;
    }
}
