package net.blacksmithzstudios.wasteland.client;

final class FrameTimer {

    private static final float LONGEST_FRAME = 0.1F;

    private long last = System.nanoTime();

    float seconds() {
        long now = System.nanoTime();
        float elapsed = (now - last) / 1.0E9F;
        last = now;
        return Math.min(elapsed, LONGEST_FRAME);
    }
}
