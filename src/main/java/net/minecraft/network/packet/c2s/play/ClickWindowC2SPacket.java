package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ClickWindowC2SPacket extends Packet {
    private int syncId;
    private int slot;
    private int button;
    private short transactionId;
    private ItemStack selectedStack;
    private int actionType;

    public ClickWindowC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClickWindowC2SPacket(int var1, int var2, int var3, int var4, ItemStack var5, short var6) {
        this.syncId = var1;
        this.slot = var2;
        this.button = var3;
        this.selectedStack = var5 != null ? var5.copy() : null;
        this.transactionId = var6;
        this.actionType = var4;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onClickWindow(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.syncId = var1.readByte();
        this.slot = var1.readShort();
        this.button = var1.readByte();
        this.transactionId = var1.readShort();
        this.actionType = var1.readByte();
        this.selectedStack = var1.readItemStack();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.slot);
        var1.writeByte(this.button);
        var1.writeShort(this.transactionId);
        var1.writeByte(this.actionType);
        var1.writeItemStack(this.selectedStack);
    }

    @Override
    public String dataToString() {
        return this.selectedStack != null
            ? String.format(
                "id=%d, slot=%d, button=%d, type=%d, itemid=%d, itemcount=%d, itemaux=%d",
                this.syncId,
                this.slot,
                this.button,
                this.actionType,
                Item.getRawId(this.selectedStack.getItem()),
                this.selectedStack.count,
                this.selectedStack.getData()
            )
            : String.format("id=%d, slot=%d, button=%d, type=%d, itemid=-1", this.syncId, this.slot, this.button, this.actionType);
    }

    public int getSyncId() {
        return this.syncId;
    }

    public int getSlot() {
        return this.slot;
    }

    public int getButton() {
        return this.button;
    }

    public short getTransactionId() {
        return this.transactionId;
    }

    public ItemStack getSelectedStack() {
        return this.selectedStack;
    }

    public int getActionType() {
        return this.actionType;
    }
}

