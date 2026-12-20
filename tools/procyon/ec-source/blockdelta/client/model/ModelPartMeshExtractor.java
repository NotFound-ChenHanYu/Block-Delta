// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.model;

import java.util.List;
import java.util.ArrayList;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.WeakHashMap;
import java.util.Optional;
import net.minecraft.client.model.geom.ModelPart;
import java.util.Map;

public final class ModelPartMeshExtractor
{
    private static final Map<ModelPart, Optional<LimbMeshSplitter.iLliiilIIli11LlILLIL>> IIlI11lLil1LilI1L11l;
    private static final Map<ModelPart, Optional<LimbMeshSplitter.iLliiilIIli11LlILLIL>> l11IiiILILi1IllLl1il;
    
    static {
        IIlI11lLil1LilI1L11l = new WeakHashMap<ModelPart, Optional<LimbMeshSplitter.iLliiilIIli11LlILLIL>>();
        l11IiiILILi1IllLl1il = new WeakHashMap<ModelPart, Optional<LimbMeshSplitter.iLliiilIIli11LlILLIL>>();
    }
    
    public static LimbMeshSplitter.iLliiilIIli11LlILLIL extractLimbMeshes(final ModelPart key) {
        return ((Optional<LimbMeshSplitter.iLliiilIIli11LlILLIL>)ModelPartMeshExtractor.l11IiiILILi1IllLl1il.computeIfAbsent(key, modelPart -> Optional.ofNullable(extractDefaultLimbMeshes(modelPart)))).orElse(null);
    }
    
    private static LimbMeshSplitter.iLliiilIIli11LlILLIL extractDefaultLimbMeshes(final ModelPart modelPart) {
        final l1li1llLiI1IllLIlILl l1li1llLiI1IllLIlILl = new l1li1llLiI1IllLIlILl();
        final PoseStack.Pose last = new PoseStack().last();
        final int[] array = { 0 };
        final boolean[] array2 = { false };
        modelPart.visit(new PoseStack(), (pose2, s, n, cube) -> {
            if (!s.isEmpty() || cube.getClass() != ModelPart.Cube.class) {
                array2[0] = true;
            }
            else {
                final int n2 = 0;
                ++array[n2];
                cube.compile(last, (VertexConsumer)l1li1llLiI1IllLIlILl, 0, 0, -1);
            }
        });
        if (array2[0] || array[0] != 1 || l1li1llLiI1IllLIlILl.meshFaces.size() != 6) {
            return null;
        }
        float min = Float.POSITIVE_INFINITY;
        float max = Float.NEGATIVE_INFINITY;
        final Iterator<LimbMeshSplitter.Il1i1iIlilILiIILlLLi> iterator = l1li1llLiI1IllLIlILl.meshFaces.iterator();
        while (iterator.hasNext()) {
            for (final LimbMeshSplitter.l111ILlLlLli1i11IilL l111ILlLlLli1i11IilL : ((LimbMeshSplitter.Il1i1iIlilILiIILlLLi)iterator.next()).vertices()) {
                min = Math.min(min, l111ILlLlLli1i11IilL.y());
                max = Math.max(max, l111ILlLlLli1i11IilL.y());
            }
        }
        if (min > 0.0f || min < -0.125f || max < 0.75f || max > 0.875f) {
            return null;
        }
        return LimbMeshSplitter.iLliL11liL1III11iLLi(l1li1llLiI1IllLIlILl.meshFaces);
    }
    
    public static LimbMeshSplitter.iLliiilIIli11LlILLIL extractLimbMeshes(final ModelPart key, final boolean b) {
        return ((Optional<LimbMeshSplitter.iLliiilIIli11LlILLIL>)ModelPartMeshExtractor.IIlI11lLil1LilI1L11l.computeIfAbsent(key, modelPart -> Optional.ofNullable(splitLimbMeshes(modelPart, b2)))).orElse(null);
    }
    
    private static LimbMeshSplitter.iLliiilIIli11LlILLIL splitLimbMeshes(final ModelPart modelPart, final boolean b) {
        final l1li1llLiI1IllLIlILl l1li1llLiI1IllLIlILl = new l1li1llLiI1IllLIlILl();
        modelPart.visit(new PoseStack(), (pose2, s, n, cube) -> {
            if (s.isEmpty()) {
                cube.compile(pose, (VertexConsumer)l1li1llLiI1IllLIlILl, 0, 0, -1);
            }
        });
        if (l1li1llLiI1IllLIlILl.meshFaces.isEmpty()) {
            return null;
        }
        float min = Float.POSITIVE_INFINITY;
        float max = Float.NEGATIVE_INFINITY;
        final Iterator<LimbMeshSplitter.Il1i1iIlilILiIILlLLi> iterator = l1li1llLiI1IllLIlILl.meshFaces.iterator();
        while (iterator.hasNext()) {
            for (final LimbMeshSplitter.l111ILlLlLli1i11IilL l111ILlLlLli1i11IilL : ((LimbMeshSplitter.Il1i1iIlilILiIILlLLi)iterator.next()).vertices()) {
                min = Math.min(min, l111ILlLlLli1i11IilL.x());
                max = Math.max(max, l111ILlLlLli1i11IilL.x());
            }
        }
        final ArrayList list = new ArrayList();
        for (final LimbMeshSplitter.Il1i1iIlilILiIILlLLi il1i1iIlilILiIILlLLi : l1li1llLiI1IllLIlILl.meshFaces) {
            list.add(new LimbMeshSplitter.Il1i1iIlilILiIILlLLi(il1i1iIlilILiIILlLLi.vertices().stream().map(l111ILlLlLli1i11IilL2 -> new LimbMeshSplitter.l111ILlLlLli1i11IilL(l111ILlLlLli1i11IilL2.x() - n, l111ILlLlLli1i11IilL2.y(), l111ILlLlLli1i11IilL2.z(), l111ILlLlLli1i11IilL2.u(), l111ILlLlLli1i11IilL2.v())).toList(), il1i1iIlilILiIILlLLi.nx(), il1i1iIlilILiIILlLLi.ny(), il1i1iIlilILiIILlLLi.nz()));
        }
        return LimbMeshSplitter.iIiLiI1Il1lLlILl11LI(list, b ? -0.125f : 0.0f, b ? 0.25f : 0.375f);
    }
    
    private ModelPartMeshExtractor() {
    }
    
    private static final class l1li1llLiI1IllLIlILl implements VertexConsumer
    {
        private final List<LimbMeshSplitter.l111ILlLlLli1i11IilL> texturedVertexs;
        private float iI1IllLl1LlIi11II11l;
        private float iL1lliILiiiI1iILlLLL;
        private float IlIiLLIILlliIiLLI1li;
        private final List<LimbMeshSplitter.Il1i1iIlilILiIILlLLi> meshFaces;
        private float l1i1L1I1Li1lIII1Il1I;
        private float Ii1iLliILLIli11lL1l1;
        
        public VertexConsumer setUv3(final float n, final float n2) {
            return (VertexConsumer)this;
        }
        
        public VertexConsumer addVertex(final float l1i1L1I1Li1lIII1Il1I, final float ilIiLLIILlliIiLLI1li, final float ii1iLliILLIli11lL1l1) {
            this.l1i1L1I1Li1lIII1Il1I = l1i1L1I1Li1lIII1Il1I;
            this.IlIiLLIILlliIiLLI1li = ilIiLLIILlliIiLLI1li;
            this.Ii1iLliILLIli11lL1l1 = ii1iLliILLIli11lL1l1;
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setUv1(final int n, final int n2) {
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setColor(final int n, final int n2, final int n3, final int n4) {
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setUv(final float ii1IllLl1LlIi11II11l, final float il1lliILiiiI1iILlLLL) {
            this.iI1IllLl1LlIi11II11l = ii1IllLl1LlIi11II11l;
            this.iL1lliILiiiI1iILlLLL = il1lliILiiiI1iILlLLL;
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setColor(final int n) {
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setLineWidth(final float n) {
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setUv2(final int n, final int n2) {
            return (VertexConsumer)this;
        }
        
        public VertexConsumer setNormal(final float n, final float n2, final float n3) {
            this.texturedVertexs.add(new LimbMeshSplitter.l111ILlLlLli1i11IilL(this.l1i1L1I1Li1lIII1Il1I, this.IlIiLLIILlliIiLLI1li, this.Ii1iLliILLIli11lL1l1, this.iI1IllLl1LlIi11II11l, this.iL1lliILiiiI1iILlLLL));
            if (this.texturedVertexs.size() == 4) {
                this.meshFaces.add(new LimbMeshSplitter.Il1i1iIlilILiIILlLLi(this.texturedVertexs, n, n2, n3));
                this.texturedVertexs.clear();
            }
            return (VertexConsumer)this;
        }
        
        private l1li1llLiI1IllLIlILl() {
            this.meshFaces = new ArrayList<LimbMeshSplitter.Il1i1iIlilILiIILlLLi>();
            this.texturedVertexs = new ArrayList<LimbMeshSplitter.l111ILlLlLli1i11IilL>(4);
        }
    }
}
