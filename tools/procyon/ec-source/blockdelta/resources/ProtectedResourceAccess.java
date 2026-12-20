// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.resources;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.Arrays;
import java.io.PushbackInputStream;
import java.io.InputStream;

public final class ProtectedResourceAccess
{
    private static final byte[] il1IIi1l1IiilIiil1LI;
    
    private static InputStream ili1IiILlII11l1lLlLL(final InputStream in) throws IOException {
        final PushbackInputStream pushbackInputStream = new PushbackInputStream(in, ProtectedResourceAccess.il1IIi1l1IiilIiil1LI.length + 1);
        try {
            final byte[] nBytes = pushbackInputStream.readNBytes(ProtectedResourceAccess.il1IIi1l1IiilIiil1LI.length + 1);
            if (Arrays.equals(nBytes, ProtectedResourceAccess.il1IIi1l1IiilIiil1LI)) {
                pushbackInputStream.close();
                return null;
            }
            pushbackInputStream.unread(nBytes);
            return pushbackInputStream;
        }
        catch (final IOException | RuntimeException ex) {
            try {
                pushbackInputStream.close();
            }
            catch (final IOException exception) {
                ((Throwable)ex).addSuppressed(exception);
            }
            throw ex;
        }
    }
    
    public static InputStream IiIl1I1I1I1iLi1l1LI1(final String s, final InputStream inputStream) throws IOException {
        final InputStream ili1IiILlII11l1lLlLL = ili1IiILlII11l1lLlLL(inputStream);
        if (ili1IiILlII11l1lLlLL != null) {
            return ili1IiILlII11l1lLlLL;
        }
        final String s2 = "/assets/blockdelta/" + s;
        final InputStream open = ProtectedResources.open((Class)ProtectedResourceAccess.class, s2);
        if (open != null) {
            final InputStream ili1IiILlII11l1lLlLL2 = ili1IiILlII11l1lLlLL(open);
            if (ili1IiILlII11l1lLlLL2 != null) {
                return ili1IiILlII11l1lLlLL2;
            }
        }
        throw new IOException("Protected resource unavailable: " + s2);
    }
    
    public static boolean lII1iilLLI1IiliIIlii(final String s) {
        return s.startsWith("textures/") || s.startsWith("sounds/") || s.startsWith("shaders/") || s.equals("sounds.json");
    }
    
    static {
        il1IIi1l1IiilIiil1LI = ((String)"BDR2REF1").getBytes(StandardCharsets.US_ASCII);
    }
    
    private ProtectedResourceAccess() {
    }
}
