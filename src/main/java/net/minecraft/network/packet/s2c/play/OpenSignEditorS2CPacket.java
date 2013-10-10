package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class OpenSignEditorS2CPacket extends Packet {
    public int action;
    public int x;
    public int y;
    public int z;

    public OpenSignEditorS2CPacket() {
    }

    public OpenSignEditorS2CPacket(int var1, int var2, int var3, int var4) {
        this.action = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleOpenSignEditor(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.action = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.action);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }
}

