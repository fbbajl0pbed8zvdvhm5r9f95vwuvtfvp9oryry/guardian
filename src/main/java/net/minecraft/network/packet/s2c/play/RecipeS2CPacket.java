package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class RecipeS2CPacket implements Packet<ClientPlayPacketHandler> {
    private RecipeS2CPacket.State state;
    private List<Identifier> recipes;
    private List<Identifier> highlighted;
    private boolean guiOpen;
    private boolean filteringCraftable;
    private boolean furnaceGuiOpen;
    private boolean furnaceFilteringCraftable;

    public RecipeS2CPacket() {
    }

    public RecipeS2CPacket(
        RecipeS2CPacket.State state, Collection<Recipe> collection, Collection<Recipe> collection2, boolean bl, boolean bl2, boolean bl3, boolean bl4
    ) {
        this.state = state;
        this.recipes = collection.stream().map(Recipe::getId).collect(Collectors.toList());
        this.highlighted = collection2.stream().map(Recipe::getId).collect(Collectors.toList());
        this.guiOpen = bl;
        this.filteringCraftable = bl2;
        this.furnaceGuiOpen = bl3;
        this.furnaceFilteringCraftable = bl4;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipe(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.state = packetByteBuf.readEnum(RecipeS2CPacket.State.class);
        this.guiOpen = packetByteBuf.readBoolean();
        this.filteringCraftable = packetByteBuf.readBoolean();
        this.furnaceGuiOpen = packetByteBuf.readBoolean();
        this.furnaceFilteringCraftable = packetByteBuf.readBoolean();
        int i = packetByteBuf.readVarInt();
        this.recipes = Lists.newArrayList();

        for (int j = 0; j < i; j++) {
            this.recipes.add(packetByteBuf.readIdentifier());
        }

        if (this.state == RecipeS2CPacket.State.INIT) {
            i = packetByteBuf.readVarInt();
            this.highlighted = Lists.newArrayList();

            for (int k = 0; k < i; k++) {
                this.highlighted.add(packetByteBuf.readIdentifier());
            }
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.state);
        packetByteBuf.writeBoolean(this.guiOpen);
        packetByteBuf.writeBoolean(this.filteringCraftable);
        packetByteBuf.writeBoolean(this.furnaceGuiOpen);
        packetByteBuf.writeBoolean(this.furnaceFilteringCraftable);
        packetByteBuf.writeVarInt(this.recipes.size());

        for (Identifier identifier : this.recipes) {
            packetByteBuf.writeIdentifier(identifier);
        }

        if (this.state == RecipeS2CPacket.State.INIT) {
            packetByteBuf.writeVarInt(this.highlighted.size());

            for (Identifier identifier2 : this.highlighted) {
                packetByteBuf.writeIdentifier(identifier2);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List<Identifier> getRecipes() {
        return this.recipes;
    }

    @Environment(EnvType.CLIENT)
    public List<Identifier> getHighlightedRecipes() {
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
    public boolean isFurnaceGuiOpen() {
        return this.furnaceGuiOpen;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFurnaceFilteringCraftable() {
        return this.furnaceFilteringCraftable;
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

