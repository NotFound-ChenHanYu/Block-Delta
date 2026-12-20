//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.lang.reflect.Method;

public record ShaderPackReflection(
    Object api, Method assign, Method active, Method shadowPass, Object hand, Object entities) {
  public Method shadowPass() {
    return this.shadowPass;
  }

  public Method assign() {
    return this.assign;
  }

  public Object api() {
    return this.api;
  }

  public Object entities() {
    return this.entities;
  }

  public Method active() {
    return this.active;
  }

  public Object hand() {
    return this.hand;
  }
}
