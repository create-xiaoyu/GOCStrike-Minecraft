package com.xiaoyu.gocstrike;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GOCStrike.MODID)
public final class ForgeEntrypoint {
    public ForgeEntrypoint() {
        GOCStrike.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
