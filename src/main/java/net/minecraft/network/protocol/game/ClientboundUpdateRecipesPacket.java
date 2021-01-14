package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class ClientboundUpdateRecipesPacket implements Packet<ClientGamePacketListener> {
    private List<Recipe<?>> recipes;

    public ClientboundUpdateRecipesPacket() {
    }

    public ClientboundUpdateRecipesPacket(Collection<Recipe<?>> recipes) {
        this.recipes = Lists.newArrayList(recipes);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateRecipes(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.recipes = Lists.newArrayList();
        int i = friendlyByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.recipes.add(fromNetwork(friendlyByteBuf));
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.recipes.size());

        for (Recipe<?> recipe : this.recipes) {
            toNetwork(recipe, buffer);
        }
    }

    @Environment(EnvType.CLIENT)
    public List<Recipe<?>> getRecipes() {
        return this.recipes;
    }

    public static Recipe<?> fromNetwork(FriendlyByteBuf buffer) {
        ResourceLocation resourceLocation = buffer.readResourceLocation();
        ResourceLocation resourceLocation2 = buffer.readResourceLocation();
        return Registry.RECIPE_SERIALIZER
            .getOptional(resourceLocation)
            .orElseThrow(() -> new IllegalArgumentException("Unknown recipe serializer " + resourceLocation))
            .fromNetwork(resourceLocation2, buffer);
    }

    public static <T extends Recipe<?>> void toNetwork(T recipe, FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeResourceLocation(Registry.RECIPE_SERIALIZER.getKey(recipe.getSerializer()));
        friendlyByteBuf.writeResourceLocation(recipe.getId());
        ((RecipeSerializer<T>)recipe.getSerializer()).toNetwork(friendlyByteBuf, recipe);
    }
}

