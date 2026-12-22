package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import com.xiaoyu.gocstrike.CommonProxy;
import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.TimedEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import paulscode.sound.SoundSystemException;

public final class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        // 首次烘焙早于 FMLInitializationEvent，必须先注册模型与纹理事件。
        try {
            DamoclesMesh sword = new DamoclesMesh();
            MinecraftForge.EVENT_BUS.register(new ForgeSwordItemModel(sword));
            MinecraftForge.EVENT_BUS.register(new LegacyRenderEvents(sword));
            LegacyAudio audio = new LegacyAudio();
            MinecraftForge.EVENT_BUS.register(audio);
            // 1.8 的客户端刻在独立的 FML 事件总线上发布，1.8.8 起两者共用同一实例。
            EventBus ticks = FMLCommonHandler.instance().bus();
            if (ticks != MinecraftForge.EVENT_BUS) {
                ticks.register(audio);
            }
        } catch (IOException | SoundSystemException exception) {
            throw new IllegalStateException("Cannot initialize GOC Strike client effects", exception);
        }
    }

    @Override
    public void init() {
        Minecraft game = Minecraft.getMinecraft();
        RenderManager manager = game.getRenderManager();
        manager.entityRenderMap.put(TimedEntity.class, new EffectEntityRenderer(manager));
        ItemModelMesher models = game.getRenderItem().getItemModelMesher();
        models.register(GOCStrike.STRIKE_ITEM, 0, new ModelResourceLocation("gocstrike:thaumaturgic_strike", "inventory"));
        models.register(GOCStrike.DAMOCLES_ITEM, 0, ForgeSwordItemModel.KEY);
    }
}
