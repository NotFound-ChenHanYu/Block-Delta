package probe;

/** Ordinary record compiled with JDK 25; no preview features. */
public record Java25RecordProbe(String label, double probability) {
    public Java25RecordProbe {
        if (label == null || !Double.isFinite(probability)) {
            throw new IllegalArgumentException("Invalid input");
        }
    }

    public String describe(int kind) {
        return switch (kind) {
            case 0 -> label + ":" + probability;
            default -> "other";
        };
    }
}
