// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.animation;

import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import java.util.Iterator;
import blockdelta.internal.LimbBoneSwitchTable;
import java.util.EnumMap;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix4fc;
import org.joml.Matrix4f;
import java.util.Map;

public final class PlayerPose
{
    private final lLlLlLilii1ll1ILIiil IiI1i1L1lILil1L1i1Li;
    private final Map<IIiIl1ii1lLi1llI1Lil, lLlLlLilii1ll1ILIiil> transformComponentsByLimbBone;
    private final Matrix4f IlLLI1Li1lliLIILLlll;
    private final lLlLlLilii1ll1ILIiil iliiliIiliL111l1l1Li;
    private final String iiIl1IIl11Ll1ilL1LL1;
    private final double IiiiliLlIi1LlIi1LLi1;
    private final lLlLlLilii1ll1ILIiil ILiilLI1iL1LLlll1LIl;
    private final ilil1lLlL1111lL1iL1l poseTransition;
    private final lLlLlLilii1ll1ILIiil lI1IIL1IiiilillLiiiL;
    private final Matrix4f ILliLiLiiIlliLiiIII1;
    private final String iiiI1l11iLI1l1i1iIII;
    private final String iII11L111I111I11LIIi;
    private final lLlLlLilii1ll1ILIiil iIliLLll1iLL11LLLLIl;
    private final lLlLlLilii1ll1ILIiil ILilliiLIiLLL11Ii1II;
    private final lLlLlLilii1ll1ILIiil iL1i1iILllili1IL1IlL;
    
    public lLlLlLilii1ll1ILIiil IlILlIlLl111lIIIIl1I() {
        return this.iIliLLll1iLL11LLLLIl;
    }
    
    public ilil1lLlL1111lL1iL1l poseTransition() {
        return this.poseTransition;
    }
    
    public lLlLlLilii1ll1ILIiil i1IiiliI1iL1LiLLlllI() {
        return this.iL1i1iILllili1IL1IlL;
    }
    
    public String l1l11llLiIL1L1LLlIlL() {
        return this.iiIl1IIl11Ll1ilL1LL1;
    }
    
    public lLlLlLilii1ll1ILIiil illLiLIlLlLLLi1liIIL() {
        return this.iliiliIiliL111l1l1Li;
    }
    
    public Map<IIiIl1ii1lLi1llI1Lil, lLlLlLilii1ll1ILIiil> transformComponentsByLimbBone() {
        return this.transformComponentsByLimbBone;
    }
    
    public lLlLlLilii1ll1ILIiil I1lLiLI1l1LiiiilIiiI() {
        return this.IiI1i1L1lILil1L1i1Li;
    }
    
    public Matrix4f iL111ilLiLLiIli1L1li() {
        return new Matrix4f((Matrix4fc)this.IlLLI1Li1lliLIILLlll);
    }
    
    public String IiLliILiil1LiLLiLl1L() {
        return this.iiiI1l11iLI1l1i1iIII;
    }
    
    public lLlLlLilii1ll1ILIiil Il1ILLi1LLLlLll11iLl() {
        return this.lI1IIL1IiiilillLiiiL;
    }
    
    public lLlLlLilii1ll1ILIiil lli1lLlIiilLIil1iLii(final IIiIl1ii1lLi1llI1Lil iiIl1ii1lLi1llI1Lil) {
        return this.transformComponentsByLimbBone.get(iiIl1ii1lLi1llI1Lil);
    }
    
    public Matrix4f I1LLliIIILi111L1iLI1() {
        return new Matrix4f((Matrix4fc)this.ILliLiLiiIlliLiiIII1);
    }
    
    private static lLlLlLilii1ll1ILIiil ILIlL1LILiIilil1LlLL(final lLlLlLilii1ll1ILIiil lLlLlLilii1ll1ILIiil) {
        final Vector3f translation = lLlLlLilii1ll1ILIiil.translation();
        translation.x = -translation.x;
        final Quaternionf rotation = lLlLlLilii1ll1ILIiil.rotation();
        rotation.y = -rotation.y;
        rotation.z = -rotation.z;
        return new lLlLlLilii1ll1ILIiil(translation, rotation, lLlLlLilii1ll1ILIiil.scale());
    }
    
    public String lIIIl1iIiL1iLlIiIliL() {
        return this.iII11L111I111I11LIIi;
    }
    
    public PlayerPose l1lIilll1iIlLL1l1li1() {
        final EnumMap enumMap = new EnumMap((Class<K>)IIiIl1ii1lLi1llI1Lil.class);
        for (final Map.Entry entry : this.transformComponentsByLimbBone.entrySet()) {
            enumMap.put(switch (LimbBoneSwitchTable.lIiiIlllIIiIIl1IiLii[((IIiIl1ii1lLi1llI1Lil)entry.getKey()).ordinal()]) {
                default -> throw new IncompatibleClassChangeError();
                case 1 -> IIiIl1ii1lLi1llI1Lil.LEFT_UPPER_ARM;
                case 2 -> IIiIl1ii1lLi1llI1Lil.LEFT_FOREARM;
                case 3 -> IIiIl1ii1lLi1llI1Lil.RIGHT_UPPER_ARM;
                case 4 -> IIiIl1ii1lLi1llI1Lil.RIGHT_FOREARM;
                case 5 -> IIiIl1ii1lLi1llI1Lil.LEFT_THIGH;
                case 6 -> IIiIl1ii1lLi1llI1Lil.LEFT_SHIN;
                case 7 -> IIiIl1ii1lLi1llI1Lil.RIGHT_THIGH;
                case 8 -> IIiIl1ii1lLi1llI1Lil.RIGHT_SHIN;
            }, ILIlL1LILiIilil1LlLL((lLlLlLilii1ll1ILIiil)entry.getValue()));
        }
        return new PlayerPose(ILIlL1LILiIilil1LlLL(this.iL1i1iILllili1IL1IlL), ILIlL1LILiIilil1LlLL(this.lI1IIL1IiiilillLiiiL), ILIlL1LILiIilil1LlLL(this.ILilliiLIiLLL11Ii1II), ILIlL1LILiIilil1LlLL(this.iliiliIiliL111l1l1Li), ILIlL1LILiIilil1LlLL(this.ILiilLI1iL1LLlll1LIl), ILIlL1LILiIilil1LlLL(this.iIliLLll1iLL11LLLLIl), ILIlL1LILiIilil1LlLL(this.IiI1i1L1lILil1L1i1Li), enumMap, new Matrix4f().scaling(-1.0f, 1.0f, 1.0f).mul((Matrix4fc)this.IlLLI1Li1lliLIILLlll), this.iiiI1l11iLI1l1i1iIII, this.iII11L111I111I11LIIi, this.iiIl1IIl11Ll1ilL1LL1, this.IiiiliLlIi1LlIi1LLi1, new Matrix4f().scaling(-1.0f, 1.0f, 1.0f).mul((Matrix4fc)this.ILliLiLiiIlliLiiIII1), (this.poseTransition == null) ? null : new ilil1lLlL1111lL1iL1l(this.poseTransition.from.l1lIilll1iIlLL1l1li1(), this.poseTransition.progress, (this.poseTransition.snapshot == null) ? null : this.poseTransition.snapshot.copy()));
    }
    
    public double II11LI1ILllIlIiLllii() {
        return this.IiiiliLlIi1LlIi1LLi1;
    }
    
    public lLlLlLilii1ll1ILIiil illIlL1liiIIi1lLiILI() {
        return this.ILilliiLIiLLL11Ii1II;
    }
    
    public lLlLlLilii1ll1ILIiil iILliiLLl1lILIL11llI() {
        return this.ILiilLI1iL1LLlll1LIl;
    }
    
    public PlayerPose iiIIli1lilliiLliILiL(final PlayerPose playerPose, final float n, final PropPoseSampler.Il1ILii1LlilIiL1iil1 il1ILii1LlilIiL1iil1) {
        return new PlayerPose(this.iL1i1iILllili1IL1IlL, this.lI1IIL1IiiilillLiiiL, this.ILilliiLIiLLL11Ii1II, this.ILiilLI1iL1LLlll1LIl, this.iliiliIiliL111l1l1Li, this.IiI1i1L1lILil1L1i1Li, this.iIliLLll1iLL11LLLLIl, this.transformComponentsByLimbBone, this.IlLLI1Li1lliLIILLlll, this.iiiI1l11iLI1l1i1iIII, this.iII11L111I111I11LIIi, this.iiIl1IIl11Ll1ilL1LL1, this.IiiiliLlIi1LlIi1LLi1, this.ILliLiLiiIlliLiiIII1, new ilil1lLlL1111lL1iL1l(playerPose, n, il1ILii1LlilIiL1iil1));
    }
    
    public PlayerPose(final lLlLlLilii1ll1ILIiil il1i1iILllili1IL1IlL, final lLlLlLilii1ll1ILIiil li1IIL1IiiilillLiiiL, final lLlLlLilii1ll1ILIiil iLilliiLIiLLL11Ii1II, final lLlLlLilii1ll1ILIiil iLiilLI1iL1LLlll1LIl, final lLlLlLilii1ll1ILIiil iliiliIiliL111l1l1Li, final lLlLlLilii1ll1ILIiil iiI1i1L1lILil1L1i1Li, final lLlLlLilii1ll1ILIiil iIliLLll1iLL11LLLLIl, final Map<IIiIl1ii1lLi1llI1Lil, lLlLlLilii1ll1ILIiil> map, final Matrix4f matrix4f, final String iiiI1l11iLI1l1i1iIII, final String iii11L111I111I11LIIi, final String iiIl1IIl11Ll1ilL1LL1, final double iiiiliLlIi1LlIi1LLi1, final Matrix4f matrix4f2, final ilil1lLlL1111lL1iL1l poseTransition) {
        this.iL1i1iILllili1IL1IlL = il1i1iILllili1IL1IlL;
        this.lI1IIL1IiiilillLiiiL = li1IIL1IiiilillLiiiL;
        this.ILilliiLIiLLL11Ii1II = iLilliiLIiLLL11Ii1II;
        this.ILiilLI1iL1LLlll1LIl = iLiilLI1iL1LLlll1LIl;
        this.iliiliIiliL111l1l1Li = iliiliIiliL111l1l1Li;
        this.IiI1i1L1lILil1L1i1Li = iiI1i1L1lILil1L1i1Li;
        this.iIliLLll1iLL11LLLLIl = iIliLLll1iLL11LLLLIl;
        this.transformComponentsByLimbBone = Map.copyOf((Map<? extends IIiIl1ii1lLi1llI1Lil, ? extends lLlLlLilii1ll1ILIiil>)map);
        this.IlLLI1Li1lliLIILLlll = new Matrix4f((Matrix4fc)matrix4f);
        this.ILliLiLiiIlliLiiIII1 = new Matrix4f((Matrix4fc)matrix4f2);
        this.poseTransition = poseTransition;
        this.iiiI1l11iLI1l1i1iIII = iiiI1l11iLI1l1i1iIII;
        this.iII11L111I111I11LIIi = iii11L111I111I11LIIi;
        this.iiIl1IIl11Ll1ilL1LL1 = iiIl1IIl11Ll1ilL1LL1;
        this.IiiiliLlIi1LlIi1LLi1 = iiiiliLlIi1LlIi1LLi1;
    }
    
    record lLlLlLilii1ll1ILIiil(Vector3f translation, Quaternionf normalize, Vector3f scale) {
        public Vector3f translation() {
            return new Vector3f((Vector3fc)this.translation);
        }
        
        public lLlLlLilii1ll1ILIiil {
            translation = new Vector3f((Vector3fc)translation);
            normalize = new Quaternionf((Quaternionfc)normalize).normalize();
            scale = new Vector3f((Vector3fc)scale);
            if (!translation.isFinite() || !scale.isFinite() || !Float.isFinite(normalize.x) || !Float.isFinite(normalize.y) || !Float.isFinite(normalize.z) || !Float.isFinite(normalize.w)) {
                throw new IllegalArgumentException("玩家姿态无效");
            }
        }
        
        public Vector3f scale() {
            return new Vector3f((Vector3fc)this.scale);
        }
        
        public Matrix4f lL11I1iI11i1Li1i1liI() {
            return new Matrix4f().translationRotateScale((Vector3fc)new Vector3f((Vector3fc)this.translation).div(16.0f), (Quaternionfc)this.rotation, (Vector3fc)this.scale);
        }
        
        public Quaternionf rotation() {
            return new Quaternionf((Quaternionfc)this.rotation);
        }
    }
    
    record ilil1lLlL1111lL1iL1l(PlayerPose from, float n, PropPoseSampler.Il1ILii1LlilIiL1iil1 snapshot) {
        public ilil1lLlL1111lL1iL1l {
            if (from == null || !Float.isFinite(n) || n < 0.0f || n > 1.0f) {
                throw new IllegalArgumentException("挂件收尾姿态无效");
            }
        }
    }
    
    public enum IIiIl1ii1lLi1llI1Lil
    {
        RIGHT_SHIN, 
        RIGHT_THIGH, 
        LEFT_FOREARM, 
        LEFT_SHIN, 
        LEFT_UPPER_ARM, 
        RIGHT_UPPER_ARM, 
        RIGHT_FOREARM, 
        LEFT_THIGH;
    }
}
