package com.xiaoyu.gocstrike.client;

import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

final class EffectEntityRenderer extends Render {
    EffectEntityRenderer(RenderManager manager) {
        super(manager);
    }

    @Override
    public boolean shouldRender(Entity entity, ICamera camera, double x, double y, double z) {
        return false;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}
