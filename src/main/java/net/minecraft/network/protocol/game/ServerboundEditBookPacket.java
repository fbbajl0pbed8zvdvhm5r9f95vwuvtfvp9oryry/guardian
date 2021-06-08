package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.ItemStack;

public class ServerboundEditBookPacket implements Packet<ServerGamePacketListener> {
    private final ItemStack book;
    private final boolean signing;
    private final int slot;

    public ServerboundEditBookPacket(ItemStack book, boolean signing, int slot) {
        this.book = book.copy();
        this.signing = signing;
        this.slot = slot;
    }

    public ServerboundEditBookPacket(FriendlyByteBuf buffer) {
        this.book = buffer.readItem();
        this.signing = buffer.readBoolean();
        this.slot = buffer.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeItem(this.book);
        buffer.writeBoolean(this.signing);
        buffer.writeVarInt(this.slot);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleEditBook(this);
    }

    /**
     * The client written book stack containing up to date nbt data.
     */
    public ItemStack getBook() {
        return this.book;
    }

    /**
     * If true it updates author, title and pages. Otherwise just update pages.
     */
    public boolean isSigning() {
        return this.signing;
    }

    public int getSlot() {
        return this.slot;
    }
}

