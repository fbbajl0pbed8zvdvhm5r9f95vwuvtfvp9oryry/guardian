package net.minecraft.data.advancement;

import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.FrameType;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.BredAnimalsTrigger;
import net.minecraft.advancement.criterion.BrewedPotionTrigger;
import net.minecraft.advancement.criterion.ChangedDimensionTrigger;
import net.minecraft.advancement.criterion.ConstructBeaconTrigger;
import net.minecraft.advancement.criterion.ConsumeItemTrigger;
import net.minecraft.advancement.criterion.CuredZombieVillagerTrigger;
import net.minecraft.advancement.criterion.DamagePredicate;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.advancement.criterion.DistancePredicate;
import net.minecraft.advancement.criterion.EffectsChangedTrigger;
import net.minecraft.advancement.criterion.EffectsPredicate;
import net.minecraft.advancement.criterion.EnchantedItemTrigger;
import net.minecraft.advancement.criterion.EnterBlockTrigger;
import net.minecraft.advancement.criterion.EntityHurtPlayerTrigger;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.advancement.criterion.ImpossibleTrigger;
import net.minecraft.advancement.criterion.InventoryChangedTrigger;
import net.minecraft.advancement.criterion.ItemDurabilityChangedTrigger;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.advancement.criterion.KilledTrigger;
import net.minecraft.advancement.criterion.LevitationTrigger;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.advancement.criterion.LocationTrigger;
import net.minecraft.advancement.criterion.NetherTravelTrigger;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.advancement.criterion.PlacedBlockTrigger;
import net.minecraft.advancement.criterion.PlayerHurtEntityTrigger;
import net.minecraft.advancement.criterion.SummonedEntityTrigger;
import net.minecraft.advancement.criterion.TameAnimalTrigger;
import net.minecraft.advancement.criterion.UsedTotemTrigger;
import net.minecraft.advancement.criterion.VillagerTradeTrigger;
import net.minecraft.block.Blocks;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.dimension.DimensionType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementsProvider implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final DataGenerator generator;

    public AdvancementsProvider(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run() throws IOException {
        Path path = this.generator.getOutput();
        Set<Identifier> set = Sets.newHashSet();
        Consumer<Advancement> consumer = advancement -> {
            if (!set.add(advancement.getId())) {
                throw new IllegalStateException("Duplicate advancement " + advancement.getId());
            }

            this.save(
                advancement.builder().toJson(),
                path.resolve("data/" + advancement.getId().getNamespace() + "/advancements/" + advancement.getId().getPath() + ".json")
            );
        };
        this.m_56564431(consumer);
        this.m_89404471(consumer);
        this.m_36608335(consumer);
        this.m_78690550(consumer);
        this.m_16181469(consumer);
        this.save(
            Advancement.Builder.create().criterion("impossible", new ImpossibleTrigger.Instance()).toJson(),
            path.resolve("data/minecraft/advancements/recipes/root.json")
        );
    }

    private void save(JsonObject jsonObject, Path path) {
        try {
            Files.createDirectories(path.getParent());

            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                bufferedWriter.write(GSON.toJson(jsonObject));
            }
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save advancement " + path, iOException);
        }
    }

    private void m_56564431(Consumer<Advancement> consumer) {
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
            .criterion("in_city", LocationTrigger.Instance.located(LocationPredicate.inStructure("EndCity")))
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
            .criterion("levitated", LevitationTrigger.Instance.levitated(DistancePredicate.vertical(NumberPredicate.min(50.0F))))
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

    private void m_36608335(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Blocks.HAY,
                new TranslatableText("advancements.husbandry.root.title"),
                new TranslatableText("advancements.husbandry.root.description"),
                new Identifier("minecraft:textures/gui/advancements/backgrounds/husbandry.png"),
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
        Advancement advancement4 = Advancement.Builder.create()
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
            .criterion("apple", ConsumeItemTrigger.Instance.usedItem(Items.APPLE))
            .criterion("mushroom_stew", ConsumeItemTrigger.Instance.usedItem(Items.MUSHROOM_STEW))
            .criterion("bread", ConsumeItemTrigger.Instance.usedItem(Items.BREAD))
            .criterion("porkchop", ConsumeItemTrigger.Instance.usedItem(Items.PORKCHOP))
            .criterion("cooked_porkchop", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_PORKCHOP))
            .criterion("golden_apple", ConsumeItemTrigger.Instance.usedItem(Items.GOLDEN_APPLE))
            .criterion("enchanted_golden_apple", ConsumeItemTrigger.Instance.usedItem(Items.ENCHANTED_GOLDEN_APPLE))
            .criterion("raw_cod", ConsumeItemTrigger.Instance.usedItem(Items.COD))
            .criterion("raw_salmon", ConsumeItemTrigger.Instance.usedItem(Items.SALMON))
            .criterion("clownfish", ConsumeItemTrigger.Instance.usedItem(Items.TROPICAL_FISH))
            .criterion("pufferfish", ConsumeItemTrigger.Instance.usedItem(Items.PUFFERFISH))
            .criterion("cooked_cod", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_COD))
            .criterion("cooked_salmon", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_SALMON))
            .criterion("cookie", ConsumeItemTrigger.Instance.usedItem(Items.COOKIE))
            .criterion("melon", ConsumeItemTrigger.Instance.usedItem(Items.MELON))
            .criterion("beef", ConsumeItemTrigger.Instance.usedItem(Items.BEEF))
            .criterion("cooked_beef", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_BEEF))
            .criterion("chicken", ConsumeItemTrigger.Instance.usedItem(Items.CHICKEN))
            .criterion("cooked_chicken", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_CHICKEN))
            .criterion("rotten_flesh", ConsumeItemTrigger.Instance.usedItem(Items.ROTTEN_FLESH))
            .criterion("spider_eye", ConsumeItemTrigger.Instance.usedItem(Items.SPIDER_EYE))
            .criterion("carrot", ConsumeItemTrigger.Instance.usedItem(Items.CARROT))
            .criterion("potato", ConsumeItemTrigger.Instance.usedItem(Items.POTATO))
            .criterion("baked_potato", ConsumeItemTrigger.Instance.usedItem(Items.BAKED_POTATO))
            .criterion("poisonous_potato", ConsumeItemTrigger.Instance.usedItem(Items.POISONOUS_POTATO))
            .criterion("golden_carrot", ConsumeItemTrigger.Instance.usedItem(Items.GOLDEN_CARROT))
            .criterion("pumpkin_pie", ConsumeItemTrigger.Instance.usedItem(Items.PUMPKIN_PIE))
            .criterion("rabbit", ConsumeItemTrigger.Instance.usedItem(Items.RABBIT))
            .criterion("cooked_rabbit", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_RABBIT))
            .criterion("rabbit_stew", ConsumeItemTrigger.Instance.usedItem(Items.RABBIT_STEW))
            .criterion("mutton", ConsumeItemTrigger.Instance.usedItem(Items.MUTTON))
            .criterion("cooked_mutton", ConsumeItemTrigger.Instance.usedItem(Items.COOKED_MUTTON))
            .criterion("chorus_fruit", ConsumeItemTrigger.Instance.usedItem(Items.CHORUS_FRUIT))
            .criterion("beetroot", ConsumeItemTrigger.Instance.usedItem(Items.BEETROOT))
            .criterion("beetroot_soup", ConsumeItemTrigger.Instance.usedItem(Items.BEETROOT_SOUP))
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
                ItemDurabilityChangedTrigger.Instance.changedDurability(
                    ItemPredicate.Builder.item().of(Items.DIAMOND_HOE).build(), NumberPredicate.m_68246994(-1.0F)
                )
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
        Advancement advancement7 = Advancement.Builder.create()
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
            .criterion("bred_horse", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.HORSE)))
            .criterion("bred_sheep", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.SHEEP)))
            .criterion("bred_cow", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.COW)))
            .criterion("bred_mooshroom", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.MOOSHROOM)))
            .criterion("bred_pig", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.PIG)))
            .criterion("bred_chicken", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.CHICKEN)))
            .criterion("bred_wolf", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.WOLF)))
            .criterion("bred_ocelot", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.OCELOT)))
            .criterion("bred_rabbit", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.RABBIT)))
            .criterion("bred_llama", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.LLAMA)))
            .criterion("bred_turtle", BredAnimalsTrigger.Instance.bredAnimals(EntityPredicate.Builder.create().type(EntityType.TURTLE)))
            .build(consumer, "husbandry/bred_all_animals");
    }

    private void m_16181469(Consumer<Advancement> consumer) {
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
            .criterion("in_stronghold", LocationTrigger.Instance.located(LocationPredicate.inStructure("Stronghold")))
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

    private void m_89404471(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Items.EMPTY_MAP,
                new TranslatableText("advancements.adventure.root.title"),
                new TranslatableText("advancements.adventure.root.description"),
                new Identifier("minecraft:textures/gui/advancements/backgrounds/adventure.png"),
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
        Advancement advancement3 = Advancement.Builder.create()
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
            .criterion("birch_forest_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.BIRCH_FOREST_HILLS)))
            .criterion("river", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.RIVER)))
            .criterion("swampland", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.SWAMPLAND)))
            .criterion("desert", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.DESERT)))
            .criterion("forest_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.FOREST_HILLS)))
            .criterion("redwood_taiga_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.REDWOOD_TAIGA_HILLS)))
            .criterion("taiga_cold", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.TAIGA_COLD)))
            .criterion("mesa", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.MESA)))
            .criterion("forest", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.FOREST)))
            .criterion("stone_beach", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.STONE_BEACH)))
            .criterion("ice_flats", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.ICE_FLATS)))
            .criterion("taiga_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.TAIGA_HILLS)))
            .criterion("ice_mountains", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.ICE_MOUNTAINS)))
            .criterion("mesa_rock", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.MESA_ROCK)))
            .criterion("savanna", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.SAVANNA)))
            .criterion("plains", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.PLAINS)))
            .criterion("frozen_river", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.FROZEN_RIVER)))
            .criterion("redwood_taiga", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.REDWOOD_TAIGA)))
            .criterion("cold_beach", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.COLD_BEACH)))
            .criterion("deep_ocean", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.DEEP_OCEAN)))
            .criterion("jungle_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.JUNGLE_HILLS)))
            .criterion("jungle_edge", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.JUNGLE_EDGE)))
            .criterion("ocean", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.OCEAN)))
            .criterion("mushroom_island_shore", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.MUSHROOM_ISLAND_SHORE)))
            .criterion("extreme_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.EXTREME_HILLS)))
            .criterion("desert_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.DESERT_HILLS)))
            .criterion("jungle", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.JUNGLE)))
            .criterion("beaches", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.BEACHES)))
            .criterion("savanna_rock", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.SAVANNA_ROCK)))
            .criterion("taiga_cold_hills", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.TAIGA_COLD_HILLS)))
            .criterion("mesa_clear_rock", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.MESA_CLEAR_ROCK)))
            .criterion("roofed_forest", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.ROOFED_FOREST)))
            .criterion("taiga", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.TAIGA)))
            .criterion("birch_forest", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.BIRCH_FOREST)))
            .criterion("mushroom_island", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.MUSHROOM_ISLAND)))
            .criterion("extreme_hills_with_trees", LocationTrigger.Instance.located(LocationPredicate.inBiome(Biomes.EXTREME_HILLS_WITH_TREES)))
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
        Advancement advancement5 = Advancement.Builder.create()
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
            .criterion("cave_spider", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.CAVE_SPIDER)))
            .criterion("spider", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SPIDER)))
            .criterion("zombie_pigman", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ZOMBIE_PIGMAN)))
            .criterion("enderman", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ENDERMAN)))
            .criterion("polar_bear", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.POLAR_BEAR)))
            .criterion("blaze", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.BLAZE)))
            .criterion("creeper", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.CREEPER)))
            .criterion("evoker", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.EVOCATION_ILLAGER)))
            .criterion("ghast", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.GHAST)))
            .criterion("guardian", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.GUARDIAN)))
            .criterion("husk", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.HUSK)))
            .criterion("magma_cube", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.MAGMA_CUBE)))
            .criterion("shulker", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SHULKER)))
            .criterion("silverfish", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SILVERFISH)))
            .criterion("skeleton", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SKELETON)))
            .criterion("slime", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SLIME)))
            .criterion("stray", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.STRAY)))
            .criterion("vindicator", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.VINDICATION_ILLAGER)))
            .criterion("witch", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.WITCH)))
            .criterion("wither_skeleton", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.WITHER_SKELETON)))
            .criterion("zombie", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ZOMBIE)))
            .criterion("zombie_villager", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ZOMBIE_VILLAGER)))
            .build(consumer, "adventure/kill_a_mob");
        Advancement advancement6 = Advancement.Builder.create()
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
            .criterion("cave_spider", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.CAVE_SPIDER)))
            .criterion("spider", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SPIDER)))
            .criterion("zombie_pigman", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ZOMBIE_PIGMAN)))
            .criterion("enderman", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ENDERMAN)))
            .criterion("polar_bear", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.POLAR_BEAR)))
            .criterion("blaze", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.BLAZE)))
            .criterion("creeper", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.CREEPER)))
            .criterion("evoker", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.EVOCATION_ILLAGER)))
            .criterion("ghast", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.GHAST)))
            .criterion("guardian", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.GUARDIAN)))
            .criterion("husk", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.HUSK)))
            .criterion("magma_cube", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.MAGMA_CUBE)))
            .criterion("shulker", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SHULKER)))
            .criterion("silverfish", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SILVERFISH)))
            .criterion("skeleton", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SKELETON)))
            .criterion("slime", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.SLIME)))
            .criterion("stray", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.STRAY)))
            .criterion("vindicator", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.VINDICATION_ILLAGER)))
            .criterion("witch", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.WITCH)))
            .criterion("wither_skeleton", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.WITHER_SKELETON)))
            .criterion("zombie", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ZOMBIE)))
            .criterion("zombie_villager", KilledTrigger.Instance.playerKilledEntity(EntityPredicate.Builder.create().type(EntityType.ZOMBIE_VILLAGER)))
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
        Advancement advancement9 = Advancement.Builder.create()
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
                    EntityPredicate.Builder.create().type(EntityType.SKELETON).distance(DistancePredicate.horizontal(NumberPredicate.min(50.0F))),
                    DamageSourcePredicate.Instance.damageType().projectile(true)
                )
            )
            .build(consumer, "adventure/sniper_duel");
        Advancement advancement10 = Advancement.Builder.create()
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
    }

    private void m_78690550(Consumer<Advancement> consumer) {
        Advancement advancement = Advancement.Builder.create()
            .info(
                Blocks.RED_NETHER_BRICK,
                new TranslatableText("advancements.nether.root.title"),
                new TranslatableText("advancements.nether.root.description"),
                new Identifier("minecraft:textures/gui/advancements/backgrounds/nether.png"),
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
            .criterion("fortress", LocationTrigger.Instance.located(LocationPredicate.inStructure("Fortress")))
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
            .criterion("travelled", NetherTravelTrigger.Instance.travelledThroughNether(DistancePredicate.horizontal(NumberPredicate.min(7000.0F))))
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
            .criterion("beacon", ConstructBeaconTrigger.Instance.constructedBeacon(NumberPredicate.min(1.0F)))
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
            .criterion("beacon", ConstructBeaconTrigger.Instance.constructedBeacon(NumberPredicate.m_68246994(4.0F)))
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
                )
            )
            .build(consumer, "nether/all_effects");
    }

    @Override
    public String getName() {
        return "Advancements";
    }
}

