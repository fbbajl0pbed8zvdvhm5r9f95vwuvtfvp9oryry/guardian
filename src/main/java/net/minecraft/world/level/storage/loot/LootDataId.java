package net.minecraft.world.level.storage.loot;

import net.minecraft.resources.ResourceLocation;

public record LootDataId<T>(LootDataType<T> type, ResourceLocation location) {
    public LootDataId(LootDataType<T> lootDataType, ResourceLocation resourceLocation) {
        this.type = lootDataType;
        this.location = resourceLocation;
    }

    public LootDataType<T> type() {
        return this.type;
    }

    public ResourceLocation location() {
        return this.location;
    }
}

