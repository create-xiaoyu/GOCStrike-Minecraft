package com.xiaoyu.gocstrike.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class DropTransformer implements IClassTransformer {
    private static final String DROP = "net.minecraft.entity.item.EntityItem";
    private static final String DAMAGE = "Lnet/minecraft/util/DamageSource;";
    private static final String HOOK = "com/xiaoyu/gocstrike/ForgeItemDamage";

    @Override
    public byte[] transform(String name, String transformedName, byte[] data) {
        if (data == null || !DROP.equals(transformedName)) {
            return data;
        }
        ClassNode entity = new ClassNode();
        new ClassReader(data).accept(entity, 0);
        for (Object entry : entity.methods) {
            MethodNode method = (MethodNode) entry;
            if (!method.desc.equals("(" + DAMAGE + "F)Z")
                    || !("func_70097_a".equals(method.name) || "attackEntityFrom".equals(method.name))) {
                continue;
            }
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (!(instruction instanceof MethodInsnNode)) {
                    continue;
                }
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.getOpcode() == Opcodes.INVOKESTATIC && HOOK.equals(call.owner)) {
                    return data;
                }
                // 只拦截掉落物对自身的免伤检查，不改写其他模组对别的实体的调用。
                if (call.getOpcode() != Opcodes.INVOKEVIRTUAL || !call.owner.equals(entity.name)) {
                    continue;
                }
                boolean legacy = call.desc.equals("()Z")
                        && ("func_85032_ar".equals(call.name) || "isEntityInvulnerable".equals(call.name));
                boolean modern = call.desc.equals("(" + DAMAGE + ")Z")
                        && ("func_180431_b".equals(call.name) || "isEntityInvulnerable".equals(call.name));
                if (!legacy && !modern) {
                    continue;
                }
                if (legacy) {
                    // 1.7.10 的原版判定无参，需从 attackEntityFrom 的第一个参数取得伤害来源。
                    method.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 1));
                }
                String descriptor = "(L" + entity.name + ";" + DAMAGE + ")Z";
                method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK,
                        "isInvulnerableTo", descriptor, false));
                ClassWriter output = new ClassWriter(legacy ? ClassWriter.COMPUTE_MAXS : 0);
                entity.accept(output);
                return output.toByteArray();
            }
        }
        throw new IllegalStateException("Cannot locate the Minecraft dropped item damage check");
    }
}
