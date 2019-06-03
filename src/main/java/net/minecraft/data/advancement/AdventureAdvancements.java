package net.minecraft.data.advancement;

import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.FrameType;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.ChanneledLightningTrigger;
import net.minecraft.advancement.criterion.DamagePredicate;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.advancement.criterion.DistancePredicate;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.advancement.criterion.KilledTrigger;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.advancement.criterion.LocationTrigger;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.advancement.criterion.PlayerHurtEntityTrigger;
import net.minecraft.advancement.criterion.SummonedEntityTrigger;
import net.minecraft.advancement.criterion.UsedTotemTrigger;
import net.minecraft.advancement.criterion.VillagerTradeTrigger;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_08779115;
import net.minecraft.unmapped.C_14244240;
import net.minecraft.unmapped.C_41742216;
import net.minecraft.unmapped.C_63270582;
import net.minecraft.unmapped.C_92011645;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class AdventureAdvancements implements Consumer<Consumer<Advancement>> {
    private static final Biome[] EXPLORABLE_BIOMES = new Biome[]{
        Biomes.BIRCH_FOREST_HILLS,
        Biomes.RIVER,
        Biomes.SWAMPLAND,
        Biomes.DESERT,
        Biomes.FOREST_HILLS,
        Biomes.REDWOOD_TAIGA_HILLS,
        Biomes.TAIGA_COLD,
        Biomes.MESA,
        Biomes.FOREST,
        Biomes.STONE_BEACH,
        Biomes.ICE_FLATS,
        Biomes.TAIGA_HILLS,
        Biomes.ICE_MOUNTAINS,
        Biomes.MESA_ROCK,
        Biomes.SAVANNA,
        Biomes.PLAINS,
        Biomes.FROZEN_RIVER,
        Biomes.REDWOOD_TAIGA,
        Biomes.COLD_BEACH,
        Biomes.JUNGLE_HILLS,
        Biomes.JUNGLE_EDGE,
        Biomes.MUSHROOM_ISLAND_SHORE,
        Biomes.EXTREME_HILLS,
        Biomes.DESERT_HILLS,
        Biomes.JUNGLE,
        Biomes.BEACHES,
        Biomes.SAVANNA_ROCK,
        Biomes.TAIGA_COLD_HILLS,
        Biomes.MESA_CLEAR_ROCK,
        Biomes.ROOFED_FOREST,
        Biomes.TAIGA,
        Biomes.BIRCH_FOREST,
        Biomes.MUSHROOM_ISLAND,
        Biomes.EXTREME_HILLS_WITH_TREES,
        Biomes.WARM_OCEAN,
        Biomes.LUKEWARM_OCEAN,
        Biomes.COLD_OCEAN,
        Biomes.DEEP_LUKEWARM_OCEAN,
        Biomes.DEEP_COLD_OCEAN,
        Biomes.DEEP_FROZEN_OCEAN,
        Biomes.BAMBOO_JUNGLE,
        Biomes.BAMBOO_JUNGLE_HILLS
    };
    private static final EntityType<?>[] MOBS_TO_KILL = new EntityType[]{
        EntityType.CAVE_SPIDER,
        EntityType.SPIDER,
        EntityType.ZOMBIE_PIGMAN,
        EntityType.ENDERMAN,
        EntityType.BLAZE,
        EntityType.CREEPER,
        EntityType.EVOCATION_ILLAGER,
        EntityType.GHAST,
        EntityType.GUARDIAN,
        EntityType.HUSK,
        EntityType.MAGMA_CUBE,
        EntityType.SHULKER,
        EntityType.SILVERFISH,
        EntityType.SKELETON,
        EntityType.SLIME,
        EntityType.STRAY,
        EntityType.VINDICATION_ILLAGER,
        EntityType.WITCH,
        EntityType.WITHER_SKELETON,
        EntityType.ZOMBIE,
        EntityType.ZOMBIE_VILLAGER,
        EntityType.PHANTOM,
        EntityType.DROWNED,
        EntityType.PILLAGER,
        EntityType.RAVAGER
    };

    public void accept(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Items.EMPTY_MAP,
                new TranslatableText("advancements.adventure.root.title"),
                new TranslatableText("advancements.adventure.root.description"),
                new Identifier("textures/gui/advancements/backgrounds/adventure.png"),
                FrameType.TASK,
                false,
                false,
                false
            )
            .strategy(RequirementsStrategy.OR)
            .criterion("killed_something", KilledTrigger.Instance.playerKilledEntity())
            .criterion("killed_by_something", KilledTrigger.Instance.entityKilledPlayer())
            .build(consumer, "adventure/root");
        Advancement advancement2 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Blocks.RED_BED,
                new TranslatableText("advancements.adventure.sleep_in_bed.title"),
                new TranslatableText("advancements.adventure.sleep_in_bed.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("slept_in_bed", LocationTrigger.Instance.sleptInBed())
            .build(consumer, "adventure/sleep_in_bed");
        Advancement advancement3 = this.addBiomes(Advancement.Builder.create())
            .parent(advancement2)
            .info(
                Items.DIAMOND_BOOTS,
                new TranslatableText("advancements.adventure.adventuring_time.title"),
                new TranslatableText("advancements.adventure.adventuring_time.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(500))
            .build(consumer, "adventure/adventuring_time");
        Advancement advancement4 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.EMERALD,
                new TranslatableText("advancements.adventure.trade.title"),
                new TranslatableText("advancements.adventure.trade.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("traded", VillagerTradeTrigger.Instance.tradedWithVillager())
            .build(consumer, "adventure/trade");
        Advancement advancement5 = this.addMobsToKill(Advancement.Builder.create())
            .parent(advancement)
            .info(
                Items.IRON_SWORD,
                new TranslatableText("advancements.adventure.kill_a_mob.title"),
                new TranslatableText("advancements.adventure.kill_a_mob.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .strategy(RequirementsStrategy.OR)
            .build(consumer, "adventure/kill_a_mob");
        Advancement advancement6 = this.addMobsToKill(Advancement.Builder.create())
            .parent(advancement5)
            .info(
                Items.DIAMOND_SWORD,
                new TranslatableText("advancements.adventure.kill_all_mobs.title"),
                new TranslatableText("advancements.adventure.kill_all_mobs.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .build(consumer, "adventure/kill_all_mobs");
        Advancement advancement7 = Advancement.Builder.create()
            .parent(advancement5)
            .info(
                Items.BOW,
                new TranslatableText("advancements.adventure.shoot_arrow.title"),
                new TranslatableText("advancements.adventure.shoot_arrow.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion(
                "shot_arrow",
                PlayerHurtEntityTrigger.Instance.playerHurtEntity(
                    DamagePredicate.Instance.damageInstance()
                        .type(DamageSourcePredicate.Instance.damageType().projectile(true).direct(EntityPredicate.Builder.create().type(EntityType.ARROW)))
                )
            )
            .build(consumer, "adventure/shoot_arrow");
        Advancement advancement8 = Advancement.Builder.create()
            .parent(advancement5)
            .info(
                Items.TRIDENT,
                new TranslatableText("advancements.adventure.throw_trident.title"),
                new TranslatableText("advancements.adventure.throw_trident.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion(
                "shot_trident",
                PlayerHurtEntityTrigger.Instance.playerHurtEntity(
                    DamagePredicate.Instance.damageInstance()
                        .type(DamageSourcePredicate.Instance.damageType().projectile(true).direct(EntityPredicate.Builder.create().type(EntityType.TRIDENT)))
                )
            )
            .build(consumer, "adventure/throw_trident");
        Advancement advancement9 = Advancement.Builder.create()
            .parent(advancement8)
            .info(
                Items.TRIDENT,
                new TranslatableText("advancements.adventure.very_very_frightening.title"),
                new TranslatableText("advancements.adventure.very_very_frightening.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion(
                "struck_villager", ChanneledLightningTrigger.Instance.channeledLightning(EntityPredicate.Builder.create().type(EntityType.VILLAGER).build())
            )
            .build(consumer, "adventure/very_very_frightening");
        Advancement advancement10 = Advancement.Builder.create()
            .parent(advancement4)
            .info(
                Blocks.CARVED_PUMPKIN,
                new TranslatableText("advancements.adventure.summon_iron_golem.title"),
                new TranslatableText("advancements.adventure.summon_iron_golem.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("summoned_golem", SummonedEntityTrigger.Instance.summonedEntity(EntityPredicate.Builder.create().type(EntityType.IRON_GOLEM)))
            .build(consumer, "adventure/summon_iron_golem");
        Advancement advancement11 = Advancement.Builder.create()
            .parent(advancement7)
            .info(
                Items.ARROW,
                new TranslatableText("advancements.adventure.sniper_duel.title"),
                new TranslatableText("advancements.adventure.sniper_duel.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(50))
            .criterion(
                "killed_skeleton",
                KilledTrigger.Instance.playerKilledEntity(
                    EntityPredicate.Builder.create().type(EntityType.SKELETON).distance(DistancePredicate.horizontal(NumberPredicate.Floats.ofAtLeast(50.0F))),
                    DamageSourcePredicate.Instance.damageType().projectile(true)
                )
            )
            .build(consumer, "adventure/sniper_duel");
        Advancement advancement12 = Advancement.Builder.create()
            .parent(advancement5)
            .info(
                Items.TOTEM_OF_UNDYING,
                new TranslatableText("advancements.adventure.totem_of_undying.title"),
                new TranslatableText("advancements.adventure.totem_of_undying.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("used_totem", UsedTotemTrigger.Instance.usedTotem(Items.TOTEM_OF_UNDYING))
            .build(consumer, "adventure/totem_of_undying");
        Advancement advancement13 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.CROSSBOW,
                new TranslatableText("advancements.adventure.ol_betsy.title"),
                new TranslatableText("advancements.adventure.ol_betsy.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("shot_crossbow", C_14244240.C_12205099.m_39435854(Items.CROSSBOW))
            .build(consumer, "adventure/ol_betsy");
        Advancement advancement14 = Advancement.Builder.create()
            .parent(advancement13)
            .info(
                Items.CROSSBOW,
                new TranslatableText("advancements.adventure.whos_the_pillager_now.title"),
                new TranslatableText("advancements.adventure.whos_the_pillager_now.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("kill_pillager", C_63270582.C_07911462.m_57482179(EntityPredicate.Builder.create().type(EntityType.PILLAGER)))
            .build(consumer, "adventure/whos_the_pillager_now");
        Advancement advancement15 = Advancement.Builder.create()
            .parent(advancement13)
            .info(
                Items.CROSSBOW,
                new TranslatableText("advancements.adventure.two_birds_one_arrow.title"),
                new TranslatableText("advancements.adventure.two_birds_one_arrow.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(65))
            .criterion(
                "two_birds",
                C_63270582.C_07911462.m_57482179(
                    EntityPredicate.Builder.create().type(EntityType.PHANTOM), EntityPredicate.Builder.create().type(EntityType.PHANTOM)
                )
            )
            .build(consumer, "adventure/two_birds_one_arrow");
        Advancement advancement16 = Advancement.Builder.create()
            .parent(advancement13)
            .info(
                Items.CROSSBOW,
                new TranslatableText("advancements.adventure.arbalistic.title"),
                new TranslatableText("advancements.adventure.arbalistic.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                true
            )
            .rewards(AdvancementRewards.Builder.xp(85))
            .criterion("arbalistic", C_63270582.C_07911462.m_95969029(NumberPredicate.Ints.of(5)))
            .build(consumer, "adventure/arbalistic");
        Advancement advancement17 = Advancement.Builder.create()
            .parent(advancement)
            .m_18956229(
                C_08779115.m_78536799(),
                new TranslatableText("advancements.adventure.voluntary_exile.title"),
                new TranslatableText("advancements.adventure.voluntary_exile.description"),
                null,
                FrameType.TASK,
                true,
                true,
                true
            )
            .criterion(
                "voluntary_exile",
                KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().m_39630675(C_41742216.f_00535522).m_16771517(C_92011645.f_96699644))
            )
            .build(consumer, "adventure/voluntary_exile");
        Advancement advancement18 = Advancement.Builder.create()
            .parent(advancement17)
            .m_18956229(
                C_08779115.m_78536799(),
                new TranslatableText("advancements.adventure.hero_of_the_village.title"),
                new TranslatableText("advancements.adventure.hero_of_the_village.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                true
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .criterion("hero_of_the_village", LocationTrigger.Instance.m_98247558())
            .build(consumer, "adventure/hero_of_the_village");
    }

    private Advancement.Builder addMobsToKill(Advancement.Builder builder) {
        for (EntityType<?> entityType : MOBS_TO_KILL) {
            builder.criterion(
                Registry.ENTITY_TYPE.getKey(entityType).toString(),
                KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(entityType))
            );
        }

        return builder;
    }

    private Advancement.Builder addBiomes(Advancement.Builder builder) {
        for (Biome biome : EXPLORABLE_BIOMES) {
            builder.criterion(Registry.BIOME.getKey(biome).toString(), LocationTrigger.Instance.located(LocationPredicate.inBiome(biome)));
        }

        return builder;
    }
}

