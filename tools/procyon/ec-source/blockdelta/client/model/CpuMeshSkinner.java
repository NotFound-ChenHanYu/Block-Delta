// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.model;

import org.joml.Vector3fc;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import org.joml.Matrix4f;
import blockdelta.client.animation.WeaponAssets;
import java.util.List;

public final class CpuMeshSkinner
{
    private static List<RenderMesh> skinMeshes(final List<WeaponAssets.lIlLLLLII111liLILIil> list, final Matrix4f[] array) {
        final lII1LLl1lI1Li1iL1ILI skinningContext = createSkinningContext(array);
        final ArrayList coll = new ArrayList(list.size());
        final Iterator iterator = list.iterator();
        while (iterator.hasNext()) {
            coll.add(skinningContext.skin((WeaponAssets.lIlLLLLII111liLILIil)iterator.next()));
        }
        return (List<RenderMesh>)List.copyOf((Collection<?>)coll);
    }
    
    public static List<RenderMesh> skinPrimaryMeshes(final WeaponAssets.iI1llLLLll1I11iLLLLL ii1llLLLll1I11iLLLLL, final Matrix4f[] array) {
        return skinMeshes(ii1llLLLll1I11iLLLLL.alternateMeshes(), array);
    }
    
    public static List<RenderMesh> skinAlternateMeshes(final WeaponAssets.iI1llLLLll1I11iLLLLL ii1llLLLll1I11iLLLLL, final Matrix4f[] array) {
        return skinMeshes(ii1llLLLll1I11iLLLLL.meshes(), array);
    }
    
    public static lII1LLl1lI1Li1iL1ILI createSkinningContext(final Matrix4f[] array) {
        return new lII1LLl1lI1Li1iL1ILI(array);
    }
    
    private CpuMeshSkinner() {
    }
    
    public static final class lII1LLl1lI1Li1iL1ILI
    {
        private final Vector3f iIiiliLiIl1I1LLlIi1l;
        private final Vector3f lLlliIllilILiIii1ili;
        private final Matrix3f[] matrix3fs;
        private final Vector3f iL111iL1Ii1ii11Iii11;
        private final Matrix4f[] matrixs;
        
        private lII1LLl1lI1Li1iL1ILI(final Matrix4f[] matrixs) {
            this.lLlliIllilILiIii1ili = new Vector3f();
            this.iIiiliLiIl1I1LLlIi1l = new Vector3f();
            this.iL111iL1Ii1ii11Iii11 = new Vector3f();
            this.matrixs = matrixs;
            this.matrix3fs = new Matrix3f[matrixs.length];
        }
        
        public RenderMesh skin(final WeaponAssets.lIlLLLLII111liLILIil lIlLLLLII111liLILIil) {
            final int positions = lIlLLLLII111liLILIil.positions();
            final float[] array = new float[positions * 3];
            final float[] array2 = new float[array.length];
            for (int i = 0; i < positions; ++i) {
                final int n = i * 3;
                lIlLLLLII111liLILIil.IlliILl1L1i1iI1iIIIL(i, this.lLlliIllilILiIii1ili);
                lIlLLLLII111liLILIil.Il1I1IIL11LL1L1iiLiI(i, this.iIiiliLiIl1I1LLlIi1l);
                for (int j = 0; j < 4; ++j) {
                    final int n2 = i * 4 + j;
                    final float weight = lIlLLLLII111liLILIil.weightAt(n2);
                    if (weight != 0.0f) {
                        final int joint = lIlLLLLII111liLILIil.jointAt(n2);
                        if (this.matrix3fs[joint] == null) {
                            this.matrix3fs[joint] = this.matrixs[joint].normal(new Matrix3f());
                        }
                        this.matrixs[joint].transformPosition((Vector3fc)this.lLlliIllilILiIii1ili, this.iL111iL1Ii1ii11Iii11);
                        final float[] array3 = array;
                        final int n3 = n;
                        array3[n3] += this.iL111iL1Ii1ii11Iii11.x * weight;
                        final float[] array4 = array;
                        final int n4 = n + 1;
                        array4[n4] += this.iL111iL1Ii1ii11Iii11.y * weight;
                        final float[] array5 = array;
                        final int n5 = n + 2;
                        array5[n5] += this.iL111iL1Ii1ii11Iii11.z * weight;
                        this.matrix3fs[joint].transform((Vector3fc)this.iIiiliLiIl1I1LLlIi1l, this.iL111iL1Ii1ii11Iii11);
                        final float[] array6 = array2;
                        final int n6 = n;
                        array6[n6] += this.iL111iL1Ii1ii11Iii11.x * weight;
                        final float[] array7 = array2;
                        final int n7 = n + 1;
                        array7[n7] += this.iL111iL1Ii1ii11Iii11.y * weight;
                        final float[] array8 = array2;
                        final int n8 = n + 2;
                        array8[n8] += this.iL111iL1Ii1ii11Iii11.z * weight;
                    }
                }
                this.iL111iL1Ii1ii11Iii11.set(array2[n], array2[n + 1], array2[n + 2]).normalize();
                array2[n] = this.iL111iL1Ii1ii11Iii11.x;
                array2[n + 1] = this.iL111iL1Ii1ii11Iii11.y;
                array2[n + 2] = this.iL111iL1Ii1ii11Iii11.z;
            }
            return lIlLLLLII111liLILIil.iIIl1I11IILlIIlIl1lI(array, array2);
        }
    }
}
