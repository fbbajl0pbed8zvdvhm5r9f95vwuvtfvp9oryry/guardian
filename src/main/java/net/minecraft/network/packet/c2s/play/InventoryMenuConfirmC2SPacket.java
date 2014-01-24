package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class InventoryMenuConfirmC2SPacket extends Packet {
    private int menuId;
    private short actionId;
    private boolean accepted;

    public InventoryMenuConfirmC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public InventoryMenuConfirmC2SPacket(int var1, short var2, boolean var3) {
        this.menuId = var1;
        this.actionId = var2;
        this.accepted = var3;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleInventoryMenuConfirm(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readByte();
        this.actionId = var1.readShort();
        this.accepted = var1.readByte() != 0;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.actionId);
        var1.writeByte(this.accepted ? 1 : 0);
    }

    @Override
    public String asString() {
        return String.format("id=%d, uid=%d, accepted=%b", this.menuId, this.actionId, this.accepted);
    }

    public int getMenuId() {
        return this.menuId;
    }

    public short getActionId() {
        return this.actionId;
    }
}

