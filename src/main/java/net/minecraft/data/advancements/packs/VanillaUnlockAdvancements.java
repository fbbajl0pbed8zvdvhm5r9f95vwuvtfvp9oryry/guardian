package net.minecraft.data.advancements.packs;

import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.mines.WorldEffects;

public class VanillaUnlockAdvancements implements AdvancementSubProvider {
    @Override
    public void generate(HolderLookup.Provider provider, Consumer<AdvancementHolder> consumer) {
        HolderGetter<Item> holderGetter = provider.lookupOrThrow(Registries.ITEM);
        AdvancementHolder advancementHolder = Advancement.Builder.advancement()
            .display(
                Items.EXPERIENCE_BOTTLE,
                Component.translatable("advancements.unlocks.root.title"),
                Component.translatable("advancements.unlocks.root.description"),
                ResourceLocation.withDefaultNamespace("gui/advancements/backgrounds/unlocks"),
                AdvancementType.TASK,
                false,
                false,
                false
            )
            .addCriterion("complete_level", PlayerTrigger.TriggerInstance.levelCompleted())
            .save(consumer, "unlocks/root");
        AdvancementHolder advancementHolder2 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.BOOK,
                Component.translatable("advancements.unlocks.player_unlock_bought.title"),
                Component.translatable("advancements.unlocks.player_unlock_bought.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(10))
            .addCriterion("player_unlock_bought", PlayerTrigger.TriggerInstance.playerUnlockBought())
            .save(consumer, "unlocks/kaizen");
        Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.POISONOUS_POTATO,
                Component.translatable("advancements.unlocks.player_unlock_unlocked.title"),
                Component.translatable("advancements.unlocks.player_unlock_unlocked.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(10))
            .addCriterion("player_unlock_unlocked", PlayerTrigger.TriggerInstance.playerUnlockUnlocked())
            .save(consumer, "unlocks/how_do_i_unlock_that");
        AdvancementHolder advancementHolder3 = Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.BOOKSHELF,
                Component.translatable("advancements.unlocks.sigma_grindset.title"),
                Component.translatable("advancements.unlocks.sigma_grindset.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                true
            )
            .addCriterion("player_unlock_bought", PlayerTrigger.TriggerInstance.playerUnlockBought(PlayerUnlocks.LEARNING_20))
            .save(consumer, "unlocks/sigma_grindset");
        Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.LEAD,
                Component.translatable("advancements.unlocks.in_it_together.title"),
                Component.translatable("advancements.unlocks.in_it_together.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                true
            )
            .addCriterion("complete_level", PlayerTrigger.TriggerInstance.specialMineCompletedWithEffects(WorldEffects.SOUL_LINK))
            .save(consumer, "unlocks/in_it_together");
        allUnlocksAdvancement(consumer, advancementHolder2, PlayerUnlocks.SCHOOL_OF_HARD_KNOCKS);
        allUnlocksAdvancement(consumer, advancementHolder3, PlayerUnlocks.EXPLORATION);
        allUnlocksAdvancement(consumer, advancementHolder2, PlayerUnlocks.CRAFTING);
        allUnlocksAdvancement(consumer, advancementHolder2, PlayerUnlocks.GATHERER);
        allUnlocksAdvancement(consumer, advancementHolder2, PlayerUnlocks.COMBATANT);
        Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.SLIME_BLOCK,
                Component.translatable("advancements.unlocks.jump_king.title"),
                Component.translatable("advancements.unlocks.jump_king.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                true
            )
            .addCriterion("player_unlock_bought", PlayerTrigger.TriggerInstance.playerUnlockBought(PlayerUnlocks.JUMPING_10))
            .save(consumer, "unlocks/jump_king");
        Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.FIRE_WAND,
                Component.translatable("advancements.unlocks.free_sticks.title"),
                Component.translatable("advancements.unlocks.free_sticks.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion(
                "complete_level",
                PlayerTrigger.TriggerInstance.levelCompletedWithPlayerUnlocks(
                    PlayerUnlocks.FIRE_WAND, PlayerUnlocks.WIND_WAND, PlayerUnlocks.TELEPORTATION_WAND
                )
            )
            .save(consumer, "unlocks/free_sticks");
    }

    private static void allUnlocksAdvancement(Consumer<AdvancementHolder> consumer, AdvancementHolder advancementHolder, Holder<PlayerUnlock> holder) {
        String string = "all_" + holder.unwrapKey().get().location().getPath();
        Advancement.Builder builder = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                holder.value().display().getIcon(),
                Component.translatable("advancements.unlocks." + string + ".title"),
                Component.translatable("advancements.unlocks." + string + ".description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            );
        BuiltInRegistries.PLAYER_UNLOCK
            .listElements()
            .filter(reference -> rootOf(reference) == holder)
            .forEach(
                reference -> builder.addCriterion(reference.getRegisteredName(), PlayerTrigger.TriggerInstance.specialMineCompletedWithPlayerUnlocks(reference))
            );
        builder.save(consumer, "unlocks/" + string);
    }

    private static Holder<PlayerUnlock> rootOf(Holder<PlayerUnlock> holder) {
        return holder.value().parent().map(VanillaUnlockAdvancements::rootOf).orElse(holder);
    }
}

