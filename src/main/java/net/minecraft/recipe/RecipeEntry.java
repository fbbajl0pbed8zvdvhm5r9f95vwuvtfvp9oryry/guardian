package net.minecraft.recipe;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.RegistryByteBuf;
import net.minecraft.util.Identifier;

public record RecipeEntry<T extends Recipe<?>>(Identifier id, T value) {
    public static final PacketCodec<RegistryByteBuf, RecipeEntry<?>> PACKET_CODEC = PacketCodec.tuple(
        Identifier.PACKET_CODEC, RecipeEntry::id, Recipe.PACKET_CODEC, RecipeEntry::value, RecipeEntry::new
    );

    @Override
    public boolean equals(Object o) {
        return this == o ? true : o instanceof RecipeEntry<?> recipeEntry && this.id.equals(recipeEntry.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return this.id.toString();
    }
}

