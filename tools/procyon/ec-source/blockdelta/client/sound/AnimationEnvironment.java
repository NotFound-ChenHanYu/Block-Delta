// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.sound;

import java.util.Set;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.PlayerInputState;

public interface AnimationEnvironment
{
    public static final String i1lLlLiLi1ll1Ii1LLi1 = new String(charArray).intern();
    
    PlayerInputState ii1li1Ii1iILii1i1iIi();
    
    default boolean iIILIIiLlII1li1ll1ll() {
        return false;
    }
    
    default void liLLLIIiLIiiiILil1ll(final String s, final boolean b, final int n, final long n2) {
    }
    
    void iLiLi1l11l1l1ilI1lL1(final Object p0);
    
    default boolean llLlILli1i1I1I11liLL() {
        return true;
    }
    
    void ILi1iLIil1iL1lIl1Il1(final String p0, final int p1, final int p2, final long p3);
    
    default void I1l1LII1l11iiLI1Li1I(final String s) {
    }
    
    default Object lIiLIl1LlLILiLiLliIl(final String s, final boolean b) {
        return null;
    }
    
    default void lI11IIiL1i1I1LiIiIIi(final String s, final String s2, final boolean b, final String s3, final double n) {
    }
    
    default Object I1i11Ll1il1i1lLLlLil(final String s, final boolean b) {
        return ((AnimationEnvironment)this).IiI1L1lllLllIIIiILil(s);
    }
    
    boolean l1I111l1IIl111l1LiiL();
    
    default String lIIL1i1IIliliiL1LiIL(final String s, final boolean b) {
        return AnimationEnvironment.i1lLlLiLi1ll1Ii1LLi1;
    }
    
    default Object iIlILLlll1IiiLil11iI() {
        return null;
    }
    
    default void I1ILiL1i1ilILI1LI1li(final WeaponDefinition weaponDefinition, final Set<String> set) {
    }
    
    default Object i1LLlLiLIlII1iiLlLii(final String s, final boolean b, final boolean b2) {
        return ((AnimationEnvironment)this).I1i11Ll1il1i1lLLlLil(s, b);
    }
    
    Object IiI1L1lllLllIIIiILil(final String p0);
    
    default static {
        final char[] charArray = "|7&S\u0003\u001f>".toCharArray();
        int length;
        int n2;
        final int n = n2 = (length = charArray.length);
        int n3 = 0;
        while (true) {
            Label_0120: {
                if (n > 1) {
                    break Label_0120;
                }
                length = (n2 = n3);
                do {
                    final char c = charArray[n2];
                    charArray[length] = (char)(c ^ switch (n3 % 7) {
                        case 0 -> '\u0018';
                        case 1 -> 'R';
                        case 2 -> '@';
                        case 3 -> '2';
                        case 4 -> 'v';
                        case 5 -> 's';
                        default -> 'J';
                    });
                    ++n3;
                } while (n == 0);
            }
            if (n <= n3) {
                return;
            }
            continue;
        }
    }
}
