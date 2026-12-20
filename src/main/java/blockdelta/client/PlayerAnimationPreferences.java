//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;

public final class PlayerAnimationPreferences {
  private boolean fineAnimations;
  private boolean sdlDefaultsMigrated;
  private final Path path;

  public boolean fineAnimations() {
    return this.fineAnimations;
  }

  public void setFineAnimations(final boolean accepted) {
    this.fineAnimations = accepted;
    this.save();
  }

  private void save() {
    final JsonObject jsonObject2;
    final JsonObject jsonObject = jsonObject2 = new JsonObject();
    (jsonObject)
        .addProperty("fineAnimations", Boolean.valueOf(Boolean.valueOf(this.fineAnimations)));
    (jsonObject)
        .addProperty(
            "sdlDefaultsMigrated", Boolean.valueOf(Boolean.valueOf(this.sdlDefaultsMigrated)));
    try {
      Files.createDirectories(
          ((this.path).toAbsolutePath()).getParent(), (FileAttribute<?>[]) new FileAttribute[0]);
      Files.writeString(
          this.path, (CharSequence) ("" + jsonObject), StandardCharsets.UTF_8, new OpenOption[0]);
    } catch (final IOException ex) {
      (System.getLogger("Block Delta")).log(System.Logger.Level.WARNING, "保存玩家动作配置失败", ex);
    }
  }

  public boolean sdlDefaultsMigrated() {
    return this.sdlDefaultsMigrated;
  }

  public void markSdlDefaultsMigrated() {
    this.sdlDefaultsMigrated = true;
    this.save();
  }

  public PlayerAnimationPreferences(final Path path) {
    this.path = path;
    if (Files.exists(path, new LinkOption[0])) {
      try {
        final InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);
        try {
          final byte[] nBytes = (inputStream).readNBytes(65537);
          if (nBytes.length > 65536) {
            throw new IOException("玩家动作配置过大");
          }
          final JsonObject asJsonObject;
          final JsonObject jsonObject =
              asJsonObject =
                  (JsonParser.parseString(new String(nBytes, StandardCharsets.UTF_8)))
                      .getAsJsonObject();
          this.fineAnimations =
              ((jsonObject).has("fineAnimations")
                  && ((jsonObject).get("fineAnimations")).getAsBoolean());
          this.sdlDefaultsMigrated =
              ((jsonObject).has("sdlDefaultsMigrated")
                  && ((jsonObject).get("sdlDefaultsMigrated")).getAsBoolean());
          if (inputStream != null) {
            (inputStream).close();
          }
        } catch (final Throwable t) {
          if (inputStream != null) {
            try {
              (inputStream).close();
            } catch (final Throwable t2) {
              (t).addSuppressed(t2);
            }
          }
          throw t;
        }
      } catch (final IOException | RuntimeException ex) {
        (System.getLogger("Block Delta"))
            .log(System.Logger.Level.WARNING, "读取玩家动作配置失败", (Throwable) ex);
      }
    }
  }
}
