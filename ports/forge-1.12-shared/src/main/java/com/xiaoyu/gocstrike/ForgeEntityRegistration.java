package com.xiaoyu.gocstrike;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityRegistry;

final class ForgeEntityRegistration {
    private ForgeEntityRegistration() {
    }

    static void register(GOCStrike mod, RegistryEvent.Register<EntityEntry> event) {
        // 这两个构建还没有 EntityEntryBuilder，由原注册方法同时写入实体条目和生成包编号。
        EntityRegistry.registerModEntity(new ResourceLocation(GOCStrike.MODID, "thaumaturgic_strike"),
                StrikeEntity.class, "thaumaturgic_strike", 0, mod, 512, 20, false);
        EntityRegistry.registerModEntity(new ResourceLocation(GOCStrike.MODID, "damocles_sword"),
                DamoclesEntity.class, "damocles_sword", 1, mod, 256, 1, true);
    }
}
