// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.model;

public final class MeshVertexEmitter
{
    private MeshVertexEmitter() {
    }
    
    public static void Il1ILLLLLll11LIIllLI(final RenderMesh renderMesh, final lIlL1llLl11IlL1IiL1I lIlL1llLl11IlL1IiL1I) {
        IiL1LiILiiLIiLIi1il1(renderMesh, false, lIlL1llLl11IlL1IiL1I);
    }
    
    public static void ILIIll1IlLiLIlLiIII1(final RenderMesh renderMesh, final lIlL1llLl11IlL1IiL1I lIlL1llLl11IlL1IiL1I) {
        IiL1LiILiiLIiLIi1il1(renderMesh, true, lIlL1llLl11IlL1IiL1I);
    }
    
    public static void IiL1LiILiiLIiLIi1il1(final RenderMesh renderMesh, final boolean b, final lIlL1llLl11IlL1IiL1I lIlL1llLl11IlL1IiL1I) {
        renderMesh.emitVertices(lIlL1llLl11IlL1IiL1I, b);
    }
    
    @FunctionalInterface
    public interface lIlL1llLl11IlL1IiL1I
    {
        void vertex(final float p0, final float p1, final float p2, final float p3, final float p4, final float p5, final float p6, final float p7);
    }
}
