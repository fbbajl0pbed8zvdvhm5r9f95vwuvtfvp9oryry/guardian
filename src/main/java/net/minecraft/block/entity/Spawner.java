package net.minecraft.block.entity;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public interface Spawner {
    void setEntityType(EntityType<?> type, Random random);

    static void appendSpawnDataToTooltip(NbtComponent nbtComponent, Consumer<Text> textConsumer, String spawnDataKey) {
        Text text = getSpawnedEntityText(nbtComponent, spawnDataKey);
        if (text != null) {
            textConsumer.accept(text);
        } else {
            textConsumer.accept(ScreenTexts.EMPTY);
            textConsumer.accept(Text.translatable("block.minecraft.spawner.desc1").formatted(Formatting.GRAY));
            textConsumer.accept(ScreenTexts.space().append(Text.translatable("block.minecraft.spawner.desc2").formatted(Formatting.BLUE)));
        }
    }

    @Nullable
    static Text getSpawnedEntityText(NbtComponent nbtComponent, String spawnDataKey) {
        NbtCompound nbtCompound = nbtComponent.getNbt();
        Identifier identifier = getSpawnedEntityId(nbtCompound, spawnDataKey);
        return identifier != null
            ? Registries.ENTITY_TYPE
                .getOptionalValue(identifier)
                .map(entityType -> Text.translatable(entityType.getTranslationKey()).formatted(Formatting.GRAY))
                .orElse(null)
            : null;
    }

    @Nullable
    private static Identifier getSpawnedEntityId(NbtCompound nbt, String spawnDataKey) {
        if (nbt.contains(spawnDataKey, NbtElement.COMPOUND_TYPE)) {
            String string = nbt.getCompound(spawnDataKey).getCompound("entity").getString("id");
            return Identifier.tryParse(string);
        } else {
            return null;
        }
    }
}

