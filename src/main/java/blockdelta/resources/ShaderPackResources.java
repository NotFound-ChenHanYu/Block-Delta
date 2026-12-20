//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.fabricmc.fabric.impl.resource.PackSourceTracker;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;

public final class ShaderPackResources implements PackResources {
  private final PackResources delegate;

  public static PackResources wrap(final PackResources packResources) {
    if (packResources == null
        || packResources instanceof ShaderPackResources
        || (packResources).getRootResource(new String[] {"assets", "blockdelta", "icon.png"})
            == null) {
      return packResources;
    }
    final ShaderPackResources shaderPackResources2;
    final ShaderPackResources shaderPackResources =
        shaderPackResources2 = new ShaderPackResources(packResources);
    PackSourceTracker.setSource(
        (PackResources) shaderPackResources, PackSourceTracker.getSource(packResources));
    return (PackResources) shaderPackResources;
  }

  public String packId() {
    return (this.delegate).packId();
  }

  private static IoSupplier<InputStream> wrapResource(
      final PackType packType,
      final Identifier identifier,
      final IoSupplier<InputStream> ioSupplier) {
    if (ioSupplier != null
        && packType == PackType.CLIENT_RESOURCES
        && "blockdelta".equals((identifier).getNamespace())
        && ProtectedResourceAccess.isProtectedPath((identifier).getPath())) {
      return (() ->
          ProtectedResourceAccess.openResource(
              (identifier).getPath(), (InputStream) ((IoSupplier) ioSupplier).get()));
    }
    return ioSupplier;
  }

  public IoSupplier<InputStream> getRootResource(final String... array) {
    return (this.delegate).getRootResource(array);
  }

  public boolean wraps(final PackResources packResources) {
    return this.delegate == packResources;
  }

  public void listResources(
      final PackType packType,
      final String s,
      final String s2,
      final PackResources.ResourceOutput resourceOutput) {
    (this.delegate)
        .listResources(
            packType,
            s,
            s2,
            ((identifier, ioSupplier) ->
                (resourceOutput)
                    .accept(
                        identifier,
                        wrapResource(
                            packType,
                            identifier,
                            (IoSupplier<InputStream>) (IoSupplier) ioSupplier))));
  }

  private ShaderPackResources(final PackResources delegate) {
    this.delegate = delegate;
  }

  public PackLocationInfo location() {
    return (this.delegate).location();
  }

  public <T> T getMetadataSection(final MetadataSectionType<T> metadataSectionType)
      throws IOException {
    return (T) (this.delegate).getMetadataSection((MetadataSectionType) metadataSectionType);
  }

  public Set<String> getNamespaces(final PackType packType) {
    return (this.delegate).getNamespaces(packType);
  }

  public void close() {
    (this.delegate).close();
  }

  public IoSupplier<InputStream> getResource(final PackType packType, final Identifier identifier) {
    return wrapResource(
        packType,
        identifier,
        (IoSupplier<InputStream>) (IoSupplier) (this.delegate).getResource(packType, identifier));
  }
}
