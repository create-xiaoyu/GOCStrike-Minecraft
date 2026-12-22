package com.xiaoyu.gocstrike.client;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraftforge.client.model.PerspectiveMapWrapper;

abstract class ForgePerspectiveModel extends PerspectiveMapWrapper {
    ForgePerspectiveModel(IBakedModel display) {
        super(display, getTransforms(display.getItemCameraTransforms()));
    }
}
