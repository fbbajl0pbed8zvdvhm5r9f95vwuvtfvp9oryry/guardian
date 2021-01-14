package net.minecraft.network.protocol.game;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.RecipeBookSettings;

public class ClientboundRecipePacket implements Packet<ClientGamePacketListener> {
    private ClientboundRecipePacket.State state;
    private List<ResourceLocation> recipes;
    private List<ResourceLocation> toHighlight;
    private RecipeBookSettings bookSettings;

    public ClientboundRecipePacket() {
    }

    public ClientboundRecipePacket(
        ClientboundRecipePacket.State state, Collection<ResourceLocation> recipes, Collection<ResourceLocation> toHighlight, RecipeBookSettings bookSettings
    ) {
        this.state = state;
        this.recipes = ImmutableList.copyOf(recipes);
        this.toHighlight = ImmutableList.copyOf(toHighlight);
        this.bookSettings = bookSettings;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAddOrRemoveRecipes(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.state = friendlyByteBuf.readEnum(ClientboundRecipePacket.State.class);
        this.bookSettings = RecipeBookSettings.read(friendlyByteBuf);
        int i = friendlyByteBuf.readVarInt();
        this.recipes = Lists.newArrayList();

        for (int j = 0; j < i; j++) {
            this.recipes.add(friendlyByteBuf.readResourceLocation());
        }

        if (this.state == ClientboundRecipePacket.State.INIT) {
            i = friendlyByteBuf.readVarInt();
            this.toHighlight = Lists.newArrayList();

            for (int k = 0; k < i; k++) {
                this.toHighlight.add(friendlyByteBuf.readResourceLocation());
            }
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeEnum(this.state);
        this.bookSettings.write(buffer);
        buffer.writeVarInt(this.recipes.size());

        for (ResourceLocation resourceLocation : this.recipes) {
            buffer.writeResourceLocation(resourceLocation);
        }

        if (this.state == ClientboundRecipePacket.State.INIT) {
            buffer.writeVarInt(this.toHighlight.size());

            for (ResourceLocation resourceLocation2 : this.toHighlight) {
                buffer.writeResourceLocation(resourceLocation2);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List<ResourceLocation> getRecipes() {
        return this.recipes;
    }

    @Environment(EnvType.CLIENT)
    public List<ResourceLocation> getHighlights() {
        return this.toHighlight;
    }

    @Environment(EnvType.CLIENT)
    public RecipeBookSettings getBookSettings() {
        return this.bookSettings;
    }

    @Environment(EnvType.CLIENT)
    public ClientboundRecipePacket.State getState() {
        return this.state;
    }

    public enum State {
        INIT,
        ADD,
        REMOVE;
    }
}

