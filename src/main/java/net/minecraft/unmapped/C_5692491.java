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

public class C_5692491 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    public static final LootEntityProperty.C_4630898 f_0105343 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.JUNGLE));
    public static final LootEntityProperty.C_4630898 f_8113508 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.JUNGLE_HILLS));
    public static final LootEntityProperty.C_4630898 f_2810994 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.JUNGLE_EDGE));
    public static final LootEntityProperty.C_4630898 f_7710198 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.f_7596779));
    public static final LootEntityProperty.C_4630898 f_5688137 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.MUTATED_JUNGLE));
    public static final LootEntityProperty.C_4630898 f_4774181 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.MUTATED_JUNGLE_EDGE));
    public static final LootEntityProperty.C_4630898 f_1912151 = C_0427905.m_8189913(new LocationPredicate.C_9884105().m_5215386(Biomes.f_8514733));

    public void accept(BiConsumer<Identifier, LootTable.C_7790605> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.FISHING_GAMEPLAY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(LootTableLootEntry.m_8411805(BuiltInLootTables.FISHING_JUNK_GAMEPLAY).m_3937490(10).m_7511966(-2))
                        .m_1067004(LootTableLootEntry.m_8411805(BuiltInLootTables.FISHING_TREASURE_GAMEPLAY).m_3937490(5).m_7511966(2))
                        .m_1067004(LootTableLootEntry.m_8411805(BuiltInLootTables.FISHING_FISH_GAMEPLAY).m_3937490(85).m_7511966(-1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.FISHING_FISH_GAMEPLAY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1067004(ItemLootEntry.m_5494999(Items.COD).m_3937490(60))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SALMON).m_3937490(25))
                        .m_1067004(ItemLootEntry.m_5494999(Items.TROPICAL_FISH).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PUFFERFISH).m_3937490(13))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.FISHING_JUNK_GAMEPLAY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER_BOOTS)
                                .m_3937490(10)
                                .m_3536775(SetDamageFunction.m_7415380(RandomNumberBounds.between(0.0F, 0.9F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BONE).m_3937490(10))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POTION)
                                .m_3937490(10)
                                .m_3536775(
                                    SetNbtFunction.m_4331560(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:water")))
                                )
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.STRING).m_3937490(5))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FISHING_ROD)
                                .m_3937490(2)
                                .m_3536775(SetDamageFunction.m_7415380(RandomNumberBounds.between(0.0F, 0.9F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOWL).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STICK).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.INK_SAC).m_3937490(1).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(10))))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.TRIPWIRE_HOOK).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ROTTEN_FLESH).m_3937490(10))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.BAMBOO)
                                .m_3259801(
                                    f_0105343.m_8399160(f_8113508)
                                        .m_8399160(f_2810994)
                                        .m_8399160(f_7710198)
                                        .m_8399160(f_5688137)
                                        .m_8399160(f_4774181)
                                        .m_8399160(f_1912151)
                                )
                                .m_3937490(10)
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.FISHING_TREASURE_GAMEPLAY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.LILY_PAD))
                        .m_1067004(ItemLootEntry.m_5494999(Items.NAME_TAG))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BOW)
                                .m_3536775(SetDamageFunction.m_7415380(RandomNumberBounds.between(0.0F, 0.25F)))
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FISHING_ROD)
                                .m_3536775(SetDamageFunction.m_7415380(RandomNumberBounds.between(0.0F, 0.25F)))
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271())
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.NAUTILUS_SHELL))
                )
        );
    }
}

