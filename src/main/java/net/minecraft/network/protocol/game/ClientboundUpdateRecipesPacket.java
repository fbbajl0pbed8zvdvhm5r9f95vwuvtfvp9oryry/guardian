package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class ClientboundUpdateRecipesPacket implements Packet<ClientGamePacketListener> {
    private final List<RecipeHolder<?>> recipes;

    public ClientboundUpdateRecipesPacket(Collection<RecipeHolder<?>> recipes) {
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

    public List<RecipeHolder<?>> getRecipes() {
        return this.recipes;
    }

    private static RecipeHolder<?> fromNetwork(FriendlyByteBuf buffer) {
        ResourceLocation resourceLocation = buffer.readResourceLocation();
        ResourceLocation resourceLocation2 = buffer.readResourceLocation();
        Recipe<?> recipe = BuiltInRegistries.RECIPE_SERIALIZER
            .getOptional(resourceLocation)
            .orElseThrow(() -> new IllegalArgumentException("Unknown recipe serializer " + resourceLocation))
            .fromNetwork(buffer);
        return new RecipeHolder<>(resourceLocation2, recipe);
    }

    public static <T extends Recipe<?>> void toNetwork(FriendlyByteBuf buffer, RecipeHolder<?> recipe) {
        buffer.writeResourceLocation(BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.value().getSerializer()));
        buffer.writeResourceLocation(recipe.id());
        ((RecipeSerializer<Recipe<?>>)recipe.value().getSerializer()).toNetwork(buffer, recipe.value());
    }
}

