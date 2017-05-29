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
    private RecipeS2CPacket.State state;
    private List<Recipe> recipes;
    private List<Recipe> highlighted;
    private boolean guiOpen;
    private boolean filteringCraftable;

    public RecipeS2CPacket() {
    }

    public RecipeS2CPacket(RecipeS2CPacket.State state, List<Recipe> list, List<Recipe> list2, boolean bl, boolean bl2) {
        this.state = state;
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
        this.state = packetByteBuf.readEnum(RecipeS2CPacket.State.class);
        this.guiOpen = packetByteBuf.readBoolean();
        this.filteringCraftable = packetByteBuf.readBoolean();
        int i = packetByteBuf.readVarInt();
        this.recipes = Lists.newArrayList();

        for (int j = 0; j < i; j++) {
            this.recipes.add(CraftingManager.getRecipe(packetByteBuf.readVarInt()));
        }

        if (this.state == RecipeS2CPacket.State.INIT) {
            i = packetByteBuf.readVarInt();
            this.highlighted = Lists.newArrayList();

            for (int k = 0; k < i; k++) {
                this.highlighted.add(CraftingManager.getRecipe(packetByteBuf.readVarInt()));
            }
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.state);
        packetByteBuf.writeBoolean(this.guiOpen);
        packetByteBuf.writeBoolean(this.filteringCraftable);
        packetByteBuf.writeVarInt(this.recipes.size());

        for (Recipe recipe : this.recipes) {
            packetByteBuf.writeVarInt(CraftingManager.getId(recipe));
        }

        if (this.state == RecipeS2CPacket.State.INIT) {
            packetByteBuf.writeVarInt(this.highlighted.size());

            for (Recipe recipe2 : this.highlighted) {
                packetByteBuf.writeVarInt(CraftingManager.getId(recipe2));
            }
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
    public RecipeS2CPacket.State getState() {
        return this.state;
    }

    public enum State {
        INIT,
        ADD,
        REMOVE;
    }
}

