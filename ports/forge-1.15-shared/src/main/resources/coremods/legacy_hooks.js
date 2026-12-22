var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');

function redirectScoreStream(soundEngine) {
    var play = 'func_148611_c';
    var getStream = 'func_217917_b';
    var hook = 'com/xiaoyu/gocstrike/client/ForgeScoreStream';
    var methods = soundEngine.methods.iterator();
    while (methods.hasNext()) {
        var method = methods.next();
        if (method.name !== play && method.name !== 'play') {
            continue;
        }
        var sound = method.desc;
        if (!sound.endsWith(';)V')) {
            continue;
        }
        var instructions = method.instructions.iterator();
        while (instructions.hasNext()) {
            var call = instructions.next();
            if (call.getOpcode() === Opcodes.INVOKESTATIC && call.owner === hook && call.name === 'open') {
                return soundEngine;
            }
            if (call.getOpcode() !== Opcodes.INVOKEVIRTUAL || (call.name !== getStream && call.name !== 'getStream')
                    || !call.desc.endsWith(';)Ljava/util/concurrent/CompletableFuture;')) {
                continue;
            }
            // 保留原版加载与循环处理，只把声音实例传给流打开方法，以便配乐从当前演出位置开始。
            var close = call.desc.indexOf(')');
            var descriptor = '(L' + call.owner + ';' + call.desc.substring(1, close)
                    + sound.substring(1, sound.indexOf(')')) + call.desc.substring(close);
            method.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 1));
            method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, hook, 'open', descriptor, false));
            return soundEngine;
        }
    }
    throw new Error('GOC Strike could not locate the streaming sound call');
}

function protectDroppedStrike(itemEntity) {
    var hurt = 'func_70097_a';
    var invulnerable = 'func_180431_b';
    var hook = 'com/xiaoyu/gocstrike/ForgeItemDamage';
    var methods = itemEntity.methods.iterator();
    while (methods.hasNext()) {
        var method = methods.next();
        if ((method.name !== hurt && method.name !== 'hurt') || !method.desc.endsWith(';F)Z')) {
            continue;
        }
        var instructions = method.instructions.iterator();
        while (instructions.hasNext()) {
            var call = instructions.next();
            if (call.getOpcode() === Opcodes.INVOKESTATIC && call.owner === hook && call.name === 'isInvulnerableTo') {
                return itemEntity;
            }
            if (call.getOpcode() === Opcodes.INVOKEVIRTUAL && (call.name === invulnerable || call.name === 'isInvulnerableTo')
                    && call.desc.endsWith(';)Z')) {
                // 1.15 尚无物品防火属性，沿用掉落物原有的免伤分支。
                var descriptor = '(L' + itemEntity.name + ';' + call.desc.substring(1);
                method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, hook, 'isInvulnerableTo', descriptor, false));
                return itemEntity;
            }
        }
    }
    throw new Error('GOC Strike could not locate the dropped item damage check');
}

function forClass(name, transformer) {
    return { 'target': { 'type': 'CLASS', 'name': name }, 'transformer': transformer };
}

function initializeCoreMod() {
    return {
        'score_stream': forClass('net.minecraft.client.audio.SoundEngine', redirectScoreStream),
        'score_stream_dev': forClass('net.minecraft.client.sounds.SoundEngine', redirectScoreStream),
        'strike_item_fire': forClass('net.minecraft.entity.item.ItemEntity', protectDroppedStrike),
        'strike_item_fire_dev': forClass('net.minecraft.world.entity.item.ItemEntity', protectDroppedStrike)
    };
}
