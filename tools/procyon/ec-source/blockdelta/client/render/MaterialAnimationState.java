// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import blockdelta.common.config.RenderQuality;

record MaterialAnimationState(float time, float energy, float scan, float sparkle, float discharge, float screenEnergy, float screenProgress, float screenIntensity, float energyWidth) {
    public MaterialAnimationState {
        final float[] array = { time, energy, scan, sparkle, discharge, screenEnergy, screenProgress, screenIntensity, energyWidth };
        for (int length = array.length, i = 0; i < length; ++i) {
            if (!Float.isFinite(array[i])) {
                throw new IllegalArgumentException("材质帧参数必须有限");
            }
        }
    }
    
    public float[] iLL1lli1L11l1iIILL11() {
        return this.iLIlillliIlIiLlIlLiI(3);
    }
    
    public float[] IlilI11ili1ILi11lILI() {
        return this.iLIlillliIlIiLlIlLiI(1);
    }
    
    private float[] iLIlillliIlIiLlIlLiI(final int n) {
        return new float[] { this.time, this.energy, this.scan, this.sparkle, this.discharge, this.screenEnergy, this.screenProgress, this.screenIntensity, this.energyWidth, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, n + RenderQuality.IL1Li1lLi1llIIlIiL1I().iIlLILllIlLIL1l1llI1() };
    }
}
