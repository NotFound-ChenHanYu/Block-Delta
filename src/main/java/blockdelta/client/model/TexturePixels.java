//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.render.MaterialEffectRenderer;
import java.awt.image.BufferedImage;

public record TexturePixels(int width, int height, int[] pixels) {
  public static final TexturePixels texturePixels;

  public static TexturePixels fromImage(
      final BufferedImage bufferedImage, final int n, final int n2) {
    if (bufferedImage == null) {
      return TexturePixels.texturePixels;
    }
    if ((bufferedImage).getWidth() == n && (bufferedImage).getHeight() == n2) {
      return new TexturePixels(n, n2, (bufferedImage).getRGB(0, 0, n, n2, null, 0, n));
    }
    throw new IllegalArgumentException("Mismatched effect texture size");
  }

  public int[] pixels() {
    return this.pixels;
  }

  private static int bilinearColor(
      final int n,
      final int n2,
      final int n3,
      final int n4,
      final int n5,
      final float n6,
      final float n7) {
    return Math.round(
        MaterialEffectRenderer.smoothStep(
            MaterialEffectRenderer.smoothStep(
                (float) (n >>> n5 & 0xFF), (float) (n2 >>> n5 & 0xFF), n6),
            MaterialEffectRenderer.smoothStep(
                (float) (n3 >>> n5 & 0xFF), (float) (n4 >>> n5 & 0xFF), n6),
            n7));
  }

  public int sample(final float f, final float f2) {
    if (this.pixels != null && Float.isFinite(f) && Float.isFinite(f2)) {
      final float n = (float) ((f - Math.floor(f)) * this.width - 0.5);
      final float n2 = (float) ((f2 - Math.floor(f2)) * this.height - 0.5);
      final int n3 = (int) Math.floor(n);
      final int n4 = (int) Math.floor(n2);
      final float n5 = n - n3;
      final float n6 = n2 - n4;
      final int n7 = (n3 < 0) ? (this.width - 1) : n3;
      final int n8 = (n4 < 0) ? (this.height - 1) : n4;
      final int n9 = (n7 + 1 == this.width) ? 0 : (n7 + 1);
      final int n10 = (n8 + 1 == this.height) ? 0 : (n8 + 1);
      final int n11 = this.pixels[n8 * this.width + n7];
      final int n12 = this.pixels[n8 * this.width + n9];
      final int n13 = this.pixels[n10 * this.width + n7];
      final int n14 = this.pixels[n10 * this.width + n9];
      return bilinearColor(n11, n12, n13, n14, 24, n5, n6) << 24
          | bilinearColor(n11, n12, n13, n14, 16, n5, n6) << 16
          | bilinearColor(n11, n12, n13, n14, 8, n5, n6) << 8
          | bilinearColor(n11, n12, n13, n14, 0, n5, n6);
    }
    return 0;
  }

  public int width() {
    return this.width;
  }

  public int wrapCoordinate(final int n) {
    return (this.pixels == null) ? 0 : this.pixels[n];
  }

  public int height() {
    return this.height;
  }

  public boolean isPixels() {
    return this.pixels != null;
  }

  static {
    texturePixels = new TexturePixels(0, 0, null);
  }
}
