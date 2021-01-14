package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.ItemStack;

public class ServerboundEditBookPacket implements Packet<ServerGamePacketListener> {
    private ItemStack book;
    private boolean signing;
    private int slot;

    public ServerboundEditBookPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundEditBookPacket(ItemStack itemStack, boolean bl, int i) {
        this.book = itemStack.copy();
        this.signing = bl;
        this.slot = i;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.book = friendlyByteBuf.readItem();
        this.signing = friendlyByteBuf.readBoolean();
        this.slot = friendlyByteBuf.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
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

