package com.xiaoyu.gocstrike.client;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraftforge.client.model.IPerspectiveAwareModel.MapWrapper;

abstract class ForgePerspectiveModel extends MapWrapper {
    ForgePerspectiveModel(IBakedModel display) {
        super(display, getTransforms(display.getItemCameraTransforms()));
    }
}
