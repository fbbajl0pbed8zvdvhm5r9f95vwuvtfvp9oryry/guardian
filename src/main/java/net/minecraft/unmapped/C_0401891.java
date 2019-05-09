package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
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

public class C_0401891 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    private static final EntityPredicate.Builder f_7301031 = EntityPredicate.Builder.create()
        .m_9888040(C_6168363.C_1845864.m_1507369().m_0727589(true).m_0125530());
    private static final Set<EntityType<?>> f_1398919 = ImmutableSet.of(
        EntityType.PLAYER, EntityType.ARMOR_STAND, EntityType.IRON_GOLEM, EntityType.SNOWMAN, EntityType.VILLAGER
    );
    private final Map<Identifier, LootTable.C_7790605> f_6675703 = Maps.newHashMap();

    private static LootTable.C_7790605 m_6687201(ItemLike itemLike) {
        return LootTable.m_5881852()
            .m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(itemLike)))
            .m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(LootTableLootEntry.m_8411805(EntityType.SHEEP.m_5784345())));
    }

    public void accept(BiConsumer<Identifier, LootTable.C_7790605> biConsumer) {
        this.m_4840749(EntityType.ARMOR_STAND, LootTable.m_5881852());
        this.m_4840749(EntityType.BAT, LootTable.m_5881852());
        this.m_4840749(
            EntityType.BLAZE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BLAZE_ROD)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(
            EntityType.f_1035284,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STRING).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F))))
                )
        );
        this.m_4840749(
            EntityType.CAVE_SPIDER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STRING)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SPIDER_EYE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(-1.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(
            EntityType.CHICKEN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.CHICKEN)
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.COD,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COD)
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BONE_MEAL))
                        .m_3259801(RandomChanceCondition.m_7878467(0.05F))
                )
        );
        this.m_4840749(
            EntityType.COW,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEEF)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.CREEPER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1067004(C_6090468.m_8467069(ItemTags.f_1298725))
                        .m_3259801(
                            EntityPropertiesCondition.m_0258642(
                                LootContext.EntityTarget.KILLER, EntityPredicate.Builder.create().m_2753141(C_9856223.f_8256137)
                            )
                        )
                )
        );
        this.m_4840749(
            EntityType.DOLPHIN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COD)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                        )
                )
        );
        this.m_4840749(
            EntityType.DONKEY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.DROWNED,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLD_INGOT))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.05F, 0.01F))
                )
        );
        this.m_4840749(
            EntityType.ELDER_GUARDIAN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PRISMARINE_SHARD)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COD)
                                .m_3937490(3)
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PRISMARINE_CRYSTALS)
                                .m_3937490(2)
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(EmptyLootEntry.m_2876807())
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.WET_SPONGE))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(LootTableLootEntry.m_8411805(BuiltInLootTables.FISHING_FISH_GAMEPLAY))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        this.m_4840749(EntityType.ENDER_DRAGON, LootTable.m_5881852());
        this.m_4840749(
            EntityType.ENDERMAN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ENDER_PEARL)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(EntityType.ENDERMITE, LootTable.m_5881852());
        this.m_4840749(
            EntityType.EVOCATION_ILLAGER,
            LootTable.m_5881852()
                .m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Items.TOTEM_OF_UNDYING)))
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(EntityType.f_5152503, LootTable.m_5881852());
        this.m_4840749(
            EntityType.GHAST,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GHAST_TEAR)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(EntityType.GIANT, LootTable.m_5881852());
        this.m_4840749(
            EntityType.GUARDIAN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PRISMARINE_SHARD)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COD)
                                .m_3937490(2)
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PRISMARINE_CRYSTALS)
                                .m_3937490(2)
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(EmptyLootEntry.m_2876807())
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(LootTableLootEntry.m_8411805(BuiltInLootTables.FISHING_FISH_GAMEPLAY))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        this.m_4840749(
            EntityType.HORSE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.HUSK,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_INGOT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CARROT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.POTATO))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        this.m_4840749(
            EntityType.f_1709052,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(1))))
                )
        );
        this.m_4840749(EntityType.ILLUSION_ILLAGER, LootTable.m_5881852());
        this.m_4840749(
            EntityType.IRON_GOLEM,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.POPPY).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F))))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_INGOT).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 5.0F))))
                )
        );
        this.m_4840749(
            EntityType.LLAMA,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.MAGMA_CUBE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.MAGMA_CREAM)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(-2.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.MULE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.MOOSHROOM,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEEF)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(EntityType.OCELOT, LootTable.m_5881852());
        this.m_4840749(
            EntityType.f_2876185,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.BAMBOO).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(1))))
                )
        );
        this.m_4840749(
            EntityType.PARROT,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.PHANTOM,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PHANTOM_MEMBRANE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(
            EntityType.PIG,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PORKCHOP)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(EntityType.f_8352723, LootTable.m_5881852());
        this.m_4840749(EntityType.PLAYER, LootTable.m_5881852());
        this.m_4840749(
            EntityType.POLAR_BEAR,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COD)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SALMON)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.PUFFERFISH,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PUFFERFISH).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(1))))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BONE_MEAL))
                        .m_3259801(RandomChanceCondition.m_7878467(0.05F))
                )
        );
        this.m_4840749(
            EntityType.RABBIT,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.RABBIT_HIDE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.RABBIT)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RABBIT_FOOT))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.1F, 0.03F))
                )
        );
        this.m_4840749(
            EntityType.SALMON,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SALMON)
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BONE_MEAL))
                        .m_3259801(RandomChanceCondition.m_7878467(0.05F))
                )
        );
        this.m_4840749(
            EntityType.SHEEP,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.MUTTON)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                                .m_3536775(
                                    FurnaceSmeltFunction.m_0485157().m_3259801(EntityPropertiesCondition.m_0258642(LootContext.EntityTarget.THIS, f_7301031))
                                )
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_5697733(BuiltInLootTables.BLACK_SHEEP, m_6687201(Blocks.BLACK_WOOL));
        this.m_5697733(BuiltInLootTables.BLUE_SHEEP, m_6687201(Blocks.BLUE_WOOL));
        this.m_5697733(BuiltInLootTables.BROWN_SHEEP, m_6687201(Blocks.BROWN_WOOL));
        this.m_5697733(BuiltInLootTables.CYAN_SHEEP, m_6687201(Blocks.CYAN_WOOL));
        this.m_5697733(BuiltInLootTables.GRAY_SHEEP, m_6687201(Blocks.GRAY_WOOL));
        this.m_5697733(BuiltInLootTables.GREEN_SHEEP, m_6687201(Blocks.GREEN_WOOL));
        this.m_5697733(BuiltInLootTables.LIGHT_BLUE_SHEEP, m_6687201(Blocks.LIGHT_BLUE_WOOL));
        this.m_5697733(BuiltInLootTables.LIGHT_GRAY_SHEEP, m_6687201(Blocks.LIGHT_GRAY_WOOL));
        this.m_5697733(BuiltInLootTables.LIME_SHEEP, m_6687201(Blocks.LIME_WOOL));
        this.m_5697733(BuiltInLootTables.MAGENTA_SHEEP, m_6687201(Blocks.MAGENTA_WOOL));
        this.m_5697733(BuiltInLootTables.ORANGE_SHEEP, m_6687201(Blocks.ORANGE_WOOL));
        this.m_5697733(BuiltInLootTables.PINK_SHEEP, m_6687201(Blocks.PINK_WOOL));
        this.m_5697733(BuiltInLootTables.PURPLE_SHEEP, m_6687201(Blocks.PURPLE_WOOL));
        this.m_5697733(BuiltInLootTables.RED_SHEEP, m_6687201(Blocks.RED_WOOL));
        this.m_5697733(BuiltInLootTables.WHITE_SHEEP, m_6687201(Blocks.WHITE_WOOL));
        this.m_5697733(BuiltInLootTables.YELLOW_SHEEP, m_6687201(Blocks.YELLOW_WOOL));
        this.m_4840749(
            EntityType.SHULKER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SHULKER_SHELL))
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.5F, 0.0625F))
                )
        );
        this.m_4840749(EntityType.SILVERFISH, LootTable.m_5881852());
        this.m_4840749(
            EntityType.SKELETON,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.SKELETON_HORSE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.SLIME,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SLIME_BALL)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.SNOWMAN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SNOWBALL).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 15.0F))))
                )
        );
        this.m_4840749(
            EntityType.SPIDER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STRING)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SPIDER_EYE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(-1.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(
            EntityType.SQUID,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.INK_SAC)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.STRAY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)).m_3537163(1))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:slowness"))
                                    )
                                )
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(
            EntityType.f_2060672,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.TROPICAL_FISH,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.TROPICAL_FISH).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(1))))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BONE_MEAL))
                        .m_3259801(RandomChanceCondition.m_7878467(0.05F))
                )
        );
        this.m_4840749(
            EntityType.TURTLE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.SEA_GRASS)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOWL))
                        .m_3259801(C_9605183.m_3367276(DamageSourcePredicate.Instance.damageType().m_6117342(true)))
                )
        );
        this.m_4840749(EntityType.VEX, LootTable.m_5881852());
        this.m_4840749(EntityType.VILLAGER, LootTable.m_5881852());
        this.m_4840749(EntityType.f_8836400, LootTable.m_5881852());
        this.m_4840749(
            EntityType.VINDICATION_ILLAGER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                )
        );
        this.m_4840749(
            EntityType.WITCH,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GLOWSTONE_DUST)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SUGAR)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SPIDER_EYE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GLASS_BOTTLE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STICK)
                                .m_3937490(2)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(EntityType.WITCHER, LootTable.m_5881852());
        this.m_4840749(
            EntityType.WITHER_SKELETON,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(-1.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.WITHER_SKELETON_SKULL))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        this.m_4840749(EntityType.WOLF, LootTable.m_5881852());
        this.m_4840749(
            EntityType.ZOMBIE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_INGOT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CARROT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.POTATO))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        this.m_4840749(
            EntityType.ZOMBIE_HORSE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
        );
        this.m_4840749(
            EntityType.ZOMBIE_PIGMAN,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_NUGGET)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLD_INGOT))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        this.m_4840749(
            EntityType.ZOMBIE_VILLAGER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                                .m_3536775(LootingEnchantFunction.m_7035844(RandomNumberBounds.between(0.0F, 1.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_INGOT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CARROT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.POTATO))
                        .m_3259801(KilledByPlayerCondition.m_4184087())
                        .m_3259801(RandomChanceWithLootingCondition.m_3759008(0.025F, 0.01F))
                )
        );
        Set<Identifier> set = Sets.newHashSet();

        for (EntityType<?> entityType : Registry.ENTITY_TYPE) {
            Identifier identifier = entityType.m_5784345();
            if (!f_1398919.contains(entityType) && entityType.getType() == MobCategory.f_4501862) {
                if (identifier != BuiltInLootTables.EMPTY && this.f_6675703.remove(identifier) != null) {
                    throw new IllegalStateException(
                        String.format(
                            "Weird loottable '%s' for '%s', not a LivingEntity so should not have loot", identifier, Registry.ENTITY_TYPE.getKey(entityType)
                        )
                    );
                }
            } else if (identifier != BuiltInLootTables.EMPTY && set.add(identifier)) {
                LootTable.C_7790605 c_7790605 = this.f_6675703.remove(identifier);
                if (c_7790605 == null) {
                    throw new IllegalStateException(String.format("Missing loottable '%s' for '%s'", identifier, Registry.ENTITY_TYPE.getKey(entityType)));
                }

                biConsumer.accept(identifier, c_7790605);
            }
        }

        this.f_6675703.forEach(biConsumer::accept);
    }

    private void m_4840749(EntityType<?> entityType, LootTable.C_7790605 c_7790605) {
        this.m_5697733(entityType.m_5784345(), c_7790605);
    }

    private void m_5697733(Identifier identifier, LootTable.C_7790605 c_7790605) {
        this.f_6675703.put(identifier, c_7790605);
    }
}

