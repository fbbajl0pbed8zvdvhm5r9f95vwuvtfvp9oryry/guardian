package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class SpawnPointS2CPacket extends Packet {
    private int x;
    private int y;
    private int z;

    public SpawnPointS2CPacket() {
    }

    public SpawnPointS2CPacket(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSpawnPoint(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return false;
    }

    @Override
    public String asString() {
        return String.format("x=%d, y=%d, z=%d", this.x, this.y, this.z);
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

