package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;

public final class ClientProxy extends ClientEffects {
    @Override
    public void init() {
        for (Item item : new Item[]{GOCStrike.STRIKE_ITEM, GOCStrike.DAMOCLES_ITEM}) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
        super.init();
    }
}
