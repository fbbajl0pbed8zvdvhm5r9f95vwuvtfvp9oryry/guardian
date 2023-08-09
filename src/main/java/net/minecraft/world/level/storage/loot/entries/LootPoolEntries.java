package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class LootPoolEntries {
    public static final Codec<LootPoolEntryContainer> CODEC;
    public static final LootPoolEntryType EMPTY;
    public static final LootPoolEntryType ITEM;
    public static final LootPoolEntryType REFERENCE;
    public static final LootPoolEntryType DYNAMIC;
    public static final LootPoolEntryType TAG;
    public static final LootPoolEntryType ALTERNATIVES;
    public static final LootPoolEntryType SEQUENCE;
    public static final LootPoolEntryType GROUP;

    private static LootPoolEntryType register(String string, Codec<? extends LootPoolEntryContainer> codec) {
        return (LootPoolEntryType)Registry.register(BuiltInRegistries.LOOT_POOL_ENTRY_TYPE, (ResourceLocation)(new ResourceLocation(string)), new LootPoolEntryType(codec));
    }

    static {
        CODEC = BuiltInRegistries.LOOT_POOL_ENTRY_TYPE.byNameCodec().dispatch(LootPoolEntryContainer::getType, LootPoolEntryType::codec);
        EMPTY = register("empty", EmptyLootItem.CODEC);
        ITEM = register("item", LootItem.CODEC);
        REFERENCE = register("loot_table", LootTableReference.CODEC);
        DYNAMIC = register("dynamic", DynamicLoot.CODEC);
        TAG = register("tag", TagEntry.CODEC);
        ALTERNATIVES = register("alternatives", AlternativesEntry.CODEC);
        SEQUENCE = register("sequence", SequentialEntry.CODEC);
        GROUP = register("group", EntryGroup.CODEC);
    }
}

