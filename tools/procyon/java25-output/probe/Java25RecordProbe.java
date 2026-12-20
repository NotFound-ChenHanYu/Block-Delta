// 
// Decompiled by Procyon v0.6.0
// 

package probe;

record Java25RecordProbe(String label, double probability) {
    public Java25RecordProbe {
        if (label == null || !Double.isFinite(probability)) {
            throw new IllegalArgumentException("Invalid input");
        }
    }
    
    public String describe(final int kind) {
        return switch (kind) {
            case 0 -> this.label + ":" + this.probability;
            default -> "other";
        };
    }
}
