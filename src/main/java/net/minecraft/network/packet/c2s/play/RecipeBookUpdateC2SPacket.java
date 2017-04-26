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
    public static int f_23845579 = 1;
    public static int f_07286660 = 2;
    private int f_96755148;
    private Recipe recipe;
    private boolean guiOpen;
    private boolean filteringCraftable;

    public RecipeBookUpdateC2SPacket() {
    }

    public RecipeBookUpdateC2SPacket(Recipe recipe) {
        this.f_96755148 = f_23845579;
        this.recipe = recipe;
    }

    @Environment(EnvType.CLIENT)
    public RecipeBookUpdateC2SPacket(boolean bl, boolean bl2) {
        this.f_96755148 = f_07286660;
        this.guiOpen = bl;
        this.filteringCraftable = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_96755148 = packetByteBuf.readInt();
        if (this.f_96755148 == f_23845579) {
            this.recipe = CraftingManager.getRecipe(packetByteBuf.readInt());
        } else if (this.f_96755148 == f_07286660) {
            this.guiOpen = packetByteBuf.readBoolean();
            this.filteringCraftable = packetByteBuf.readBoolean();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.f_96755148);
        if (this.f_96755148 == f_23845579) {
            packetByteBuf.writeInt(CraftingManager.getId(this.recipe));
        } else if (this.f_96755148 == f_07286660) {
            packetByteBuf.writeBoolean(this.guiOpen);
            packetByteBuf.writeBoolean(this.filteringCraftable);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleRecipeBookUpdate(this);
    }

    public int getPurpose() {
        return this.f_96755148;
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
}

