import java.util.*;
import java.lang.reflect.Array;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Decode the sample's long-key invokedynamic member table without reflection
 * over sample/game classes. MiniVM only interprets the pure string routines.
 */
final class ResourceIndyResolver implements Opcodes {
    static final String BOOTSTRAP = "iLlLlIi11ILiilIi1l1i/li1LIIiIiII1IiiiiLII";
    static final String INDEX_METHOD = "i1lLlLiLi1ll1Ii1LLi1";
    static final String ENCODED_TABLE = "i1lLlLiLi1ll1Ii1LLi1";
    static final String DECODED_TABLE = "lI1iIlL1ilIiIiI1lliL";
    final MiniVM vm;
    final Map<String,ClassNode> classes;

    record Target(int opcode, String owner, String name, String descriptor,
                  boolean ownerIsInterface, int tableIndex) {
        String text() {
            return opcode + "\t" + owner + "\t" + name + "\t" + descriptor + "\t" + ownerIsInterface + "\t" + tableIndex;
        }
    }

    ResourceIndyResolver(MiniVM vm, Map<String,ClassNode> classes) {
        this.vm = vm;
        this.classes = classes;
        vm.initialize(BOOTSTRAP);
    }

    int tableIndex(long key) {
        return ((Number)vm.invoke(BOOTSTRAP, INDEX_METHOD, "(J)I", key)).intValue();
    }

    Object encoded(int index) {
        Object array = vm.fields.get(BOOTSTRAP + "." + ENCODED_TABLE);
        if (array == null) throw new IllegalStateException("Bootstrap encoded table was not initialized: " + vm.initializationStops);
        return Array.get(array, index);
    }

    String decoded(long key) {
        int index = tableIndex(key);
        Object array = vm.fields.get(BOOTSTRAP + "." + DECODED_TABLE);
        Object value = Array.get(array, index);
        if (!(value instanceof String result)) throw new IllegalStateException("Undecoded table entry " + index);
        return result;
    }

    String typeDescriptor(long key) {
        int index = tableIndex(key);
        Object value = encoded(index);
        if (value instanceof Class<?> type) return Type.getDescriptor(type);
        String name = decoded(key);
        return switch(name) {
            case "void" -> "V"; case "boolean" -> "Z"; case "byte" -> "B";
            case "char" -> "C"; case "short" -> "S"; case "int" -> "I";
            case "long" -> "J"; case "float" -> "F"; case "double" -> "D";
            default -> name.startsWith("[") ? name.replace('.', '/') : "L" + name.replace('.', '/') + ";";
        };
    }

    String owner(long key) {
        String descriptor = typeDescriptor(key);
        if (!descriptor.startsWith("L") || !descriptor.endsWith(";")) throw new IllegalArgumentException("Member owner is not a class: " + descriptor);
        return descriptor.substring(1, descriptor.length()-1);
    }

    Target resolve(String callSiteName, long key) {
        int index = tableIndex(key);
        String entry = decoded(key);
        String[] parts = entry.split("\u0008", -1);
        if (parts.length < 3) throw new IllegalArgumentException("Invalid member table entry " + index + ": " + entry);
        String owner = owner(Long.parseLong(parts[0],36));
        String name = parts[1];
        char operation = callSiteName.charAt(0);
        int opcode;
        String descriptor;
        if (operation == 'k' || operation == '\u00e4' || operation == '\u00c8' || operation == 'd') {
            if (parts.length != 3) throw new IllegalArgumentException("Invalid field table entry " + index);
            opcode = switch(operation) { case 'k' -> GETFIELD; case '\u00e4' -> PUTFIELD; case '\u00c8' -> GETSTATIC; default -> PUTSTATIC; };
            descriptor = typeDescriptor(Long.parseLong(parts[2],36));
        } else {
            if (!parts[parts.length-1].isEmpty()) throw new IllegalArgumentException("Missing method table terminator " + index);
            StringBuilder desc = new StringBuilder("(");
            for (int i=2; i<parts.length-2; i++) desc.append(typeDescriptor(Long.parseLong(parts[i],36)));
            desc.append(')').append(typeDescriptor(Long.parseLong(parts[parts.length-2],36)));
            descriptor = desc.toString();
            opcode = operation == '\u00c2' ? INVOKEVIRTUAL : operation == '\u00f2' ? INVOKESTATIC : INVOKESPECIAL;
        }
        ClassNode metadata = classes.get(owner);
        boolean isInterface = metadata != null && (metadata.access & ACC_INTERFACE) != 0;
        if (metadata == null && (owner.startsWith("java/") || owner.startsWith("javax/"))) {
            try { isInterface = Class.forName(owner.replace('/','.'), false, ClassLoader.getPlatformClassLoader()).isInterface(); }
            catch (ClassNotFoundException ignored) { }
        }
        if (opcode == INVOKEVIRTUAL && isInterface) opcode = INVOKEINTERFACE;
        return new Target(opcode, owner, name, descriptor, isInterface, index);
    }
}
