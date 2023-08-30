package net.minecraft.advancements;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record AdvancementHolder(ResourceLocation id, Advancement value) {
    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeResourceLocation(this.id);
        this.value.write(friendlyByteBuf);
    }

    public static AdvancementHolder read(FriendlyByteBuf friendlyByteBuf) {
        return new AdvancementHolder(friendlyByteBuf.readResourceLocation(), Advancement.read(friendlyByteBuf));
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof AdvancementHolder advancementHolder && this.id.equals(advancementHolder.id);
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

