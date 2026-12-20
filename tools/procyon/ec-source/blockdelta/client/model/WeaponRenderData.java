// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.model;

import java.util.Collection;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.client.animation.WeaponAssets;
import java.util.List;
import blockdelta.client.render.MaterialAnimationState;

record WeaponRenderData(WeaponDefinition weapon, WeaponAssets.iI1I1lIiILi1ILii1lIi hands, List<RenderMesh> meshes, MaterialAnimationState material, List<RenderMesh> props) {
    public WeaponRenderData(final WeaponDefinition weaponDefinition, final WeaponAssets.iI1I1lIiILi1ILii1lIi ii1I1lIiILi1ILii1lIi, final List<RenderMesh> list, final MaterialAnimationState materialAnimationState) {
        this(weaponDefinition, ii1I1lIiILi1ILii1lIi, list, materialAnimationState, List.of());
    }
    
    public WeaponRenderData(final WeaponDefinition weapon, final WeaponAssets.iI1I1lIiILi1ILii1lIi hands, final List<RenderMesh> coll, final MaterialAnimationState material, final List<RenderMesh> coll2) {
        final List<Object> copy = (List<Object>)List.copyOf((Collection<? extends RenderMesh>)coll);
        final List<Object> copy2 = (List<Object>)List.copyOf((Collection<? extends RenderMesh>)coll2);
        this.weapon = weapon;
        this.hands = hands;
        this.meshes = (List<RenderMesh>)copy;
        this.material = material;
        this.props = (List<RenderMesh>)copy2;
    }
}
