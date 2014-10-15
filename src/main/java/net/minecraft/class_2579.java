package net.minecraft;

import com.google.common.base.Objects;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

public class class_2579 {
    private final int field_11645;
    private final GameMode field_11646;
    private final GameProfile field_11647;
    private final Text field_11648;

    public class_2579(PlayerListS2CPacket var1, GameProfile var2, int var3, GameMode var4, Text var5) {
        this.field_11644 = var1;
        this.field_11647 = var2;
        this.field_11645 = var3;
        this.field_11646 = var4;
        this.field_11648 = var5;
    }

    public GameProfile method_10671() {
        return this.field_11647;
    }

    public int method_10672() {
        return this.field_11645;
    }

    public GameMode method_10673() {
        return this.field_11646;
    }

    public Text method_10674() {
        return this.field_11648;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this)
            .add("latency", this.field_11645)
            .add("gameMode", this.field_11646)
            .add("profile", this.field_11647)
            .add("displayName", this.field_11648 == null ? null : class_1983.method_7476(this.field_11648))
            .toString();
    }
}

