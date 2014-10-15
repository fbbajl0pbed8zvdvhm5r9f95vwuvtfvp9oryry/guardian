package net.minecraft.network.packet.s2c.play;

import com.google.common.base.Objects;
import com.mojang.authlib.GameProfile;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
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

    @Override
    public String toString() {
        return Objects.toStringHelper(this)
            .add("latency", this.ping)
            .add("gameMode", this.gameMode)
            .add("profile", this.profile)
            .add("displayName", this.displayName == null ? null : Text__Serializer.toJson(this.displayName))
            .toString();
    }
}

