package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;

final class ForgeSwordItemModel {
    private ForgeSwordItemModel() {
    }

    static void register(DamoclesMesh sword) {
        GOCStrike.DAMOCLES_ITEM.setTileEntityItemStackRenderer(new DamoclesItemRenderer(sword));
    }
}
