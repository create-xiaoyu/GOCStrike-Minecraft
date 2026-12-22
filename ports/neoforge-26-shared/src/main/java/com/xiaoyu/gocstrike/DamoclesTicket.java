package com.xiaoyu.gocstrike;

import net.minecraft.server.level.TicketType;

final class DamoclesTicket {
    static final boolean REQUIRES_EMPTY_TIMER_RESET = false;

    private DamoclesTicket() {
    }

    static TicketType create() {
        return new TicketType(20 * 90, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION
                | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);
    }
}
