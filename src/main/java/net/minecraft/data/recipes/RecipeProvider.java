package net.minecraft.data.recipes;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.critereon.EnterBlockTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public abstract class RecipeProvider implements DataProvider {
    private final PackOutput.PathProvider recipePathProvider;
    private final PackOutput.PathProvider advancementPathProvider;
    private static final Map<BlockFamily.Variant, BiFunction<ItemLike, ItemLike, RecipeBuilder>> SHAPE_BUILDERS = ImmutableMap.<BlockFamily.Variant, BiFunction<ItemLike, ItemLike, RecipeBuilder>>builder()
        .put(BlockFamily.Variant.BUTTON, (itemLike, itemLike2) -> buttonBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.CHISELED, (itemLike, itemLike2) -> chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.CUT, (itemLike, itemLike2) -> cutBuilder(RecipeCategory.BUILDING_BLOCKS, itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.DOOR, (itemLike, itemLike2) -> doorBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.CUSTOM_FENCE, (itemLike, itemLike2) -> fenceBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.FENCE, (itemLike, itemLike2) -> fenceBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.CUSTOM_FENCE_GATE, (itemLike, itemLike2) -> fenceGateBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.FENCE_GATE, (itemLike, itemLike2) -> fenceGateBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.SIGN, (itemLike, itemLike2) -> signBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.SLAB, (itemLike, itemLike2) -> slabBuilder(RecipeCategory.BUILDING_BLOCKS, itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.STAIRS, (itemLike, itemLike2) -> stairBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.PRESSURE_PLATE, (itemLike, itemLike2) -> pressurePlateBuilder(RecipeCategory.REDSTONE, itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.POLISHED, (itemLike, itemLike2) -> polishedBuilder(RecipeCategory.BUILDING_BLOCKS, itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.TRAPDOOR, (itemLike, itemLike2) -> trapdoorBuilder(itemLike, Ingredient.of(itemLike2)))
        .put(BlockFamily.Variant.WALL, (itemLike, itemLike2) -> wallBuilder(RecipeCategory.DECORATIONS, itemLike, Ingredient.of(itemLike2)))
        .build();

    public RecipeProvider(PackOutput output) {
        this.recipePathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipes");
        this.advancementPathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancements");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Set<ResourceLocation> set = Sets.newHashSet();
        List<CompletableFuture<?>> list = new ArrayList<>();
        this.buildRecipes(finishedRecipe -> {
            if (!set.add(finishedRecipe.getId())) {
                throw new IllegalStateException("Duplicate recipe " + finishedRecipe.getId());
            }

            list.add(DataProvider.saveStable(output, finishedRecipe.serializeRecipe(), this.recipePathProvider.json(finishedRecipe.getId())));
            JsonObject jsonObject = finishedRecipe.serializeAdvancement();
            if (jsonObject != null) {
                list.add(DataProvider.saveStable(output, jsonObject, this.advancementPathProvider.json(finishedRecipe.getAdvancementId())));
            }
        });
        return CompletableFuture.allOf(list.toArray(CompletableFuture[]::new));
    }

    protected CompletableFuture<?> buildAdvancement(CachedOutput output, ResourceLocation advancementOutputDir, Advancement.Builder advancementBuilder) {
        return DataProvider.saveStable(output, advancementBuilder.serializeToJson(), this.advancementPathProvider.json(advancementOutputDir));
    }

    protected abstract void buildRecipes(Consumer<FinishedRecipe> writer);

    protected static void generateForEnabledBlockFamilies(Consumer<FinishedRecipe> finishedRecipeConsumer, FeatureFlagSet enabledFeatures) {
        BlockFamilies.getAllFamilies()
            .filter(blockFamily -> blockFamily.shouldGenerateRecipe(enabledFeatures))
            .forEach(blockFamily -> generateRecipes(finishedRecipeConsumer, blockFamily));
    }

    protected static void oneToOneConversionRecipe(
        Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike result, ItemLike ingredient, @Nullable String group
    ) {
        oneToOneConversionRecipe(finishedRecipeConsumer, result, ingredient, group, 1);
    }

    protected static void oneToOneConversionRecipe(
        Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike result, ItemLike ingredient, @Nullable String group, int resultCount
    ) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, resultCount)
            .requires(ingredient)
            .group(group)
            .unlockedBy(getHasName(ingredient), has(ingredient))
            .save(finishedRecipeConsumer, getConversionRecipeName(result, ingredient));
    }

    protected static void oreSmelting(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        List<ItemLike> ingredients,
        RecipeCategory category,
        ItemLike result,
        float experience,
        int cookingTIme,
        String group
    ) {
        oreCooking(finishedRecipeConsumer, RecipeSerializer.SMELTING_RECIPE, ingredients, category, result, experience, cookingTIme, group, "_from_smelting");
    }

    protected static void oreBlasting(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        List<ItemLike> ingredients,
        RecipeCategory category,
        ItemLike result,
        float experience,
        int cookingTime,
        String group
    ) {
        oreCooking(finishedRecipeConsumer, RecipeSerializer.BLASTING_RECIPE, ingredients, category, result, experience, cookingTime, group, "_from_blasting");
    }

    private static void oreCooking(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        RecipeSerializer<? extends AbstractCookingRecipe> cookingSerializer,
        List<ItemLike> ingredients,
        RecipeCategory category,
        ItemLike result,
        float experience,
        int cookingTime,
        String group,
        String recipeName
    ) {
        for (ItemLike itemLike : ingredients) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemLike), category, result, experience, cookingTime, cookingSerializer)
                .group(group)
                .unlockedBy(getHasName(itemLike), has(itemLike))
                .save(finishedRecipeConsumer, getItemName(result) + recipeName + "_" + getItemName(itemLike));
        }
    }

    @Deprecated
    protected static void legacyNetheriteSmithing(Consumer<FinishedRecipe> finishedRecipeConsumer, Item ingredientItem, RecipeCategory category, Item reultItem) {
        LegacyUpgradeRecipeBuilder.smithing(Ingredient.of(ingredientItem), Ingredient.of(Items.NETHERITE_INGOT), category, reultItem)
            .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
            .save(finishedRecipeConsumer, getItemName(reultItem) + "_smithing");
    }

    protected static void netheriteSmithing(Consumer<FinishedRecipe> finishedRecipeConsumer, Item ingredientItem, RecipeCategory category, Item resultItem) {
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                Ingredient.of(ingredientItem),
                Ingredient.of(Items.NETHERITE_INGOT),
                category,
                resultItem
            )
            .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
            .save(finishedRecipeConsumer, getItemName(resultItem) + "_smithing");
    }

    protected static void trimSmithing(Consumer<FinishedRecipe> finishedRecipeConsumer, Item template) {
        SmithingTrimRecipeBuilder.smithingTrim(
                Ingredient.of(template), Ingredient.of(ItemTags.TRIMMABLE_ARMOR), Ingredient.of(ItemTags.TRIM_MATERIALS), RecipeCategory.MISC
            )
            .unlocks("has_smithing_trim_template", has(template))
            .save(finishedRecipeConsumer, getItemName(template) + "_smithing_trim");
    }

    protected static void twoByTwoPacker(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike packed, ItemLike unpacked) {
        ShapedRecipeBuilder.shaped(category, packed, 1)
            .define('#', unpacked)
            .pattern("##")
            .pattern("##")
            .unlockedBy(getHasName(unpacked), has(unpacked))
            .save(finishedRecipeConsumer);
    }

    protected static void threeByThreePacker(
        Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike packed, ItemLike unpacked, String criterionName
    ) {
        ShapelessRecipeBuilder.shapeless(category, packed).requires(unpacked, 9).unlockedBy(criterionName, has(unpacked)).save(finishedRecipeConsumer);
    }

    protected static void threeByThreePacker(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike packed, ItemLike unpacked) {
        threeByThreePacker(finishedRecipeConsumer, category, packed, unpacked, getHasName(unpacked));
    }

    protected static void planksFromLog(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike planks, TagKey<Item> logs, int resultCount) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, resultCount)
            .requires(logs)
            .group("planks")
            .unlockedBy("has_log", has(logs))
            .save(finishedRecipeConsumer);
    }

    protected static void planksFromLogs(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike planks, TagKey<Item> logs, int resultCount) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, resultCount)
            .requires(logs)
            .group("planks")
            .unlockedBy("has_logs", has(logs))
            .save(finishedRecipeConsumer);
    }

    protected static void woodFromLogs(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike wood, ItemLike log) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, wood, 3)
            .define('#', log)
            .pattern("##")
            .pattern("##")
            .group("bark")
            .unlockedBy("has_log", has(log))
            .save(finishedRecipeConsumer);
    }

    protected static void woodenBoat(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike boat, ItemLike material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, boat)
            .define('#', material)
            .pattern("# #")
            .pattern("###")
            .group("boat")
            .unlockedBy("in_water", insideOf(Blocks.WATER))
            .save(finishedRecipeConsumer);
    }

    protected static void chestBoat(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike boat, ItemLike material) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, boat)
            .requires(Blocks.CHEST)
            .requires(material)
            .group("chest_boat")
            .unlockedBy("has_boat", has(ItemTags.BOATS))
            .save(finishedRecipeConsumer);
    }

    private static RecipeBuilder buttonBuilder(ItemLike button, Ingredient material) {
        return ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, button).requires(material);
    }

    protected static RecipeBuilder doorBuilder(ItemLike door, Ingredient material) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, door, 3).define('#', material).pattern("##").pattern("##").pattern("##");
    }

    private static RecipeBuilder fenceBuilder(ItemLike fence, Ingredient material) {
        int i = fence == Blocks.NETHER_BRICK_FENCE ? 6 : 3;
        Item item = fence == Blocks.NETHER_BRICK_FENCE ? Items.NETHER_BRICK : Items.STICK;
        return ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, fence, i).define('W', material).define('#', item).pattern("W#W").pattern("W#W");
    }

    private static RecipeBuilder fenceGateBuilder(ItemLike fenceGate, Ingredient material) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, fenceGate).define('#', Items.STICK).define('W', material).pattern("#W#").pattern("#W#");
    }

    protected static void pressurePlate(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike pressurePlate, ItemLike material) {
        pressurePlateBuilder(RecipeCategory.REDSTONE, pressurePlate, Ingredient.of(material))
            .unlockedBy(getHasName(material), has(material))
            .save(finishedRecipeConsumer);
    }

    private static RecipeBuilder pressurePlateBuilder(RecipeCategory category, ItemLike pressurePlate, Ingredient material) {
        return ShapedRecipeBuilder.shaped(category, pressurePlate).define('#', material).pattern("##");
    }

    protected static void slab(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike pressurePlate, ItemLike material) {
        slabBuilder(category, pressurePlate, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(finishedRecipeConsumer);
    }

    protected static RecipeBuilder slabBuilder(RecipeCategory category, ItemLike slab, Ingredient material) {
        return ShapedRecipeBuilder.shaped(category, slab, 6).define('#', material).pattern("###");
    }

    protected static RecipeBuilder stairBuilder(ItemLike stairs, Ingredient material) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, stairs, 4).define('#', material).pattern("#  ").pattern("## ").pattern("###");
    }

    private static RecipeBuilder trapdoorBuilder(ItemLike trapdoor, Ingredient material) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, trapdoor, 2).define('#', material).pattern("###").pattern("###");
    }

    private static RecipeBuilder signBuilder(ItemLike sign, Ingredient material) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, sign, 3)
            .group("sign")
            .define('#', material)
            .define('X', Items.STICK)
            .pattern("###")
            .pattern("###")
            .pattern(" X ");
    }

    protected static void hangingSign(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike sign, ItemLike material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, sign, 6)
            .group("hanging_sign")
            .define('#', material)
            .define('X', Items.CHAIN)
            .pattern("X X")
            .pattern("###")
            .pattern("###")
            .unlockedBy("has_stripped_logs", has(material))
            .save(finishedRecipeConsumer);
    }

    protected static void coloredWoolFromWhiteWoolAndDye(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike dyedWool, ItemLike dye) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, dyedWool)
            .requires(dye)
            .requires(Blocks.WHITE_WOOL)
            .group("wool")
            .unlockedBy("has_white_wool", has(Blocks.WHITE_WOOL))
            .save(finishedRecipeConsumer);
    }

    protected static void carpet(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike carpet, ItemLike material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, carpet, 3)
            .define('#', material)
            .pattern("##")
            .group("carpet")
            .unlockedBy(getHasName(material), has(material))
            .save(finishedRecipeConsumer);
    }

    protected static void coloredCarpetFromWhiteCarpetAndDye(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike dyedCarpet, ItemLike dye) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, dyedCarpet, 8)
            .define('#', Blocks.WHITE_CARPET)
            .define('$', dye)
            .pattern("###")
            .pattern("#$#")
            .pattern("###")
            .group("carpet")
            .unlockedBy("has_white_carpet", has(Blocks.WHITE_CARPET))
            .unlockedBy(getHasName(dye), has(dye))
            .save(finishedRecipeConsumer, getConversionRecipeName(dyedCarpet, Blocks.WHITE_CARPET));
    }

    protected static void bedFromPlanksAndWool(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike bed, ItemLike wool) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, bed)
            .define('#', wool)
            .define('X', ItemTags.PLANKS)
            .pattern("###")
            .pattern("XXX")
            .group("bed")
            .unlockedBy(getHasName(wool), has(wool))
            .save(finishedRecipeConsumer);
    }

    protected static void bedFromWhiteBedAndDye(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike dyedBed, ItemLike dye) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, dyedBed)
            .requires(Items.WHITE_BED)
            .requires(dye)
            .group("dyed_bed")
            .unlockedBy("has_bed", has(Items.WHITE_BED))
            .save(finishedRecipeConsumer, getConversionRecipeName(dyedBed, Items.WHITE_BED));
    }

    protected static void banner(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike banner, ItemLike material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, banner)
            .define('#', material)
            .define('|', Items.STICK)
            .pattern("###")
            .pattern("###")
            .pattern(" | ")
            .group("banner")
            .unlockedBy(getHasName(material), has(material))
            .save(finishedRecipeConsumer);
    }

    protected static void stainedGlassFromGlassAndDye(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike stainedGlass, ItemLike dye) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, stainedGlass, 8)
            .define('#', Blocks.GLASS)
            .define('X', dye)
            .pattern("###")
            .pattern("#X#")
            .pattern("###")
            .group("stained_glass")
            .unlockedBy("has_glass", has(Blocks.GLASS))
            .save(finishedRecipeConsumer);
    }

    protected static void stainedGlassPaneFromStainedGlass(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike stainedGlassPane, ItemLike stainedGlass) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, stainedGlassPane, 16)
            .define('#', stainedGlass)
            .pattern("###")
            .pattern("###")
            .group("stained_glass_pane")
            .unlockedBy("has_glass", has(stainedGlass))
            .save(finishedRecipeConsumer);
    }

    protected static void stainedGlassPaneFromGlassPaneAndDye(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike stainedGlassPane, ItemLike dye) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, stainedGlassPane, 8)
            .define('#', Blocks.GLASS_PANE)
            .define('$', dye)
            .pattern("###")
            .pattern("#$#")
            .pattern("###")
            .group("stained_glass_pane")
            .unlockedBy("has_glass_pane", has(Blocks.GLASS_PANE))
            .unlockedBy(getHasName(dye), has(dye))
            .save(finishedRecipeConsumer, getConversionRecipeName(stainedGlassPane, Blocks.GLASS_PANE));
    }

    protected static void coloredTerracottaFromTerracottaAndDye(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike coloredTerracotta, ItemLike dye) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, coloredTerracotta, 8)
            .define('#', Blocks.TERRACOTTA)
            .define('X', dye)
            .pattern("###")
            .pattern("#X#")
            .pattern("###")
            .group("stained_terracotta")
            .unlockedBy("has_terracotta", has(Blocks.TERRACOTTA))
            .save(finishedRecipeConsumer);
    }

    protected static void concretePowder(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike dyedConcretePowder, ItemLike dye) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, dyedConcretePowder, 8)
            .requires(dye)
            .requires(Blocks.SAND, 4)
            .requires(Blocks.GRAVEL, 4)
            .group("concrete_powder")
            .unlockedBy("has_sand", has(Blocks.SAND))
            .unlockedBy("has_gravel", has(Blocks.GRAVEL))
            .save(finishedRecipeConsumer);
    }

    protected static void candle(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike candle, ItemLike dye) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, candle)
            .requires(Blocks.CANDLE)
            .requires(dye)
            .group("dyed_candle")
            .unlockedBy(getHasName(dye), has(dye))
            .save(finishedRecipeConsumer);
    }

    protected static void wall(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike wall, ItemLike material) {
        wallBuilder(category, wall, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(finishedRecipeConsumer);
    }

    private static RecipeBuilder wallBuilder(RecipeCategory category, ItemLike wall, Ingredient material) {
        return ShapedRecipeBuilder.shaped(category, wall, 6).define('#', material).pattern("###").pattern("###");
    }

    protected static void polished(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike result, ItemLike material) {
        polishedBuilder(category, result, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(finishedRecipeConsumer);
    }

    private static RecipeBuilder polishedBuilder(RecipeCategory category, ItemLike result, Ingredient material) {
        return ShapedRecipeBuilder.shaped(category, result, 4).define('S', material).pattern("SS").pattern("SS");
    }

    protected static void cut(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike cutResult, ItemLike material) {
        cutBuilder(category, cutResult, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(finishedRecipeConsumer);
    }

    private static ShapedRecipeBuilder cutBuilder(RecipeCategory category, ItemLike cutResult, Ingredient material) {
        return ShapedRecipeBuilder.shaped(category, cutResult, 4).define('#', material).pattern("##").pattern("##");
    }

    protected static void chiseled(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike chiseledResult, ItemLike material) {
        chiseledBuilder(category, chiseledResult, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(finishedRecipeConsumer);
    }

    protected static void mosaicBuilder(Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike result, ItemLike material) {
        ShapedRecipeBuilder.shaped(category, result)
            .define('#', material)
            .pattern("#")
            .pattern("#")
            .unlockedBy(getHasName(material), has(material))
            .save(finishedRecipeConsumer);
    }

    protected static ShapedRecipeBuilder chiseledBuilder(RecipeCategory category, ItemLike chiseledResult, Ingredient material) {
        return ShapedRecipeBuilder.shaped(category, chiseledResult).define('#', material).pattern("#").pattern("#");
    }

    protected static void stonecutterResultFromBase(
        Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike result, ItemLike material
    ) {
        stonecutterResultFromBase(finishedRecipeConsumer, category, result, material, 1);
    }

    protected static void stonecutterResultFromBase(
        Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory category, ItemLike result, ItemLike material, int resultCount
    ) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(material), category, result, resultCount)
            .unlockedBy(getHasName(material), has(material))
            .save(finishedRecipeConsumer, getConversionRecipeName(result, material) + "_stonecutting");
    }

    private static void smeltingResultFromBase(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike result, ItemLike ingredient) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), RecipeCategory.BUILDING_BLOCKS, result, 0.1F, 200)
            .unlockedBy(getHasName(ingredient), has(ingredient))
            .save(finishedRecipeConsumer);
    }

    protected static void nineBlockStorageRecipes(
        Consumer<FinishedRecipe> finishedRecipeConsumer, RecipeCategory unpackedCategory, ItemLike unpacked, RecipeCategory packedCategory, ItemLike packed
    ) {
        nineBlockStorageRecipes(
            finishedRecipeConsumer, unpackedCategory, unpacked, packedCategory, packed, getSimpleRecipeName(packed), null, getSimpleRecipeName(unpacked), null
        );
    }

    protected static void nineBlockStorageRecipesWithCustomPacking(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        RecipeCategory unpackedCategory,
        ItemLike unpacked,
        RecipeCategory packedCategory,
        ItemLike packed,
        String packedName,
        String packedGroup
    ) {
        nineBlockStorageRecipes(
            finishedRecipeConsumer, unpackedCategory, unpacked, packedCategory, packed, packedName, packedGroup, getSimpleRecipeName(unpacked), null
        );
    }

    protected static void nineBlockStorageRecipesRecipesWithCustomUnpacking(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        RecipeCategory unpackedCategory,
        ItemLike unpacked,
        RecipeCategory packedCategory,
        ItemLike packed,
        String unpackedName,
        String unpackedGroup
    ) {
        nineBlockStorageRecipes(
            finishedRecipeConsumer, unpackedCategory, unpacked, packedCategory, packed, getSimpleRecipeName(packed), null, unpackedName, unpackedGroup
        );
    }

    private static void nineBlockStorageRecipes(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        RecipeCategory unpackedCategory,
        ItemLike unpacked,
        RecipeCategory packedCategory,
        ItemLike packed,
        String packedName,
        @Nullable String packedGroup,
        String unpackedName,
        @Nullable String unpackedGroup
    ) {
        ShapelessRecipeBuilder.shapeless(unpackedCategory, unpacked, 9)
            .requires(packed)
            .group(unpackedGroup)
            .unlockedBy(getHasName(packed), has(packed))
            .save(finishedRecipeConsumer, new ResourceLocation(unpackedName));
        ShapedRecipeBuilder.shaped(packedCategory, packed)
            .define('#', unpacked)
            .pattern("###")
            .pattern("###")
            .pattern("###")
            .group(packedGroup)
            .unlockedBy(getHasName(unpacked), has(unpacked))
            .save(finishedRecipeConsumer, new ResourceLocation(packedName));
    }

    protected static void copySmithingTemplate(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike result, TagKey<Item> baseItem) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result, 2)
            .define('#', Items.DIAMOND)
            .define('C', baseItem)
            .define('S', result)
            .pattern("#S#")
            .pattern("#C#")
            .pattern("###")
            .unlockedBy(getHasName(result), has(result))
            .save(finishedRecipeConsumer);
    }

    protected static void copySmithingTemplate(Consumer<FinishedRecipe> finishedRecipeConsumer, ItemLike result, ItemLike baseItem) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result, 2)
            .define('#', Items.DIAMOND)
            .define('C', baseItem)
            .define('S', result)
            .pattern("#S#")
            .pattern("#C#")
            .pattern("###")
            .unlockedBy(getHasName(result), has(result))
            .save(finishedRecipeConsumer);
    }

    protected static void cookRecipes(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        String cookingMethod,
        RecipeSerializer<? extends AbstractCookingRecipe> cookingSerializer,
        int cookingTime
    ) {
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.BEEF, Items.COOKED_BEEF, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.CHICKEN, Items.COOKED_CHICKEN, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.COD, Items.COOKED_COD, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.KELP, Items.DRIED_KELP, 0.1F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.SALMON, Items.COOKED_SALMON, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.MUTTON, Items.COOKED_MUTTON, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.PORKCHOP, Items.COOKED_PORKCHOP, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.POTATO, Items.BAKED_POTATO, 0.35F);
        simpleCookingRecipe(finishedRecipeConsumer, cookingMethod, cookingSerializer, cookingTime, Items.RABBIT, Items.COOKED_RABBIT, 0.35F);
    }

    private static void simpleCookingRecipe(
        Consumer<FinishedRecipe> finishedRecipeConsumer,
        String cookingMethod,
        RecipeSerializer<? extends AbstractCookingRecipe> cookingSerializer,
        int cookingTime,
        ItemLike ingredient,
        ItemLike result,
        float experience
    ) {
        SimpleCookingRecipeBuilder.generic(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, cookingTime, cookingSerializer)
            .unlockedBy(getHasName(ingredient), has(ingredient))
            .save(finishedRecipeConsumer, getItemName(result) + "_from_" + cookingMethod);
    }

    protected static void waxRecipes(Consumer<FinishedRecipe> finishedRecipeConsumer) {
        HoneycombItem.WAXABLES
            .get()
            .forEach(
                (block, block2) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, block2)
                    .requires(block)
                    .requires(Items.HONEYCOMB)
                    .group(getItemName(block2))
                    .unlockedBy(getHasName(block), has(block))
                    .save(finishedRecipeConsumer, getConversionRecipeName(block2, Items.HONEYCOMB))
            );
    }

    protected static void generateRecipes(Consumer<FinishedRecipe> finishedRecipeConsumer, BlockFamily family) {
        family.getVariants()
            .forEach(
                (variant, block) -> {
                    BiFunction<ItemLike, ItemLike, RecipeBuilder> biFunction = SHAPE_BUILDERS.get(variant);
                    ItemLike itemLike = getBaseBlock(family, variant);
                    if (biFunction != null) {
                        RecipeBuilder recipeBuilder = biFunction.apply(block, itemLike);
                        family.getRecipeGroupPrefix()
                            .ifPresent(string -> recipeBuilder.group(string + (variant == BlockFamily.Variant.CUT ? "" : "_" + variant.getName())));
                        recipeBuilder.unlockedBy(family.getRecipeUnlockedBy().orElseGet(() -> getHasName(itemLike)), has(itemLike));
                        recipeBuilder.save(finishedRecipeConsumer);
                    }

                    if (variant == BlockFamily.Variant.CRACKED) {
                        smeltingResultFromBase(finishedRecipeConsumer, block, itemLike);
                    }
                }
            );
    }

    private static Block getBaseBlock(BlockFamily family, BlockFamily.Variant variant) {
        if (variant == BlockFamily.Variant.CHISELED) {
            if (!family.getVariants().containsKey(BlockFamily.Variant.SLAB)) {
                throw new IllegalStateException("Slab is not defined for the family.");
            } else {
                return family.get(BlockFamily.Variant.SLAB);
            }
        } else {
            return family.getBaseBlock();
        }
    }

    /**
     * Creates a new {@link EnterBlockTrigger} for use with recipe unlock criteria.
     */
    private static EnterBlockTrigger.TriggerInstance insideOf(Block block) {
        return new EnterBlockTrigger.TriggerInstance(EntityPredicate.Composite.ANY, block, StatePropertiesPredicate.ANY);
    }

    private static InventoryChangeTrigger.TriggerInstance has(MinMaxBounds.Ints count, ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(item).withCount(count).build());
    }

    /**
     * Creates a new {@link InventoryChangeTrigger} that checks for a player having a certain item.
     */
    protected static InventoryChangeTrigger.TriggerInstance has(ItemLike itemLike) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(itemLike).build());
    }

    /**
     * Creates a new {@link InventoryChangeTrigger} that checks for a player having an item within the given tag.
     */
    protected static InventoryChangeTrigger.TriggerInstance has(TagKey<Item> tag) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(tag).build());
    }

    /**
     * Creates a new {@link InventoryChangeTrigger} that checks for a player having a certain item.
     */
    private static InventoryChangeTrigger.TriggerInstance inventoryTrigger(ItemPredicate... predicates) {
        return new InventoryChangeTrigger.TriggerInstance(
            EntityPredicate.Composite.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, predicates
        );
    }

    protected static String getHasName(ItemLike itemLike) {
        return "has_" + getItemName(itemLike);
    }

    protected static String getItemName(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem()).getPath();
    }

    protected static String getSimpleRecipeName(ItemLike itemLike) {
        return getItemName(itemLike);
    }

    protected static String getConversionRecipeName(ItemLike result, ItemLike ingredient) {
        return getItemName(result) + "_from_" + getItemName(ingredient);
    }

    protected static String getSmeltingRecipeName(ItemLike itemLike) {
        return getItemName(itemLike) + "_from_smelting";
    }

    protected static String getBlastingRecipeName(ItemLike itemLike) {
        return getItemName(itemLike) + "_from_blasting";
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public final String getName() {
        return "Recipes";
    }
}

