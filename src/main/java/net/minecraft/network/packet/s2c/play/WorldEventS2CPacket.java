package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class WorldEventS2CPacket extends Packet {
    private int event;
    private BlockPos pos;
    private int data;
    private boolean global;

    public WorldEventS2CPacket() {
    }

    public WorldEventS2CPacket(int var1, BlockPos var2, int var3, boolean var4) {
        this.event = var1;
        this.pos = var2;
        this.data = var3;
        this.global = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.event = var1.readInt();
        int var2 = var1.readInt();
        int var3 = var1.readByte() & 255;
        int var4 = var1.readInt();
        this.pos = new BlockPos(var2, var3, var4);
        this.data = var1.readInt();
        this.global = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.event);
        var1.writeInt(this.pos.getX());
        var1.writeByte(this.pos.getY() & 0xFF);
        var1.writeInt(this.pos.getZ());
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
    public BlockPos getPos() {
        return this.pos;
    }
}

