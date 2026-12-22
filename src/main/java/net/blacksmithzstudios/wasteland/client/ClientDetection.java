package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.net.DetectionTracker;

public final class ClientDetection {

    private static int state = DetectionTracker.UNKNOWN;
    private static float closeness;

    private ClientDetection() {
    }

    public static void set(int newState, int newCloseness) {
        state = newState;
        closeness = Math.max(0.0F, Math.min(1.0F, newCloseness / 100.0F));
    }

    public static void reset() {
        set(DetectionTracker.UNKNOWN, 0);
    }

    public static int state() {
        return state;
    }

    public static float closeness() {
        return closeness;
    }
}
