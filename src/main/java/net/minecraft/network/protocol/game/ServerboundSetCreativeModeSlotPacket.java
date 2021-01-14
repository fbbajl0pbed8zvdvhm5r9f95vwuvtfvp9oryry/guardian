package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.ItemStack;

public class ServerboundSetCreativeModeSlotPacket implements Packet<ServerGamePacketListener> {
    private int slotNum;
    private ItemStack itemStack = ItemStack.EMPTY;

    public ServerboundSetCreativeModeSlotPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundSetCreativeModeSlotPacket(int slotNum, ItemStack itemStack) {
        this.slotNum = slotNum;
        this.itemStack = itemStack.copy();
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleSetCreativeModeSlot(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.slotNum = friendlyByteBuf.readShort();
        this.itemStack = friendlyByteBuf.readItem();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeShort(this.slotNum);
        buffer.writeItem(this.itemStack);
    }

    public int getSlotNum() {
        return this.slotNum;
    }

    public ItemStack getItem() {
        return this.itemStack;
    }
}

