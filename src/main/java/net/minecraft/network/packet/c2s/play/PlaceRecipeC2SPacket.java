package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlaceRecipeC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int menuId;
    private Recipe recipe;
    private boolean shift;

    public PlaceRecipeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlaceRecipeC2SPacket(int i, Recipe recipe, boolean bl) {
        this.menuId = i;
        this.recipe = recipe;
        this.shift = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.recipe = CraftingManager.getRecipe(packetByteBuf.readVarInt());
        this.shift = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeVarInt(CraftingManager.getId(this.recipe));
        packetByteBuf.writeBoolean(this.shift);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlaceRecipe(this);
    }

    public int getMenuId() {
        return this.menuId;
    }

    public Recipe getRecipe() {
        return this.recipe;
    }

    public boolean hasShiftDown() {
        return this.shift;
    }
}

