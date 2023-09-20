package net.minecraft.advancements;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record AdvancementHolder(ResourceLocation id, Advancement value) {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(this.id);
        this.value.write(buffer);
    }

    public static AdvancementHolder read(FriendlyByteBuf buffer) {
        return new AdvancementHolder(buffer.readResourceLocation(), Advancement.read(buffer));
    }

    @Override
    public boolean equals(Object other) {
        return this == other ? true : other instanceof AdvancementHolder advancementHolder && this.id.equals(advancementHolder.id);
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

