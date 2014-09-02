package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class WorldEventS2CPacket implements Packet {
    private int eventId;
    private BlockPos pos;
    private int data;
    private boolean global;

    public WorldEventS2CPacket() {
    }

    public WorldEventS2CPacket(int var1, BlockPos var2, int var3, boolean var4) {
        this.eventId = var1;
        this.pos = var2;
        this.data = var3;
        this.global = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.eventId = var1.readInt();
        this.pos = var1.readBlockPos();
        this.data = var1.readInt();
        this.global = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.eventId);
        var1.writeBlockPos(this.pos);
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
    public BlockPos getPos() {
        return this.pos;
    }
}

