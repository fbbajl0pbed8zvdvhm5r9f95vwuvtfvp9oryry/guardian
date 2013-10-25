package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ConfirmGuiActionC2SPacket extends Packet {
    private int windowId;
    private short actionId;
    private boolean accepted;

    public ConfirmGuiActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ConfirmGuiActionC2SPacket(int var1, short var2, boolean var3) {
        this.windowId = var1;
        this.actionId = var2;
        this.accepted = var3;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onConfirmTransaction(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.windowId = var1.readByte();
        this.actionId = var1.readShort();
        this.accepted = var1.readByte() != 0;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.windowId);
        var1.writeShort(this.actionId);
        var1.writeByte(this.accepted ? 1 : 0);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, uid=%d, accepted=%b", this.windowId, this.actionId, this.accepted);
    }

    public int getWindowId() {
        return this.windowId;
    }

    public short getSyncId() {
        return this.actionId;
    }
}

