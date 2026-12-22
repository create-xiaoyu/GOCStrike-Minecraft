package com.xiaoyu.gocstrike;

import com.xiaoyu.gocstrike.client.DamoclesItemRenderer;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(GOCStrike.MODID)
public final class GOCStrike {
    public static final String MODID = "gocstrike";
    public static final Logger LOGGER = LogManager.getLogger(MODID);
    static Item strikeItem;
    static EntityType<StrikeEntity> STRIKE;
    static EntityType<DamoclesEntity> DAMOCLES;
    public static SoundEvent EMPLACEMENT_SCORE;
    public static SoundEvent DAMOCLES_SCORE;

    public GOCStrike() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addGenericListener(Item.class, this::registerItems);
        bus.addGenericListener(EntityType.class, this::registerEntities);
        bus.addGenericListener(SoundEvent.class, this::registerSounds);
        MinecraftForge.EVENT_BUS.addListener((WorldEvent.Unload event) -> {
            if (event.getWorld() instanceof WorldServer) {
                LockedChunk.unload((WorldServer) event.getWorld());
            }
        });
    }

    private void registerItems(RegistryEvent.Register<Item> event) {
        strikeItem = new RitualItem(false, itemProperties()).setRegistryName(id("thaumaturgic_strike"));
        Item sword = new RitualItem(true, itemProperties().setTEISR(() -> DamoclesItemRenderer::new))
                .setRegistryName(id("damocles_sword"));
        event.getRegistry().registerAll(strikeItem, sword);
    }

    private void registerEntities(RegistryEvent.Register<EntityType<?>> event) {
        STRIKE = EntityType.Builder.create(StrikeEntity.class, StrikeEntity::new)
                .disableSerialization().disableSummoning().tracker(512, 20, false)
                .build("thaumaturgic_strike");
        DAMOCLES = EntityType.Builder.create(DamoclesEntity.class, DamoclesEntity::new)
                .disableSerialization().disableSummoning().tracker(256, 1, true)
                .build("damocles_sword");
        STRIKE.setRegistryName(id("thaumaturgic_strike"));
        DAMOCLES.setRegistryName(id("damocles_sword"));
        event.getRegistry().registerAll(STRIKE, DAMOCLES);
    }

    private void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        EMPLACEMENT_SCORE = sound("emplacement_score");
        DAMOCLES_SCORE = sound("damocles_score");
        event.getRegistry().registerAll(EMPLACEMENT_SCORE, DAMOCLES_SCORE);
    }

    private static Item.Properties itemProperties() {
        return new Item.Properties().maxStackSize(1).group(ItemGroup.TOOLS);
    }

    private static SoundEvent sound(String path) {
        ResourceLocation id = id(path);
        return new SoundEvent(id).setRegistryName(id);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
