package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.ItemStack;

public class ClientboundContainerSetContentPacket implements Packet<ClientGamePacketListener> {
    private final int containerId;
    private final List<ItemStack> items;

    public ClientboundContainerSetContentPacket(int containerId, NonNullList<ItemStack> items) {
        this.containerId = containerId;
        this.items = NonNullList.withSize(items.size(), ItemStack.EMPTY);

        for (int i = 0; i < this.items.size(); i++) {
            this.items.set(i, items.get(i).copy());
        }
    }

    public ClientboundContainerSetContentPacket(FriendlyByteBuf buffer) {
        this.containerId = buffer.readUnsignedByte();
        int i = buffer.readShort();
        this.items = NonNullList.withSize(i, ItemStack.EMPTY);

        for (int j = 0; j < i; j++) {
            this.items.set(j, buffer.readItem());
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeByte(this.containerId);
        buffer.writeShort(this.items.size());

        for (ItemStack itemStack : this.items) {
            buffer.writeItem(itemStack);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleContainerContent(this);
    }

    public int getContainerId() {
        return this.containerId;
    }

    public List<ItemStack> getItems() {
        return this.items;
    }
}

