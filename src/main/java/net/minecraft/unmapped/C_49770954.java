package net.minecraft.unmapped;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;
import net.minecraft.world.gen.loot.entries.LootTableLootEntry;
import net.minecraft.world.gen.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.gen.loot.functions.SetCountFunction;
import net.minecraft.world.gen.loot.functions.SetDamageFunction;
import net.minecraft.world.gen.loot.functions.SetNbtFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_49770954 implements Consumer<BiConsumer<Identifier, LootTable.C_96647086>> {
    public static final LootEntityProperty.C_99902508 f_74489049 = C_24054759.m_58120862(new LocationPredicate.C_33264085().m_92365280(Biomes.JUNGLE));
    public static final LootEntityProperty.C_99902508 f_50883578 = C_24054759.m_58120862(new LocationPredicate.C_33264085().m_92365280(Biomes.JUNGLE_HILLS));
    public static final LootEntityProperty.C_99902508 f_39580019 = C_24054759.m_58120862(new LocationPredicate.C_33264085().m_92365280(Biomes.JUNGLE_EDGE));
    public static final LootEntityProperty.C_99902508 f_60305831 = C_24054759.m_58120862(new LocationPredicate.C_33264085().m_92365280(Biomes.BAMBOO_JUNGLE));
    public static final LootEntityProperty.C_99902508 f_60097281 = C_24054759.m_58120862(new LocationPredicate.C_33264085().m_92365280(Biomes.MUTATED_JUNGLE));
    public static final LootEntityProperty.C_99902508 f_74415723 = C_24054759.m_58120862(
        new LocationPredicate.C_33264085().m_92365280(Biomes.MUTATED_JUNGLE_EDGE)
    );
    public static final LootEntityProperty.C_99902508 f_42643053 = C_24054759.m_58120862(
        new LocationPredicate.C_33264085().m_92365280(Biomes.BAMBOO_JUNGLE_HILLS)
    );

    public void accept(BiConsumer<Identifier, LootTable.C_96647086> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.FISHING_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(LootTableLootEntry.m_97448143(BuiltInLootTables.FISHING_JUNK_GAMEPLAY).m_38569130(10).m_69994088(-2))
                        .m_37024736(LootTableLootEntry.m_97448143(BuiltInLootTables.FISHING_TREASURE_GAMEPLAY).m_38569130(5).m_69994088(2))
                        .m_37024736(LootTableLootEntry.m_97448143(BuiltInLootTables.FISHING_FISH_GAMEPLAY).m_38569130(85).m_69994088(-1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.FISHING_FISH_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_37024736(ItemLootEntry.m_01509896(Items.COD).m_38569130(60))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SALMON).m_38569130(25))
                        .m_37024736(ItemLootEntry.m_01509896(Items.TROPICAL_FISH).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PUFFERFISH).m_38569130(13))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.FISHING_JUNK_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER_BOOTS)
                                .m_38569130(10)
                                .m_09421508(SetDamageFunction.m_68324218(RandomNumberBounds.between(0.0F, 0.9F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BONE).m_38569130(10))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POTION)
                                .m_38569130(10)
                                .m_09421508(
                                    SetNbtFunction.m_86923356(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:water")))
                                )
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.STRING).m_38569130(5))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FISHING_ROD)
                                .m_38569130(2)
                                .m_09421508(SetDamageFunction.m_68324218(RandomNumberBounds.between(0.0F, 0.9F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOWL).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STICK).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.INK_SAC).m_38569130(1).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(10))))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.TRIPWIRE_HOOK).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ROTTEN_FLESH).m_38569130(10))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.BAMBOO)
                                .m_38904160(
                                    f_74489049.m_48750296(f_50883578)
                                        .m_48750296(f_39580019)
                                        .m_48750296(f_60305831)
                                        .m_48750296(f_60097281)
                                        .m_48750296(f_74415723)
                                        .m_48750296(f_42643053)
                                )
                                .m_38569130(10)
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.FISHING_TREASURE_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.LILY_PAD))
                        .m_37024736(ItemLootEntry.m_01509896(Items.NAME_TAG))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOW)
                                .m_09421508(SetDamageFunction.m_68324218(RandomNumberBounds.between(0.0F, 0.25F)))
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FISHING_ROD)
                                .m_09421508(SetDamageFunction.m_68324218(RandomNumberBounds.between(0.0F, 0.25F)))
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK).m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.NAUTILUS_SHELL))
                )
        );
    }
}

