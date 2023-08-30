package net.minecraft.advancements;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record AdvancementHolder(ResourceLocation id, Advancement value) {
    public AdvancementHolder(ResourceLocation resourceLocation, Advancement advancement) {
        this.id = resourceLocation;
        this.value = advancement;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeResourceLocation(this.id);
        this.value.write(friendlyByteBuf);
    }

    public static AdvancementHolder read(FriendlyByteBuf friendlyByteBuf) {
        return new AdvancementHolder(friendlyByteBuf.readResourceLocation(), Advancement.read(friendlyByteBuf));
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof AdvancementHolder) {
                AdvancementHolder advancementHolder = (AdvancementHolder)object;
                if (this.id.equals(advancementHolder.id)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public String toString() {
        return this.id.toString();
    }

    public ResourceLocation id() {
        return this.id;
    }

    public Advancement value() {
        return this.value;
    }
}

