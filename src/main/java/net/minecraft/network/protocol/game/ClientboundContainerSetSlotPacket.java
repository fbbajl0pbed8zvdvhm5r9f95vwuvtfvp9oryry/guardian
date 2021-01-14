package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.ItemStack;

public class ClientboundContainerSetSlotPacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private int slot;
    private ItemStack itemStack = ItemStack.EMPTY;

    public ClientboundContainerSetSlotPacket() {
    }

    public ClientboundContainerSetSlotPacket(int i, int j, ItemStack itemStack) {
        this.containerId = i;
        this.slot = j;
        this.itemStack = itemStack.copy();
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleContainerSetSlot(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readByte();
        this.slot = friendlyByteBuf.readShort();
        this.itemStack = friendlyByteBuf.readItem();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeByte(this.containerId);
        buffer.writeShort(this.slot);
        buffer.writeItem(this.itemStack);
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.itemStack;
    }
}

