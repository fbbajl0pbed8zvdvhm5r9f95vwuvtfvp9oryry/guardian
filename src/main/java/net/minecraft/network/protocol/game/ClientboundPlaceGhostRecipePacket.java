package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

public class ClientboundPlaceGhostRecipePacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private ResourceLocation recipe;

    public ClientboundPlaceGhostRecipePacket() {
    }

    public ClientboundPlaceGhostRecipePacket(int containerId, Recipe<?> recipe) {
        this.containerId = containerId;
        this.recipe = recipe.getId();
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getRecipe() {
        return this.recipe;
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readByte();
        this.recipe = friendlyByteBuf.readResourceLocation();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf byteBuf) throws IOException {
        byteBuf.writeByte(this.containerId);
        byteBuf.writeResourceLocation(this.recipe);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlaceRecipe(this);
    }
}

