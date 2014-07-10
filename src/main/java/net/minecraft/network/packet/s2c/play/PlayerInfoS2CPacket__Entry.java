package net.minecraft.network.packet.s2c.play;

import com.mojang.authlib.GameProfile;
import net.minecraft.text.Text;
import net.minecraft.world.WorldSettings__GameMode;

public class PlayerInfoS2CPacket__Entry {
    private final int ping;
    private final WorldSettings__GameMode gameMode;
    private final GameProfile profile;
    private final Text displayName;

    public PlayerInfoS2CPacket__Entry(PlayerInfoS2CPacket var1, GameProfile var2, int var3, WorldSettings__GameMode var4, Text var5) {
        this.f_94151913 = var1;
        this.profile = var2;
        this.ping = var3;
        this.gameMode = var4;
        this.displayName = var5;
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public int getPing() {
        return this.ping;
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }

    public Text getDisplayName() {
        return this.displayName;
    }
}

