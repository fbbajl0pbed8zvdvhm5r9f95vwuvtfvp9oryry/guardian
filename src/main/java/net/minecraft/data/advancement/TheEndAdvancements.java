package net.minecraft.data.advancement;

import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.FrameType;
import net.minecraft.advancement.criterion.ChangedDimensionTrigger;
import net.minecraft.advancement.criterion.DistancePredicate;
import net.minecraft.advancement.criterion.EnterBlockTrigger;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.advancement.criterion.InventoryChangedTrigger;
import net.minecraft.advancement.criterion.KilledTrigger;
import net.minecraft.advancement.criterion.LevitationTrigger;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.advancement.criterion.LocationTrigger;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.advancement.criterion.SummonedEntityTrigger;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.feature.Feature;

public class TheEndAdvancements implements Consumer<Consumer<Advancement>> {
    public void accept(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Blocks.END_STONE,
                new TranslatableText("advancements.end.root.title"),
                new TranslatableText("advancements.end.root.description"),
                new Identifier("minecraft:textures/gui/advancements/backgrounds/end.png"),
                FrameType.TASK,
                false,
                false,
                false
            )
            .criterion("entered_end", ChangedDimensionTrigger.Instance.changedDimension(DimensionType.THE_END))
            .build(consumer, "end/root");
        Advancement advancement2 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Blocks.DRAGON_HEAD,
                new TranslatableText("advancements.end.kill_dragon.title"),
                new TranslatableText("advancements.end.kill_dragon.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("killed_dragon", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ENDER_DRAGON)))
            .build(consumer, "end/kill_dragon");
        Advancement advancement3 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Items.ENDER_PEARL,
                new TranslatableText("advancements.end.enter_end_gateway.title"),
                new TranslatableText("advancements.end.enter_end_gateway.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("entered_end_gateway", EnterBlockTrigger.Instance.enteredBlock(Blocks.END_GATEWAY))
            .build(consumer, "end/enter_end_gateway");
        Advancement advancement4 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Items.END_CRYSTAL,
                new TranslatableText("advancements.end.respawn_dragon.title"),
                new TranslatableText("advancements.end.respawn_dragon.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("summoned_dragon", SummonedEntityTrigger.Instance.summonedEntity(EntityPredicate.Builder.create().type(EntityType.ENDER_DRAGON)))
            .build(consumer, "end/respawn_dragon");
        Advancement advancement5 = Advancement.Builder.create()
            .parent(advancement3)
            .info(
                Blocks.PURPUR_BLOCK,
                new TranslatableText("advancements.end.find_end_city.title"),
                new TranslatableText("advancements.end.find_end_city.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("in_city", LocationTrigger.Instance.located(LocationPredicate.inStructure(Feature.END_CITY)))
            .build(consumer, "end/find_end_city");
        Advancement advancement6 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Items.DRAGON_BREATH,
                new TranslatableText("advancements.end.dragon_breath.title"),
                new TranslatableText("advancements.end.dragon_breath.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("dragon_breath", InventoryChangedTrigger.Instance.hasItem(Items.DRAGON_BREATH))
            .build(consumer, "end/dragon_breath");
        Advancement advancement7 = Advancement.Builder.create()
            .parent(advancement5)
            .info(
                Items.SHULKER_SHELL,
                new TranslatableText("advancements.end.levitate.title"),
                new TranslatableText("advancements.end.levitate.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(50))
            .criterion("levitated", LevitationTrigger.Instance.levitated(DistancePredicate.vertical(NumberPredicate.Floats.ofAtLeast(50.0F))))
            .build(consumer, "end/levitate");
        Advancement advancement8 = Advancement.Builder.create()
            .parent(advancement5)
            .info(
                Items.ELYTRA,
                new TranslatableText("advancements.end.elytra.title"),
                new TranslatableText("advancements.end.elytra.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("elytra", InventoryChangedTrigger.Instance.hasItem(Items.ELYTRA))
            .build(consumer, "end/elytra");
        Advancement advancement9 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Blocks.DRAGON_EGG,
                new TranslatableText("advancements.end.dragon_egg.title"),
                new TranslatableText("advancements.end.dragon_egg.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("dragon_egg", InventoryChangedTrigger.Instance.hasItem(Blocks.DRAGON_EGG))
            .build(consumer, "end/dragon_egg");
    }
}

