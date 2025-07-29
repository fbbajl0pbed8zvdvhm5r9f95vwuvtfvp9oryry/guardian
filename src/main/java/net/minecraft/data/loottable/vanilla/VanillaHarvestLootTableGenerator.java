package net.minecraft.data.loottable.vanilla;

import java.util.function.BiConsumer;
import net.minecraft.data.loottable.LootTableGenerator;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;

public record VanillaHarvestLootTableGenerator(RegistryWrapper.WrapperLookup registries) implements LootTableGenerator {
    @Override
    public void accept(BiConsumer<RegistryKey<LootTable>, LootTable.Builder> lootTableBiConsumer) {
        lootTableBiConsumer.accept(
            LootTables.BEEHIVE_HARVEST,
            LootTable.builder()
                .pool(
                    LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1.0F))
                        .with(ItemEntry.builder(Items.HONEYCOMB).apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create(3.0F))))
                )
        );
        lootTableBiConsumer.accept(
            LootTables.CAVE_VINE_HARVEST,
            LootTable.builder().pool(LootPool.builder().rolls(ConstantLootNumberProvider.create(1.0F)).with(ItemEntry.builder(Items.GLOW_BERRIES)))
        );
        lootTableBiConsumer.accept(
            LootTables.PUMPKIN_CARVE,
            LootTable.builder()
                .pool(
                    LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1.0F))
                        .with(ItemEntry.builder(Items.PUMPKIN_SEEDS).apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create(4.0F))))
                )
        );
    }
}

