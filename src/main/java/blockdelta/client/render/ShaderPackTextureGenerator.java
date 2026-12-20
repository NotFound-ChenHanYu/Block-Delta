//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import blockdelta.resources.ResourceStreamProvider;
import blockdelta.resources.ShaderPackTexturePaths;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;

public final class ShaderPackTextureGenerator {
  private static final int MAX_TEXTURE_DIMENSION = 1024;
  private static final byte[] BLURRED_TEXTURE_METADATA;
  private static final float MIN_TRANSLUCENT_ALPHA = 0.1f;
  private static final int MIN_TRANSLUCENT_ALPHA_BYTE = 26;
  private static final long MAX_TEXTURE_PIXELS = 33554432L;

  public static InputStream encodePng(final BufferedImage bufferedImage) throws IOException {
    final ByteArrayOutputStream stream = new ByteArrayOutputStream();
    final MemoryCacheImageOutputStream memoryCacheImageOutputStream =
        new MemoryCacheImageOutputStream(stream);
    try {
      if (!ImageIO.write(bufferedImage, "PNG", memoryCacheImageOutputStream)) {
        throw new IOException("PNG encoder is unavailable");
      }
      (memoryCacheImageOutputStream).close();
    } catch (final Throwable t) {
      try {
        (memoryCacheImageOutputStream).close();
      } catch (final Throwable t2) {
        (t).addSuppressed(t2);
      }
      throw t;
    }
    return new ByteArrayInputStream((stream).toByteArray());
  }

  public static MaterialDefinition parseMaterialPath(final String s) {
    if (!(s).startsWith("textures/weapon/") || !(s).endsWith(".png")) {
      return null;
    }
    final String s2 = "/shaderpack/";
    final String s3 = "textures/weapon/";
    final int index = (s).indexOf(s2, 16);
    if (index < 0) {
      return null;
    }
    final String s4 = "textures/weapon/";
    final String substring = (s).substring(16, index);
    final WeaponDefinition weapon = WeaponRegistry.findWeapon(("blockdelta:" + substring));
    if (weapon == null || ((weapon).weaponId()).equals(substring)) {
      return null;
    }
    final int n = index;
    final String s5 = "/shaderpack/";
    String name = (s).substring(n + 12, (s).length() - 4);
    MaterialTextureKind base = MaterialTextureKind.BASE;
    final Iterator<MaterialTextureKind> iterator = MaterialTextureKind.textureKinds.iterator();
    while (iterator.hasNext()) {
      final MaterialTextureKind materialTextureKind = iterator.next();
      if (!(name).endsWith((materialTextureKind).filenameSuffix)) {
        continue;
      }
      base = materialTextureKind;
      name = (name).substring(0, (name).length() - ((materialTextureKind).filenameSuffix).length());
      break;
    }
    final MaterialProperties material = ((weapon).materials()).materials().get(name);
    if (material != null
        && (base != MaterialTextureKind.EFFECT || needsScreenTexture(name, material))) {
      return new MaterialDefinition("textures/weapon/" + substring + "/", name, material, base);
    }
    return null;
  }

  public static String textureRoot(final WeaponDefinition weaponDefinition, final String s) {
    return needsScreenTexture(s, ((weaponDefinition).materials()).material(s))
        ? texturePath(weaponDefinition, s, MaterialTextureKind.EFFECT)
        : null;
  }

  private static int colorByte(final float b) {
    return Math.round(Math.max(0.0f, Math.min(1.0f, b)) * 255.0f);
  }

  public static InputStream emptyTexture() {
    return new ByteArrayInputStream(ShaderPackTextureGenerator.BLURRED_TEXTURE_METADATA);
  }

  public static int[] readImagePixels(
      final ResourceStreamProvider resourceStreamProvider,
      final String s,
      final int n,
      final int n2)
      throws IOException {
    final InputStream open = (resourceStreamProvider).open(s);
    try {
      if (open == null) {
        final int[] array = null;
        if (open != null) {
          (open).close();
        }
        return array;
      }
      final MemoryCacheImageInputStream memoryCacheImageInputStream =
          new MemoryCacheImageInputStream(open);
      try {
        final Iterator<ImageReader> imageReaders =
            ImageIO.getImageReaders(memoryCacheImageInputStream);
        if (!imageReaders.hasNext()) {
          throw new IOException("Invalid material image: " + s);
        }
        final ImageReader imageReader = imageReaders.next();
        try {
          (imageReader).setInput(memoryCacheImageInputStream, true, true);
          checkImageSize((imageReader).getWidth(0), (imageReader).getHeight(0), s);
          final int[] resizeImage = resizeImage((imageReader).read(0), n, n2);
          (imageReader).dispose();
          (memoryCacheImageInputStream).close();
          if (open != null) {
            (open).close();
          }
          return resizeImage;
        } finally {
          (imageReader).dispose();
        }
      } catch (final Throwable t) {
        try {
          (memoryCacheImageInputStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
    } catch (final Throwable t3) {
      if (open != null) {
        try {
          (open).close();
        } catch (final Throwable t4) {
          (t3).addSuppressed(t4);
        }
      }
      throw t3;
    }
  }

  private static String texturePath(
      final WeaponDefinition weaponDefinition,
      final String s,
      final MaterialTextureKind materialTextureKind) {
    return "textures/weapon/"
        + (weaponDefinition).weaponId()
        + "/shaderpack/"
        + s
        + (materialTextureKind).filenameSuffix
        + ".png";
  }

  private static void checkImageSize(final int n, final int n2, final String s) throws IOException {
    if (n > 0
        && n2 > 0
        && n <= 8192
        && n2 <= 8192
        && n * (long) n2 <= ShaderPackTextureGenerator.MAX_TEXTURE_PIXELS) {
      return;
    }
    throw new IOException("Material image exceeds size limit: " + s);
  }

  public static int[] readImageOrFill(
      final ResourceStreamProvider resourceStreamProvider,
      final String s,
      final int n,
      final int n2,
      final int val)
      throws IOException {
    final int[] imagePixels = readImagePixels(resourceStreamProvider, s, n, n2);
    if (imagePixels != null) {
      return imagePixels;
    }
    final int[] array = new int[n * n2];
    Arrays.fill(array, val);
    return array;
  }

  private static boolean needsScreenTexture(
      final String s, final MaterialProperties materialProperties) {
    return !(materialProperties).translucent()
        && MaterialEffectRenderer.hasMaterialEffect(
            materialProperties, (s).equals((Object) "screen"));
  }

  private static int[] resizeImage(final BufferedImage bufferedImage, final int n, final int n2) {
    final int width = (bufferedImage).getWidth();
    final int height = (bufferedImage).getHeight();
    if (width == n && height == n2) {
      return (bufferedImage).getRGB(0, 0, width, height, null, 0, width);
    }
    final int[] array = new int[n * n2];
    final int[] array2 = new int[width];
    final long[] array3 = new long[n];
    final long[] array4 = new long[n];
    final long[] array5 = new long[n];
    final long[] array6 = new long[n];
    int n3 = -1;
    for (int i = 0; i < n2; ++i) {
      final int n4 = i * height / n2;
      final int max = Math.max(n4 + 1, (i + 1) * height / n2);
      for (int j = n4; j < max; ++j) {
        if (j != n3) {
          (bufferedImage).getRGB(0, j, width, 1, array2, 0, width);
          n3 = j;
        }
        for (int k = 0; k < n; ++k) {
          final int n5 = k * width / n;
          for (int max2 = Math.max(n5 + 1, (k + 1) * width / n), l = n5; l < max2; ++l) {
            final int n6 = array2[l];
            final long[] array7 = array3;
            final int n7 = k;
            array7[n7] += n6 >>> 24;
            final long[] array8 = array4;
            final int n8 = k;
            array8[n8] += (n6 >>> 16 & 0xFF);
            final long[] array9 = array5;
            final int n9 = k;
            array9[n9] += (n6 >>> 8 & 0xFF);
            final long[] array10 = array6;
            final int n10 = k;
            array10[n10] += (n6 & 0xFF);
          }
        }
      }
      for (int n11 = 0; n11 < n; ++n11) {
        final int n12 = n11 * width / n;
        final int n13 = (Math.max(n12 + 1, (n11 + 1) * width / n) - n12) * (max - n4);
        final int n14 = n13 / 2;
        array[i * n + n11] =
            (int)
                ((array3[n11] + n14) / n13 << 24
                    | (array4[n11] + n14) / n13 << 16
                    | (array5[n11] + n14) / n13 << 8
                    | (array6[n11] + n14) / n13);
        final long[] array11 = array3;
        final int n15 = n11;
        final long[] array12 = array4;
        final int n16 = n11;
        final long[] array13 = array5;
        final int n17 = n11;
        final long[] array14 = array6;
        final int n18 = n11;
        final long n19 = 0L;
        array13[n17] = (array14[n18] = n19);
        array11[n15] = (array12[n16] = n19);
      }
    }
    return array;
  }

  public static int packedMaterialColor(
      final MaterialProperties materialProperties, final boolean b, final int n, final int n2) {
    if (b) {
      return -15461094;
    }
    int a =
        (materialProperties).cullFaces()
            ? (n2 >>> 24)
            : ((materialProperties).emissive() ? (n >>> 24) : 255);
    final String effectName = (materialProperties).effectName();
    int n3 = -1;
    switch ((effectName).hashCode()) {
      case -863532208:
        {
          if ((effectName).equals("motion_blur")) {
            n3 = 0;
            break;
          }
          break;
        }
      case 105091339:
        {
          if ((effectName).equals("nrmac")) {
            n3 = 2;
            break;
          }
          break;
        }
      case 98436988:
        {
          if ((effectName).equals("glass")) {
            n3 = 1;
            break;
          }
          break;
        }
    }
    switch (n3) {
      case 2:
        {
          final float scalar = (materialProperties).scalar("GlassBRF", 0.04f);
          if (a != 0 && a / 255.0f >= (materialProperties).alphaCutout() && scalar > 0.0f) {
            a = colorByte(a / 255.0f * scalar);
            if ((materialProperties).translucent()) {
              a = Math.max(a, ShaderPackTextureGenerator.MIN_TRANSLUCENT_ALPHA_BYTE);
            }
          } else {
            a = 0;
          }
          break;
        }
      case 1:
        {
          final float scalar2 = (materialProperties).scalar("GlassOpacityHD", 0.5f);
          final int colorByte = colorByte(a / 255.0f * scalar2);
          a =
              (((materialProperties).translucent() && a > 0 && scalar2 > 0.0f)
                  ? Math.max(colorByte, ShaderPackTextureGenerator.MIN_TRANSLUCENT_ALPHA_BYTE)
                  : colorByte);
          break;
        }
      case 0:
        {
          a =
              colorByte(
                  (materialProperties).scalar("Appear", 0.0f)
                      * (materialProperties).scalar("Opacity", 1.0f));
          break;
        }
    }
    if (!(materialProperties).translucent()
        && (materialProperties).alphaCutout() > 0.1f
        && a / 255.0f < (materialProperties).alphaCutout()) {
      a = 0;
    }
    return (n & 0xFFFFFF) | a << 24;
  }

  public static int materialSpecularColor(
      final MaterialProperties materialProperties,
      final boolean b,
      final int n,
      final int n2,
      final int n3,
      final float[] array) {
    if (b) {
      return 2560;
    }
    float n4 = channelValue(n2, 0);
    float b2 = channelValue(n2, 1);
    final String effectName = (materialProperties).effectName();
    int n5 = -1;
    switch ((effectName).hashCode()) {
      case -1741312354:
        {
          if ((effectName).equals("collection")) {
            n5 = 8;
            break;
          }
          break;
        }
      case 96593424:
        {
          if ((effectName).equals("elegy")) {
            n5 = 6;
            break;
          }
          break;
        }
      case -2141602328:
        {
          if ((effectName).equals("starfield")) {
            n5 = 0;
            break;
          }
          break;
        }
      case -810883302:
        {
          if ((effectName).equals("volume")) {
            n5 = 2;
            break;
          }
          break;
        }
      case 105091339:
        {
          if ((effectName).equals("nrmac")) {
            n5 = 7;
            break;
          }
          break;
        }
      case 105560318:
        {
          if ((effectName).equals("ocean")) {
            n5 = 5;
            break;
          }
          break;
        }
      case 817885274:
        {
          if ((effectName).equals("iridescent")) {
            n5 = 1;
            break;
          }
          break;
        }
      case 106540102:
        {
          if ((effectName).equals("pearl")) {
            n5 = 3;
            break;
          }
          break;
        }
      case 93832698:
        {
          if ((effectName).equals("blood")) {
            n5 = 4;
            break;
          }
          break;
        }
    }
    switch (n5) {
      case 3:
        {
          n4 = clamp(n4, array[2], channelValue(n3, 1));
          b2 = clamp(b2, array[3], channelValue(n3, 1));
          break;
        }
      case 6:
        {
          n4 = clamp(n4, array[5], channelValue(n3, 0));
          b2 = clamp(b2, array[6], channelValue(n3, 0));
          break;
        }
      case 8:
        {
          n4 = channelValue(n, 3);
          b2 = channelValue(n, 2);
          break;
        }
      case 0:
        {
          n4 = clamp(n4, array[5], channelValue(n3, 3));
          b2 = clamp(b2, array[6], channelValue(n3, 3));
          break;
        }
      case 5:
        {
          n4 = clamp(clamp(n4, array[5], channelValue(n3, 2)), array[10], channelValue(n3, 3));
          b2 = clamp(clamp(b2, array[6], channelValue(n3, 2)), array[11], channelValue(n3, 3));
          break;
        }
      case 1:
        {
          n4 = clamp(n4, array[20], channelValue(n3, 0));
          b2 = clamp(clamp(b2, array[3], channelValue(n3, 1)), array[21], channelValue(n3, 0));
          break;
        }
      case 2:
        {
          b2 *= array[14];
          break;
        }
      case 7:
        {
          b2 = channelValue(n, 2);
          break;
        }
      case 4:
        {
          final float max =
              Math.max(
                  channelValue(n3, (materialProperties).colorMaskChannel()),
                  channelValue(n3, (materialProperties).emissiveMaskChannel()));
          n4 = clamp(n4, array[1], max);
          b2 = clamp(b2, array[2], max);
          break;
        }
    }
    final float n6 =
        ((materialProperties).effectName()).equals("surface")
            ? ((materialProperties).scalar("NonmetalSpecularIntensity", 0.5f) * 0.08f)
            : 0.04f;
    return colorByte(1.0f - (float) Math.sqrt(Math.max(0.12f, Math.min(1.0f, b2)))) << 16
        | ((n4 >= 0.5f) ? 255 : Math.min(229, colorByte(n6))) << 8;
  }

  public static boolean isWeaponTexturePath(final String s) {
    return (s).startsWith("textures/weapon/") && (s).contains("/shaderpack/.builtin/");
  }

  private static float channelValue(final int n, final int n2) {
    return (n >>> ((n2 == 3) ? 24 : (16 - n2 * 8)) & 0xFF) / 255.0f;
  }

  static {
    BLURRED_TEXTURE_METADATA = "{\"texture\":{\"blur\":true}}".getBytes(StandardCharsets.US_ASCII);
  }

  public static String shaderPackTexturePath(
      final WeaponDefinition weaponDefinition, final String s) {
    if (!((weaponDefinition).materials()).materials().containsKey(s)) {
      throw new IllegalArgumentException("Unknown weapon material");
    }
    return texturePath(weaponDefinition, s, MaterialTextureKind.BASE);
  }

  public static int materialNormalColor(
      final MaterialProperties materialProperties,
      final int n,
      final int n2,
      final int n3,
      final float[] array) {
    float n4 = (channelValue(n, 0) * 2.0f - 1.0f) * 0.8f;
    float n5 = (channelValue(n, 1) * 2.0f - 1.0f) * 0.8f;
    if (((materialProperties).effectName()).equals("starfield")) {
      n4 *= 1.0f - array[1];
      n5 *= 1.0f - array[1];
    } else if (((materialProperties).effectName()).equals("volume")) {
      n4 *= array[3];
      n5 *= array[3];
    }
    final float n6 = (float) Math.sqrt(n4 * n4 + n5 * n5);
    if (n6 > 1.0f) {
      n4 /= n6;
      n5 /= n6;
    }
    return 0xFF000000
        | colorByte(n4 * 0.5f + 0.5f) << 16
        | colorByte(n5 * 0.5f + 0.5f) << 8
        | colorByte(
            ((materialProperties).effectName()).equals("collection")
                ? 1.0f
                : channelValue(n2, ((materialProperties).effectName()).equals("nrmac") ? 1 : 2));
  }

  public static BufferedImage createImage(final int n, final int n2, final int[] array) {
    final BufferedImage bufferedImage = new BufferedImage(n, n2, 2);
    (bufferedImage).setRGB(0, 0, n, n2, array, 0, n);
    return bufferedImage;
  }

  public static List<String> generatedTexturePaths() {
    return ShaderPackTexturePaths.GENERATED_TEXTURE_PATHS;
  }

  private ShaderPackTextureGenerator() {}

  public static List<String> collectTexturePaths() {
    final ArrayList list = new ArrayList();
    final Iterator<WeaponDefinition> iterator = WeaponRegistry.weapons.iterator();
    while (iterator.hasNext()) {
      final WeaponDefinition weaponDefinition = iterator.next();
      final Iterator<Map.Entry<String, MaterialProperties>> iterator2 =
          ((weaponDefinition).materials()).materials().entrySet().iterator();
      while (iterator2.hasNext()) {
        final Map.Entry entry = (Map.Entry) iterator2.next();
        final String s = (String) (entry).getKey();
        for (final MaterialTextureKind materialTextureKind : MaterialTextureKind.values()) {
          if (materialTextureKind != MaterialTextureKind.EFFECT
              || needsScreenTexture(s, (MaterialProperties) (entry).getValue())) {
            ((List) list).add(texturePath(weaponDefinition, s, materialTextureKind));
          }
        }
      }
    }
    return List.copyOf((Collection) list);
  }

  private static float clamp(final float n, final float n2, final float b) {
    return n + (n2 - n) * Math.max(0.0f, Math.min(1.0f, b));
  }

  public static int[] readRequiredImage(
      final ResourceStreamProvider resourceStreamProvider, final String s) throws IOException {
    final InputStream open = (resourceStreamProvider).open(s);
    try {
      if (open == null) {
        throw new IOException("Missing shader pack material texture: " + s);
      }
      final MemoryCacheImageInputStream memoryCacheImageInputStream =
          new MemoryCacheImageInputStream(open);
      try {
        final Iterator<ImageReader> imageReaders =
            ImageIO.getImageReaders(memoryCacheImageInputStream);
        if (!imageReaders.hasNext()) {
          throw new IOException("Invalid material image: " + s);
        }
        final ImageReader imageReader = imageReaders.next();
        try {
          (imageReader).setInput(memoryCacheImageInputStream, true, true);
          final int width = (imageReader).getWidth(0);
          final int height = (imageReader).getHeight(0);
          checkImageSize(width, height, s);
          final int[] array = {width, height};
          (imageReader).dispose();
          (memoryCacheImageInputStream).close();
          if (open != null) {
            (open).close();
          }
          return array;
        } finally {
          (imageReader).dispose();
        }
      } catch (final Throwable t) {
        try {
          (memoryCacheImageInputStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
    } catch (final Throwable t3) {
      if (open != null) {
        try {
          (open).close();
        } catch (final Throwable t4) {
          (t3).addSuppressed(t4);
        }
      }
      throw t3;
    }
  }
}
