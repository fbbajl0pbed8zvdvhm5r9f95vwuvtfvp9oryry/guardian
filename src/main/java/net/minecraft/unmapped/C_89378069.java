package net.minecraft.unmapped;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.Utils;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.EntityPropertiesCondition;
import net.minecraft.world.gen.loot.conditions.KilledByPlayerCondition;
import net.minecraft.world.gen.loot.conditions.RandomChanceCondition;
import net.minecraft.world.gen.loot.conditions.RandomChanceWithLootingCondition;
import net.minecraft.world.gen.loot.entries.EmptyLootEntry;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;
import net.minecraft.world.gen.loot.entries.LootTableLootEntry;
import net.minecraft.world.gen.loot.functions.FurnaceSmeltFunction;
import net.minecraft.world.gen.loot.functions.LootingEnchantFunction;
import net.minecraft.world.gen.loot.functions.SetCountFunction;
import net.minecraft.world.gen.loot.functions.SetNbtFunction;

public class C_89378069 implements Consumer<BiConsumer<Identifier, LootTable.C_96647086>> {
    private static final EntityPredicate.Builder f_62141666 = EntityPredicate.Builder.create()
        .m_28551513(C_89228467.C_21009309.m_19420146().m_20016786(true).m_21922300());

    private static LootTable.C_96647086 m_25426966(ItemLike itemLike) {
        return LootTable.m_10529673()
            .m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(itemLike)))
            .m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(LootTableLootEntry.m_97448143(BuiltInLootTables.SHEEP)));
    }

    public void accept(BiConsumer<Identifier, LootTable.C_96647086> biConsumer) {
        biConsumer.accept(BuiltInLootTables.ARMOR_STAND_ENTITIE, LootTable.m_10529673());
        biConsumer.accept(BuiltInLootTables.BAT, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.BLAZE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BLAZE_ROD)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.CAT_ENTITIE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STRING).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F))))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.CAVE_SPIDER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STRING)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SPIDER_EYE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(-1.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.CHICKEN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.CHICKEN)
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.COD,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COD)
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BONE_MEAL))
                        .m_23307571(RandomChanceCondition.m_73861721(0.05F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.COW,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEEF)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.CREEPER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_37024736(C_03310475.m_98599380(ItemTags.MUSIC_DISCS))
                        .m_23307571(
                            EntityPropertiesCondition.m_14054718(
                                LootContext.EntityTarget.KILLER, EntityPredicate.Builder.create().m_39630675(C_41742216.f_16622243)
                            )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.DOLPHIN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COD)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.DONKEY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.DROWNED,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLD_INGOT))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.05F, 0.01F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.ELDER_GUARDIAN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PRISMARINE_SHARD)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COD)
                                .m_38569130(3)
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PRISMARINE_CRYSTALS)
                                .m_38569130(2)
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(EmptyLootEntry.m_57810768())
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.WET_SPONGE))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(LootTableLootEntry.m_97448143(BuiltInLootTables.FISHING_FISH_GAMEPLAY))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
        biConsumer.accept(BuiltInLootTables.ENDER_DRAGON, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.ENDERMAN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ENDER_PEARL)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.ENDERMITE, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.EVOCATION_ILLAGER,
            LootTable.m_10529673()
                .m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Items.TOTEM_OF_UNDYING)))
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.GHAST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GHAST_TEAR)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.GIANT, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.GUARDIAN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PRISMARINE_SHARD)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COD)
                                .m_38569130(2)
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PRISMARINE_CRYSTALS)
                                .m_38569130(2)
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(EmptyLootEntry.m_57810768())
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(LootTableLootEntry.m_97448143(BuiltInLootTables.FISHING_FISH_GAMEPLAY))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HORSE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HUSK,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_INGOT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CARROT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.POTATO))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.ILLAGER_BEAST_ENTITIE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(1))))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.IRON_GOLEM,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.POPPY).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F))))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_INGOT).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 5.0F))))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.LLAMA,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.MAGMA_CUBE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.MAGMA_CREAM)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(-2.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.MULE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.MUSHROOM_COW,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEEF)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.OCELOT, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.PANDA_ENTITIE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.BAMBOO).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(1))))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.PARROT,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FEATHER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.PHANTOM,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PHANTOM_MEMBRANE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.PIG,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PORKCHOP)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.PLAYER_ENTITIE, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.POLAR_BEAR,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COD)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SALMON)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.PUFFERFISH,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PUFFERFISH).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(1))))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BONE_MEAL))
                        .m_23307571(RandomChanceCondition.m_73861721(0.05F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.RABBIT,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.RABBIT_HIDE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.RABBIT)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RABBIT_FOOT))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.1F, 0.03F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SALMON,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SALMON)
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BONE_MEAL))
                        .m_23307571(RandomChanceCondition.m_73861721(0.05F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHEEP,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.MUTTON)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                                .m_09421508(
                                    FurnaceSmeltFunction.m_91804864()
                                        .m_40608284(EntityPropertiesCondition.m_14054718(LootContext.EntityTarget.THIS, f_62141666))
                                )
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.BLACK_SHEEP, m_25426966(Blocks.BLACK_WOOL));
        biConsumer.accept(BuiltInLootTables.BLUE_SHEEP, m_25426966(Blocks.BLUE_WOOL));
        biConsumer.accept(BuiltInLootTables.BROWN_SHEEP, m_25426966(Blocks.BROWN_WOOL));
        biConsumer.accept(BuiltInLootTables.CYAN_SHEEP, m_25426966(Blocks.CYAN_WOOL));
        biConsumer.accept(BuiltInLootTables.GRAY_SHEEP, m_25426966(Blocks.GRAY_WOOL));
        biConsumer.accept(BuiltInLootTables.GREEN_SHEEP, m_25426966(Blocks.GREEN_WOOL));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_SHEEP, m_25426966(Blocks.LIGHT_BLUE_WOOL));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_SHEEP, m_25426966(Blocks.LIGHT_GRAY_WOOL));
        biConsumer.accept(BuiltInLootTables.LIME_SHEEP, m_25426966(Blocks.LIME_WOOL));
        biConsumer.accept(BuiltInLootTables.MAGENTA_SHEEP, m_25426966(Blocks.MAGENTA_WOOL));
        biConsumer.accept(BuiltInLootTables.ORANGE_SHEEP, m_25426966(Blocks.ORANGE_WOOL));
        biConsumer.accept(BuiltInLootTables.PINK_SHEEP, m_25426966(Blocks.PINK_WOOL));
        biConsumer.accept(BuiltInLootTables.PURPLE_SHEEP, m_25426966(Blocks.PURPLE_WOOL));
        biConsumer.accept(BuiltInLootTables.RED_SHEEP, m_25426966(Blocks.RED_WOOL));
        biConsumer.accept(BuiltInLootTables.WHITE_SHEEP, m_25426966(Blocks.WHITE_WOOL));
        biConsumer.accept(BuiltInLootTables.YELLOW_SHEEP, m_25426966(Blocks.YELLOW_WOOL));
        biConsumer.accept(
            BuiltInLootTables.SHULKER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SHULKER_SHELL))
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.5F, 0.0625F))
                )
        );
        biConsumer.accept(BuiltInLootTables.SILVERFISH, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.SKELETON,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SKELETON_HORSE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SLIME,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SLIME_BALL)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SNOWMAN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SNOWBALL).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 15.0F))))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SPIDER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STRING)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SPIDER_EYE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(-1.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SQUID,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.INK_SAC)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)).m_93922428(1))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:slowness"))
                                    )
                                )
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.TROPICAL_FISH,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.TROPICAL_FISH).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(1))))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BONE_MEAL))
                        .m_23307571(RandomChanceCondition.m_73861721(0.05F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.TURTLE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.SEA_GRASS)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOWL))
                        .m_23307571(C_68137319.m_26686643(DamageSourcePredicate.Instance.damageType().m_74251591(true)))
                )
        );
        biConsumer.accept(BuiltInLootTables.VEX, LootTable.m_10529673());
        biConsumer.accept(BuiltInLootTables.VILLAGER_ENTITIE, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.VINDICATION_ILLAGER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                )
        );
        biConsumer.accept(
            BuiltInLootTables.WITCH,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GLOWSTONE_DUST)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SUGAR)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SPIDER_EYE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GLASS_BOTTLE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STICK)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.WITHER_ENTITIE, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.WITHER_SKELETON,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(-1.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.WITHER_SKELETON_SKULL))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
        biConsumer.accept(BuiltInLootTables.WOLF, LootTable.m_10529673());
        biConsumer.accept(
            BuiltInLootTables.ZOMBIE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_INGOT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CARROT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.POTATO))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.ZOMBIE_HORSE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.ZOMBIE_PIGMAN,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_NUGGET)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLD_INGOT))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_09421508(LootingEnchantFunction.m_06127909(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_INGOT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CARROT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.POTATO))
                        .m_23307571(KilledByPlayerCondition.m_86173303())
                        .m_23307571(RandomChanceWithLootingCondition.m_85487334(0.025F, 0.01F))
                )
        );
    }
}

