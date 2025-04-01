package net.minecraft.data.advancements.packs;

import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.DamageSourcePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.TagPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.mines.SpecialMines;
import net.minecraft.world.level.mines.WorldEffects;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class VanillaFeatsAdvancements implements AdvancementSubProvider {
    @Override
    public void generate(HolderLookup.Provider provider, Consumer<AdvancementHolder> consumer) {
        HolderGetter<EntityType<?>> holderGetter = provider.lookupOrThrow(Registries.ENTITY_TYPE);
        HolderGetter<Item> holderGetter2 = provider.lookupOrThrow(Registries.ITEM);
        HolderGetter<Block> holderGetter3 = provider.lookupOrThrow(Registries.BLOCK);
        AdvancementHolder advancementHolder = Advancement.Builder.advancement()
            .display(
                Items.NETHERITE_SWORD,
                Component.translatable("advancements.feats.root.title"),
                Component.translatable("advancements.feats.root.description"),
                ResourceLocation.withDefaultNamespace("gui/advancements/backgrounds/feats"),
                AdvancementType.TASK,
                false,
                false,
                false
            )
            .addCriterion("entered_mine", ChangeDimensionTrigger.TriggerInstance.changedDimension())
            .save(consumer, "feats/root");
        AdvancementHolder advancementHolder2 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.MINE,
                Component.translatable("advancements.adventure.special_mine_completed.title"),
                Component.translatable("advancements.adventure.special_mine_completed.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(10))
            .addCriterion("special_mine_completed", PlayerTrigger.TriggerInstance.specialMineCompleted())
            .save(consumer, "mines/special_mine_completed");
        Advancement.Builder builder = Advancement.Builder.advancement()
            .parent(advancementHolder2)
            .display(
                Items.BEACON,
                Component.translatable("advancements.mines.all_special_mines_completed.title"),
                Component.translatable("advancements.mines.all_special_mines_completed.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(100));
        BuiltInRegistries.SPECIAL_MINE
            .listElements()
            .forEach(reference -> builder.addCriterion(reference.getRegisteredName(), PlayerTrigger.TriggerInstance.specialMineCompleted(reference.value())));
        builder.save(consumer, "mines/all_special_mines_completed");
        Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.ENDER_PEARL,
                Component.translatable("advancements.feats.enderman.title"),
                Component.translatable("advancements.feats.enderman.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.ENDERMAN_BOSS))
            .save(consumer, "feats/enderman");
        ItemStack itemStack = new ItemStack(Items.MINE);
        itemStack.set(DataComponents.ITEM_MODEL, WorldEffects.KUIPER_WORLD.itemModel());
        Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                itemStack,
                Component.translatable("advancements.feats.kuiper_world.title"),
                Component.translatable("advancements.feats.kuiper_world.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.KUIPER_BELT))
            .save(consumer, "feats/kuiper_world");
        Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.SILVERFISH_SPAWN_EGG,
                Component.translatable("advancements.feats.small_but_deadly.title"),
                Component.translatable("advancements.feats.small_but_deadly.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.SMALL_BUT_DEADLY_BOSS))
            .save(consumer, "feats/small_but_deadly");
        AdvancementHolder advancementHolder3 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.BONE,
                Component.translatable("advancements.feats.kill_skeleton.title"),
                Component.translatable("advancements.feats.kill_skeleton.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion(
                "killed_skeleton", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(holderGetter, EntityType.SKELETON))
            )
            .save(consumer, "feats/kill_skeleton");
        Advancement.Builder.advancement()
            .parent(advancementHolder3)
            .display(
                Items.SKELETON_SKULL,
                Component.translatable("advancements.feats.spooky_scary_skeletons.title"),
                Component.translatable("advancements.feats.spooky_scary_skeletons.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.SPOOKY_SCARY_SKELETONS_BOSS))
            .save(consumer, "feats/spooky_scary_skeletons");
        AdvancementHolder advancementHolder4 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.FIRE_CHARGE,
                Component.translatable("advancements.nether.return_to_sender.title"),
                Component.translatable("advancements.nether.return_to_sender.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.experience(50))
            .addCriterion(
                "killed_ghast",
                KilledTrigger.TriggerInstance.playerKilledEntity(
                    EntityPredicate.Builder.entity().of(holderGetter, EntityType.GHAST),
                    DamageSourcePredicate.Builder.damageType()
                        .tag(TagPredicate.is(DamageTypeTags.IS_PROJECTILE))
                        .direct(EntityPredicate.Builder.entity().of(holderGetter, EntityType.FIREBALL))
                )
            )
            .save(consumer, "feats/return_to_sender");
        Advancement.Builder.advancement()
            .parent(advancementHolder4)
            .display(
                Items.GHAST_TEAR,
                Component.translatable("advancements.feats.angry_ghast.title"),
                Component.translatable("advancements.feats.angry_ghast.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.ANGRY_GHAST_BOSS))
            .save(consumer, "feats/angry_ghast");
        AdvancementHolder advancementHolder5 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Raid.getOminousBannerInstance(provider.lookupOrThrow(Registries.BANNER_PATTERN)),
                Component.translatable("advancements.feats.kill_pillager.title"),
                Component.translatable("advancements.feats.kill_pillager.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion(
                "killed_pillager", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(holderGetter, EntityType.PILLAGER))
            )
            .save(consumer, "feats/kill_pillager");
        Advancement.Builder.advancement()
            .parent(advancementHolder5)
            .display(
                Items.OMINOUS_BOTTLE,
                Component.translatable("advancements.feats.raid.title"),
                Component.translatable("advancements.feats.raid.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.RAID))
            .save(consumer, "feats/raid");
        AdvancementHolder advancementHolder6 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.WITHER_SKELETON_SKULL,
                Component.translatable("advancements.feats.wither_skeleton_skull.title"),
                Component.translatable("advancements.feats.wither_skeleton_skull.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("has_skull", InventoryChangeTrigger.TriggerInstance.hasItems(Items.WITHER_SKELETON_SKULL))
            .save(consumer, "feats/wither_skeleton_skull");
        Advancement.Builder.advancement()
            .parent(advancementHolder6)
            .display(
                Items.NETHER_STAR,
                Component.translatable("advancements.feats.wither.title"),
                Component.translatable("advancements.feats.wither.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.WITHER_BOSS))
            .save(consumer, "feats/wither");
        AdvancementHolder advancementHolder7 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.END_CRYSTAL,
                Component.translatable("advancements.feats.end_world.title"),
                Component.translatable("advancements.feats.end_world.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion("completed_mine", PlayerTrigger.TriggerInstance.levelCompletedWithEffects(WorldEffects.END))
            .save(consumer, "feats/end_world");
        Advancement.Builder.advancement()
            .parent(advancementHolder7)
            .display(
                Items.DRAGON_HEAD,
                Component.translatable("advancements.feats.ender_dragon.title"),
                Component.translatable("advancements.feats.ender_dragon.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.ENDER_DRAGON_BOSS))
            .save(consumer, "feats/ender_dragon");
        Advancement.Builder.advancement()
            .parent(advancementHolder7)
            .display(
                Items.DRAGON_BREATH,
                Component.translatable("advancements.end.dragon_breath.title"),
                Component.translatable("advancements.end.dragon_breath.description"),
                null,
                AdvancementType.GOAL,
                true,
                true,
                false
            )
            .addCriterion("dragon_breath", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DRAGON_BREATH))
            .save(consumer, "feats/dragon_breath");
        AdvancementHolder advancementHolder8 = Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.LARGE_AMETHYST_BUD,
                Component.translatable("advancements.feats.crystal.title"),
                Component.translatable("advancements.feats.crystal.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion(
                "has_crystal", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(holderGetter2, ItemTags.AMETHYST_CRYSTALS))
            )
            .save(consumer, "feats/crystal");
        Advancement.Builder.advancement()
            .parent(advancementHolder8)
            .display(
                Items.SCULK_CATALYST,
                Component.translatable("advancements.feats.warden.title"),
                Component.translatable("advancements.feats.warden.description"),
                null,
                AdvancementType.CHALLENGE,
                true,
                true,
                false
            )
            .addCriterion("completed_event", PlayerTrigger.TriggerInstance.specialMineCompleted(SpecialMines.WARDEN_BOSS))
            .save(consumer, "feats/warden");
        Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.SHIMMERING_KEY,
                Component.translatable("advancements.feats.shimmering_key.title"),
                Component.translatable("advancements.feats.shimmering_key.description"),
                null,
                AdvancementType.GOAL,
                true,
                true,
                false
            )
            .addCriterion("shimmering_key", InventoryChangeTrigger.TriggerInstance.hasItems(Items.SHIMMERING_KEY))
            .save(consumer, "mines/shimmering_key");
        Advancement.Builder.advancement()
            .parent(advancementHolder)
            .display(
                Items.POISONOUS_POTATO,
                Component.translatable("advancements.feats.eat_your_veggies.title"),
                Component.translatable("advancements.feats.eat_your_veggies.description"),
                null,
                AdvancementType.GOAL,
                true,
                true,
                false
            )
            .addCriterion("taters_eaten", ConsumeItemTrigger.TriggerInstance.hasEatenOneHundredPotatoes())
            .rewards(new AdvancementRewards.Builder().addLootTable(BuiltInLootTables.EAT_YOUR_VEGGIES))
            .save(consumer, "mines/eat_your_veggies");
    }
}

