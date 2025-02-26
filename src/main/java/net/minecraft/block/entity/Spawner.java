package net.minecraft.block.entity;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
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
        return nbtComponent.getNbt()
            .getCompound(spawnDataKey)
            .flatMap(nbtCompound -> nbtCompound.getCompound("entity"))
            .flatMap(nbtCompound -> nbtCompound.get("id", EntityType.field_57582))
            .map(entityType -> Text.translatable(entityType.getTranslationKey()).formatted(Formatting.GRAY))
            .orElse(null);
    }
}

