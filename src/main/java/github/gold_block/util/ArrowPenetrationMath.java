package github.gold_block.util;

public final class ArrowPenetrationMath {
    private ArrowPenetrationMath() {
    }

    public static float restore(float before, float after, double fraction) {
        if (!Float.isFinite(before) || !Float.isFinite(after) || !Double.isFinite(fraction)
                || before <= 0.0F || after < 0.0F || after >= before) {
            return after;
        }
        double ratio = Math.max(0.0D, Math.min(1.0D, fraction));
        double result = after + ((double) before - after) * ratio;
        return Double.isFinite(result) && result <= Float.MAX_VALUE ? (float) result : after;
    }
}
