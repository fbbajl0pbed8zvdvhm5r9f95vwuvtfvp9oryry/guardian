package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class WorldEventS2CPacket extends Packet {
    public int eventId;
    public int data;
    public int x;
    public int y;
    public int z;
    private boolean global;

    public WorldEventS2CPacket() {
    }

    public WorldEventS2CPacket(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        this.eventId = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.data = var5;
        this.global = var6;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.eventId = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readByte() & 255;
        this.z = var1.readInt();
        this.data = var1.readInt();
        this.global = var1.readBoolean();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.eventId);
        var1.writeInt(this.x);
        var1.writeByte(this.y & 0xFF);
        var1.writeInt(this.z);
        var1.writeInt(this.data);
        var1.writeBoolean(this.global);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onWorldEvent(this);
    }

    @Override
    public int getSize() {
        return 21;
    }

    @Environment(EnvType.CLIENT)
    public boolean isGlobal() {
        return this.global;
    }
}

