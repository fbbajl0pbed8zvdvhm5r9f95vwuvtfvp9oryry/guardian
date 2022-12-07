package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class ClientboundUpdateRecipesPacket implements Packet<ClientGamePacketListener> {
    private final List<Recipe<?>> recipes;

    public ClientboundUpdateRecipesPacket(Collection<Recipe<?>> recipes) {
        this.recipes = Lists.newArrayList(recipes);
    }

    public ClientboundUpdateRecipesPacket(FriendlyByteBuf buffer) {
        this.recipes = buffer.readList(ClientboundUpdateRecipesPacket::fromNetwork);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeCollection(this.recipes, ClientboundUpdateRecipesPacket::toNetwork);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateRecipes(this);
    }

    public List<Recipe<?>> getRecipes() {
        return this.recipes;
    }

    public static Recipe<?> fromNetwork(FriendlyByteBuf buffer) {
        ResourceLocation resourceLocation = buffer.readResourceLocation();
        ResourceLocation resourceLocation2 = buffer.readResourceLocation();
        return BuiltInRegistries.RECIPE_SERIALIZER
            .getOptional(resourceLocation)
            .orElseThrow(() -> new IllegalArgumentException("Unknown recipe serializer " + resourceLocation))
            .fromNetwork(resourceLocation2, buffer);
    }

    public static <T extends Recipe<?>> void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeResourceLocation(BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer()));
        buffer.writeResourceLocation(recipe.getId());
        ((RecipeSerializer<T>)recipe.getSerializer()).toNetwork(buffer, recipe);
    }
}

