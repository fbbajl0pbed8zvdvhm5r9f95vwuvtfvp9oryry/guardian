package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class BlockMiningProgressS2CPacket extends Packet {
    private int id;
    private int x;
    private int y;
    private int z;
    private int progress;

    public BlockMiningProgressS2CPacket() {
    }

    public BlockMiningProgressS2CPacket(int var1, int var2, int var3, int var4, int var5) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.progress = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.progress = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.progress);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockMiningProgress(this);
    }

    @Environment(EnvType.CLIENT)
    public int getPlayerId() {
        return this.id;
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

    @Environment(EnvType.CLIENT)
    public int getProgress() {
        return this.progress;
    }
}

