var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');

function redirect(node, methodDescriptor, originalNames, originalDescriptor, hook, replacement) {
    var methods = node.methods.iterator();
    while (methods.hasNext()) {
        var method = methods.next();
        if (method.desc !== methodDescriptor) {
            continue;
        }
        var instructions = method.instructions.iterator();
        while (instructions.hasNext()) {
            var call = instructions.next();
            if (call.getOpcode() === Opcodes.INVOKESTATIC && call.owner === hook && call.name === replacement) {
                return node;
            }
            if (call.getOpcode() === Opcodes.INVOKEVIRTUAL && call.desc === originalDescriptor
                    && originalNames.indexOf(call.name) >= 0) {
                var descriptor = '(L' + call.owner + ';' + call.desc.substring(1);
                method.instructions.set(call,
                        new MethodInsnNode(Opcodes.INVOKESTATIC, hook, replacement, descriptor, false));
                return node;
            }
        }
    }
    throw new Error('GOC Strike could not locate ' + replacement + ' in ' + node.name);
}

function initializeCoreMod() {
    return {
        'locked_chunk': {
            'target': {'type': 'CLASS', 'name': 'net.minecraft.world.dimension.Dimension'},
            'transformer': function (node) {
                // 仅替换卸载判定中对强制区块的查询，保持 /forceload 的查询与存档行为。
                return redirect(node, '(II)Z', ['func_212416_f'], '(II)Z',
                        'com/xiaoyu/gocstrike/LockedChunk', 'keepLoaded');
            }
        },
        'strike_item_fire': {
            'target': {'type': 'CLASS', 'name': 'net.minecraft.entity.item.EntityItem'},
            'transformer': function (node) {
                return redirect(node, '(Lnet/minecraft/util/DamageSource;F)Z',
                        ['func_180431_b', 'isInvulnerableTo'], '(Lnet/minecraft/util/DamageSource;)Z',
                        'com/xiaoyu/gocstrike/ForgeItemDamage', 'isInvulnerableTo');
            }
        }
    };
}
