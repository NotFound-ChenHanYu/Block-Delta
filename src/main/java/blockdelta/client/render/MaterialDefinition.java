//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.resources.ResourceStreamProvider;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

public record MaterialDefinition(
    String root, String name, MaterialProperties material, MaterialTextureKind kind) {
  public MaterialProperties material() {
    return this.material;
  }

  private boolean isScreen() {
    return (this.name).equals("screen");
  }

  private boolean isEffectTexture() {
    if (!this.isScreen()) {
      if (this.kind != MaterialTextureKind.NORMAL) {
        if (this.kind != MaterialTextureKind.SPECULAR) {
          return false;
        }
        if (!((this.material).effectName()).equals("nrmac")) {
          if (!((this.material).effectName()).equals("collection")) {
            return false;
          }
        }
      }
      return true;
    }
    return false;
  }

  private boolean needsGeneratedTexture() {
    if (this.kind == MaterialTextureKind.SPECULAR && !this.isScreen()) {
      final String effectName = (this.material).effectName();
      int n = -1;
      switch ((effectName).hashCode()) {
        case -2141602328:
          {
            if ((effectName).equals("starfield")) {
              n = 0;
              break;
            }
            break;
          }
        case 96593424:
          {
            if ((effectName).equals("elegy")) {
              n = 5;
              break;
            }
            break;
          }
        case 106540102:
          {
            if ((effectName).equals("pearl")) {
              n = 2;
              break;
            }
            break;
          }
        case 93832698:
          {
            if ((effectName).equals("blood")) {
              n = 3;
              break;
            }
            break;
          }
        case 817885274:
          {
            if ((effectName).equals("iridescent")) {
              n = 1;
              break;
            }
            break;
          }
        case 105560318:
          {
            if ((effectName).equals("ocean")) {
              n = 4;
              break;
            }
            break;
          }
      }
      return switch (n) {
        default -> false;
        case 0, 1, 2, 3, 4, 5 -> true;
      };
    }
    return false;
  }

  public InputStream openTexture(final ResourceStreamProvider resourceStreamProvider)
      throws IOException {
    final int[] requiredImage =
        ShaderPackTextureGenerator.readRequiredImage(
            resourceStreamProvider, this.sourceTexturePath());
    final int max = Math.max(requiredImage[0], requiredImage[1]);
    final int n = (max > 1024) ? Math.max(1, requiredImage[0] * 1024 / max) : requiredImage[0];
    final int n2 = (max > 1024) ? Math.max(1, requiredImage[1] * 1024 / max) : requiredImage[1];
    if (this.kind == MaterialTextureKind.EFFECT) {
      final HashMap<String, BufferedImage> hashMap = new HashMap<String, BufferedImage>();
      final Iterator<String> iterator =
          MaterialEffectRenderer.requiredTextures(this.material, this.isScreen()).iterator();
      while (iterator.hasNext()) {
        final String key = iterator.next();
        final int[] imagePixels =
            ShaderPackTextureGenerator.readImagePixels(
                resourceStreamProvider, (this.root + key + ".png"), n, n2);
        if (imagePixels != null) {
          hashMap.put(key, ShaderPackTextureGenerator.createImage(n, n2, imagePixels));
        }
      }
      return ShaderPackTextureGenerator.encodePng(
          MaterialEffectRenderer.renderTexture(this.material, this.isScreen(), hashMap, n, n2));
    }
    final int[] array =
        ((this.kind == MaterialTextureKind.BASE && !this.isScreen())
            ? ShaderPackTextureGenerator.readImageOrFill(
                resourceStreamProvider, this.sourceTexturePath(), n, n2, 0)
            : null);
    final int[] array2 =
        (this.isEffectTexture()
            ? ShaderPackTextureGenerator.readImageOrFill(
                resourceStreamProvider,
                this.texturePath("normal"),
                n,
                n2,
                ((this.material).effectName()).equals("collection") ? 8421631 : -8355585)
            : null);
    final int[] array3 =
        (this.isGenerated()
            ? ShaderPackTextureGenerator.readImageOrFill(
                resourceStreamProvider, this.texturePath("mra"), n, n2, -16711681)
            : null);
    final int[] array4 =
        (this.needsGeneratedTexture()
            ? ShaderPackTextureGenerator.readImageOrFill(
                resourceStreamProvider, this.texturePath("special_mask"), n, n2, 0)
            : null);
    final int[] array5 = new int[n * n2];
    final float[] scalarUniformValues = ShaderMaterialUniforms.scalarUniformValues(this.material);
    for (int i = 0; i < array5.length; ++i) {
      final int n3 = (array == null) ? 0 : array[i];
      final int n4 = (array2 == null) ? -8355585 : array2[i];
      final int n5 = (array3 == null) ? -16711681 : array3[i];
      final int n6 = (array4 == null) ? 0 : array4[i];
      final int[] array6 = array5;
      final int n7 = i;
      array6[n7] =
          switch (this.kind) {
            case EFFECT ->
                throw new IllegalStateException("Effect map requires its own composition");
            case BASE ->
                ShaderPackTextureGenerator.packedMaterialColor(
                    this.material, this.isScreen(), n3, n5);
            default -> throw new IncompatibleClassChangeError();
            case NORMAL ->
                ShaderPackTextureGenerator.materialNormalColor(
                    this.material, n4, n5, n6, scalarUniformValues);
            case SPECULAR ->
                ShaderPackTextureGenerator.materialSpecularColor(
                    this.material, this.isScreen(), n4, n5, n6, scalarUniformValues);
          };
    }
    return ShaderPackTextureGenerator.encodePng(
        ShaderPackTextureGenerator.createImage(n, n2, array5));
  }

  public String builtinTexturePath() {
    return this.root + "shaderpack/.builtin/" + this.name + (this.kind).filenameSuffix + ".png";
  }

  public String root() {
    return this.root;
  }

  private boolean isGenerated() {
    if (this.isScreen()) {
      return false;
    }
    switch (this.kind) {
      case EFFECT:
        {
          return false;
        }
      default:
        {
          throw new IncompatibleClassChangeError();
        }
      case NORMAL:
        {
          if (!((this.material).effectName()).equals("collection")) {
            break;
          }
          return false;
        }
      case BASE:
        {
          if ((this.material).cullFaces()) {
            break;
          }
          return false;
        }
      case SPECULAR:
        {
          if (!((this.material).effectName()).equals("collection")) {
            break;
          }
          return false;
        }
    }
    return true;
  }

  public String name() {
    return this.name;
  }

  public MaterialTextureKind kind() {
    return this.kind;
  }

  private String texturePath(final String s) {
    return this.root + (this.material).texture(s, s) + ".png";
  }

  public List<String> requiredTexturePaths() {
    final LinkedHashSet set = new LinkedHashSet();
    if (this.kind == MaterialTextureKind.EFFECT) {
      final Iterator<String> iterator =
          MaterialEffectRenderer.requiredTextures(this.material, this.isScreen()).iterator();
      while (iterator.hasNext()) {
        (set).add(this.root + iterator.next() + ".png");
      }
    }
    if (this.isEffectTexture()) {
      (set).add(this.texturePath("normal"));
    }
    if (this.isGenerated()) {
      (set).add(this.texturePath("mra"));
    }
    if (this.needsGeneratedTexture()) {
      (set).add(this.texturePath("special_mask"));
    }
    (set).remove(this.sourceTexturePath());
    return List.copyOf((Collection) set);
  }

  public String sourceTexturePath() {
    return this.root
        + ((this.name).equals("screen") ? "screen01" : (this.material).texture("blade", "blade"))
        + ".png";
  }
}
