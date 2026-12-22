package com.xiaoyu.gocstrike;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraft.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = GOCStrike.MODID, name = "GOC Strike", useMetadata = true, acceptedMinecraftVersions = ForgeLegacyApi.ACCEPTED_MINECRAFT_VERSIONS)
public final class GOCStrike {
    public static final String MODID = "gocstrike";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.xiaoyu.gocstrike.client.ClientProxy", serverSide = "com.xiaoyu.gocstrike.CommonProxy")
    public static CommonProxy proxy;
    @Mod.Instance(MODID)
    public static GOCStrike instance;
    public static final Item STRIKE_ITEM = createItem(false, "thaumaturgic_strike");
    public static final Item DAMOCLES_ITEM = createItem(true, "damocles_sword");

    public static final SoundEvent EMPLACEMENT_SCORE = createSound("emplacement_score");
    public static final SoundEvent DAMOCLES_SCORE = createSound("damocles_score");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // 1.10 尚无注册事件，两个版本都在 preInit 注册，随后客户端才能绑定物品模型。
        GameRegistry.register(STRIKE_ITEM);
        GameRegistry.register(DAMOCLES_ITEM);
        GameRegistry.register(EMPLACEMENT_SCORE);
        GameRegistry.register(DAMOCLES_SCORE);
        // 旧接口自动添加模组前缀，两个网络编号须与其他移植版本保持一致。
        EntityRegistry.registerModEntity(StrikeEntity.class, "thaumaturgic_strike", 0, this, 512, 20, false);
        EntityRegistry.registerModEntity(DamoclesEntity.class, "damocles_sword", 1, this, 256, 1, true);
        // 演出不写入存档，重载的旧票据也不重新强制加载。
        ForgeChunkManager.setForcedChunkLoadingCallback(this, (tickets, world) -> {
            for (ForgeChunkManager.Ticket ticket : tickets) {
                ForgeChunkManager.releaseTicket(ticket);
            }
        });
        proxy.init();
    }

    private static Item createItem(boolean sword, String name) {
        return new RitualItem(sword).setRegistryName(MODID, name).setTranslationKey(MODID + "." + name);
    }

    private static SoundEvent createSound(String name) {
        ResourceLocation id = new ResourceLocation(MODID, name);
        return new SoundEvent(id).setRegistryName(id);
    }

    @Mod.EventHandler
    public void stopping(FMLServerStoppingEvent event) {
        DamoclesEntity.cancelAll();
    }
}
