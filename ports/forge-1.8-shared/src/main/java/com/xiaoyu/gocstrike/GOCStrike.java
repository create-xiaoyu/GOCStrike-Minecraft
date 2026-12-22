package com.xiaoyu.gocstrike;

import net.minecraft.item.Item;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = GOCStrike.MODID, name = "GOC Strike", useMetadata = true, acceptedMinecraftVersions = "[" + Loader.MC_VERSION + "]")
public final class GOCStrike {
    public static final String MODID = "gocstrike";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.xiaoyu.gocstrike.client.ClientProxy", serverSide = "com.xiaoyu.gocstrike.CommonProxy")
    public static CommonProxy proxy;
    @Mod.Instance(MODID)
    public static GOCStrike instance;
    public static final Item STRIKE_ITEM = new RitualItem(false);
    public static final Item DAMOCLES_ITEM = new RitualItem(true);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerItem(STRIKE_ITEM, "thaumaturgic_strike");
        GameRegistry.registerItem(DAMOCLES_ITEM, "damocles_sword");
        EntityRegistry.registerModEntity(StrikeEntity.class, "thaumaturgic_strike", 0, this, 512, 20, false);
        EntityRegistry.registerModEntity(DamoclesEntity.class, "damocles_sword", 1, this, 256, 1, true);
        ForgeChunkManager.setForcedChunkLoadingCallback(this, (tickets, world) -> {
            for (ForgeChunkManager.Ticket ticket : tickets) {
                ForgeChunkManager.releaseTicket(ticket);
            }
        });
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }

    @Mod.EventHandler
    public void stopping(FMLServerStoppingEvent event) {
        DamoclesEntity.cancelAll();
    }
}
