package io.github.headlesshq.headlessmc.patcher.authlib;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthlibPatcherTest {
    private static final String SESSION_SERVICE = "com/mojang/authlib/yggdrasil/YggdrasilMinecraftSessionService";
    private static final String USER_API_SERVICE = "com/mojang/authlib/yggdrasil/YggdrasilUserApiService";

    @Test
    public void patchesJoinServerToNoOp() {
        ClassNode cn = classNode(SESSION_SERVICE);
        MethodNode joinServer = method("joinServer");
        cn.methods.add(joinServer);

        new AuthlibPatcher().patch(cn);

        assertEquals(1, joinServer.instructions.size());
        assertEquals(Opcodes.RETURN, joinServer.instructions.getFirst().getOpcode());
        assertTrue(joinServer.tryCatchBlocks.isEmpty());
        assertTrue(joinServer.localVariables.isEmpty());
    }

    @Test
    public void patchesGetKeyPairToReturnNull() {
        ClassNode cn = classNode(USER_API_SERVICE);
        MethodNode getKeyPair = method("getKeyPair");
        cn.methods.add(getKeyPair);

        new AuthlibPatcher().patch(cn);

        assertEquals(2, getKeyPair.instructions.size());
        assertEquals(Opcodes.ACONST_NULL, getKeyPair.instructions.getFirst().getOpcode());
        assertEquals(Opcodes.ARETURN, getKeyPair.instructions.getLast().getOpcode());
    }

    @Test
    public void matchesOnlyAuthlibServices() {
        AuthlibPatcher patcher = new AuthlibPatcher();
        assertTrue(patcher.matches(SESSION_SERVICE + ".class"));
        assertTrue(patcher.matches(USER_API_SERVICE + ".class"));
        assertFalse(patcher.matches("com/example/Other.class"));
    }

    @Test
    public void leavesOtherClassesUntouched() {
        ClassNode cn = classNode("com/example/Other");
        MethodNode joinServer = method("joinServer");
        cn.methods.add(joinServer);

        new AuthlibPatcher().patch(cn);

        assertEquals(1, joinServer.instructions.size());
        assertEquals(Opcodes.NOP, joinServer.instructions.getFirst().getOpcode());
    }

    private static ClassNode classNode(String name) {
        ClassNode cn = new ClassNode();
        cn.name = name;
        return cn;
    }

    private static MethodNode method(String name) {
        MethodNode mn = new MethodNode(Opcodes.ACC_PUBLIC, name, "()V", null, null);
        mn.instructions.add(new InsnNode(Opcodes.NOP));
        return mn;
    }
}
