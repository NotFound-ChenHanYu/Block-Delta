//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.util.List;

public enum MaterialEffect {
  NONE(new String[0]),
  SCREEN(new String[] {"screen01", "screen02", "circuit", "space"}),
  ENERGY(new String[] {"special_mask", "energy_pattern"}),
  GEM(new String[] {"special_mask", "energy_pattern"}),
  STARFIELD(new String[] {"special_mask", "energy_pattern"}),
  IRIDESCENT(new String[] {"special_mask", "energy_pattern"}),
  VOLUME(new String[] {"special_mask", "energy_pattern"}),
  PEARL(new String[] {"special_mask", "energy_pattern"}),
  BLOOD(new String[] {"special_mask", "energy_pattern", "flow_pattern", "noise_pattern"}),
  OCEAN(new String[] {"special_mask", "energy_pattern"}),
  JADE(new String[] {"special_mask", "blade", "flow_pattern", "noise_pattern"}),
  HOLOGRAM(new String[] {"special_mask", "energy_pattern"}),
  ELEGY(new String[] {"special_mask", "energy_pattern"});

  public final List<String> textureKeys;

  private MaterialEffect(final String[] array) {
    this.textureKeys = List.of((String[]) (Object[]) array);
  }
}
