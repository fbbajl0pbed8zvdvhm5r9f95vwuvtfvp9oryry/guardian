package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class WorldEventS2CPacket extends Packet {
    private int eventId;
    private int data;
    private int field_8653;
    private int field_8654;
    private int field_8655;
    private boolean global;

    public WorldEventS2CPacket() {
    }

    public WorldEventS2CPacket(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        this.eventId = var1;
        this.field_8653 = var2;
        this.field_8654 = var3;
        this.field_8655 = var4;
        this.data = var5;
        this.global = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.eventId = var1.readInt();
        this.field_8653 = var1.readInt();
        this.field_8654 = var1.readByte() & 255;
        this.field_8655 = var1.readInt();
        this.data = var1.readInt();
        this.global = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.eventId);
        var1.writeInt(this.field_8653);
        var1.writeByte(this.field_8654 & 0xFF);
        var1.writeInt(this.field_8655);
        var1.writeInt(this.data);
        var1.writeBoolean(this.global);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onWorldEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean isGlobal() {
        return this.global;
    }

    @Environment(EnvType.CLIENT)
    public int getEventId() {
        return this.eventId;
    }

    @Environment(EnvType.CLIENT)
    public int getEffectData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public int method_7775() {
        return this.field_8653;
    }

    @Environment(EnvType.CLIENT)
    public int method_7776() {
        return this.field_8654;
    }

    @Environment(EnvType.CLIENT)
    public int method_7777() {
        return this.field_8655;
    }
}

