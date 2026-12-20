package jp.convly.earphonemuse;

/**
 * 自動タップの有効窓。イヤホン長押し直後の数秒だけ有効にし、
 * 通常のMuse利用中に勝手に通話を始めないようにする。
 */
public final class RelayState {
    private static volatile long armedUntilMs;
    private static volatile boolean lockAfterCall;

    private RelayState() {
    }

    public static void arm(long nowMs, long windowMs) {
        arm(nowMs, windowMs, false);
    }

    public static void arm(long nowMs, long windowMs, boolean lockAfter) {
        armedUntilMs = nowMs + windowMs;
        lockAfterCall = lockAfter;
    }

    public static boolean lockAfterCall() {
        return lockAfterCall;
    }

    public static boolean isArmed(long nowMs) {
        return nowMs <= armedUntilMs;
    }

    public static void disarm() {
        armedUntilMs = 0;
    }
}
