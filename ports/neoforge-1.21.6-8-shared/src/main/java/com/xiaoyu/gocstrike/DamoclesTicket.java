package com.xiaoyu.gocstrike;

import net.minecraft.server.level.TicketType;

final class DamoclesTicket {
    static final boolean REQUIRES_EMPTY_TIMER_RESET = true;

    private DamoclesTicket() {
    }

    static TicketType create() {
        return new TicketType(20 * 90, false, TicketType.TicketUse.LOADING_AND_SIMULATION);
    }
}
