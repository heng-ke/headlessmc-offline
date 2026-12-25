package io.github.headlesshq.headlessmc.patcher.authlib;

import io.github.headlesshq.headlessmc.patcher.asm.AbstractClassPatcher;
import jakarta.enterprise.context.Dependent;
import lombok.extern.slf4j.Slf4j;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Patches Mojang's authlib so offline/invalid accounts can join servers.
 *
 * <p>{@code YggdrasilMinecraftSessionService.joinServer()} is replaced with a no-op, so the
 * client does not contact Mojang's session servers. {@code YggdrasilUserApiService.getKeyPair()}
 * is replaced with {@code null}, so chat signing is skipped instead of failing with a 401.</p>
 */
@Slf4j
@Dependent
public class AuthlibPatcher extends AbstractClassPatcher {
    private static final String SESSION_SERVICE = "com/mojang/authlib/yggdrasil/YggdrasilMinecraftSessionService";
    private static final String USER_API_SERVICE = "com/mojang/authlib/yggdrasil/YggdrasilUserApiService";

    @Override
    public void patch(ClassNode classNode) {
        if (SESSION_SERVICE.equals(classNode.name)) {
            for (MethodNode method : classNode.methods) {
                if ("joinServer".equals(method.name)) {
                    log.info("Patching {} to no-op for offline server support", classNode.name + "." + method.name);
                    InsnList insns = new InsnList();
                    insns.add(new InsnNode(Opcodes.RETURN));
                    replace(method, insns);
                }
            }
        } else if (USER_API_SERVICE.equals(classNode.name)) {
            for (MethodNode method : classNode.methods) {
                if ("getKeyPair".equals(method.name)) {
                    log.info("Patching {} to return null for offline server support", classNode.name + "." + method.name);
                    InsnList insns = new InsnList();
                    insns.add(new InsnNode(Opcodes.ACONST_NULL));
                    insns.add(new InsnNode(Opcodes.ARETURN));
                    replace(method, insns);
                }
            }
        }
    }

    private void replace(MethodNode method, InsnList insns) {
        method.instructions = insns;
        method.tryCatchBlocks = new ArrayList<>();
        method.localVariables = new ArrayList<>();
        method.parameters = new ArrayList<>();
        method.visitMaxs(0, 0);
    }

    @Override
    public boolean matches(String entry) {
        String name = classFileAsClassName(entry);
        return SESSION_SERVICE.equals(name) || USER_API_SERVICE.equals(name);
    }

    @Override
    protected boolean shouldPatch(Path library) {
        return library.toString().toLowerCase(Locale.ENGLISH).contains("authlib");
    }

    @Override
    public String name() {
        return NO_AUTH;
    }

    @Override
    public long version() {
        return 0;
    }
}
