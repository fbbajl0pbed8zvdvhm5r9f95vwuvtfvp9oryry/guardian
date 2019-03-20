package net.minecraft.data.advancement;

import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.FrameType;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.BredAnimalsTrigger;
import net.minecraft.advancement.criterion.ConsumeItemTrigger;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.advancement.criterion.FilledBucketTrigger;
import net.minecraft.advancement.criterion.FishingRodHookedTrigger;
import net.minecraft.advancement.criterion.ItemDurabilityChangedTrigger;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.advancement.criterion.PlacedBlockTrigger;
import net.minecraft.advancement.criterion.TameAnimalTrigger;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class BreedingAdvancements implements Consumer<Consumer<Advancement>> {
    private static final EntityType<?>[] BREEDABLE_ANIMALS = new EntityType[]{
        EntityType.HORSE,
        EntityType.SHEEP,
        EntityType.COW,
        EntityType.MOOSHROOM,
        EntityType.PIG,
        EntityType.CHICKEN,
        EntityType.WOLF,
        EntityType.OCELOT,
        EntityType.RABBIT,
        EntityType.LLAMA,
        EntityType.TURTLE,
        EntityType.f_1035284,
        EntityType.f_2876185,
        EntityType.f_5152503
    };
    private static final Item[] FISH = new Item[]{Items.COD, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.SALMON};
    private static final Item[] FISH_BUCKETS = new Item[]{Items.COD_BUCKET, Items.TROPICAL_FISH_BUCKET, Items.PUFFERFISH_BUCKET, Items.SALMON_BUCKET};
    private static final Item[] EDIBLE_ITEMS = new Item[]{
        Items.APPLE,
        Items.MUSHROOM_STEW,
        Items.BREAD,
        Items.PORKCHOP,
        Items.COOKED_PORKCHOP,
        Items.GOLDEN_APPLE,
        Items.ENCHANTED_GOLDEN_APPLE,
        Items.COD,
        Items.SALMON,
        Items.TROPICAL_FISH,
        Items.PUFFERFISH,
        Items.COOKED_COD,
        Items.COOKED_SALMON,
        Items.COOKIE,
        Items.MELON_SLICE,
        Items.BEEF,
        Items.COOKED_BEEF,
        Items.CHICKEN,
        Items.COOKED_CHICKEN,
        Items.ROTTEN_FLESH,
        Items.SPIDER_EYE,
        Items.CARROT,
        Items.POTATO,
        Items.BAKED_POTATO,
        Items.POISONOUS_POTATO,
        Items.GOLDEN_CARROT,
        Items.PUMPKIN_PIE,
        Items.RABBIT,
        Items.COOKED_RABBIT,
        Items.RABBIT_STEW,
        Items.MUTTON,
        Items.COOKED_MUTTON,
        Items.CHORUS_FRUIT,
        Items.BEETROOT,
        Items.BEETROOT_SOUP,
        Items.DRIED_KELP,
        Items.SUSPICIOUS_STEW,
        Items.SWEET_BERRIES
    };

    public void accept(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Blocks.HAY,
                new TranslatableText("advancements.husbandry.root.title"),
                new TranslatableText("advancements.husbandry.root.description"),
                new Identifier("textures/gui/advancements/backgrounds/husbandry.png"),
                FrameType.TASK,
                false,
                false,
                false
            )
            .criterion("consumed_item", ConsumeItemTrigger.Instance.usedItem())
            .build(consumer, "husbandry/root");
        Advancement advancement2 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.WHEAT,
                new TranslatableText("advancements.husbandry.plant_seed.title"),
                new TranslatableText("advancements.husbandry.plant_seed.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .strategy(RequirementsStrategy.OR)
            .criterion("wheat", PlacedBlockTrigger.Instance.placedBlock(Blocks.WHEAT))
            .criterion("pumpkin_stem", PlacedBlockTrigger.Instance.placedBlock(Blocks.PUMPKIN_STEM))
            .criterion("melon_stem", PlacedBlockTrigger.Instance.placedBlock(Blocks.MELON_STEM))
            .criterion("beetroots", PlacedBlockTrigger.Instance.placedBlock(Blocks.BEETROOTS))
            .criterion("nether_wart", PlacedBlockTrigger.Instance.placedBlock(Blocks.NETHER_WART))
            .build(consumer, "husbandry/plant_seed");
        Advancement advancement3 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.WHEAT,
                new TranslatableText("advancements.husbandry.breed_an_animal.title"),
                new TranslatableText("advancements.husbandry.breed_an_animal.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .strategy(RequirementsStrategy.OR)
            .criterion("bred", BredAnimalsTrigger.Instance.bredAnimals())
            .build(consumer, "husbandry/breed_an_animal");
        Advancement advancement4 = this.addFood(Advancement.Builder.create())
            .parent(advancement2)
            .info(
                Items.APPLE,
                new TranslatableText("advancements.husbandry.balanced_diet.title"),
                new TranslatableText("advancements.husbandry.balanced_diet.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .build(consumer, "husbandry/balanced_diet");
        Advancement advancement5 = Advancement.Builder.create()
            .parent(advancement2)
            .info(
                Items.DIAMOND_HOE,
                new TranslatableText("advancements.husbandry.break_diamond_hoe.title"),
                new TranslatableText("advancements.husbandry.break_diamond_hoe.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .criterion(
                "broke_hoe",
                ItemDurabilityChangedTrigger.Instance.changedDurability(ItemPredicate.Builder.item().of(Items.DIAMOND_HOE).build(), NumberPredicate.Ints.of(0))
            )
            .build(consumer, "husbandry/break_diamond_hoe");
        Advancement advancement6 = Advancement.Builder.create()
            .parent(advancement)
            .info(
                Items.LEAD,
                new TranslatableText("advancements.husbandry.tame_an_animal.title"),
                new TranslatableText("advancements.husbandry.tame_an_animal.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .criterion("tamed_animal", TameAnimalTrigger.Instance.tamedAnimal())
            .build(consumer, "husbandry/tame_an_animal");
        Advancement advancement7 = this.addBreedable(Advancement.Builder.create())
            .parent(advancement3)
            .info(
                Items.GOLDEN_CARROT,
                new TranslatableText("advancements.husbandry.breed_all_animals.title"),
                new TranslatableText("advancements.husbandry.breed_all_animals.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(100))
            .build(consumer, "husbandry/bred_all_animals");
        Advancement advancement8 = this.addFish(Advancement.Builder.create())
            .parent(advancement)
            .strategy(RequirementsStrategy.OR)
            .info(
                Items.FISHING_ROD,
                new TranslatableText("advancements.husbandry.fishy_business.title"),
                new TranslatableText("advancements.husbandry.fishy_business.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .build(consumer, "husbandry/fishy_business");
        Advancement advancement9 = this.addFishBucket(Advancement.Builder.create())
            .parent(advancement8)
            .strategy(RequirementsStrategy.OR)
            .info(
                Items.PUFFERFISH_BUCKET,
                new TranslatableText("advancements.husbandry.tactical_fishing.title"),
                new TranslatableText("advancements.husbandry.tactical_fishing.description"),
                null,
                FrameType.TASK,
                true,
                true,
                false
            )
            .build(consumer, "husbandry/tactical_fishing");
        Advancement advancement10 = this.m_8476489(Advancement.Builder.create())
            .parent(advancement6)
            .info(
                Items.COD,
                new TranslatableText("advancements.husbandry.complete_catalogue.title"),
                new TranslatableText("advancements.husbandry.complete_catalogue.description"),
                null,
                FrameType.CHALLENGE,
                true,
                true,
                false
            )
            .rewards(AdvancementRewards.Builder.xp(50))
            .build(consumer, "husbandry/complete_catalogue");
    }

    private Advancement.Builder addFood(Advancement.Builder builder) {
        for (Item item : EDIBLE_ITEMS) {
            builder.criterion(Registry.ITEM.getKey(item).getPath(), ConsumeItemTrigger.Instance.usedItem(item));
        }

        return builder;
    }

    private Advancement.Builder addBreedable(Advancement.Builder builder) {
        for (EntityType<?> entityType : BREEDABLE_ANIMALS) {
            builder.criterion(
                EntityType.getKey(entityType).toString(), BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(entityType))
            );
        }

        return builder;
    }

    private Advancement.Builder addFishBucket(Advancement.Builder builder) {
        for (Item item : FISH_BUCKETS) {
            builder.criterion(Registry.ITEM.getKey(item).getPath(), FilledBucketTrigger.Instance.filledBucket(ItemPredicate.Builder.item().of(item).build()));
        }

        return builder;
    }

    private Advancement.Builder addFish(Advancement.Builder builder) {
        for (Item item : FISH) {
            builder.criterion(
                Registry.ITEM.getKey(item).getPath(),
                FishingRodHookedTrigger.Instance.fishedItem(ItemPredicate.ANY, EntityPredicate.ANY, ItemPredicate.Builder.item().of(item).build())
            );
        }

        return builder;
    }

    private Advancement.Builder m_8476489(Advancement.Builder builder) {
        OcelotEntity.f_4879062
            .forEach(
                (integer, identifier) -> builder.criterion(
                    identifier.getPath(), TameAnimalTrigger.Instance.m_4747355(EntityPredicate.Builder.create().m_3083428(identifier).build())
                )
            );
        return builder;
    }
}

