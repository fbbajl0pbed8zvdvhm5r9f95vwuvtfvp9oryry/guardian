package net.minecraft.data.advancement;

import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.FrameType;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.ChangedDimensionTrigger;
import net.minecraft.advancement.criterion.CuredZombieVillagerTrigger;
import net.minecraft.advancement.criterion.DamagePredicate;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.advancement.criterion.EnchantedItemTrigger;
import net.minecraft.advancement.criterion.EntityHurtPlayerTrigger;
import net.minecraft.advancement.criterion.InventoryChangedTrigger;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.advancement.criterion.LocationTrigger;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.feature.Feature;

public class StoryAdvancements implements Consumer<Consumer<Advancement>> {
    public void accept(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Blocks.GRASS_BLOCK,
                new TranslatableText("advancements.story.root.title"),
                new TranslatableText("advancements.story.root.description"),
                new Identifier("minecraft:textures/gui/advancements/backgrounds/stone.png"),
                FrameType.TASK,
                false,
                false,
                false
            )
            .criterion("crafting_table", InventoryChangedTrigger.Instance.hasItem(Blocks.CRAFTING_TABLE))
            .build(consumer, "story/root");
        Advancement advancement2 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.WOODEN_PICKAXE,
                new TranslatableText("advancements.story.mine_stone.title"),
                new TranslatableText("advancements.story.mine_stone.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("get_stone", InventoryChangedTrigger.Instance.hasItem(Blocks.COBBLESTONE))
            .build(consumer, "story/mine_stone");
        Advancement advancement3 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Items.STONE_PICKAXE,
                new TranslatableText("advancements.story.upgrade_tools.title"),
                new TranslatableText("advancements.story.upgrade_tools.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("stone_pickaxe", InventoryChangedTrigger.Instance.hasItem(Items.STONE_PICKAXE))
            .build(consumer, "story/upgrade_tools");
        Advancement advancement4 = Advancement.Builder.create()
            .parent(advancement3)
            .info(
                Items.IRON_INGOT,
                new TranslatableText("advancements.story.smelt_iron.title"),
                new TranslatableText("advancements.story.smelt_iron.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("iron", InventoryChangedTrigger.Instance.hasItem(Items.IRON_INGOT))
            .build(consumer, "story/smelt_iron");
        Advancement advancement5 = Advancement.Builder.create()
            .parent(advancement4)
            .info(
                Items.IRON_PICKAXE,
                new TranslatableText("advancements.story.iron_tools.title"),
                new TranslatableText("advancements.story.iron_tools.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("iron_pickaxe", InventoryChangedTrigger.Instance.hasItem(Items.IRON_PICKAXE))
            .build(consumer, "story/iron_tools");
        Advancement advancement6 = Advancement.Builder.create()
            .parent(advancement5)
            .info(
                Items.DIAMOND,
                new TranslatableText("advancements.story.mine_diamond.title"),
                new TranslatableText("advancements.story.mine_diamond.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("diamond", InventoryChangedTrigger.Instance.hasItem(Items.DIAMOND))
            .build(consumer, "story/mine_diamond");
        Advancement advancement7 = Advancement.Builder.create()
            .parent(advancement4)
            .info(
                Items.LAVA_BUCKET,
                new TranslatableText("advancements.story.lava_bucket.title"),
                new TranslatableText("advancements.story.lava_bucket.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("lava_bucket", InventoryChangedTrigger.Instance.hasItem(Items.LAVA_BUCKET))
            .build(consumer, "story/lava_bucket");
        Advancement advancement8 = Advancement.Builder.create()
            .parent(advancement4)
            .info(
                Items.IRON_CHESTPLATE,
                new TranslatableText("advancements.story.obtain_armor.title"),
                new TranslatableText("advancements.story.obtain_armor.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .strategy(RequirementsStrategy.OR)
            .criterion("iron_helmet", InventoryChangedTrigger.Instance.hasItem(Items.IRON_HELMET))
            .criterion("iron_chestplate", InventoryChangedTrigger.Instance.hasItem(Items.IRON_CHESTPLATE))
            .criterion("iron_leggings", InventoryChangedTrigger.Instance.hasItem(Items.IRON_LEGGINGS))
            .criterion("iron_boots", InventoryChangedTrigger.Instance.hasItem(Items.IRON_BOOTS))
            .build(consumer, "story/obtain_armor");
        Advancement advancement9 = Advancement.Builder.create()
            .parent(advancement6)
            .info(
                Items.ENCHANTED_BOOK,
                new TranslatableText("advancements.story.enchant_item.title"),
                new TranslatableText("advancements.story.enchant_item.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("enchanted_item", EnchantedItemTrigger.Instance.enchantedItem())
            .build(consumer, "story/enchant_item");
        Advancement advancement10 = Advancement.Builder.create()
            .parent(advancement7)
            .info(
                Blocks.OBSIDIAN,
                new TranslatableText("advancements.story.form_obsidian.title"),
                new TranslatableText("advancements.story.form_obsidian.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("obsidian", InventoryChangedTrigger.Instance.hasItem(Blocks.OBSIDIAN))
            .build(consumer, "story/form_obsidian");
        Advancement advancement11 = Advancement.Builder.create()
            .parent(advancement8)
            .info(
                Items.SHIELD,
                new TranslatableText("advancements.story.deflect_arrow.title"),
                new TranslatableText("advancements.story.deflect_arrow.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion(
                "deflected_projectile",
                EntityHurtPlayerTrigger.Instance.entityHurtPlayer(
                    DamagePredicate.Instance.damageInstance().type(DamageSourcePredicate.Instance.damageType().projectile(true)).blocked(true)
                )
            )
            .build(consumer, "story/deflect_arrow");
        Advancement advancement12 = Advancement.Builder.create()
            .parent(advancement6)
            .info(
                Items.DIAMOND_CHESTPLATE,
                new TranslatableText("advancements.story.shiny_gear.title"),
                new TranslatableText("advancements.story.shiny_gear.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .strategy(RequirementsStrategy.OR)
            .criterion("diamond_helmet", InventoryChangedTrigger.Instance.hasItem(Items.DIAMOND_HELMET))
            .criterion("diamond_chestplate", InventoryChangedTrigger.Instance.hasItem(Items.DIAMOND_CHESTPLATE))
            .criterion("diamond_leggings", InventoryChangedTrigger.Instance.hasItem(Items.DIAMOND_LEGGINGS))
            .criterion("diamond_boots", InventoryChangedTrigger.Instance.hasItem(Items.DIAMOND_BOOTS))
            .build(consumer, "story/shiny_gear");
        Advancement advancement13 = Advancement.Builder.create()
            .parent(advancement10)
            .info(
                Items.FLINT_AND_STEEL,
                new TranslatableText("advancements.story.enter_the_nether.title"),
                new TranslatableText("advancements.story.enter_the_nether.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("entered_nether", ChangedDimensionTrigger.Instance.changedDimension(DimensionType.NETHER))
            .build(consumer, "story/enter_the_nether");
        Advancement advancement14 = Advancement.Builder.create()
            .parent(advancement13)
            .info(
                Items.GOLDEN_APPLE,
                new TranslatableText("advancements.story.cure_zombie_villager.title"),
                new TranslatableText("advancements.story.cure_zombie_villager.description"),
                null,
                FrameType.GOAL,
                true,
                true,
                false
            )
            .criterion("cured_zombie", CuredZombieVillagerTrigger.Instance.curedZombieVillager())
            .build(consumer, "story/cure_zombie_villager");
        Advancement advancement15 = Advancement.Builder.create()
            .parent(advancement13)
            .info(
                Items.ENDER_EYE,
                new TranslatableText("advancements.story.follow_ender_eye.title"),
                new TranslatableText("advancements.story.follow_ender_eye.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("in_stronghold", LocationTrigger.Instance.located(LocationPredicate.inStructure(Feature.STRONGHOLD)))
            .build(consumer, "story/follow_ender_eye");
        Advancement advancement16 = Advancement.Builder.create()
            .parent(advancement15)
            .info(
                Blocks.END_STONE,
                new TranslatableText("advancements.story.enter_the_end.title"),
                new TranslatableText("advancements.story.enter_the_end.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("entered_end", ChangedDimensionTrigger.Instance.changedDimension(DimensionType.THE_END))
            .build(consumer, "story/enter_the_end");
    }
}

