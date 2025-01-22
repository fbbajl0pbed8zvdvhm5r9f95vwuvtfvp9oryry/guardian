package net.minecraft.world.level;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.CustomData;

public interface Spawner {
    void setEntityId(EntityType<?> entityType, RandomSource randomSource);

    static void appendHoverText(CustomData customData, Consumer<Component> consumer, String string) {
        Component component = getSpawnEntityDisplayName(customData, string);
        if (component != null) {
            consumer.accept(component);
        } else {
            consumer.accept(CommonComponents.EMPTY);
            consumer.accept(Component.translatable("block.minecraft.spawner.desc1").withStyle(ChatFormatting.GRAY));
            consumer.accept(CommonComponents.space().append(Component.translatable("block.minecraft.spawner.desc2").withStyle(ChatFormatting.BLUE)));
        }
    }

    @Nullable
    static Component getSpawnEntityDisplayName(CustomData customData, String string) {
        CompoundTag compoundTag = customData.getUnsafe();
        ResourceLocation resourceLocation = getEntityKey(compoundTag, string);
        return resourceLocation != null
            ? BuiltInRegistries.ENTITY_TYPE
                .getOptional(resourceLocation)
                .map(entityType -> Component.translatable(entityType.getDescriptionId()).withStyle(ChatFormatting.GRAY))
                .orElse(null)
            : null;
    }

    @Nullable
    private static ResourceLocation getEntityKey(CompoundTag compoundTag, String string) {
        if (compoundTag.contains(string, 10)) {
            String string2 = compoundTag.getCompound(string).getCompound("entity").getString("id");
            return ResourceLocation.tryParse(string2);
        } else {
            return null;
        }
    }
}

