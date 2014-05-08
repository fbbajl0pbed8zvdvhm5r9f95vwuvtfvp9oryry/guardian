package net.minecraft.network.packet.s2c.play;

import java.util.UUID;
import net.minecraft.world.WorldSettings__GameMode;

public class PlayerInfoS2CPacket__Entry {
    private final UUID uuid;
    private final String name;
    private final int ping;
    private final WorldSettings__GameMode gameMode;

    public PlayerInfoS2CPacket__Entry(PlayerInfoS2CPacket var1, UUID var2, String var3, int var4, WorldSettings__GameMode var5) {
        this.f_94151913 = var1;
        this.uuid = var2;
        this.name = var3;
        this.ping = var4;
        this.gameMode = var5;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public int getPing() {
        return this.ping;
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }
}

