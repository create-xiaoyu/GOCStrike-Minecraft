package com.xiaoyu.gocstrike;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

import static com.xiaoyu.gocstrike.GOCStrike.MODID;

final class ForgeEntityRegistration {
    private ForgeEntityRegistration() {
    }

    static void register(GOCStrike mod, RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.create().entity(StrikeEntity.class)
                .id(new ResourceLocation(MODID, "thaumaturgic_strike"), 0).name("thaumaturgic_strike")
                .tracker(512, 20, false).build());
        event.getRegistry().register(EntityEntryBuilder.create().entity(DamoclesEntity.class)
                .id(new ResourceLocation(MODID, "damocles_sword"), 1).name("damocles_sword")
                .tracker(256, 1, true).build());
    }
}
