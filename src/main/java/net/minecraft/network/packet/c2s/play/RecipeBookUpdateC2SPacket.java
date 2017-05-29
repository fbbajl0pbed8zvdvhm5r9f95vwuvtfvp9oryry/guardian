package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class RecipeBookUpdateC2SPacket implements Packet<ServerPlayPacketHandler> {
    private RecipeBookUpdateC2SPacket.Purpose purpose;
    private Recipe recipe;
    private boolean guiOpen;
    private boolean filteringCraftable;

    public RecipeBookUpdateC2SPacket() {
    }

    public RecipeBookUpdateC2SPacket(Recipe recipe) {
        this.purpose = RecipeBookUpdateC2SPacket.Purpose.SHOWN;
        this.recipe = recipe;
    }

    @Environment(EnvType.CLIENT)
    public RecipeBookUpdateC2SPacket(boolean bl, boolean bl2) {
        this.purpose = RecipeBookUpdateC2SPacket.Purpose.SETTINGS;
        this.guiOpen = bl;
        this.filteringCraftable = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.purpose = packetByteBuf.readEnum(RecipeBookUpdateC2SPacket.Purpose.class);
        if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SHOWN) {
            this.recipe = CraftingManager.getRecipe(packetByteBuf.readInt());
        } else if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SETTINGS) {
            this.guiOpen = packetByteBuf.readBoolean();
            this.filteringCraftable = packetByteBuf.readBoolean();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.purpose);
        if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SHOWN) {
            packetByteBuf.writeInt(CraftingManager.getId(this.recipe));
        } else if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SETTINGS) {
            packetByteBuf.writeBoolean(this.guiOpen);
            packetByteBuf.writeBoolean(this.filteringCraftable);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleRecipeBookUpdate(this);
    }

    public RecipeBookUpdateC2SPacket.Purpose getPurpose() {
        return this.purpose;
    }

    public Recipe getRecipe() {
        return this.recipe;
    }

    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }

    public enum Purpose {
        SHOWN,
        SETTINGS;
    }
}

