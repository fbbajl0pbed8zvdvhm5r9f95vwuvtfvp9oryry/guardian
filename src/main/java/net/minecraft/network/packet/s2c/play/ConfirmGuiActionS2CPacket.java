package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ConfirmGuiActionS2CPacket extends Packet {
    private int id;
    private short actionId;
    private boolean accepted;

    public ConfirmGuiActionS2CPacket() {
    }

    public ConfirmGuiActionS2CPacket(int var1, short var2, boolean var3) {
        this.id = var1;
        this.actionId = var2;
        this.accepted = var3;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onGuiActionConfirm(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readUnsignedByte();
        this.actionId = var1.readShort();
        this.accepted = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.id);
        var1.writeShort(this.actionId);
        var1.writeBoolean(this.accepted);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, uid=%d, accepted=%b", this.id, this.actionId, this.accepted);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public short getActionId() {
        return this.actionId;
    }

    @Environment(EnvType.CLIENT)
    public boolean wasAccepted() {
        return this.accepted;
    }
}

