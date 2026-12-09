package com.xiaoyu.gocstrike;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

final class ForgeEntityRegistry {
    private ForgeEntityRegistry() {
    }

    static DeferredRegister<EntityType<?>> create() {
        return DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GOCStrike.MODID);
    }
}
