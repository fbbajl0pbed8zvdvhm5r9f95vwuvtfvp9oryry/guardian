package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class RecipeS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int f_71827875;
    private List<Recipe> recipes;
    private List<Recipe> highlighted;
    private boolean guiOpen;
    private boolean filteringCraftable;

    public RecipeS2CPacket() {
    }

    public RecipeS2CPacket(List<Recipe> list, List<Recipe> list2, boolean bl, boolean bl2, int i) {
        this.f_71827875 = i;
        this.recipes = list;
        this.highlighted = list2;
        this.guiOpen = bl;
        this.filteringCraftable = bl2;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipe(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_71827875 = packetByteBuf.readShort();
        this.guiOpen = packetByteBuf.readBoolean();
        this.filteringCraftable = packetByteBuf.readBoolean();
        int i = packetByteBuf.readVarInt();
        this.recipes = Lists.newArrayList();

        for (int j = 0; j < i; j++) {
            this.recipes.add(CraftingManager.getRecipe(packetByteBuf.readInt()));
        }

        i = packetByteBuf.readVarInt();
        this.highlighted = Lists.newArrayList();

        for (int k = 0; k < i; k++) {
            this.highlighted.add(CraftingManager.getRecipe(packetByteBuf.readInt()));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeShort(this.f_71827875);
        packetByteBuf.writeBoolean(this.guiOpen);
        packetByteBuf.writeBoolean(this.filteringCraftable);
        packetByteBuf.writeVarInt(this.recipes.size());

        for (Recipe recipe : this.recipes) {
            packetByteBuf.writeInt(CraftingManager.getId(recipe));
        }

        packetByteBuf.writeVarInt(this.highlighted.size());

        for (Recipe recipe2 : this.highlighted) {
            packetByteBuf.writeInt(CraftingManager.getId(recipe2));
        }
    }

    @Environment(EnvType.CLIENT)
    public List<Recipe> getRecipes() {
        return this.recipes;
    }

    @Environment(EnvType.CLIENT)
    public List<Recipe> getHighlightedRecipes() {
        return this.highlighted;
    }

    @Environment(EnvType.CLIENT)
    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }

    @Environment(EnvType.CLIENT)
    public int getState() {
        return this.f_71827875;
    }
}

