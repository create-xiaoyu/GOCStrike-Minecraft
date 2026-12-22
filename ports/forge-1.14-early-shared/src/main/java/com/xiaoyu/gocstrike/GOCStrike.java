package com.xiaoyu.gocstrike;

import java.util.function.Supplier;

import com.xiaoyu.gocstrike.client.DamoclesItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class GOCStrike {
    public static final String MODID = "gocstrike";
    public static final Logger LOGGER = LogManager.getLogger(GOCStrike.class);
    private static Item strikeItem;
    private static Item swordItem;
    private static EntityType<StrikeEntity> strike;
    private static EntityType<DamoclesEntity> sword;

    public static final Supplier<Item> THAUMATURGIC_STRIKE = () -> strikeItem;
    public static final Supplier<Item> DAMOCLES_SWORD = () -> swordItem;
    public static final Supplier<EntityType<StrikeEntity>> STRIKE = () -> strike;
    public static final Supplier<EntityType<DamoclesEntity>> DAMOCLES = () -> sword;

    private GOCStrike() {
    }

    static void register(IEventBus modBus) {
        modBus.addGenericListener(Item.class, GOCStrike::registerItems);
        modBus.addGenericListener(EntityType.class, GOCStrike::registerEntities);
    }

    private static void registerItems(RegistryEvent.Register<Item> event) {
        strikeItem = new StrikeItem(ForgePlatform.itemProperties().stacksTo(1));
        strikeItem.setRegistryName(id("thaumaturgic_strike"));
        // 旧版 Forge 尚未支持新版 OBJ JSON 加载器，直接用原网格绘制物品。
        swordItem = new DamoclesItem(ForgePlatform.itemProperties().stacksTo(1)
                .setTEISR(() -> DamoclesItemRenderer::new));
        swordItem.setRegistryName(id("damocles_sword"));
        event.getRegistry().registerAll(strikeItem, swordItem);
    }

    private static void registerEntities(RegistryEvent.Register<EntityType<?>> event) {
        strike = EntityType.Builder.<StrikeEntity>of(StrikeEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F).setTrackingRange(32).setUpdateInterval(20)
                .noSave().noSummon().fireImmune().build(id("thaumaturgic_strike").toString());
        strike.setRegistryName(id("thaumaturgic_strike"));
        sword = EntityType.Builder.<DamoclesEntity>of(DamoclesEntity::new, MobCategory.MISC)
                .sized(0.1F, 0.1F).setTrackingRange(16).setUpdateInterval(1)
                .noSave().noSummon().fireImmune().build(id("damocles_sword").toString());
        sword.setRegistryName(id("damocles_sword"));
        event.getRegistry().registerAll(strike, sword);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
