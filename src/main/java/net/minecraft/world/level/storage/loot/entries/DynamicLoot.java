package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class DynamicLoot extends LootPoolSingletonContainer {
    public static final Codec<DynamicLoot> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ResourceLocation.CODEC.fieldOf("name").forGetter((dynamicLoot) -> {
            return dynamicLoot.name;
        })).and(singletonFields(instance)).apply(instance, (Function5)(DynamicLoot::new));
    });
    private final ResourceLocation name;

    private DynamicLoot(ResourceLocation resourceLocation, int i, int j, List<LootItemCondition> list, List<LootItemFunction> list2) {
        super(i, j, list, list2);
        this.name = resourceLocation;
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.DYNAMIC;
    }

    public void createItemStack(Consumer<ItemStack> consumer, LootContext lootContext) {
        lootContext.addDynamicDrops(this.name, consumer);
    }

    public static LootPoolSingletonContainer.Builder<?> dynamicEntry(ResourceLocation resourceLocation) {
        return simpleBuilder((i, j, list, list2) -> {
            return new DynamicLoot(resourceLocation, i, j, list, list2);
        });
    }
}

