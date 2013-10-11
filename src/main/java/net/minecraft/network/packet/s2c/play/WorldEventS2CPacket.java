package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class WorldEventS2CPacket extends Packet {
    private int event;
    private int data;
    private int x;
    private int y;
    private int z;
    private boolean global;

    public WorldEventS2CPacket() {
    }

    public WorldEventS2CPacket(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        this.event = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.data = var5;
        this.global = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.event = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readByte() & 255;
        this.z = var1.readInt();
        this.data = var1.readInt();
        this.global = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.event);
        var1.writeInt(this.x);
        var1.writeByte(this.y & 0xFF);
        var1.writeInt(this.z);
        var1.writeInt(this.data);
        var1.writeBoolean(this.global);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean isGlobal() {
        return this.global;
    }

    @Environment(EnvType.CLIENT)
    public int getEvent() {
        return this.event;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }
}

