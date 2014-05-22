package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Entry;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class PlayerInfo {
    private final GameProfile profile;
    private WorldSettings__GameMode gameMode;
    private int ping;

    public PlayerInfo(GameProfile var1) {
        this.profile = var1;
    }

    public PlayerInfo(PlayerInfoS2CPacket__Entry var1) {
        this.profile = var1.getProfile();
        this.gameMode = var1.getGameMode();
        this.ping = var1.getPing();
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }

    public int getPing() {
        return this.ping;
    }

    protected void setGameMode(WorldSettings__GameMode var1) {
        this.gameMode = var1;
    }

    protected void setPing(int var1) {
        this.ping = var1;
    }
}

