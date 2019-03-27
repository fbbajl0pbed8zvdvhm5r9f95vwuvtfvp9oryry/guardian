package net.minecraft.data.advancement;

import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.FrameType;
import net.minecraft.advancement.criterion.BrewedPotionTrigger;
import net.minecraft.advancement.criterion.ChangedDimensionTrigger;
import net.minecraft.advancement.criterion.ConstructBeaconTrigger;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.advancement.criterion.DistancePredicate;
import net.minecraft.advancement.criterion.EffectsChangedTrigger;
import net.minecraft.advancement.criterion.EffectsPredicate;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.advancement.criterion.InventoryChangedTrigger;
import net.minecraft.advancement.criterion.KilledTrigger;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.advancement.criterion.LocationTrigger;
import net.minecraft.advancement.criterion.NetherTravelTrigger;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.advancement.criterion.SummonedEntityTrigger;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.feature.Feature;

public class NetherAdvancements implements Consumer<Consumer<Advancement>> {
    public void accept(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Blocks.RED_NETHER_BRICK,
                new TranslatableText("advancements.nether.root.title"),
                new TranslatableText("advancements.nether.root.description"),
                new Identifier("textures/gui/advancements/backgrounds/nether.png"),
                FrameType.TASK,
                false,
                false,
                false
            )
            .criterion("entered_nether", ChangedDimensionTrigger.Instance.changedDimension(DimensionType.NETHER))
            .build(consumer, "nether/root");
        Advancement advancement2 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.FIRE_CHARGE,
                new TranslatableText("advancements.nether.return_to_sender.title"),
                new TranslatableText("advancements.nether.return_to_sender.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(50))
            .criterion(
                "killed_ghast",
                KilledTrigger.Instance.playerKilledEntity(
                    EntityPredicate.Builder.create().type(EntityType.GHAST),
                    DamageSourcePredicate.Instance.damageType().projectile(true).direct(EntityPredicate.Builder.create().type(EntityType.FIREBALL))
                )
            )
            .build(consumer, "nether/return_to_sender");
        Advancement advancement3 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Blocks.NETHER_BRICKS,
                new TranslatableText("advancements.nether.find_fortress.title"),
                new TranslatableText("advancements.nether.find_fortress.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("fortress", LocationTrigger.Instance.located(LocationPredicate.inStructure(Feature.FORTRESS)))
            .build(consumer, "nether/find_fortress");
        Advancement advancement4 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.EMPTY_MAP,
                new TranslatableText("advancements.nether.fast_travel.title"),
                new TranslatableText("advancements.nether.fast_travel.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .criterion(
                "travelled", NetherTravelTrigger.Instance.travelledThroughNether(DistancePredicate.horizontal(NumberPredicate.Floats.ofAtLeast(7000.0F)))
            )
            .build(consumer, "nether/fast_travel");
        Advancement advancement5 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Items.GHAST_TEAR,
                new TranslatableText("advancements.nether.uneasy_alliance.title"),
                new TranslatableText("advancements.nether.uneasy_alliance.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .criterion(
                "killed_ghast",
                KilledTrigger.Instance.playerKilledEntity(
                    EntityPredicate.Builder.create().type(EntityType.GHAST).location(LocationPredicate.inDimension(DimensionType.OVERWORLD))
                )
            )
            .build(consumer, "nether/uneasy_alliance");
        Advancement advancement6 = Advancement.Builder.create()
            .parent(advancement3)
            .info(
                Blocks.WITHER_SKELETON_SKULL,
                new TranslatableText("advancements.nether.get_wither_skull.title"),
                new TranslatableText("advancements.nether.get_wither_skull.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("wither_skull", InventoryChangedTrigger.Instance.hasItem(Blocks.WITHER_SKELETON_SKULL))
            .build(consumer, "nether/get_wither_skull");
        Advancement advancement7 = Advancement.Builder.create()
            .parent(advancement6)
            .info(
                Items.NETHER_STAR,
                new TranslatableText("advancements.nether.summon_wither.title"),
                new TranslatableText("advancements.nether.summon_wither.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("summoned", SummonedEntityTrigger.Instance.summonedEntity(EntityPredicate.Builder.create().type(EntityType.WITCHER)))
            .build(consumer, "nether/summon_wither");
        Advancement advancement8 = Advancement.Builder.create()
            .parent(advancement3)
            .info(
                Items.BLAZE_ROD,
                new TranslatableText("advancements.nether.obtain_blaze_rod.title"),
                new TranslatableText("advancements.nether.obtain_blaze_rod.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("blaze_rod", InventoryChangedTrigger.Instance.hasItem(Items.BLAZE_ROD))
            .build(consumer, "nether/obtain_blaze_rod");
        Advancement advancement9 = Advancement.Builder.create()
            .parent(advancement7)
            .info(
                Blocks.BEACON,
                new TranslatableText("advancements.nether.create_beacon.title"),
                new TranslatableText("advancements.nether.create_beacon.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("beacon", ConstructBeaconTrigger.Instance.constructedBeacon(NumberPredicate.Ints.ofAtLeast(1)))
            .build(consumer, "nether/create_beacon");
        Advancement advancement10 = Advancement.Builder.create()
            .parent(advancement9)
            .info(
                Blocks.BEACON,
                new TranslatableText("advancements.nether.create_full_beacon.title"),
                new TranslatableText("advancements.nether.create_full_beacon.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("beacon", ConstructBeaconTrigger.Instance.constructedBeacon(NumberPredicate.Ints.of(4)))
            .build(consumer, "nether/create_full_beacon");
        Advancement advancement11 = Advancement.Builder.create()
            .parent(advancement8)
            .info(
                Items.POTION,
                new TranslatableText("advancements.nether.brew_potion.title"),
                new TranslatableText("advancements.nether.brew_potion.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("potion", BrewedPotionTrigger.Instance.brewedPotion())
            .build(consumer, "nether/brew_potion");
        Advancement advancement12 = Advancement.Builder.create()
            .parent(advancement11)
            .info(
                Items.MILK_BUCKET,
                new TranslatableText("advancements.nether.all_potions.title"),
                new TranslatableText("advancements.nether.all_potions.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .criterion(
                "all_effects",
                EffectsChangedTrigger.Instance.hasEffects(
                    EffectsPredicate.effects()
                        .and(StatusEffects.SPEED)
                        .and(StatusEffects.SLOWNESS)
                        .and(StatusEffects.STRENGTH)
                        .and(StatusEffects.JUMP_BOOST)
                        .and(StatusEffects.REGENERATION)
                        .and(StatusEffects.FIRE_RESISTANCE)
                        .and(StatusEffects.WATER_BREATHING)
                        .and(StatusEffects.INVISIBILITY)
                        .and(StatusEffects.NIGHT_VISION)
                        .and(StatusEffects.WEAKNESS)
                        .and(StatusEffects.POISON)
                        .and(StatusEffects.SLOW_FALLING)
                        .and(StatusEffects.RESISTANCE)
                )
            )
            .build(consumer, "nether/all_potions");
        Advancement advancement13 = Advancement.Builder.create()
            .parent(advancement12)
            .info(
                Items.BUCKET,
                new TranslatableText("advancements.nether.all_effects.title"),
                new TranslatableText("advancements.nether.all_effects.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                true
            )
            .rewards(AdvancementRewards.Builder.xp(1000))
            .criterion(
                "all_effects",
                EffectsChangedTrigger.Instance.hasEffects(
                    EffectsPredicate.effects()
                        .and(StatusEffects.SPEED)
                        .and(StatusEffects.SLOWNESS)
                        .and(StatusEffects.STRENGTH)
                        .and(StatusEffects.JUMP_BOOST)
                        .and(StatusEffects.REGENERATION)
                        .and(StatusEffects.FIRE_RESISTANCE)
                        .and(StatusEffects.WATER_BREATHING)
                        .and(StatusEffects.INVISIBILITY)
                        .and(StatusEffects.NIGHT_VISION)
                        .and(StatusEffects.WEAKNESS)
                        .and(StatusEffects.POISON)
                        .and(StatusEffects.WITHER)
                        .and(StatusEffects.HASTE)
                        .and(StatusEffects.MINING_FATIGUE)
                        .and(StatusEffects.LEVITATION)
                        .and(StatusEffects.GLOWING)
                        .and(StatusEffects.ABSORPTION)
                        .and(StatusEffects.HUNGER)
                        .and(StatusEffects.NAUSEA)
                        .and(StatusEffects.RESISTANCE)
                        .and(StatusEffects.SLOW_FALLING)
                        .and(StatusEffects.CONDUIT_POWER)
                        .and(StatusEffects.DOLPHINS_GRACE)
                        .and(StatusEffects.SATURATION)
                        .and(StatusEffects.BLINDNESS)
                        .and(StatusEffects.BAD_OMEN)
                        .and(StatusEffects.HERO_OF_THE_VILLAGE)
                )
            )
            .build(consumer, "nether/all_effects");
    }
}

