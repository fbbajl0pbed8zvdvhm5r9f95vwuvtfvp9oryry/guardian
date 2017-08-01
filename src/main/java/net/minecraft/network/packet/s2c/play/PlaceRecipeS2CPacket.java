package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlaceRecipeS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int inventoryId;
    private Recipe recipe;

    public PlaceRecipeS2CPacket() {
    }

    public PlaceRecipeS2CPacket(int i, Recipe recipe) {
        this.inventoryId = i;
        this.recipe = recipe;
    }

    @Environment(EnvType.CLIENT)
    public Recipe getRecipe() {
        return this.recipe;
    }

    @Environment(EnvType.CLIENT)
    public int getInventoryId() {
        return this.inventoryId;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.inventoryId = packetByteBuf.readByte();
        this.recipe = CraftingManager.getRecipe(packetByteBuf.readVarInt());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.inventoryId);
        packetByteBuf.writeVarInt(CraftingManager.getId(this.recipe));
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlaceRecipe(this);
    }
}

