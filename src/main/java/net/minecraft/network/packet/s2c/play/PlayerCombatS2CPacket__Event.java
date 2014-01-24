package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import java.util.Map;

public enum PlayerCombatS2CPacket__Event {
    ENTER_COMBAT(0),
    END_COMBAT(1),
    ENTITY_DIED(2);

    public static final Map BY_ID = Maps.newHashMap();
    public final int id;

    PlayerCombatS2CPacket__Event(int var3) {
        this.id = var3;
    }

    static {
        for (PlayerCombatS2CPacket__Event var3 : values()) {
            BY_ID.put(var3.id, var3);
        }
    }
}

