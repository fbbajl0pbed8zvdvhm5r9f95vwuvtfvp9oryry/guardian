package net.minecraft.data.advancements.packs;

import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.mines.UnlockMode;
import net.minecraft.world.level.mines.WorldEffects;

public class VanillaMineAdvancements implements AdvancementSubProvider {
    @Override
    public void generate(HolderLookup.Provider provider, Consumer<AdvancementHolder> consumer) {
        HolderGetter<Item> holderGetter = provider.lookupOrThrow(Registries.ITEM);
        AdvancementHolder advancementHolder = Advancement.Builder.advancement()
            .display(
                Items.MINE_CRAFTER,
                Component.translatable("advancements.adventure.enter_a_mine.title"),
                Component.translatable("advancements.adventure.enter_a_mine.description"),
                ResourceLocation.withDefaultNamespace("gui/advancements/backgrounds/mines"),
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("entered_a_mine", ChangeDimensionTrigger.TriggerInstance.changedDimension())
            .save(consumer, "mines/enter_a_mine");
        AdvancementHolder advancementHolder2 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.MINE_INGREDIENT,
                Component.translatable("advancements.mine.get_mine_ingredient.title"),
                Component.translatable("advancements.mine.get_mine_ingredient.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("mine_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(Items.MINE_INGREDIENT))
            .save(consumer, "mines/get_mine_ingredient");
        AdvancementHolder advancementHolder3 = Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.GOLD_INGOT,
                Component.translatable("advancements.mine.cash_in.title"),
                Component.translatable("advancements.mine.cash_in.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion(
                "cash_in", ItemUsedOnLocationTrigger.TriggerInstance.cashedInItems(ItemPredicate.Builder.item().of(holderGetter, Items.MINE_INGREDIENT))
            )
            .save(consumer, "mines/cash_in_mine_ingredient");
        AdvancementHolder advancementHolder4 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.MINE,
                Component.translatable("advancements.adventure.level.title"),
                Component.translatable("advancements.adventure.level.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(10))
            .addCriterion("complete_level", PlayerTrigger.TriggerInstance.levelCompleted())
            .save(consumer, "mines/level_completed");
        Advancement.Builder.advancement()
            .parent(advancementHolder4)
            .display(
                Items.MINE_REVISITOR,
                Component.translatable("advancements.adventure.mine_revisitor_activated.title"),
                Component.translatable("advancements.adventure.mine_revisitor_activated.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("mine_revisitor_activated", PlayerTrigger.TriggerInstance.mineRevisitorActivated())
            .save(consumer, "mines/mine_revisitor_activated");
        Advancement.Builder builder = Advancement.Builder.advancement()
            .parent(advancementHolder4)
            .display(
                Items.NETHERITE_PICKAXE,
                Component.translatable("advancements.mines.all_mine_ingredients.title"),
                Component.translatable("advancements.mines.all_mine_ingredients.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(100));
        BuiltInRegistries.WORLD_EFFECT
            .listElements()
            .filter(reference -> reference.value().unlockMode() != UnlockMode.NEVER_UNLOCKED)
            .forEach(
                reference -> builder.addCriterion(reference.getRegisteredName(), PlayerTrigger.TriggerInstance.levelCompletedWithEffects(reference.value()))
            );
        builder.save(consumer, "mines/all_mine_ingredients");
        Advancement.Builder.advancement()
            .parent(advancementHolder4)
            .display(
                Items.EXPERIENCE_BOTTLE,
                Component.translatable("advancements.adventure.mine_crafter_upgraded.title"),
                Component.translatable("advancements.adventure.mine_crafter_upgraded.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(10))
            .addCriterion("mine_crafter_upgraded", PlayerTrigger.TriggerInstance.mineCrafterUpgraded())
            .save(consumer, "mines/mine_crafter_upgraded");
        Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.GRAVE_ADVANCEMENT,
                Component.translatable("advancements.adventure.level_failed.title"),
                Component.translatable("advancements.adventure.level_failed.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                true
            )
            .rewards(AdvancementRewards.Builder.experience(0))
            .addCriterion("level_failed", PlayerTrigger.TriggerInstance.levelFailed())
            .save(consumer, "mines/player_failed_level");
        AdvancementHolder advancementHolder5 = Advancement.Builder.advancement()
            .parent(advancementHolder4)
            .display(
                Items.WATER_BUCKET,
                Component.translatable("advancements.adventure.water_world.title"),
                Component.translatable("advancements.adventure.water_world.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("complete_level", PlayerTrigger.TriggerInstance.levelCompletedWithEffects(WorldEffects.WATER_WORLD))
            .save(consumer, "mines/complete_water_world_level");
        Advancement.Builder.advancement()
            .parent(advancementHolder5)
            .display(
                Items.PUFFERFISH,
                Component.translatable("advancements.adventure.water_cave.title"),
                Component.translatable("advancements.adventure.water_cave.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("complete_level", PlayerTrigger.TriggerInstance.levelCompletedWithEffects(WorldEffects.WATER_WORLD, WorldEffects.CAVE_WORLD))
            .save(consumer, "mines/complete_water_cave_level");
        Advancement.Builder.advancement()
            .parent(advancementHolder5)
            .display(
                Items.LEATHER_HELMET,
                Component.translatable("advancements.adventure.deluge.title"),
                Component.translatable("advancements.adventure.deluge.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("complete_level", PlayerTrigger.TriggerInstance.levelCompletedWithEffects(WorldEffects.ETERNAL_RAIN, WorldEffects.WATER_WORLD))
            .save(consumer, "mines/complete_deluge_level");
    }
}

