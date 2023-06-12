package net.minecraft.world.level.storage.loot;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface LootDataResolver {
    @Nullable
    <T> T getElement(LootDataId<T> id);

    @Nullable
    default <T> T getElement(LootDataType<T> type, ResourceLocation location) {
        return this.getElement(new LootDataId<>(type, location));
    }

    default <T> Optional<T> getElementOptional(LootDataId<T> id) {
        return Optional.ofNullable(this.getElement(id));
    }

    default <T> Optional<T> getElementOptional(LootDataType<T> type, ResourceLocation location) {
        return this.getElementOptional(new LootDataId<>(type, location));
    }

    default LootTable getLootTable(ResourceLocation location) {
        return this.getElementOptional(LootDataType.TABLE, location).orElse(LootTable.EMPTY);
    }
}

