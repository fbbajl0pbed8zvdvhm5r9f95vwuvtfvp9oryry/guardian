package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PlayerListS2CPacket extends Packet {
    private String field_2597;
    private boolean field_2598;
    private int field_2599;

    public PlayerListS2CPacket() {
    }

    public PlayerListS2CPacket(String var1, boolean var2, int var3) {
        this.field_2597 = var1;
        this.field_2598 = var2;
        this.field_2599 = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_2597 = var1.readString(16);
        this.field_2598 = var1.readBoolean();
        this.field_2599 = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.field_2597);
        var1.writeBoolean(this.field_2598);
        var1.writeShort(this.field_2599);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlayerList(this);
    }

    @Environment(EnvType.CLIENT)
    public String method_7832() {
        return this.field_2597;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_7833() {
        return this.field_2598;
    }

    @Environment(EnvType.CLIENT)
    public int method_7834() {
        return this.field_2599;
    }
}

