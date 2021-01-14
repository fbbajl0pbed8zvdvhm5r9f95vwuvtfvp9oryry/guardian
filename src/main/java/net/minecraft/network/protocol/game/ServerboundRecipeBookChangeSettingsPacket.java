package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.inventory.RecipeBookType;

public class ServerboundRecipeBookChangeSettingsPacket implements Packet<ServerGamePacketListener> {
    private RecipeBookType bookType;
    private boolean isOpen;
    private boolean isFiltering;

    public ServerboundRecipeBookChangeSettingsPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundRecipeBookChangeSettingsPacket(RecipeBookType bookType, boolean isOpen, boolean isFiltering) {
        this.bookType = bookType;
        this.isOpen = isOpen;
        this.isFiltering = isFiltering;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.bookType = friendlyByteBuf.readEnum(RecipeBookType.class);
        this.isOpen = friendlyByteBuf.readBoolean();
        this.isFiltering = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeEnum(this.bookType);
        buffer.writeBoolean(this.isOpen);
        buffer.writeBoolean(this.isFiltering);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleRecipeBookChangeSettingsPacket(this);
    }

    public RecipeBookType getBookType() {
        return this.bookType;
    }

    public boolean isOpen() {
        return this.isOpen;
    }

    public boolean isFiltering() {
        return this.isFiltering;
    }
}

