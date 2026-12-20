//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import blockdelta.client.render.MaterialDefinition;
import blockdelta.client.render.MaterialTextureKind;
import blockdelta.client.render.ShaderPackTextureGenerator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.impl.resource.PackSourceTracker;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;

public final class ProtectedPackResources implements PackResources {
  private final PackResources delegate;
  private final ResourceProvider resourceProvider;
  private final boolean hasBlockDeltaResources;
  private final ResourceByteCache resourceCache;

  public Set<String> getNamespaces(final PackType packType) {
    return (this.delegate).getNamespaces(packType);
  }

  private static Identifier identifierForPath(final String s) {
    return Identifier.fromNamespaceAndPath("blockdelta", s);
  }

  private boolean hasResource(final Identifier identifier) {
    final ResourceProvider resourceProvider = this.resourceProvider;
    if (resourceProvider instanceof final ResourceManager resourceManager) {
      return (((List) resourceManager.getResourceStack(identifier)).stream())
          .anyMatch(resource -> this.isWrapped(((Resource) resource).source()));
    }
    return ((Optional) (this.resourceProvider).getResource(identifier)).isPresent();
  }

  public static PackResources wrap(
      PackResources delegate, final ResourceProvider resourceProvider) {
    if (delegate == null) {
      return null;
    }
    if (delegate instanceof final ProtectedPackResources protectedPackResources) {
      if ((protectedPackResources).resourceProvider == resourceProvider) {
        return delegate;
      }
      delegate = (protectedPackResources).delegate;
    }
    final ProtectedPackResources protectedPackResources2 =
        new ProtectedPackResources(delegate, resourceProvider);
    PackSourceTracker.setSource(
        (PackResources) protectedPackResources2, PackSourceTracker.getSource(delegate));
    return (PackResources) protectedPackResources2;
  }

  public String packId() {
    return (this.delegate).packId();
  }

  private boolean isWrapped(final PackResources packResources) {
    return packResources == this
        || (packResources instanceof ShaderPackResources
            && ((ShaderPackResources) packResources).wraps((PackResources) this));
  }

  public void close() {
    (this.resourceCache).clear();
    (this.delegate).close();
  }

  public PackLocationInfo location() {
    return (this.delegate).location();
  }

  private boolean hasProtectedResource(final PackType packType, final String s) {
    final Identifier identifierForPath = identifierForPath(s);
    final Optional resource = (this.resourceProvider).getResource(identifierForPath);
    if ((resource).isEmpty()) {
      return (this.delegate).getResource(packType, identifierForPath) == null;
    }
    return this.isWrapped(((Resource) (resource).get()).source());
  }

  private byte[] loadMaterialResource(
      final MaterialDefinition materialDefinition, final IoSupplier<InputStream> ioSupplier)
      throws IOException {
    final InputStream openTexture =
        (materialDefinition)
            .openTexture(s2 -> {
              if ((s2).equals((materialDefinition).sourceTexturePath())) {
                final InputStream inputStream = (InputStream) ((IoSupplier) ioSupplier).get();
                InputStream openResource;
                if (this.hasBlockDeltaResources) {
                  openResource = ProtectedResourceAccess.openResource(s2, inputStream);
                } else {
                  openResource = inputStream;
                }
                return openResource;
              } else {
                final Optional<Resource> optional =
                    (this.resourceProvider).getResource(identifierForPath(s2));
                InputStream open;
                if (((Optional) optional).isPresent()) {
                  open = ((Resource) ((Optional) optional).get()).open();
                } else {
                  open = null;
                }
                return open;
              }
            });
    try {
      final byte[] allBytes = (openTexture).readAllBytes();
      if (openTexture != null) {
        (openTexture).close();
      }
      return allBytes;
    } catch (final Throwable t) {
      if (openTexture != null) {
        try {
          (openTexture).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
      }
      throw t;
    }
  }

  public IoSupplier<InputStream> getRootResource(final String... array) {
    return (this.delegate).getRootResource(array);
  }

  public IoSupplier<InputStream> getResource(final PackType packType, final Identifier identifier) {
    String s = (identifier).getPath();
    if (supportsResource(packType, (identifier).getNamespace())
        && ShaderPackTextureGenerator.isWeaponTexturePath(s)) {
      return null;
    }
    final IoSupplier resource = (this.delegate).getResource(packType, identifier);
    if (resource != null || supportsResource(packType, (identifier).getNamespace())) {
      return (IoSupplier<InputStream>) resource;
    }
    final boolean endsWith = (s).endsWith(".png.mcmeta");
    if (endsWith) {
      final int length = (s).length();
      final String s2 = ".mcmeta";
      s = (s).substring(0, length - 7);
      if ((this.delegate).getResource(packType, identifierForPath(s)) != null) {
        return null;
      }
    }
    final MaterialDefinition materialPath = ShaderPackTextureGenerator.parseMaterialPath(s);
    if (materialPath == null) {
      return null;
    }
    final Identifier identifierForPath = identifierForPath((materialPath).sourceTexturePath());
    final IoSupplier resource2 = (this.delegate).getResource(packType, identifierForPath);
    if (resource2 == null || this.hasResource(identifierForPath)) {
      return null;
    }
    if (endsWith) {
      return (materialPath).kind() == MaterialTextureKind.SPECULAR
          ? null
          : ShaderPackTextureGenerator::emptyTexture;
    }
    final String builtinTexturePath = (materialPath).builtinTexturePath();
    final IoSupplier resource3 =
        (this.delegate).getResource(packType, identifierForPath(builtinTexturePath));
    if (resource3 != null
        && (((materialPath).requiredTexturePaths()).stream())
            .allMatch(s3 -> this.hasProtectedResource(packType, s3))) {
      return (() ->
          this.hasBlockDeltaResources
              ? ProtectedResourceAccess.openResource(
                  builtinTexturePath, (InputStream) (resource3).get())
              : ((InputStream) (resource3).get()));
    }
    return (() ->
        new ByteArrayInputStream(
            (this.resourceCache)
                .getOrLoad(
                    (identifier).getPath(),
                    () ->
                        this.loadMaterialResource(
                            materialPath, (IoSupplier<InputStream>) resource2))));
  }

  private static boolean supportsResource(final PackType packType, final String s) {
    return packType == PackType.CLIENT_RESOURCES && (s).equals("blockdelta");
  }

  public void listResources(
      final PackType packType,
      final String s,
      final String s2,
      final PackResources.ResourceOutput resourceOutput) {
    final HashSet set = new HashSet();
    (this.delegate)
        .listResources(
            packType,
            s,
            s2,
            ((identifier, ioSupplier) -> {
              if (supportsResource(packType, s)
                  && ShaderPackTextureGenerator.isWeaponTexturePath((identifier).getPath())) {
                return;
              }
              ((Set) set).add(identifier);
              (resourceOutput).accept(identifier, ioSupplier);
            }));
    if (packType == PackType.CLIENT_RESOURCES
        && (s).equals("blockdelta")
        && ((s2).isEmpty()
            || "textures/weapon".startsWith(s2)
            || (s2).startsWith("textures/weapon/"))) {
      final Iterator<String> iterator = (ShaderPackTexturePaths.GENERATED_TEXTURE_PATHS).iterator();
      while ((iterator).hasNext()) {
        final String s3 = (iterator).next();
        if (!(s2).isEmpty() && !(s3).startsWith(s2)) {
          continue;
        }
        this.listGeneratedResources(packType, identifierForPath(s3), set, resourceOutput);
        this.listGeneratedResources(
            packType, identifierForPath((s3 + ".mcmeta")), set, resourceOutput);
      }
    }
  }

  private ProtectedPackResources(
      final PackResources delegate, final ResourceProvider resourceProvider) {
    this.resourceCache = new ResourceByteCache();
    this.delegate = delegate;
    this.resourceProvider = resourceProvider;
    this.hasBlockDeltaResources =
        ((delegate).getRootResource(new String[] {"assets", "blockdelta", "icon.png"}) != null);
  }

  private void listGeneratedResources(
      final PackType packType,
      final Identifier identifier,
      final Set<Identifier> set,
      final PackResources.ResourceOutput resourceOutput) {
    if ((set).contains(identifier)) {
      return;
    }
    final IoSupplier<InputStream> resource = this.getResource(packType, identifier);
    if (resource != null) {
      (resourceOutput).accept(identifier, resource);
    }
  }

  public <T> T getMetadataSection(final MetadataSectionType<T> metadataSectionType)
      throws IOException {
    return (T) (this.delegate).getMetadataSection((MetadataSectionType) metadataSectionType);
  }
}
