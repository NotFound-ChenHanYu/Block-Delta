//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public interface ItemIdentityAdapter<T> {
  boolean isWeaponStack(final T p0);

  default String instanceId(final T t) {
    return "";
  }

  void setIdentity(final T p0, final String p1, final String p2);

  void clearIdentity(final T p0);
}
