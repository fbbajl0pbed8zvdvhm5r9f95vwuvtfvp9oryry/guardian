package net.minecraft.data.recipe;

import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.criterion.EnterBlockTrigger;
import net.minecraft.advancement.criterion.ImpossibleTrigger;
import net.minecraft.advancement.criterion.InventoryChangedTrigger;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_16925493;
import net.minecraft.unmapped.C_23159014;
import net.minecraft.unmapped.C_23548635;
import net.minecraft.unmapped.C_23676216;
import net.minecraft.unmapped.C_24015032;
import net.minecraft.unmapped.C_66998788;
import net.minecraft.unmapped.C_93758058;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RecipesProvider implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final DataGenerator generator;

    public RecipesProvider(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        Path path = this.generator.getOutput();
        Set<Identifier> set = Sets.newHashSet();
        this.buildShapelessRecipes(
            c_23159014 -> {
                if (!set.add(c_23159014.m_80989661())) {
                    throw new IllegalStateException("Duplicate recipe " + c_23159014.m_80989661());
                }

                this.save(
                    hashCache,
                    c_23159014.m_77277228(),
                    path.resolve("data/" + c_23159014.m_80989661().getNamespace() + "/recipes/" + c_23159014.m_80989661().getPath() + ".json")
                );
                JsonObject jsonObject = c_23159014.m_38911806();
                if (jsonObject != null) {
                    this.saveAdvancement(
                        hashCache,
                        jsonObject,
                        path.resolve("data/" + c_23159014.m_80989661().getNamespace() + "/advancements/" + c_23159014.m_66233363().getPath() + ".json")
                    );
                }
            }
        );
        this.saveAdvancement(
            hashCache,
            Advancement.Builder.create().criterion("impossible", new ImpossibleTrigger.Instance()).toJson(),
            path.resolve("data/minecraft/advancements/recipes/root.json")
        );
    }

    private void save(HashCache hashCache, JsonObject jsonObject, Path path) {
        try {
            String string = GSON.toJson(jsonObject);
            String string2 = SHA1.hashUnencodedChars(string).toString();
            if (!Objects.equals(hashCache.get(path), string2) || !Files.exists(path)) {
                Files.createDirectories(path.getParent());

                try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                    bufferedWriter.write(string);
                }
            }

            hashCache.put(path, string2);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save recipe {}", path, iOException);
        }
    }

    private void saveAdvancement(HashCache hashCache, JsonObject jsonObject, Path path) {
        try {
            String string = GSON.toJson(jsonObject);
            String string2 = SHA1.hashUnencodedChars(string).toString();
            if (!Objects.equals(hashCache.get(path), string2) || !Files.exists(path)) {
                Files.createDirectories(path.getParent());

                try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                    bufferedWriter.write(string);
                }
            }

            hashCache.put(path, string2);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save recipe advancement {}", path, iOException);
        }
    }

    private void buildShapelessRecipes(Consumer<C_23159014> consumer) {
        C_16925493.m_28651643(Blocks.ACACIA_WOOD, 3)
            .m_43077635('#', Blocks.ACACIA_LOG)
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("bark")
            .m_16651950("has_log", this.m_04657628(Blocks.ACACIA_LOG))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.ACACIA_BOAT)
            .m_43077635('#', Blocks.ACACIA_PLANKS)
            .m_40798787("# #")
            .m_40798787("###")
            .m_62035420("boat")
            .m_16651950("in_water", this.m_22877789(Blocks.WATER))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.ACACIA_BUTTON)
            .m_79935164(Blocks.ACACIA_PLANKS)
            .m_44859339("wooden_button")
            .m_88974789("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.ACACIA_DOOR, 3)
            .m_43077635('#', Blocks.ACACIA_PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("wooden_door")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ACACIA_FENCE, 3)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.ACACIA_PLANKS)
            .m_40798787("W#W")
            .m_40798787("W#W")
            .m_62035420("wooden_fence")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.ACACIA_FENCE_GATE)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.ACACIA_PLANKS)
            .m_40798787("#W#")
            .m_40798787("#W#")
            .m_62035420("wooden_fence_gate")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.ACACIA_PLANKS, 4)
            .m_43504281(ItemTags.ACACIA_LOGS)
            .m_44859339("planks")
            .m_88974789("has_logs", this.m_53363402(ItemTags.ACACIA_LOGS))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.ACACIA_PRESSURE_PLATE)
            .m_43077635('#', Blocks.ACACIA_PLANKS)
            .m_40798787("##")
            .m_62035420("wooden_pressure_plate")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ACACIA_SLAB, 6)
            .m_43077635('#', Blocks.ACACIA_PLANKS)
            .m_40798787("###")
            .m_62035420("wooden_slab")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ACACIA_STAIRS, 4)
            .m_43077635('#', Blocks.ACACIA_PLANKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_62035420("wooden_stairs")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ACACIA_TRAPDOOR, 2)
            .m_43077635('#', Blocks.ACACIA_PLANKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("wooden_trapdoor")
            .m_16651950("has_planks", this.m_04657628(Blocks.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ACTIVATOR_RAIL, 6)
            .m_43077635('#', Blocks.REDSTONE_TORCH)
            .m_43077635('S', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("XSX")
            .m_40798787("X#X")
            .m_40798787("XSX")
            .m_16651950("has_rail", this.m_04657628(Blocks.RAIL))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.ANDESITE, 2)
            .m_79935164(Blocks.DIORITE)
            .m_79935164(Blocks.COBBLESTONE)
            .m_88974789("has_stone", this.m_04657628(Blocks.DIORITE))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.ANVIL)
            .m_43077635('I', Blocks.IRON_BLOCK)
            .m_43077635('i', Items.IRON_INGOT)
            .m_40798787("III")
            .m_40798787(" i ")
            .m_40798787("iii")
            .m_16651950("has_iron_block", this.m_04657628(Blocks.IRON_BLOCK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.ARMOR_STAND)
            .m_43077635('/', Items.STICK)
            .m_43077635('_', Blocks.SMOOTH_STONE_SLAB)
            .m_40798787("///")
            .m_40798787(" / ")
            .m_40798787("/_/")
            .m_16651950("has_stone_slab", this.m_04657628(Blocks.SMOOTH_STONE_SLAB))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.ARROW, 4)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.FLINT)
            .m_43077635('Y', Items.FEATHER)
            .m_40798787("X")
            .m_40798787("#")
            .m_40798787("Y")
            .m_16651950("has_feather", this.m_04657628(Items.FEATHER))
            .m_16651950("has_flint", this.m_04657628(Items.FLINT))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BARREL, 1)
            .m_13762063('P', ItemTags.PLANKS)
            .m_13762063('S', ItemTags.WOODEN_SLABS)
            .m_40798787("PSP")
            .m_40798787("P P")
            .m_40798787("PSP")
            .m_16651950("has_planks", this.m_53363402(ItemTags.PLANKS))
            .m_16651950("has_wood_slab", this.m_53363402(ItemTags.WOODEN_SLABS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.BEACON)
            .m_43077635('S', Items.NETHER_STAR)
            .m_43077635('G', Blocks.GLASS)
            .m_43077635('O', Blocks.OBSIDIAN)
            .m_40798787("GGG")
            .m_40798787("GSG")
            .m_40798787("OOO")
            .m_16651950("has_nether_star", this.m_04657628(Items.NETHER_STAR))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.BEETROOT_SOUP)
            .m_79935164(Items.BOWL)
            .m_84936714(Items.BEETROOT, 6)
            .m_88974789("has_beetroot", this.m_04657628(Items.BEETROOT))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.BIRCH_WOOD, 3)
            .m_43077635('#', Blocks.BIRCH_LOG)
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("bark")
            .m_16651950("has_log", this.m_04657628(Blocks.BIRCH_LOG))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BIRCH_BOAT)
            .m_43077635('#', Blocks.BIRCH_PLANKS)
            .m_40798787("# #")
            .m_40798787("###")
            .m_62035420("boat")
            .m_16651950("in_water", this.m_22877789(Blocks.WATER))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.BIRCH_BUTTON)
            .m_79935164(Blocks.BIRCH_PLANKS)
            .m_44859339("wooden_button")
            .m_88974789("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.BIRCH_DOOR, 3)
            .m_43077635('#', Blocks.BIRCH_PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("wooden_door")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BIRCH_FENCE, 3)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.BIRCH_PLANKS)
            .m_40798787("W#W")
            .m_40798787("W#W")
            .m_62035420("wooden_fence")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.BIRCH_FENCE_GATE)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.BIRCH_PLANKS)
            .m_40798787("#W#")
            .m_40798787("#W#")
            .m_62035420("wooden_fence_gate")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.BIRCH_PLANKS, 4)
            .m_43504281(ItemTags.BIRCH_LOGS)
            .m_44859339("planks")
            .m_88974789("has_log", this.m_53363402(ItemTags.BIRCH_LOGS))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.BIRCH_PRESSURE_PLATE)
            .m_43077635('#', Blocks.BIRCH_PLANKS)
            .m_40798787("##")
            .m_62035420("wooden_pressure_plate")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BIRCH_SLAB, 6)
            .m_43077635('#', Blocks.BIRCH_PLANKS)
            .m_40798787("###")
            .m_62035420("wooden_slab")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BIRCH_STAIRS, 4)
            .m_43077635('#', Blocks.BIRCH_PLANKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_62035420("wooden_stairs")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BIRCH_TRAPDOOR, 2)
            .m_43077635('#', Blocks.BIRCH_PLANKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("wooden_trapdoor")
            .m_16651950("has_planks", this.m_04657628(Blocks.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BLACK_BANNER)
            .m_43077635('#', Blocks.BLACK_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_black_wool", this.m_04657628(Blocks.BLACK_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BLACK_BED)
            .m_43077635('#', Blocks.BLACK_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_black_wool", this.m_04657628(Blocks.BLACK_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.BLACK_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.BLACK_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "black_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.BLACK_CARPET, 3)
            .m_43077635('#', Blocks.BLACK_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_black_wool", this.m_04657628(Blocks.BLACK_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLACK_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.BLACK_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_black_dye", this.m_04657628(Items.BLACK_DYE))
            .m_53696885(consumer, "black_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.BLACK_CONCRETE_POWDER, 8)
            .m_79935164(Items.BLACK_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.BLACK_DYE)
            .m_79935164(Items.INK_SAC)
            .m_44859339("black_dye")
            .m_88974789("has_ink_sac", this.m_04657628(Items.INK_SAC))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.BLACK_DYE)
            .m_79935164(Blocks.WITHER_ROSE)
            .m_44859339("black_dye")
            .m_88974789("has_black_flower", this.m_04657628(Blocks.WITHER_ROSE))
            .m_55464935(consumer, "black_dye_from_wither_rose");
        C_16925493.m_28651643(Blocks.BLACK_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.BLACK_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLACK_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.BLACK_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLACK_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.BLACK_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_black_dye", this.m_04657628(Items.BLACK_DYE))
            .m_53696885(consumer, "black_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.BLACK_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.BLACK_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.BLACK_WOOL)
            .m_79935164(Items.BLACK_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.BLAZE_POWDER, 2)
            .m_79935164(Items.BLAZE_ROD)
            .m_88974789("has_blaze_rod", this.m_04657628(Items.BLAZE_ROD))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.BLUE_BANNER)
            .m_43077635('#', Blocks.BLUE_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_blue_wool", this.m_04657628(Blocks.BLUE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BLUE_BED)
            .m_43077635('#', Blocks.BLUE_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_blue_wool", this.m_04657628(Blocks.BLUE_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.BLUE_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.BLUE_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "blue_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.BLUE_CARPET, 3)
            .m_43077635('#', Blocks.BLUE_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_blue_wool", this.m_04657628(Blocks.BLUE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLUE_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_53696885(consumer, "blue_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.BLUE_CONCRETE_POWDER, 8)
            .m_79935164(Items.BLUE_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.BLUE_DYE)
            .m_79935164(Items.LAPIS_LAZULI)
            .m_44859339("blue_dye")
            .m_88974789("has_lapis_lazuli", this.m_04657628(Items.LAPIS_LAZULI))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.BLUE_DYE)
            .m_79935164(Blocks.CORNFLOWER)
            .m_44859339("blue_dye")
            .m_88974789("has_blue_flower", this.m_04657628(Blocks.CORNFLOWER))
            .m_55464935(consumer, "blue_dye_from_cornflower");
        C_16925493.m_82278975(Blocks.BLUE_ICE)
            .m_43077635('#', Blocks.PACKED_ICE)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_packed_ice", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Blocks.PACKED_ICE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLUE_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLUE_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.BLUE_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BLUE_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_53696885(consumer, "blue_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.BLUE_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.BLUE_WOOL)
            .m_79935164(Items.BLUE_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.OAK_BOAT)
            .m_43077635('#', Blocks.OAK_PLANKS)
            .m_40798787("# #")
            .m_40798787("###")
            .m_62035420("boat")
            .m_16651950("in_water", this.m_22877789(Blocks.WATER))
            .m_41812560(consumer);
        Item item = Items.BONE_MEAL;
        C_16925493.m_82278975(Blocks.BONE_BLOCK)
            .m_43077635('X', Items.BONE_MEAL)
            .m_40798787("XXX")
            .m_40798787("XXX")
            .m_40798787("XXX")
            .m_16651950("has_at_least_9_bonemeal", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), item))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.BONE_MEAL, 3)
            .m_79935164(Items.BONE)
            .m_44859339("bonemeal")
            .m_88974789("has_bone", this.m_04657628(Items.BONE))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.BONE_MEAL, 9)
            .m_79935164(Blocks.BONE_BLOCK)
            .m_44859339("bonemeal")
            .m_88974789("has_at_least_9_bonemeal", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.BONE_MEAL))
            .m_88974789("has_bone_block", this.m_04657628(Blocks.BONE_BLOCK))
            .m_55464935(consumer, "bone_meal_from_bone_block");
        C_23676216.m_70851175(Items.BOOK)
            .m_84936714(Items.PAPER, 3)
            .m_79935164(Items.LEATHER)
            .m_88974789("has_paper", this.m_04657628(Items.PAPER))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.BOOKSHELF)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('X', Items.BOOK)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_40798787("###")
            .m_16651950("has_book", this.m_04657628(Items.BOOK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BOW)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.STRING)
            .m_40798787(" #X")
            .m_40798787("# X")
            .m_40798787(" #X")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.BOWL, 4)
            .m_13762063('#', ItemTags.PLANKS)
            .m_40798787("# #")
            .m_40798787(" # ")
            .m_16651950("has_brown_mushroom", this.m_04657628(Blocks.BROWN_MUSHROOM))
            .m_16651950("has_red_mushroom", this.m_04657628(Blocks.RED_MUSHROOM))
            .m_16651950("has_mushroom_stew", this.m_04657628(Items.MUSHROOM_STEW))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BREAD)
            .m_43077635('#', Items.WHEAT)
            .m_40798787("###")
            .m_16651950("has_wheat", this.m_04657628(Items.WHEAT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.BREWING_STAND)
            .m_43077635('B', Items.BLAZE_ROD)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787(" B ")
            .m_40798787("###")
            .m_16651950("has_blaze_rod", this.m_04657628(Items.BLAZE_ROD))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.BRICKS)
            .m_43077635('#', Items.BRICK)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_brick", this.m_04657628(Items.BRICK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BRICK_SLAB, 6)
            .m_43077635('#', Blocks.BRICKS)
            .m_40798787("###")
            .m_16651950("has_brick_block", this.m_04657628(Blocks.BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.BRICKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_brick_block", this.m_04657628(Blocks.BRICKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BROWN_BANNER)
            .m_43077635('#', Blocks.BROWN_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_brown_wool", this.m_04657628(Blocks.BROWN_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.BROWN_BED)
            .m_43077635('#', Blocks.BROWN_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_brown_wool", this.m_04657628(Blocks.BROWN_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.BROWN_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.BROWN_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "brown_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.BROWN_CARPET, 3)
            .m_43077635('#', Blocks.BROWN_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_brown_wool", this.m_04657628(Blocks.BROWN_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BROWN_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.BROWN_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_brown_dye", this.m_04657628(Items.BROWN_DYE))
            .m_53696885(consumer, "brown_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.BROWN_CONCRETE_POWDER, 8)
            .m_79935164(Items.BROWN_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.BROWN_DYE)
            .m_79935164(Items.COCOA_BEANS)
            .m_44859339("brown_dye")
            .m_88974789("has_cocoa_beans", this.m_04657628(Items.COCOA_BEANS))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.BROWN_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.BROWN_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BROWN_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.BROWN_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BROWN_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.BROWN_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_brown_dye", this.m_04657628(Items.BROWN_DYE))
            .m_53696885(consumer, "brown_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.BROWN_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.BROWN_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.BROWN_WOOL)
            .m_79935164(Items.BROWN_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.BUCKET)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("# #")
            .m_40798787(" # ")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CAKE)
            .m_43077635('A', Items.MILK_BUCKET)
            .m_43077635('B', Items.SUGAR)
            .m_43077635('C', Items.WHEAT)
            .m_43077635('E', Items.EGG)
            .m_40798787("AAA")
            .m_40798787("BEB")
            .m_40798787("CCC")
            .m_16651950("has_egg", this.m_04657628(Items.EGG))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CAMPFIRE)
            .m_13762063('L', ItemTags.LOGS)
            .m_43077635('S', Items.STICK)
            .m_13762063('C', ItemTags.COALS)
            .m_40798787(" S ")
            .m_40798787("SCS")
            .m_40798787("LLL")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_16651950("has_coal", this.m_53363402(ItemTags.COALS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.CARROT_ON_A_STICK)
            .m_43077635('#', Items.FISHING_ROD)
            .m_43077635('X', Items.CARROT)
            .m_40798787("# ")
            .m_40798787(" X")
            .m_16651950("has_carrot", this.m_04657628(Items.CARROT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CAULDRON)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("# #")
            .m_40798787("# #")
            .m_40798787("###")
            .m_16651950("has_water_bucket", this.m_04657628(Items.WATER_BUCKET))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.COMPOSTER)
            .m_13762063('F', ItemTags.WOODEN_FENCES)
            .m_13762063('#', ItemTags.PLANKS)
            .m_40798787("F F")
            .m_40798787("F F")
            .m_40798787("###")
            .m_16651950("has_wooden_fences", this.m_53363402(ItemTags.WOODEN_FENCES))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CHEST)
            .m_13762063('#', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("# #")
            .m_40798787("###")
            .m_16651950(
                "has_lots_of_items",
                new InventoryChangedTrigger.Instance(
                    NumberPredicate.Ints.ofAtLeast(10), NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, new ItemPredicate[0]
                )
            )
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.CHEST_MINECART)
            .m_43077635('A', Blocks.CHEST)
            .m_43077635('B', Items.MINECART)
            .m_40798787("A")
            .m_40798787("B")
            .m_16651950("has_minecart", this.m_04657628(Items.MINECART))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CHISELED_QUARTZ_BLOCK)
            .m_43077635('#', Blocks.QUARTZ_SLAB)
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_chiseled_quartz_block", this.m_04657628(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_16651950("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_16651950("has_quartz_pillar", this.m_04657628(Blocks.QUARTZ_PILLAR))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CHISELED_STONE_BRICKS)
            .m_43077635('#', Blocks.STONE_BRICK_SLAB)
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_stone_bricks", this.m_53363402(ItemTags.STONE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CLAY)
            .m_43077635('#', Items.CLAY_BALL)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_clay_ball", this.m_04657628(Items.CLAY_BALL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.CLOCK)
            .m_43077635('#', Items.GOLD_INGOT)
            .m_43077635('X', Items.REDSTONE)
            .m_40798787(" # ")
            .m_40798787("#X#")
            .m_40798787(" # ")
            .m_16651950("has_redstone", this.m_04657628(Items.REDSTONE))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.COAL, 9)
            .m_79935164(Blocks.COAL_BLOCK)
            .m_88974789("has_at_least_9_coal", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.COAL))
            .m_88974789("has_coal_block", this.m_04657628(Blocks.COAL_BLOCK))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.COAL_BLOCK)
            .m_43077635('#', Items.COAL)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_coal", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.COAL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.COARSE_DIRT, 4)
            .m_43077635('D', Blocks.DIRT)
            .m_43077635('G', Blocks.GRAVEL)
            .m_40798787("DG")
            .m_40798787("GD")
            .m_16651950("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.COBBLESTONE_SLAB, 6)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787("###")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.COBBLESTONE_WALL, 6)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.COMPARATOR)
            .m_43077635('#', Blocks.REDSTONE_TORCH)
            .m_43077635('X', Items.QUARTZ)
            .m_43077635('I', Blocks.STONE)
            .m_40798787(" # ")
            .m_40798787("#X#")
            .m_40798787("III")
            .m_16651950("has_quartz", this.m_04657628(Items.QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.COMPASS)
            .m_43077635('#', Items.IRON_INGOT)
            .m_43077635('X', Items.REDSTONE)
            .m_40798787(" # ")
            .m_40798787("#X#")
            .m_40798787(" # ")
            .m_16651950("has_redstone", this.m_04657628(Items.REDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.COOKIE, 8)
            .m_43077635('#', Items.WHEAT)
            .m_43077635('X', Items.COCOA_BEANS)
            .m_40798787("#X#")
            .m_16651950("has_cocoa", this.m_04657628(Items.COCOA_BEANS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CRAFTING_TABLE)
            .m_13762063('#', ItemTags.PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_planks", this.m_53363402(ItemTags.PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.CROSSBOW)
            .m_43077635('~', Items.STRING)
            .m_43077635('#', Items.STICK)
            .m_43077635('&', Items.IRON_INGOT)
            .m_43077635('$', Blocks.TRIPWIRE_HOOK)
            .m_40798787("#&#")
            .m_40798787("~$~")
            .m_40798787(" # ")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_16651950("has_tripwire_hook", this.m_04657628(Blocks.TRIPWIRE_HOOK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.LOOM)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('@', Items.STRING)
            .m_40798787("@@")
            .m_40798787("##")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CHISELED_RED_SANDSTONE)
            .m_43077635('#', Blocks.RED_SANDSTONE_SLAB)
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_16651950("has_chiseled_red_sandstone", this.m_04657628(Blocks.CHISELED_RED_SANDSTONE))
            .m_16651950("has_cut_red_sandstone", this.m_04657628(Blocks.CUT_RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CHISELED_SANDSTONE)
            .m_43077635('#', Blocks.SANDSTONE_SLAB)
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_stone_slab", this.m_04657628(Blocks.SANDSTONE_SLAB))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.CYAN_BANNER)
            .m_43077635('#', Blocks.CYAN_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_cyan_wool", this.m_04657628(Blocks.CYAN_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.CYAN_BED)
            .m_43077635('#', Blocks.CYAN_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_cyan_wool", this.m_04657628(Blocks.CYAN_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.CYAN_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.CYAN_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "cyan_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.CYAN_CARPET, 3)
            .m_43077635('#', Blocks.CYAN_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_cyan_wool", this.m_04657628(Blocks.CYAN_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.CYAN_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.CYAN_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_cyan_dye", this.m_04657628(Items.CYAN_DYE))
            .m_53696885(consumer, "cyan_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.CYAN_CONCRETE_POWDER, 8)
            .m_79935164(Items.CYAN_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.CYAN_DYE, 2)
            .m_79935164(Items.BLUE_DYE)
            .m_79935164(Items.GREEN_DYE)
            .m_88974789("has_green_dye", this.m_04657628(Items.GREEN_DYE))
            .m_88974789("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.CYAN_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.CYAN_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.CYAN_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.CYAN_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.CYAN_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.CYAN_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_cyan_dye", this.m_04657628(Items.CYAN_DYE))
            .m_53696885(consumer, "cyan_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.CYAN_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.CYAN_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.CYAN_WOOL)
            .m_79935164(Items.CYAN_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.DARK_OAK_WOOD, 3)
            .m_43077635('#', Blocks.DARK_OAK_LOG)
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("bark")
            .m_16651950("has_log", this.m_04657628(Blocks.DARK_OAK_LOG))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DARK_OAK_BOAT)
            .m_43077635('#', Blocks.DARK_OAK_PLANKS)
            .m_40798787("# #")
            .m_40798787("###")
            .m_62035420("boat")
            .m_16651950("in_water", this.m_22877789(Blocks.WATER))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.DARK_OAK_BUTTON)
            .m_79935164(Blocks.DARK_OAK_PLANKS)
            .m_44859339("wooden_button")
            .m_88974789("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.DARK_OAK_DOOR, 3)
            .m_43077635('#', Blocks.DARK_OAK_PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("wooden_door")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DARK_OAK_FENCE, 3)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.DARK_OAK_PLANKS)
            .m_40798787("W#W")
            .m_40798787("W#W")
            .m_62035420("wooden_fence")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.DARK_OAK_FENCE_GATE)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.DARK_OAK_PLANKS)
            .m_40798787("#W#")
            .m_40798787("#W#")
            .m_62035420("wooden_fence_gate")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.DARK_OAK_PLANKS, 4)
            .m_43504281(ItemTags.DARK_OAK_LOGS)
            .m_44859339("planks")
            .m_88974789("has_logs", this.m_53363402(ItemTags.DARK_OAK_LOGS))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.DARK_OAK_PRESSURE_PLATE)
            .m_43077635('#', Blocks.DARK_OAK_PLANKS)
            .m_40798787("##")
            .m_62035420("wooden_pressure_plate")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DARK_OAK_SLAB, 6)
            .m_43077635('#', Blocks.DARK_OAK_PLANKS)
            .m_40798787("###")
            .m_62035420("wooden_slab")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DARK_OAK_STAIRS, 4)
            .m_43077635('#', Blocks.DARK_OAK_PLANKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_62035420("wooden_stairs")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DARK_OAK_TRAPDOOR, 2)
            .m_43077635('#', Blocks.DARK_OAK_PLANKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("wooden_trapdoor")
            .m_16651950("has_planks", this.m_04657628(Blocks.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.DARK_PRISMARINE)
            .m_43077635('S', Items.PRISMARINE_SHARD)
            .m_43077635('I', Items.INK_SAC)
            .m_40798787("SSS")
            .m_40798787("SIS")
            .m_40798787("SSS")
            .m_16651950("has_prismarine_shard", this.m_04657628(Items.PRISMARINE_SHARD))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PRISMARINE_STAIRS, 4)
            .m_43077635('#', Blocks.PRISMARINE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_prismarine", this.m_04657628(Blocks.PRISMARINE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PRISMARINE_BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.PRISMARINE_BRICKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_prismarine_bricks", this.m_04657628(Blocks.PRISMARINE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DARK_PRISMARINE_STAIRS, 4)
            .m_43077635('#', Blocks.DARK_PRISMARINE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_dark_prismarine", this.m_04657628(Blocks.DARK_PRISMARINE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.DAYLIGHT_DETECTOR)
            .m_43077635('Q', Items.QUARTZ)
            .m_43077635('G', Blocks.GLASS)
            .m_56144271('W', Ingredient.of(ItemTags.WOODEN_SLABS))
            .m_40798787("GGG")
            .m_40798787("QQQ")
            .m_40798787("WWW")
            .m_16651950("has_quartz", this.m_04657628(Items.QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DETECTOR_RAIL, 6)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('#', Blocks.STONE_PRESSURE_PLATE)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("X X")
            .m_40798787("X#X")
            .m_40798787("XRX")
            .m_16651950("has_rail", this.m_04657628(Blocks.RAIL))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.DIAMOND, 9)
            .m_79935164(Blocks.DIAMOND_BLOCK)
            .m_88974789("has_at_least_9_diamond", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.DIAMOND))
            .m_88974789("has_diamond_block", this.m_04657628(Blocks.DIAMOND_BLOCK))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.DIAMOND_AXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("XX")
            .m_40798787("X#")
            .m_40798787(" #")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.DIAMOND_BLOCK)
            .m_43077635('#', Items.DIAMOND)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_diamond", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_BOOTS)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_CHESTPLATE)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("X X")
            .m_40798787("XXX")
            .m_40798787("XXX")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_HELMET)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_HOE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("XX")
            .m_40798787(" #")
            .m_40798787(" #")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_LEGGINGS)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_PICKAXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("XXX")
            .m_40798787(" # ")
            .m_40798787(" # ")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_SHOVEL)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("X")
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.DIAMOND_SWORD)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("X")
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DIORITE, 2)
            .m_43077635('Q', Items.QUARTZ)
            .m_43077635('C', Blocks.COBBLESTONE)
            .m_40798787("CQ")
            .m_40798787("QC")
            .m_16651950("has_quartz", this.m_04657628(Items.QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.DISPENSER)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_43077635('X', Items.BOW)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("#R#")
            .m_16651950("has_bow", this.m_04657628(Items.BOW))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.DROPPER)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787("###")
            .m_40798787("# #")
            .m_40798787("#R#")
            .m_16651950("has_redstone", this.m_04657628(Items.REDSTONE))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.EMERALD, 9)
            .m_79935164(Blocks.EMERALD_BLOCK)
            .m_88974789("has_at_least_9_emerald", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.EMERALD))
            .m_88974789("has_emerald_block", this.m_04657628(Blocks.EMERALD_BLOCK))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.EMERALD_BLOCK)
            .m_43077635('#', Items.EMERALD)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_emerald", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.EMERALD))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.ENCHANTING_TABLE)
            .m_43077635('B', Items.BOOK)
            .m_43077635('#', Blocks.OBSIDIAN)
            .m_43077635('D', Items.DIAMOND)
            .m_40798787(" B ")
            .m_40798787("D#D")
            .m_40798787("###")
            .m_16651950("has_obsidian", this.m_04657628(Blocks.OBSIDIAN))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.ENDER_CHEST)
            .m_43077635('#', Blocks.OBSIDIAN)
            .m_43077635('E', Items.ENDER_EYE)
            .m_40798787("###")
            .m_40798787("#E#")
            .m_40798787("###")
            .m_16651950("has_ender_eye", this.m_04657628(Items.ENDER_EYE))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.ENDER_EYE)
            .m_79935164(Items.ENDER_PEARL)
            .m_79935164(Items.BLAZE_POWDER)
            .m_88974789("has_blaze_powder", this.m_04657628(Items.BLAZE_POWDER))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.END_BRICKS, 4)
            .m_43077635('#', Blocks.END_STONE)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_end_stone", this.m_04657628(Blocks.END_STONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.END_CRYSTAL)
            .m_43077635('T', Items.GHAST_TEAR)
            .m_43077635('E', Items.ENDER_EYE)
            .m_43077635('G', Blocks.GLASS)
            .m_40798787("GGG")
            .m_40798787("GEG")
            .m_40798787("GTG")
            .m_16651950("has_ender_eye", this.m_04657628(Items.ENDER_EYE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.END_ROD, 4)
            .m_43077635('#', Items.CHORUS_FRUIT_POPPED)
            .m_43077635('/', Items.BLAZE_ROD)
            .m_40798787("/")
            .m_40798787("#")
            .m_16651950("has_chorus_fruit_popped", this.m_04657628(Items.CHORUS_FRUIT_POPPED))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.FENCE, 3)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.OAK_PLANKS)
            .m_40798787("W#W")
            .m_40798787("W#W")
            .m_62035420("wooden_fence")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.FENCE_GATE)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.OAK_PLANKS)
            .m_40798787("#W#")
            .m_40798787("#W#")
            .m_62035420("wooden_fence_gate")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.FERMENTED_SPIDER_EYE)
            .m_79935164(Items.SPIDER_EYE)
            .m_79935164(Blocks.BROWN_MUSHROOM)
            .m_79935164(Items.SUGAR)
            .m_88974789("has_spider_eye", this.m_04657628(Items.SPIDER_EYE))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.FIRE_CHARGE, 3)
            .m_79935164(Items.GUNPOWDER)
            .m_79935164(Items.BLAZE_POWDER)
            .m_82052981(Ingredient.of(Items.COAL, Items.CHARCOAL))
            .m_88974789("has_blaze_powder", this.m_04657628(Items.BLAZE_POWDER))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.FISHING_ROD)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.STRING)
            .m_40798787("  #")
            .m_40798787(" #X")
            .m_40798787("# X")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.FLINT_AND_STEEL)
            .m_79935164(Items.IRON_INGOT)
            .m_79935164(Items.FLINT)
            .m_88974789("has_flint", this.m_04657628(Items.FLINT))
            .m_88974789("has_obsidian", this.m_04657628(Blocks.OBSIDIAN))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.FLOWER_POT)
            .m_43077635('#', Items.BRICK)
            .m_40798787("# #")
            .m_40798787(" # ")
            .m_16651950("has_brick", this.m_04657628(Items.BRICK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.FURNACE)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787("###")
            .m_40798787("# #")
            .m_40798787("###")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.FURNACE_MINECART)
            .m_43077635('A', Blocks.FURNACE)
            .m_43077635('B', Items.MINECART)
            .m_40798787("A")
            .m_40798787("B")
            .m_16651950("has_minecart", this.m_04657628(Items.MINECART))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.GLASS_BOTTLE, 3)
            .m_43077635('#', Blocks.GLASS)
            .m_40798787("# #")
            .m_40798787(" # ")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GLASS_PANE, 16)
            .m_43077635('#', Blocks.GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.GLOWSTONE)
            .m_43077635('#', Items.GLOWSTONE_DUST)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_glowstone_dust", this.m_04657628(Items.GLOWSTONE_DUST))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_APPLE)
            .m_43077635('#', Items.GOLD_INGOT)
            .m_43077635('X', Items.APPLE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_AXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("XX")
            .m_40798787("X#")
            .m_40798787(" #")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_BOOTS)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_CARROT)
            .m_43077635('#', Items.GOLD_NUGGET)
            .m_43077635('X', Items.CARROT)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_gold_nugget", this.m_04657628(Items.GOLD_NUGGET))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_CHESTPLATE)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("X X")
            .m_40798787("XXX")
            .m_40798787("XXX")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_HELMET)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_HOE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("XX")
            .m_40798787(" #")
            .m_40798787(" #")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_LEGGINGS)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_PICKAXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("XXX")
            .m_40798787(" # ")
            .m_40798787(" # ")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POWERED_RAIL, 6)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("X X")
            .m_40798787("X#X")
            .m_40798787("XRX")
            .m_16651950("has_rail", this.m_04657628(Blocks.RAIL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_SHOVEL)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("X")
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GOLDEN_SWORD)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.GOLD_INGOT)
            .m_40798787("X")
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.GOLD_BLOCK)
            .m_43077635('#', Items.GOLD_INGOT)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_gold_ingot", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.GOLD_INGOT, 9)
            .m_79935164(Blocks.GOLD_BLOCK)
            .m_44859339("gold_ingot")
            .m_88974789("has_at_least_9_gold_ingot", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_INGOT))
            .m_88974789("has_gold_block", this.m_04657628(Blocks.GOLD_BLOCK))
            .m_55464935(consumer, "gold_ingot_from_gold_block");
        C_16925493.m_82278975(Items.GOLD_INGOT)
            .m_43077635('#', Items.GOLD_NUGGET)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("gold_ingot")
            .m_16651950("has_at_least_9_gold_nugget", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_NUGGET))
            .m_53696885(consumer, "gold_ingot_from_nuggets");
        C_23676216.m_31130411(Items.GOLD_NUGGET, 9)
            .m_79935164(Items.GOLD_INGOT)
            .m_88974789("has_at_least_9_gold_nugget", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_NUGGET))
            .m_88974789("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_42333484(consumer);
        C_23676216.m_70851175(Blocks.GRANITE)
            .m_79935164(Blocks.DIORITE)
            .m_79935164(Items.QUARTZ)
            .m_88974789("has_quartz", this.m_04657628(Items.QUARTZ))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.GRAY_BANNER)
            .m_43077635('#', Blocks.GRAY_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_gray_wool", this.m_04657628(Blocks.GRAY_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GRAY_BED)
            .m_43077635('#', Blocks.GRAY_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_gray_wool", this.m_04657628(Blocks.GRAY_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.GRAY_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.GRAY_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "gray_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.GRAY_CARPET, 3)
            .m_43077635('#', Blocks.GRAY_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_gray_wool", this.m_04657628(Blocks.GRAY_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GRAY_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_gray_dye", this.m_04657628(Items.GRAY_DYE))
            .m_53696885(consumer, "gray_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.GRAY_CONCRETE_POWDER, 8)
            .m_79935164(Items.GRAY_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.GRAY_DYE, 2)
            .m_79935164(Items.BLACK_DYE)
            .m_79935164(Items.WHITE_DYE)
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_88974789("has_black_dye", this.m_04657628(Items.BLACK_DYE))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.GRAY_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GRAY_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.GRAY_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GRAY_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_gray_dye", this.m_04657628(Items.GRAY_DYE))
            .m_53696885(consumer, "gray_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.GRAY_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.GRAY_WOOL)
            .m_79935164(Items.GRAY_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.GREEN_BANNER)
            .m_43077635('#', Blocks.GREEN_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_green_wool", this.m_04657628(Blocks.GREEN_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.GREEN_BED)
            .m_43077635('#', Blocks.GREEN_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_green_wool", this.m_04657628(Blocks.GREEN_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.GREEN_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.GREEN_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "green_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.GREEN_CARPET, 3)
            .m_43077635('#', Blocks.GREEN_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_green_wool", this.m_04657628(Blocks.GREEN_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GREEN_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.GREEN_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_green_dye", this.m_04657628(Items.GREEN_DYE))
            .m_53696885(consumer, "green_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.GREEN_CONCRETE_POWDER, 8)
            .m_79935164(Items.GREEN_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.GREEN_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.GREEN_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GREEN_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.GREEN_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GREEN_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.GREEN_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_green_dye", this.m_04657628(Items.GREEN_DYE))
            .m_53696885(consumer, "green_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.GREEN_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.GREEN_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.GREEN_WOOL)
            .m_79935164(Items.GREEN_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.HAY)
            .m_43077635('#', Items.WHEAT)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_wheat", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.WHEAT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("##")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.HOPPER)
            .m_43077635('C', Blocks.CHEST)
            .m_43077635('I', Items.IRON_INGOT)
            .m_40798787("I I")
            .m_40798787("ICI")
            .m_40798787(" I ")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.HOPPER_MINECART)
            .m_43077635('A', Blocks.HOPPER)
            .m_43077635('B', Items.MINECART)
            .m_40798787("A")
            .m_40798787("B")
            .m_16651950("has_minecart", this.m_04657628(Items.MINECART))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_AXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("XX")
            .m_40798787("X#")
            .m_40798787(" #")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.IRON_BARS, 16)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.IRON_BLOCK)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_iron_ingot", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_BOOTS)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_CHESTPLATE)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("X X")
            .m_40798787("XXX")
            .m_40798787("XXX")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.IRON_DOOR, 3)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_HELMET)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_HOE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("XX")
            .m_40798787(" #")
            .m_40798787(" #")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.IRON_INGOT, 9)
            .m_79935164(Blocks.IRON_BLOCK)
            .m_44859339("iron_ingot")
            .m_88974789("has_at_least_9_iron_ingot", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_INGOT))
            .m_88974789("has_iron_block", this.m_04657628(Blocks.IRON_BLOCK))
            .m_55464935(consumer, "iron_ingot_from_iron_block");
        C_16925493.m_82278975(Items.IRON_INGOT)
            .m_43077635('#', Items.IRON_NUGGET)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("iron_ingot")
            .m_16651950("has_at_least_9_iron_nugget", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_NUGGET))
            .m_53696885(consumer, "iron_ingot_from_nuggets");
        C_16925493.m_82278975(Items.IRON_LEGGINGS)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.IRON_NUGGET, 9)
            .m_79935164(Items.IRON_INGOT)
            .m_88974789("has_at_least_9_iron_nugget", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_NUGGET))
            .m_88974789("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.IRON_PICKAXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("XXX")
            .m_40798787(" # ")
            .m_40798787(" # ")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_SHOVEL)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("X")
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.IRON_SWORD)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("X")
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.IRON_TRAPDOOR)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.ITEM_FRAME)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.LEATHER)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_leather", this.m_04657628(Items.LEATHER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.JUKEBOX)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('X', Items.DIAMOND)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_diamond", this.m_04657628(Items.DIAMOND))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.JUNGLE_WOOD, 3)
            .m_43077635('#', Blocks.JUNGLE_LOG)
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("bark")
            .m_16651950("has_log", this.m_04657628(Blocks.JUNGLE_LOG))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.JUNGLE_BOAT)
            .m_43077635('#', Blocks.JUNGLE_PLANKS)
            .m_40798787("# #")
            .m_40798787("###")
            .m_62035420("boat")
            .m_16651950("in_water", this.m_22877789(Blocks.WATER))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.JUNGLE_BUTTON)
            .m_79935164(Blocks.JUNGLE_PLANKS)
            .m_44859339("wooden_button")
            .m_88974789("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.JUNGLE_DOOR, 3)
            .m_43077635('#', Blocks.JUNGLE_PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("wooden_door")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.JUNGLE_FENCE, 3)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.JUNGLE_PLANKS)
            .m_40798787("W#W")
            .m_40798787("W#W")
            .m_62035420("wooden_fence")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.JUNGLE_FENCE_GATE)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.JUNGLE_PLANKS)
            .m_40798787("#W#")
            .m_40798787("#W#")
            .m_62035420("wooden_fence_gate")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.JUNGLE_PLANKS, 4)
            .m_43504281(ItemTags.JUNGLE_LOGS)
            .m_44859339("planks")
            .m_88974789("has_log", this.m_53363402(ItemTags.JUNGLE_LOGS))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.JUNGLE_PRESSURE_PLATE)
            .m_43077635('#', Blocks.JUNGLE_PLANKS)
            .m_40798787("##")
            .m_62035420("wooden_pressure_plate")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.JUNGLE_SLAB, 6)
            .m_43077635('#', Blocks.JUNGLE_PLANKS)
            .m_40798787("###")
            .m_62035420("wooden_slab")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.JUNGLE_STAIRS, 4)
            .m_43077635('#', Blocks.JUNGLE_PLANKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_62035420("wooden_stairs")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.JUNGLE_TRAPDOOR, 2)
            .m_43077635('#', Blocks.JUNGLE_PLANKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("wooden_trapdoor")
            .m_16651950("has_planks", this.m_04657628(Blocks.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LADDER, 3)
            .m_43077635('#', Items.STICK)
            .m_40798787("# #")
            .m_40798787("###")
            .m_40798787("# #")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.LAPIS_BLOCK)
            .m_43077635('#', Items.LAPIS_LAZULI)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_lapis", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.LAPIS_LAZULI))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.LAPIS_LAZULI, 9)
            .m_79935164(Blocks.LAPIS_BLOCK)
            .m_88974789("has_at_least_9_lapis", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.LAPIS_LAZULI))
            .m_88974789("has_lapis_block", this.m_04657628(Blocks.LAPIS_BLOCK))
            .m_42333484(consumer);
        C_16925493.m_28651643(Items.LEAD, 2)
            .m_43077635('~', Items.STRING)
            .m_43077635('O', Items.SLIME_BALL)
            .m_40798787("~~ ")
            .m_40798787("~O ")
            .m_40798787("  ~")
            .m_16651950("has_slime_ball", this.m_04657628(Items.SLIME_BALL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LEATHER)
            .m_43077635('#', Items.RABBIT_HIDE)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_rabbit_hide", this.m_04657628(Items.RABBIT_HIDE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LEATHER_BOOTS)
            .m_43077635('X', Items.LEATHER)
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_leather", this.m_04657628(Items.LEATHER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LEATHER_CHESTPLATE)
            .m_43077635('X', Items.LEATHER)
            .m_40798787("X X")
            .m_40798787("XXX")
            .m_40798787("XXX")
            .m_16651950("has_leather", this.m_04657628(Items.LEATHER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LEATHER_HELMET)
            .m_43077635('X', Items.LEATHER)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_16651950("has_leather", this.m_04657628(Items.LEATHER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LEATHER_LEGGINGS)
            .m_43077635('X', Items.LEATHER)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_40798787("X X")
            .m_16651950("has_leather", this.m_04657628(Items.LEATHER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LEATHER_HORSE_ARMOR)
            .m_43077635('X', Items.LEATHER)
            .m_40798787("X X")
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_16651950("has_leather", this.m_04657628(Items.LEATHER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.LECTERN)
            .m_13762063('S', ItemTags.WOODEN_SLABS)
            .m_43077635('B', Blocks.BOOKSHELF)
            .m_40798787("SSS")
            .m_40798787(" B ")
            .m_40798787(" S ")
            .m_16651950("has_book", this.m_04657628(Items.BOOK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.LEVER)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_43077635('X', Items.STICK)
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LIGHT_BLUE_BANNER)
            .m_43077635('#', Blocks.LIGHT_BLUE_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_light_blue_wool", this.m_04657628(Blocks.LIGHT_BLUE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LIGHT_BLUE_BED)
            .m_43077635('#', Blocks.LIGHT_BLUE_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_light_blue_wool", this.m_04657628(Blocks.LIGHT_BLUE_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.LIGHT_BLUE_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.LIGHT_BLUE_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "light_blue_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.LIGHT_BLUE_CARPET, 3)
            .m_43077635('#', Blocks.LIGHT_BLUE_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_light_blue_wool", this.m_04657628(Blocks.LIGHT_BLUE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIGHT_BLUE_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.LIGHT_BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_light_blue_dye", this.m_04657628(Items.LIGHT_BLUE_DYE))
            .m_53696885(consumer, "light_blue_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.LIGHT_BLUE_CONCRETE_POWDER, 8)
            .m_79935164(Items.LIGHT_BLUE_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.LIGHT_BLUE_DYE)
            .m_79935164(Blocks.BLUE_ORCHID)
            .m_44859339("light_blue_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.BLUE_ORCHID))
            .m_55464935(consumer, "light_blue_dye_from_blue_orchid");
        C_23676216.m_31130411(Items.LIGHT_BLUE_DYE, 2)
            .m_79935164(Items.BLUE_DYE)
            .m_79935164(Items.WHITE_DYE)
            .m_44859339("light_blue_dye")
            .m_88974789("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_55464935(consumer, "light_blue_dye_from_blue_white_dye");
        C_16925493.m_28651643(Blocks.LIGHT_BLUE_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.LIGHT_BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.LIGHT_BLUE_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.LIGHT_BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_light_blue_dye", this.m_04657628(Items.LIGHT_BLUE_DYE))
            .m_53696885(consumer, "light_blue_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.LIGHT_BLUE_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.LIGHT_BLUE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.LIGHT_BLUE_WOOL)
            .m_79935164(Items.LIGHT_BLUE_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.LIGHT_GRAY_BANNER)
            .m_43077635('#', Blocks.LIGHT_GRAY_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_light_gray_wool", this.m_04657628(Blocks.LIGHT_GRAY_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LIGHT_GRAY_BED)
            .m_43077635('#', Blocks.LIGHT_GRAY_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_light_gray_wool", this.m_04657628(Blocks.LIGHT_GRAY_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.LIGHT_GRAY_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.LIGHT_GRAY_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "light_gray_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.LIGHT_GRAY_CARPET, 3)
            .m_43077635('#', Blocks.LIGHT_GRAY_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_light_gray_wool", this.m_04657628(Blocks.LIGHT_GRAY_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIGHT_GRAY_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.LIGHT_GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_light_gray_dye", this.m_04657628(Items.LIGHT_GRAY_DYE))
            .m_53696885(consumer, "light_gray_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.LIGHT_GRAY_CONCRETE_POWDER, 8)
            .m_79935164(Items.LIGHT_GRAY_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.LIGHT_GRAY_DYE)
            .m_79935164(Blocks.AZURE_BLUET)
            .m_44859339("light_gray_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.AZURE_BLUET))
            .m_55464935(consumer, "light_gray_dye_from_azure_bluet");
        C_23676216.m_31130411(Items.LIGHT_GRAY_DYE, 2)
            .m_79935164(Items.GRAY_DYE)
            .m_79935164(Items.WHITE_DYE)
            .m_44859339("light_gray_dye")
            .m_88974789("has_gray_dye", this.m_04657628(Items.GRAY_DYE))
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_55464935(consumer, "light_gray_dye_from_gray_white_dye");
        C_23676216.m_31130411(Items.LIGHT_GRAY_DYE, 3)
            .m_79935164(Items.BLACK_DYE)
            .m_84936714(Items.WHITE_DYE, 2)
            .m_44859339("light_gray_dye")
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_88974789("has_black_dye", this.m_04657628(Items.BLACK_DYE))
            .m_55464935(consumer, "light_gray_dye_from_black_white_dye");
        C_23676216.m_70851175(Items.LIGHT_GRAY_DYE)
            .m_79935164(Blocks.OXEYE_DAISY)
            .m_44859339("light_gray_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.OXEYE_DAISY))
            .m_55464935(consumer, "light_gray_dye_from_oxeye_daisy");
        C_23676216.m_70851175(Items.LIGHT_GRAY_DYE)
            .m_79935164(Blocks.WHITE_TULIP)
            .m_44859339("light_gray_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.WHITE_TULIP))
            .m_55464935(consumer, "light_gray_dye_from_white_tulip");
        C_16925493.m_28651643(Blocks.LIGHT_GRAY_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.LIGHT_GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.LIGHT_GRAY_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.LIGHT_GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_light_gray_dye", this.m_04657628(Items.LIGHT_GRAY_DYE))
            .m_53696885(consumer, "light_gray_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.LIGHT_GRAY_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.LIGHT_GRAY_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.LIGHT_GRAY_WOOL)
            .m_79935164(Items.LIGHT_GRAY_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE)
            .m_43077635('#', Items.GOLD_INGOT)
            .m_40798787("##")
            .m_16651950("has_gold_ingot", this.m_04657628(Items.GOLD_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LIME_BANNER)
            .m_43077635('#', Blocks.LIME_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_lime_wool", this.m_04657628(Blocks.LIME_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.LIME_BED)
            .m_43077635('#', Blocks.LIME_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_lime_wool", this.m_04657628(Blocks.LIME_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.LIME_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.LIME_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "lime_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.LIME_CARPET, 3)
            .m_43077635('#', Blocks.LIME_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_lime_wool", this.m_04657628(Blocks.LIME_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIME_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.LIME_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_lime_dye", this.m_04657628(Items.LIME_DYE))
            .m_53696885(consumer, "lime_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.LIME_CONCRETE_POWDER, 8)
            .m_79935164(Items.LIME_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.LIME_DYE, 2)
            .m_79935164(Items.GREEN_DYE)
            .m_79935164(Items.WHITE_DYE)
            .m_88974789("has_green_dye", this.m_04657628(Items.GREEN_DYE))
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.LIME_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.LIME_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIME_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.LIME_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.LIME_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.LIME_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_lime_dye", this.m_04657628(Items.LIME_DYE))
            .m_53696885(consumer, "lime_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.LIME_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.LIME_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.LIME_WOOL)
            .m_79935164(Items.LIME_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.LIT_PUMPKIN)
            .m_43077635('A', Blocks.CARVED_PUMPKIN)
            .m_43077635('B', Blocks.TORCH)
            .m_40798787("A")
            .m_40798787("B")
            .m_16651950("has_carved_pumpkin", this.m_04657628(Blocks.CARVED_PUMPKIN))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.MAGENTA_BANNER)
            .m_43077635('#', Blocks.MAGENTA_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_magenta_wool", this.m_04657628(Blocks.MAGENTA_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.MAGENTA_BED)
            .m_43077635('#', Blocks.MAGENTA_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_magenta_wool", this.m_04657628(Blocks.MAGENTA_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.MAGENTA_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.MAGENTA_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "magenta_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.MAGENTA_CARPET, 3)
            .m_43077635('#', Blocks.MAGENTA_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_magenta_wool", this.m_04657628(Blocks.MAGENTA_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MAGENTA_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.MAGENTA_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_magenta_dye", this.m_04657628(Items.MAGENTA_DYE))
            .m_53696885(consumer, "magenta_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.MAGENTA_CONCRETE_POWDER, 8)
            .m_79935164(Items.MAGENTA_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.MAGENTA_DYE)
            .m_79935164(Blocks.ALLIUM)
            .m_44859339("magenta_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.ALLIUM))
            .m_55464935(consumer, "magenta_dye_from_allium");
        C_23676216.m_31130411(Items.MAGENTA_DYE, 4)
            .m_79935164(Items.BLUE_DYE)
            .m_84936714(Items.RED_DYE, 2)
            .m_79935164(Items.WHITE_DYE)
            .m_44859339("magenta_dye")
            .m_88974789("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_88974789("has_rose_red", this.m_04657628(Items.RED_DYE))
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_55464935(consumer, "magenta_dye_from_blue_red_white_dye");
        C_23676216.m_31130411(Items.MAGENTA_DYE, 3)
            .m_79935164(Items.BLUE_DYE)
            .m_79935164(Items.RED_DYE)
            .m_79935164(Items.PINK_DYE)
            .m_44859339("magenta_dye")
            .m_88974789("has_pink_dye", this.m_04657628(Items.PINK_DYE))
            .m_88974789("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_88974789("has_red_dye", this.m_04657628(Items.RED_DYE))
            .m_55464935(consumer, "magenta_dye_from_blue_red_pink");
        C_23676216.m_31130411(Items.MAGENTA_DYE, 2)
            .m_79935164(Blocks.LILAC)
            .m_44859339("magenta_dye")
            .m_88974789("has_double_plant", this.m_04657628(Blocks.LILAC))
            .m_55464935(consumer, "magenta_dye_from_lilac");
        C_23676216.m_31130411(Items.MAGENTA_DYE, 2)
            .m_79935164(Items.PURPLE_DYE)
            .m_79935164(Items.PINK_DYE)
            .m_44859339("magenta_dye")
            .m_88974789("has_pink_dye", this.m_04657628(Items.PINK_DYE))
            .m_88974789("has_purple_dye", this.m_04657628(Items.PURPLE_DYE))
            .m_55464935(consumer, "magenta_dye_from_purple_and_pink");
        C_16925493.m_28651643(Blocks.MAGENTA_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.MAGENTA_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MAGENTA_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.MAGENTA_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MAGENTA_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.MAGENTA_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_magenta_dye", this.m_04657628(Items.MAGENTA_DYE))
            .m_53696885(consumer, "magenta_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.MAGENTA_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.MAGENTA_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.MAGENTA_WOOL)
            .m_79935164(Items.MAGENTA_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.MAGMA)
            .m_43077635('#', Items.MAGMA_CREAM)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_magma_cream", this.m_04657628(Items.MAGMA_CREAM))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.MAGMA_CREAM)
            .m_79935164(Items.BLAZE_POWDER)
            .m_79935164(Items.SLIME_BALL)
            .m_88974789("has_blaze_powder", this.m_04657628(Items.BLAZE_POWDER))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.EMPTY_MAP)
            .m_43077635('#', Items.PAPER)
            .m_43077635('X', Items.COMPASS)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_compass", this.m_04657628(Items.COMPASS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.MELON_BLOCK)
            .m_43077635('M', Items.MELON_SLICE)
            .m_40798787("MMM")
            .m_40798787("MMM")
            .m_40798787("MMM")
            .m_16651950("has_melon", this.m_04657628(Items.MELON_SLICE))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.MELON_SEEDS).m_79935164(Items.MELON_SLICE).m_88974789("has_melon", this.m_04657628(Items.MELON_SLICE)).m_42333484(consumer);
        C_16925493.m_82278975(Items.MINECART)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787("# #")
            .m_40798787("###")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.MOSSY_COBBLESTONE)
            .m_79935164(Blocks.COBBLESTONE)
            .m_79935164(Blocks.VINE)
            .m_88974789("has_vine", this.m_04657628(Blocks.VINE))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.MOSSY_COBBLESTONE_WALL, 6)
            .m_43077635('#', Blocks.MOSSY_COBBLESTONE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.MOSSY_STONE_BRICKS)
            .m_79935164(Blocks.STONE_BRICKS)
            .m_79935164(Blocks.VINE)
            .m_88974789("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.MUSHROOM_STEW)
            .m_79935164(Blocks.BROWN_MUSHROOM)
            .m_79935164(Blocks.RED_MUSHROOM)
            .m_79935164(Items.BOWL)
            .m_88974789("has_mushroom_stew", this.m_04657628(Items.MUSHROOM_STEW))
            .m_88974789("has_bowl", this.m_04657628(Items.BOWL))
            .m_88974789("has_brown_mushroom", this.m_04657628(Blocks.BROWN_MUSHROOM))
            .m_88974789("has_red_mushroom", this.m_04657628(Blocks.RED_MUSHROOM))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.NETHER_BRICKS)
            .m_43077635('N', Items.NETHER_BRICK)
            .m_40798787("NN")
            .m_40798787("NN")
            .m_16651950("has_netherbrick", this.m_04657628(Items.NETHER_BRICK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.NETHER_BRICK_FENCE, 6)
            .m_43077635('#', Blocks.NETHER_BRICKS)
            .m_43077635('-', Items.NETHER_BRICK)
            .m_40798787("#-#")
            .m_40798787("#-#")
            .m_16651950("has_nether_brick", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.NETHER_BRICK_SLAB, 6)
            .m_43077635('#', Blocks.NETHER_BRICKS)
            .m_40798787("###")
            .m_16651950("has_nether_brick", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.NETHER_BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.NETHER_BRICKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_nether_brick", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.NETHER_WART_BLOCK)
            .m_43077635('#', Items.NETHER_WART)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_nether_wart", this.m_04657628(Items.NETHER_WART))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.NOTE_BLOCK)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('X', Items.REDSTONE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_redstone", this.m_04657628(Items.REDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.OAK_WOOD, 3)
            .m_43077635('#', Blocks.OAK_LOG)
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("bark")
            .m_16651950("has_log", this.m_04657628(Blocks.OAK_LOG))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.OAK_BUTTON)
            .m_79935164(Blocks.OAK_PLANKS)
            .m_44859339("wooden_button")
            .m_88974789("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_42333484(consumer);
        C_23676216.m_31130411(Blocks.OAK_PLANKS, 4)
            .m_43504281(ItemTags.OAK_LOGS)
            .m_44859339("planks")
            .m_88974789("has_log", this.m_53363402(ItemTags.OAK_LOGS))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.OAK_PRESSURE_PLATE)
            .m_43077635('#', Blocks.OAK_PLANKS)
            .m_40798787("##")
            .m_62035420("wooden_pressure_plate")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.OAK_SLAB, 6)
            .m_43077635('#', Blocks.OAK_PLANKS)
            .m_40798787("###")
            .m_62035420("wooden_slab")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.OAK_STAIRS, 4)
            .m_43077635('#', Blocks.OAK_PLANKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_62035420("wooden_stairs")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.OAK_TRAPDOOR, 2)
            .m_43077635('#', Blocks.OAK_PLANKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("wooden_trapdoor")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.OBSERVER)
            .m_43077635('Q', Items.QUARTZ)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787("###")
            .m_40798787("RRQ")
            .m_40798787("###")
            .m_16651950("has_quartz", this.m_04657628(Items.QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.ORANGE_BANNER)
            .m_43077635('#', Blocks.ORANGE_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_orange_wool", this.m_04657628(Blocks.ORANGE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.ORANGE_BED)
            .m_43077635('#', Blocks.ORANGE_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_orange_wool", this.m_04657628(Blocks.ORANGE_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.ORANGE_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.ORANGE_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "orange_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.ORANGE_CARPET, 3)
            .m_43077635('#', Blocks.ORANGE_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_orange_wool", this.m_04657628(Blocks.ORANGE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ORANGE_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.ORANGE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_oramge_dye", this.m_04657628(Items.ORANGE_DYE))
            .m_53696885(consumer, "orange_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.ORANGE_CONCRETE_POWDER, 8)
            .m_79935164(Items.ORANGE_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.ORANGE_DYE)
            .m_79935164(Blocks.ORANGE_TULIP)
            .m_44859339("orange_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.ORANGE_TULIP))
            .m_55464935(consumer, "orange_dye_from_orange_tulip");
        C_23676216.m_31130411(Items.ORANGE_DYE, 2)
            .m_79935164(Items.RED_DYE)
            .m_79935164(Items.YELLOW_DYE)
            .m_44859339("orange_dye")
            .m_88974789("has_red_dye", this.m_04657628(Items.RED_DYE))
            .m_88974789("has_yellow_dye", this.m_04657628(Items.YELLOW_DYE))
            .m_55464935(consumer, "orange_dye_from_red_yellow");
        C_16925493.m_28651643(Blocks.ORANGE_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.ORANGE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ORANGE_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.ORANGE_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ORANGE_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.ORANGE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_orange_dye", this.m_04657628(Items.ORANGE_DYE))
            .m_53696885(consumer, "orange_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.ORANGE_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.ORANGE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.ORANGE_WOOL)
            .m_79935164(Items.ORANGE_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.PAINTING)
            .m_43077635('#', Items.STICK)
            .m_56144271('X', Ingredient.of(ItemTags.WOOL))
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_wool", this.m_53363402(ItemTags.WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.PAPER, 3)
            .m_43077635('#', Blocks.REEDS)
            .m_40798787("###")
            .m_16651950("has_reeds", this.m_04657628(Blocks.REEDS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.QUARTZ_PILLAR, 2)
            .m_43077635('#', Blocks.QUARTZ_BLOCK)
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_chiseled_quartz_block", this.m_04657628(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_16651950("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_16651950("has_quartz_pillar", this.m_04657628(Blocks.QUARTZ_PILLAR))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.PACKED_ICE)
            .m_84936714(Blocks.ICE, 9)
            .m_88974789("has_at_least_9_ice", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Blocks.ICE))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.PINK_BANNER)
            .m_43077635('#', Blocks.PINK_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_pink_wool", this.m_04657628(Blocks.PINK_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.PINK_BED)
            .m_43077635('#', Blocks.PINK_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_pink_wool", this.m_04657628(Blocks.PINK_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.PINK_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.PINK_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "pink_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.PINK_CARPET, 3)
            .m_43077635('#', Blocks.PINK_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_pink_wool", this.m_04657628(Blocks.PINK_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PINK_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.PINK_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_pink_dye", this.m_04657628(Items.PINK_DYE))
            .m_53696885(consumer, "pink_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.PINK_CONCRETE_POWDER, 8)
            .m_79935164(Items.PINK_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.PINK_DYE, 2)
            .m_79935164(Blocks.PEONY)
            .m_44859339("pink_dye")
            .m_88974789("has_double_plant", this.m_04657628(Blocks.PEONY))
            .m_55464935(consumer, "pink_dye_from_peony");
        C_23676216.m_70851175(Items.PINK_DYE)
            .m_79935164(Blocks.PINK_TULIP)
            .m_44859339("pink_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.PINK_TULIP))
            .m_55464935(consumer, "pink_dye_from_pink_tulip");
        C_23676216.m_31130411(Items.PINK_DYE, 2)
            .m_79935164(Items.RED_DYE)
            .m_79935164(Items.WHITE_DYE)
            .m_44859339("pink_dye")
            .m_88974789("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_88974789("has_red_dye", this.m_04657628(Items.RED_DYE))
            .m_55464935(consumer, "pink_dye_from_red_white_dye");
        C_16925493.m_28651643(Blocks.PINK_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.PINK_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PINK_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.PINK_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PINK_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.PINK_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_pink_dye", this.m_04657628(Items.PINK_DYE))
            .m_53696885(consumer, "pink_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.PINK_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.PINK_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.PINK_WOOL)
            .m_79935164(Items.PINK_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.PISTON)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_13762063('T', ItemTags.PLANKS)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("TTT")
            .m_40798787("#X#")
            .m_40798787("#R#")
            .m_16651950("has_redstone", this.m_04657628(Items.REDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_GRANITE, 4)
            .m_43077635('S', Blocks.GRANITE)
            .m_40798787("SS")
            .m_40798787("SS")
            .m_16651950("has_stone", this.m_04657628(Blocks.GRANITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_DIORITE, 4)
            .m_43077635('S', Blocks.DIORITE)
            .m_40798787("SS")
            .m_40798787("SS")
            .m_16651950("has_stone", this.m_04657628(Blocks.DIORITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_ANDESITE, 4)
            .m_43077635('S', Blocks.ANDESITE)
            .m_40798787("SS")
            .m_40798787("SS")
            .m_16651950("has_stone", this.m_04657628(Blocks.ANDESITE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.PRISMARINE)
            .m_43077635('S', Items.PRISMARINE_SHARD)
            .m_40798787("SS")
            .m_40798787("SS")
            .m_16651950("has_prismarine_shard", this.m_04657628(Items.PRISMARINE_SHARD))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.PRISMARINE_BRICKS)
            .m_43077635('S', Items.PRISMARINE_SHARD)
            .m_40798787("SSS")
            .m_40798787("SSS")
            .m_40798787("SSS")
            .m_16651950("has_prismarine_shard", this.m_04657628(Items.PRISMARINE_SHARD))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PRISMARINE_SLAB, 6)
            .m_43077635('#', Blocks.PRISMARINE)
            .m_40798787("###")
            .m_16651950("has_prismarine", this.m_04657628(Blocks.PRISMARINE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PRISMARINE_BRICK_SLAB, 6)
            .m_43077635('#', Blocks.PRISMARINE_BRICKS)
            .m_40798787("###")
            .m_16651950("has_prismarine_bricks", this.m_04657628(Blocks.PRISMARINE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DARK_PRISMARINE_SLAB, 6)
            .m_43077635('#', Blocks.DARK_PRISMARINE)
            .m_40798787("###")
            .m_16651950("has_dark_prismarine", this.m_04657628(Blocks.DARK_PRISMARINE))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.PUMPKIN_PIE)
            .m_79935164(Blocks.PUMPKIN)
            .m_79935164(Items.SUGAR)
            .m_79935164(Items.EGG)
            .m_88974789("has_carved_pumpkin", this.m_04657628(Blocks.CARVED_PUMPKIN))
            .m_88974789("has_pumpkin", this.m_04657628(Blocks.PUMPKIN))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.PUMPKIN_SEEDS, 4)
            .m_79935164(Blocks.PUMPKIN)
            .m_88974789("has_pumpkin", this.m_04657628(Blocks.PUMPKIN))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.PURPLE_BANNER)
            .m_43077635('#', Blocks.PURPLE_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_purple_wool", this.m_04657628(Blocks.PURPLE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.PURPLE_BED)
            .m_43077635('#', Blocks.PURPLE_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_purple_wool", this.m_04657628(Blocks.PURPLE_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.PURPLE_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.PURPLE_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "purple_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.PURPLE_CARPET, 3)
            .m_43077635('#', Blocks.PURPLE_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_purple_wool", this.m_04657628(Blocks.PURPLE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PURPLE_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.PURPLE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_purple_dye", this.m_04657628(Items.PURPLE_DYE))
            .m_53696885(consumer, "purple_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.PURPLE_CONCRETE_POWDER, 8)
            .m_79935164(Items.PURPLE_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.PURPLE_DYE, 2)
            .m_79935164(Items.BLUE_DYE)
            .m_79935164(Items.RED_DYE)
            .m_88974789("has_blue_dye", this.m_04657628(Items.BLUE_DYE))
            .m_88974789("has_red_dye", this.m_04657628(Items.RED_DYE))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.SHULKER_BOX)
            .m_43077635('#', Blocks.CHEST)
            .m_43077635('-', Items.SHULKER_SHELL)
            .m_40798787("-")
            .m_40798787("#")
            .m_40798787("-")
            .m_16651950("has_shulker_shell", this.m_04657628(Items.SHULKER_SHELL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PURPLE_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.PURPLE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PURPLE_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.PURPLE_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PURPLE_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.PURPLE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_purple_dye", this.m_04657628(Items.PURPLE_DYE))
            .m_53696885(consumer, "purple_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.PURPLE_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.PURPLE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.PURPLE_WOOL)
            .m_79935164(Items.PURPLE_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.PURPUR_BLOCK, 4)
            .m_43077635('F', Items.CHORUS_FRUIT_POPPED)
            .m_40798787("FF")
            .m_40798787("FF")
            .m_16651950("has_chorus_fruit_popped", this.m_04657628(Items.CHORUS_FRUIT_POPPED))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.PURPUR_PILLAR)
            .m_43077635('#', Blocks.PURPUR_SLAB)
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_purpur_block", this.m_04657628(Blocks.PURPUR_BLOCK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PURPUR_SLAB, 6)
            .m_56144271('#', Ingredient.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR))
            .m_40798787("###")
            .m_16651950("has_purpur_block", this.m_04657628(Blocks.PURPUR_BLOCK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PURPUR_STAIRS, 4)
            .m_56144271('#', Ingredient.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR))
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_purpur_block", this.m_04657628(Blocks.PURPUR_BLOCK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.QUARTZ_BLOCK)
            .m_43077635('#', Items.QUARTZ)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_quartz", this.m_04657628(Items.QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.QUARTZ_SLAB, 6)
            .m_56144271('#', Ingredient.of(Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR))
            .m_40798787("###")
            .m_16651950("has_chiseled_quartz_block", this.m_04657628(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_16651950("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_16651950("has_quartz_pillar", this.m_04657628(Blocks.QUARTZ_PILLAR))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.QUARTZ_STAIRS, 4)
            .m_56144271('#', Ingredient.of(Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR))
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_chiseled_quartz_block", this.m_04657628(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_16651950("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_16651950("has_quartz_pillar", this.m_04657628(Blocks.QUARTZ_PILLAR))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.RABBIT_STEW)
            .m_79935164(Items.BAKED_POTATO)
            .m_79935164(Items.COOKED_RABBIT)
            .m_79935164(Items.BOWL)
            .m_79935164(Items.CARROT)
            .m_79935164(Blocks.BROWN_MUSHROOM)
            .m_44859339("rabbit_stew")
            .m_88974789("has_cooked_rabbit", this.m_04657628(Items.COOKED_RABBIT))
            .m_55464935(consumer, "rabbit_stew_from_brown_mushroom");
        C_23676216.m_70851175(Items.RABBIT_STEW)
            .m_79935164(Items.BAKED_POTATO)
            .m_79935164(Items.COOKED_RABBIT)
            .m_79935164(Items.BOWL)
            .m_79935164(Items.CARROT)
            .m_79935164(Blocks.RED_MUSHROOM)
            .m_44859339("rabbit_stew")
            .m_88974789("has_cooked_rabbit", this.m_04657628(Items.COOKED_RABBIT))
            .m_55464935(consumer, "rabbit_stew_from_red_mushroom");
        C_16925493.m_28651643(Blocks.RAIL, 16)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.IRON_INGOT)
            .m_40798787("X X")
            .m_40798787("X#X")
            .m_40798787("X X")
            .m_16651950("has_minecart", this.m_04657628(Items.MINECART))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.REDSTONE, 9)
            .m_79935164(Blocks.REDSTONE_BLOCK)
            .m_88974789("has_redstone_block", this.m_04657628(Blocks.REDSTONE_BLOCK))
            .m_88974789("has_at_least_9_redstone", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.REDSTONE))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.REDSTONE_BLOCK)
            .m_43077635('#', Items.REDSTONE)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_redstone", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.REDSTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.REDSTONE_LAMP)
            .m_43077635('R', Items.REDSTONE)
            .m_43077635('G', Blocks.GLOWSTONE)
            .m_40798787(" R ")
            .m_40798787("RGR")
            .m_40798787(" R ")
            .m_16651950("has_glowstone", this.m_04657628(Blocks.GLOWSTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.REDSTONE_TORCH)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Items.REDSTONE)
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_redstone", this.m_04657628(Items.REDSTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.RED_BANNER)
            .m_43077635('#', Blocks.RED_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_red_wool", this.m_04657628(Blocks.RED_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.RED_BED)
            .m_43077635('#', Blocks.RED_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_red_wool", this.m_04657628(Blocks.RED_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.RED_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.RED_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "red_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.RED_CARPET, 3)
            .m_43077635('#', Blocks.RED_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_red_wool", this.m_04657628(Blocks.RED_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.RED_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_red_dye", this.m_04657628(Items.RED_DYE))
            .m_53696885(consumer, "red_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.RED_CONCRETE_POWDER, 8)
            .m_79935164(Items.RED_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.RED_DYE)
            .m_79935164(Items.BEETROOT)
            .m_44859339("red_dye")
            .m_88974789("has_beetroot", this.m_04657628(Items.BEETROOT))
            .m_55464935(consumer, "red_dye_from_beetroot");
        C_23676216.m_70851175(Items.RED_DYE)
            .m_79935164(Blocks.POPPY)
            .m_44859339("red_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.POPPY))
            .m_55464935(consumer, "red_dye_from_poppy");
        C_23676216.m_31130411(Items.RED_DYE, 2)
            .m_79935164(Blocks.ROSE_BUSH)
            .m_44859339("red_dye")
            .m_88974789("has_double_plant", this.m_04657628(Blocks.ROSE_BUSH))
            .m_55464935(consumer, "red_dye_from_rose_bush");
        C_23676216.m_70851175(Items.RED_DYE)
            .m_79935164(Blocks.RED_TULIP)
            .m_44859339("red_dye")
            .m_88974789("has_red_flower", this.m_04657628(Blocks.RED_TULIP))
            .m_55464935(consumer, "red_dye_from_tulip");
        C_16925493.m_82278975(Blocks.RED_NETHER_BRICK)
            .m_43077635('W', Items.NETHER_WART)
            .m_43077635('N', Items.NETHER_BRICK)
            .m_40798787("NW")
            .m_40798787("WN")
            .m_16651950("has_nether_wart", this.m_04657628(Items.NETHER_WART))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.RED_SANDSTONE)
            .m_43077635('#', Blocks.RED_SAND)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_sand", this.m_04657628(Blocks.RED_SAND))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_SANDSTONE_SLAB, 6)
            .m_56144271('#', Ingredient.of(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE))
            .m_40798787("###")
            .m_16651950("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_16651950("has_chiseled_red_sandstone", this.m_04657628(Blocks.CHISELED_RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.CUT_RED_SANDSTONE_SLAB, 6)
            .m_43077635('#', Blocks.CUT_RED_SANDSTONE)
            .m_40798787("###")
            .m_16651950("has_cut_red_sandstone", this.m_04657628(Blocks.CUT_RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_SANDSTONE_STAIRS, 4)
            .m_56144271('#', Ingredient.of(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE))
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_16651950("has_chiseled_red_sandstone", this.m_04657628(Blocks.CHISELED_RED_SANDSTONE))
            .m_16651950("has_cut_red_sandstone", this.m_04657628(Blocks.CUT_RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.RED_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.RED_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.RED_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_red_dye", this.m_04657628(Items.RED_DYE))
            .m_53696885(consumer, "red_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.RED_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.RED_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.RED_WOOL)
            .m_79935164(Items.RED_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.REPEATER)
            .m_43077635('#', Blocks.REDSTONE_TORCH)
            .m_43077635('X', Items.REDSTONE)
            .m_43077635('I', Blocks.STONE)
            .m_40798787("#X#")
            .m_40798787("III")
            .m_16651950("has_redstone_torch", this.m_04657628(Blocks.REDSTONE_TORCH))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SANDSTONE)
            .m_43077635('#', Blocks.SAND)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_sand", this.m_04657628(Blocks.SAND))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SANDSTONE_SLAB, 6)
            .m_56144271('#', Ingredient.of(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE))
            .m_40798787("###")
            .m_16651950("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_16651950("has_chiseled_sandstone", this.m_04657628(Blocks.CHISELED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.CUT_SANDSTONE_SLAB, 6)
            .m_43077635('#', Blocks.CUT_SANDSTONE)
            .m_40798787("###")
            .m_16651950("has_cut_sandstone", this.m_04657628(Blocks.CUT_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SANDSTONE_STAIRS, 4)
            .m_56144271('#', Ingredient.of(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE))
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_16651950("has_chiseled_sandstone", this.m_04657628(Blocks.CHISELED_SANDSTONE))
            .m_16651950("has_cut_sandstone", this.m_04657628(Blocks.CUT_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SEA_LANTERN)
            .m_43077635('S', Items.PRISMARINE_SHARD)
            .m_43077635('C', Items.PRISMARINE_CRYSTALS)
            .m_40798787("SCS")
            .m_40798787("CCC")
            .m_40798787("SCS")
            .m_16651950("has_prismarine_crystals", this.m_04657628(Items.PRISMARINE_CRYSTALS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.SHEARS)
            .m_43077635('#', Items.IRON_INGOT)
            .m_40798787(" #")
            .m_40798787("# ")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.SHIELD)
            .m_13762063('W', ItemTags.PLANKS)
            .m_43077635('o', Items.IRON_INGOT)
            .m_40798787("WoW")
            .m_40798787("WWW")
            .m_40798787(" W ")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.OAK_SIGN, 3)
            .m_43077635('#', Items.OAK_PLANKS)
            .m_43077635('X', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" X ")
            .m_16651950("has_oak_planks", this.m_04657628(Items.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.SPRUCE_SIGN, 3)
            .m_43077635('#', Items.SPRUCE_PLANKS)
            .m_43077635('X', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" X ")
            .m_16651950("has_spruce_planks", this.m_04657628(Items.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.BIRCH_SIGN, 3)
            .m_43077635('#', Items.BIRCH_PLANKS)
            .m_43077635('X', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" X ")
            .m_16651950("has_birch_planks", this.m_04657628(Items.BIRCH_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.ACACIA_SIGN, 3)
            .m_43077635('#', Items.ACACIA_PLANKS)
            .m_43077635('X', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" X ")
            .m_16651950("has_acacia_planks", this.m_04657628(Items.ACACIA_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.JUNGLE_SIGN, 3)
            .m_43077635('#', Items.JUNGLE_PLANKS)
            .m_43077635('X', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" X ")
            .m_16651950("has_jungle_planks", this.m_04657628(Items.JUNGLE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.DARK_OAK_SIGN, 3)
            .m_43077635('#', Items.DARK_OAK_PLANKS)
            .m_43077635('X', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" X ")
            .m_16651950("has_dark_oak_planks", this.m_04657628(Items.DARK_OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SLIME)
            .m_43077635('#', Items.SLIME_BALL)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_at_least_9_slime_ball", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.SLIME_BALL))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.SLIME_BALL, 9)
            .m_79935164(Blocks.SLIME)
            .m_88974789("has_at_least_9_slime_ball", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.SLIME_BALL))
            .m_88974789("has_slime", this.m_04657628(Blocks.SLIME))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.CUT_RED_SANDSTONE, 4)
            .m_43077635('#', Blocks.RED_SANDSTONE)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.CUT_SANDSTONE, 4)
            .m_43077635('#', Blocks.SANDSTONE)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SNOW)
            .m_43077635('#', Items.SNOWBALL)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_snowball", this.m_04657628(Items.SNOWBALL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SNOW_LAYER, 6)
            .m_43077635('#', Blocks.SNOW)
            .m_40798787("###")
            .m_16651950("has_snowball", this.m_04657628(Items.SNOWBALL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.SPECKLED_MELON)
            .m_43077635('#', Items.GOLD_NUGGET)
            .m_43077635('X', Items.MELON_SLICE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_melon", this.m_04657628(Items.MELON_SLICE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.SPECTRAL_ARROW, 2)
            .m_43077635('#', Items.GLOWSTONE_DUST)
            .m_43077635('X', Items.ARROW)
            .m_40798787(" # ")
            .m_40798787("#X#")
            .m_40798787(" # ")
            .m_16651950("has_glowstone_dust", this.m_04657628(Items.GLOWSTONE_DUST))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SPRUCE_WOOD, 3)
            .m_43077635('#', Blocks.SPRUCE_LOG)
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("bark")
            .m_16651950("has_log", this.m_04657628(Blocks.SPRUCE_LOG))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.SPRUCE_BOAT)
            .m_43077635('#', Blocks.SPRUCE_PLANKS)
            .m_40798787("# #")
            .m_40798787("###")
            .m_62035420("boat")
            .m_16651950("in_water", this.m_22877789(Blocks.WATER))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.SPRUCE_BUTTON)
            .m_79935164(Blocks.SPRUCE_PLANKS)
            .m_44859339("wooden_button")
            .m_88974789("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.SPRUCE_DOOR, 3)
            .m_43077635('#', Blocks.SPRUCE_PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("wooden_door")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SPRUCE_FENCE, 3)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.SPRUCE_PLANKS)
            .m_40798787("W#W")
            .m_40798787("W#W")
            .m_62035420("wooden_fence")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SPRUCE_FENCE_GATE)
            .m_43077635('#', Items.STICK)
            .m_43077635('W', Blocks.SPRUCE_PLANKS)
            .m_40798787("#W#")
            .m_40798787("#W#")
            .m_62035420("wooden_fence_gate")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.SPRUCE_PLANKS, 4)
            .m_43504281(ItemTags.SPRUCE_LOGS)
            .m_44859339("planks")
            .m_88974789("has_log", this.m_53363402(ItemTags.SPRUCE_LOGS))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.SPRUCE_PRESSURE_PLATE)
            .m_43077635('#', Blocks.SPRUCE_PLANKS)
            .m_40798787("##")
            .m_62035420("wooden_pressure_plate")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SPRUCE_SLAB, 6)
            .m_43077635('#', Blocks.SPRUCE_PLANKS)
            .m_40798787("###")
            .m_62035420("wooden_slab")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SPRUCE_STAIRS, 4)
            .m_43077635('#', Blocks.SPRUCE_PLANKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_62035420("wooden_stairs")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SPRUCE_TRAPDOOR, 2)
            .m_43077635('#', Blocks.SPRUCE_PLANKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("wooden_trapdoor")
            .m_16651950("has_planks", this.m_04657628(Blocks.SPRUCE_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.STICK, 4)
            .m_13762063('#', ItemTags.PLANKS)
            .m_40798787("#")
            .m_40798787("#")
            .m_62035420("sticks")
            .m_16651950("has_planks", this.m_53363402(ItemTags.PLANKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Items.STICK, 1)
            .m_43077635('#', Blocks.BAMBOO)
            .m_40798787("#")
            .m_40798787("#")
            .m_62035420("sticks")
            .m_16651950("has_bamboo", this.m_04657628(Blocks.BAMBOO))
            .m_53696885(consumer, "stick_from_bamboo_item");
        C_16925493.m_82278975(Blocks.STICKY_PISTON)
            .m_43077635('P', Blocks.PISTON)
            .m_43077635('S', Items.SLIME_BALL)
            .m_40798787("S")
            .m_40798787("P")
            .m_16651950("has_slime_ball", this.m_04657628(Items.SLIME_BALL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.STONE_BRICKS, 4)
            .m_43077635('#', Blocks.STONE)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_stone", this.m_04657628(Blocks.STONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.STONE_AXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Blocks.COBBLESTONE)
            .m_40798787("XX")
            .m_40798787("X#")
            .m_40798787(" #")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.STONE_BRICK_SLAB, 6)
            .m_43077635('#', Blocks.STONE_BRICKS)
            .m_40798787("###")
            .m_16651950("has_stone_bricks", this.m_53363402(ItemTags.STONE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.STONE_BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.STONE_BRICKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_stone_bricks", this.m_53363402(ItemTags.STONE_BRICKS))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.STONE_BUTTON).m_79935164(Blocks.STONE).m_88974789("has_stone", this.m_04657628(Blocks.STONE)).m_42333484(consumer);
        C_16925493.m_82278975(Items.STONE_HOE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Blocks.COBBLESTONE)
            .m_40798787("XX")
            .m_40798787(" #")
            .m_40798787(" #")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.STONE_PICKAXE)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Blocks.COBBLESTONE)
            .m_40798787("XXX")
            .m_40798787(" # ")
            .m_40798787(" # ")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.STONE_PRESSURE_PLATE)
            .m_43077635('#', Blocks.STONE)
            .m_40798787("##")
            .m_16651950("has_stone", this.m_04657628(Blocks.STONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.STONE_SHOVEL)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Blocks.COBBLESTONE)
            .m_40798787("X")
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.STONE_SLAB, 6)
            .m_43077635('#', Blocks.STONE)
            .m_40798787("###")
            .m_16651950("has_stone", this.m_04657628(Blocks.STONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_STONE_SLAB, 6)
            .m_43077635('#', Blocks.SMOOTH_STONE)
            .m_40798787("###")
            .m_16651950("has_smooth_stone", this.m_04657628(Blocks.SMOOTH_STONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.COBBLESTONE_STAIRS, 4)
            .m_43077635('#', Blocks.COBBLESTONE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.STONE_SWORD)
            .m_43077635('#', Items.STICK)
            .m_43077635('X', Blocks.COBBLESTONE)
            .m_40798787("X")
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.WHITE_WOOL)
            .m_43077635('#', Items.STRING)
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_53696885(consumer, "white_wool_from_string");
        C_23676216.m_70851175(Items.SUGAR).m_79935164(Blocks.REEDS).m_88974789("has_reeds", this.m_04657628(Blocks.REEDS)).m_42333484(consumer);
        C_16925493.m_82278975(Blocks.TNT)
            .m_56144271('#', Ingredient.of(Blocks.SAND, Blocks.RED_SAND))
            .m_43077635('X', Items.GUNPOWDER)
            .m_40798787("X#X")
            .m_40798787("#X#")
            .m_40798787("X#X")
            .m_16651950("has_gunpowder", this.m_04657628(Items.GUNPOWDER))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.TNT_MINECART)
            .m_43077635('A', Blocks.TNT)
            .m_43077635('B', Items.MINECART)
            .m_40798787("A")
            .m_40798787("B")
            .m_16651950("has_minecart", this.m_04657628(Items.MINECART))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.TORCH, 4)
            .m_43077635('#', Items.STICK)
            .m_56144271('X', Ingredient.of(Items.COAL, Items.CHARCOAL))
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_stone_pickaxe", this.m_04657628(Items.STONE_PICKAXE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.LANTERN)
            .m_43077635('#', Items.TORCH)
            .m_43077635('X', Items.IRON_NUGGET)
            .m_40798787("XXX")
            .m_40798787("X#X")
            .m_40798787("XXX")
            .m_16651950("has_iron_nugget", this.m_04657628(Items.IRON_NUGGET))
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.TRAPPED_CHEST)
            .m_79935164(Blocks.CHEST)
            .m_79935164(Blocks.TRIPWIRE_HOOK)
            .m_88974789("has_tripwire_hook", this.m_04657628(Blocks.TRIPWIRE_HOOK))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.TRIPWIRE_HOOK, 2)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('S', Items.STICK)
            .m_43077635('I', Items.IRON_INGOT)
            .m_40798787("I")
            .m_40798787("S")
            .m_40798787("#")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.TURTLE_HELMET)
            .m_43077635('X', Items.SCUTE)
            .m_40798787("XXX")
            .m_40798787("X X")
            .m_16651950("has_scute", this.m_04657628(Items.SCUTE))
            .m_41812560(consumer);
        C_23676216.m_31130411(Items.WHEAT, 9)
            .m_79935164(Blocks.HAY)
            .m_88974789("has_at_least_9_wheat", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.WHEAT))
            .m_88974789("has_hay_block", this.m_04657628(Blocks.HAY))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.WHITE_BANNER)
            .m_43077635('#', Blocks.WHITE_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.WHITE_BED)
            .m_43077635('#', Blocks.WHITE_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.WHITE_CARPET, 3)
            .m_43077635('#', Blocks.WHITE_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_41812560(consumer);
        C_23676216.m_31130411(Blocks.WHITE_CONCRETE_POWDER, 8)
            .m_79935164(Items.WHITE_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.WHITE_DYE)
            .m_79935164(Items.BONE_MEAL)
            .m_44859339("white_dye")
            .m_88974789("has_bone_meal", this.m_04657628(Items.BONE_MEAL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.WHITE_DYE)
            .m_79935164(Blocks.LILY_OF_THE_VALLEY)
            .m_44859339("white_dye")
            .m_88974789("has_white_flower", this.m_04657628(Blocks.LILY_OF_THE_VALLEY))
            .m_55464935(consumer, "white_dye_from_lily_of_the_valley");
        C_16925493.m_28651643(Blocks.WHITE_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.WHITE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.WHITE_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.WHITE_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.WHITE_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.WHITE_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_white_dye", this.m_04657628(Items.WHITE_DYE))
            .m_53696885(consumer, "white_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.WHITE_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.WHITE_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.WOODEN_AXE)
            .m_43077635('#', Items.STICK)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("XX")
            .m_40798787("X#")
            .m_40798787(" #")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.WOODEN_DOOR, 3)
            .m_43077635('#', Blocks.OAK_PLANKS)
            .m_40798787("##")
            .m_40798787("##")
            .m_40798787("##")
            .m_62035420("wooden_door")
            .m_16651950("has_planks", this.m_04657628(Blocks.OAK_PLANKS))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.WOODEN_HOE)
            .m_43077635('#', Items.STICK)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("XX")
            .m_40798787(" #")
            .m_40798787(" #")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.WOODEN_PICKAXE)
            .m_43077635('#', Items.STICK)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("XXX")
            .m_40798787(" # ")
            .m_40798787(" # ")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.WOODEN_SHOVEL)
            .m_43077635('#', Items.STICK)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("X")
            .m_40798787("#")
            .m_40798787("#")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.WOODEN_SWORD)
            .m_43077635('#', Items.STICK)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("X")
            .m_40798787("X")
            .m_40798787("#")
            .m_16651950("has_stick", this.m_04657628(Items.STICK))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.WRITABLE_BOOK)
            .m_79935164(Items.BOOK)
            .m_79935164(Items.INK_SAC)
            .m_79935164(Items.FEATHER)
            .m_88974789("has_book", this.m_04657628(Items.BOOK))
            .m_42333484(consumer);
        C_16925493.m_82278975(Items.YELLOW_BANNER)
            .m_43077635('#', Blocks.YELLOW_WOOL)
            .m_43077635('|', Items.STICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_40798787(" | ")
            .m_62035420("banner")
            .m_16651950("has_yellow_wool", this.m_04657628(Blocks.YELLOW_WOOL))
            .m_41812560(consumer);
        C_16925493.m_82278975(Items.YELLOW_BED)
            .m_43077635('#', Blocks.YELLOW_WOOL)
            .m_13762063('X', ItemTags.PLANKS)
            .m_40798787("###")
            .m_40798787("XXX")
            .m_62035420("bed")
            .m_16651950("has_yellow_wool", this.m_04657628(Blocks.YELLOW_WOOL))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.YELLOW_BED)
            .m_79935164(Items.WHITE_BED)
            .m_79935164(Items.YELLOW_DYE)
            .m_44859339("dyed_bed")
            .m_88974789("has_bed", this.m_04657628(Items.WHITE_BED))
            .m_55464935(consumer, "yellow_bed_from_white_bed");
        C_16925493.m_28651643(Blocks.YELLOW_CARPET, 3)
            .m_43077635('#', Blocks.YELLOW_WOOL)
            .m_40798787("##")
            .m_62035420("carpet")
            .m_16651950("has_yellow_wool", this.m_04657628(Blocks.YELLOW_WOOL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.YELLOW_CARPET, 8)
            .m_43077635('#', Blocks.WHITE_CARPET)
            .m_43077635('$', Items.YELLOW_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("carpet")
            .m_16651950("has_white_carpet", this.m_04657628(Blocks.WHITE_CARPET))
            .m_16651950("has_yellow_dye", this.m_04657628(Items.YELLOW_DYE))
            .m_53696885(consumer, "yellow_carpet_from_white_carpet");
        C_23676216.m_31130411(Blocks.YELLOW_CONCRETE_POWDER, 8)
            .m_79935164(Items.YELLOW_DYE)
            .m_84936714(Blocks.SAND, 4)
            .m_84936714(Blocks.GRAVEL, 4)
            .m_44859339("concrete_powder")
            .m_88974789("has_sand", this.m_04657628(Blocks.SAND))
            .m_88974789("has_gravel", this.m_04657628(Blocks.GRAVEL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.YELLOW_DYE)
            .m_79935164(Blocks.DANDELION)
            .m_44859339("yellow_dye")
            .m_88974789("has_yellow_flower", this.m_04657628(Blocks.DANDELION))
            .m_55464935(consumer, "yellow_dye_from_dandelion");
        C_23676216.m_31130411(Items.YELLOW_DYE, 2)
            .m_79935164(Blocks.SUNFLOWER)
            .m_44859339("yellow_dye")
            .m_88974789("has_double_plant", this.m_04657628(Blocks.SUNFLOWER))
            .m_55464935(consumer, "yellow_dye_from_sunflower");
        C_16925493.m_28651643(Blocks.YELLOW_STAINED_GLASS, 8)
            .m_43077635('#', Blocks.GLASS)
            .m_43077635('X', Items.YELLOW_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_glass")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.YELLOW_STAINED_GLASS_PANE, 16)
            .m_43077635('#', Blocks.YELLOW_STAINED_GLASS)
            .m_40798787("###")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass", this.m_04657628(Blocks.GLASS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.YELLOW_STAINED_GLASS_PANE, 8)
            .m_43077635('#', Blocks.GLASS_PANE)
            .m_43077635('$', Items.YELLOW_DYE)
            .m_40798787("###")
            .m_40798787("#$#")
            .m_40798787("###")
            .m_62035420("stained_glass_pane")
            .m_16651950("has_glass_pane", this.m_04657628(Blocks.GLASS_PANE))
            .m_16651950("has_yellow_dye", this.m_04657628(Items.YELLOW_DYE))
            .m_53696885(consumer, "yellow_stained_glass_pane_from_glass_pane");
        C_16925493.m_28651643(Blocks.YELLOW_TERRACOTTA, 8)
            .m_43077635('#', Blocks.HARDENED_CLAY)
            .m_43077635('X', Items.YELLOW_DYE)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_62035420("stained_terracotta")
            .m_16651950("has_terracotta", this.m_04657628(Blocks.HARDENED_CLAY))
            .m_41812560(consumer);
        C_23676216.m_70851175(Blocks.YELLOW_WOOL)
            .m_79935164(Items.YELLOW_DYE)
            .m_79935164(Blocks.WHITE_WOOL)
            .m_44859339("wool")
            .m_88974789("has_white_wool", this.m_04657628(Blocks.WHITE_WOOL))
            .m_42333484(consumer);
        C_23676216.m_31130411(Items.DRIED_KELP, 9)
            .m_79935164(Blocks.DRIED_KELP_BLOCK)
            .m_88974789("has_at_least_9_dried_kelp", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.DRIED_KELP))
            .m_88974789("has_dried_kelp_block", this.m_04657628(Blocks.DRIED_KELP_BLOCK))
            .m_42333484(consumer);
        C_23676216.m_70851175(Blocks.DRIED_KELP_BLOCK)
            .m_84936714(Items.DRIED_KELP, 9)
            .m_88974789("has_at_least_9_dried_kelp", this.m_87855158(NumberPredicate.Ints.ofAtLeast(9), Items.DRIED_KELP))
            .m_88974789("has_dried_kelp_block", this.m_04657628(Blocks.DRIED_KELP_BLOCK))
            .m_42333484(consumer);
        C_16925493.m_82278975(Blocks.CONDUIT)
            .m_43077635('#', Items.NAUTILUS_SHELL)
            .m_43077635('X', Items.HEART_OF_THE_SEA)
            .m_40798787("###")
            .m_40798787("#X#")
            .m_40798787("###")
            .m_16651950("has_nautilus_core", this.m_04657628(Items.HEART_OF_THE_SEA))
            .m_16651950("has_nautilus_shell", this.m_04657628(Items.NAUTILUS_SHELL))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_GRANITE_STAIRS, 4)
            .m_43077635('#', Blocks.POLISHED_GRANITE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_polished_granite", this.m_04657628(Blocks.POLISHED_GRANITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_RED_SANDSTONE_STAIRS, 4)
            .m_43077635('#', Blocks.SMOOTH_RED_SANDSTONE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_smooth_red_sandstone", this.m_04657628(Blocks.SMOOTH_RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MOSSY_STONE_BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.MOSSY_STONE_BRICKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_mossy_stone_bricks", this.m_04657628(Blocks.MOSSY_STONE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_DIORITE_STAIRS, 4)
            .m_43077635('#', Blocks.POLISHED_DIORITE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_polished_diorite", this.m_04657628(Blocks.POLISHED_DIORITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MOSSY_COBBLESTONE_STAIRS, 4)
            .m_43077635('#', Blocks.MOSSY_COBBLESTONE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.END_STONE_BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.END_BRICKS)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_end_stone_bricks", this.m_04657628(Blocks.END_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.STONE_STAIRS, 4)
            .m_43077635('#', Blocks.STONE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_stone", this.m_04657628(Blocks.STONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_SANDSTONE_STAIRS, 4)
            .m_43077635('#', Blocks.SMOOTH_SANDSTONE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_smooth_sandstone", this.m_04657628(Blocks.SMOOTH_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_QUARTZ_STAIRS, 4)
            .m_43077635('#', Blocks.SMOOTH_QUARTZ)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_smooth_quartz", this.m_04657628(Blocks.SMOOTH_QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GRANITE_STAIRS, 4)
            .m_43077635('#', Blocks.GRANITE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ANDESITE_STAIRS, 4)
            .m_43077635('#', Blocks.ANDESITE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_NETHER_BRICK_STAIRS, 4)
            .m_43077635('#', Blocks.RED_NETHER_BRICK)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_red_nether_bricks", this.m_04657628(Blocks.RED_NETHER_BRICK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_ANDESITE_STAIRS, 4)
            .m_43077635('#', Blocks.POLISHED_ANDESITE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_polished_andesite", this.m_04657628(Blocks.POLISHED_ANDESITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DIORITE_STAIRS, 4)
            .m_43077635('#', Blocks.DIORITE)
            .m_40798787("#  ")
            .m_40798787("## ")
            .m_40798787("###")
            .m_16651950("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_GRANITE_SLAB, 6)
            .m_43077635('#', Blocks.POLISHED_GRANITE)
            .m_40798787("###")
            .m_16651950("has_polished_granite", this.m_04657628(Blocks.POLISHED_GRANITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_RED_SANDSTONE_SLAB, 6)
            .m_43077635('#', Blocks.SMOOTH_RED_SANDSTONE)
            .m_40798787("###")
            .m_16651950("has_smooth_red_sandstone", this.m_04657628(Blocks.SMOOTH_RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MOSSY_STONE_BRICK_SLAB, 6)
            .m_43077635('#', Blocks.MOSSY_STONE_BRICKS)
            .m_40798787("###")
            .m_16651950("has_mossy_stone_bricks", this.m_04657628(Blocks.MOSSY_STONE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_DIORITE_SLAB, 6)
            .m_43077635('#', Blocks.POLISHED_DIORITE)
            .m_40798787("###")
            .m_16651950("has_polished_diorite", this.m_04657628(Blocks.POLISHED_DIORITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MOSSY_COBBLESTONE_SLAB, 6)
            .m_43077635('#', Blocks.MOSSY_COBBLESTONE)
            .m_40798787("###")
            .m_16651950("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.END_STONE_BRICK_SLAB, 6)
            .m_43077635('#', Blocks.END_BRICKS)
            .m_40798787("###")
            .m_16651950("has_end_stone_bricks", this.m_04657628(Blocks.END_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_SANDSTONE_SLAB, 6)
            .m_43077635('#', Blocks.SMOOTH_SANDSTONE)
            .m_40798787("###")
            .m_16651950("has_smooth_sandstone", this.m_04657628(Blocks.SMOOTH_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SMOOTH_QUARTZ_SLAB, 6)
            .m_43077635('#', Blocks.SMOOTH_QUARTZ)
            .m_40798787("###")
            .m_16651950("has_smooth_quartz", this.m_04657628(Blocks.SMOOTH_QUARTZ))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GRANITE_SLAB, 6)
            .m_43077635('#', Blocks.GRANITE)
            .m_40798787("###")
            .m_16651950("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ANDESITE_SLAB, 6)
            .m_43077635('#', Blocks.ANDESITE)
            .m_40798787("###")
            .m_16651950("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_NETHER_BRICK_SLAB, 6)
            .m_43077635('#', Blocks.RED_NETHER_BRICK)
            .m_40798787("###")
            .m_16651950("has_red_nether_bricks", this.m_04657628(Blocks.RED_NETHER_BRICK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.POLISHED_ANDESITE_SLAB, 6)
            .m_43077635('#', Blocks.POLISHED_ANDESITE)
            .m_40798787("###")
            .m_16651950("has_polished_andesite", this.m_04657628(Blocks.POLISHED_ANDESITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DIORITE_SLAB, 6)
            .m_43077635('#', Blocks.DIORITE)
            .m_40798787("###")
            .m_16651950("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.BRICK_WALL, 6)
            .m_43077635('#', Blocks.BRICKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_bricks", this.m_04657628(Blocks.BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.PRISMARINE_WALL, 6)
            .m_43077635('#', Blocks.PRISMARINE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_prismarine", this.m_04657628(Blocks.PRISMARINE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_SANDSTONE_WALL, 6)
            .m_43077635('#', Blocks.RED_SANDSTONE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.MOSSY_STONE_BRICK_WALL, 6)
            .m_43077635('#', Blocks.MOSSY_STONE_BRICKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_mossy_stone_bricks", this.m_04657628(Blocks.MOSSY_STONE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.GRANITE_WALL, 6)
            .m_43077635('#', Blocks.GRANITE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.STONE_BRICK_WALL, 6)
            .m_43077635('#', Blocks.STONE_BRICKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_stone_bricks", this.m_04657628(Blocks.STONE_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.NETHER_BRICK_WALL, 6)
            .m_43077635('#', Blocks.NETHER_BRICKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_nether_bricks", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.ANDESITE_WALL, 6)
            .m_43077635('#', Blocks.ANDESITE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.RED_NETHER_BRICK_WALL, 6)
            .m_43077635('#', Blocks.RED_NETHER_BRICK)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_red_nether_bricks", this.m_04657628(Blocks.RED_NETHER_BRICK))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.SANDSTONE_WALL, 6)
            .m_43077635('#', Blocks.SANDSTONE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.END_STONE_BRICK_WALL, 6)
            .m_43077635('#', Blocks.END_BRICKS)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_end_stone_bricks", this.m_04657628(Blocks.END_BRICKS))
            .m_41812560(consumer);
        C_16925493.m_28651643(Blocks.DIORITE_WALL, 6)
            .m_43077635('#', Blocks.DIORITE)
            .m_40798787("###")
            .m_40798787("###")
            .m_16651950("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_41812560(consumer);
        C_23676216.m_70851175(Items.CREEPER_BANNER_PATTERN)
            .m_79935164(Items.PAPER)
            .m_79935164(Items.CREEPER_HEAD)
            .m_88974789("has_creeper_head", this.m_04657628(Items.CREEPER_HEAD))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.SKULL_BANNER_PATTERN)
            .m_79935164(Items.PAPER)
            .m_79935164(Items.WITHER_SKELETON_SKULL)
            .m_88974789("has_wither_skeleton_skull", this.m_04657628(Items.WITHER_SKELETON_SKULL))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.FLOWER_BANNER_PATTERN)
            .m_79935164(Items.PAPER)
            .m_79935164(Blocks.OXEYE_DAISY)
            .m_88974789("has_oxeye_daisy", this.m_04657628(Blocks.OXEYE_DAISY))
            .m_42333484(consumer);
        C_23676216.m_70851175(Items.MOJANG_BANNER_PATTERN)
            .m_79935164(Items.PAPER)
            .m_79935164(Items.ENCHANTED_GOLDEN_APPLE)
            .m_88974789("has_enchanted_golden_apple", this.m_04657628(Items.ENCHANTED_GOLDEN_APPLE))
            .m_42333484(consumer);
        C_16925493.m_28651643(Blocks.SCAFFOLDING, 6)
            .m_43077635('~', Items.STRING)
            .m_43077635('I', Blocks.BAMBOO)
            .m_40798787("I~I")
            .m_40798787("I I")
            .m_40798787("I I")
            .m_16651950("has_bamboo", this.m_04657628(Blocks.BAMBOO))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.GRINDSTONE)
            .m_43077635('I', Items.STICK)
            .m_43077635('-', Blocks.STONE_SLAB)
            .m_13762063('#', ItemTags.PLANKS)
            .m_40798787("I-I")
            .m_40798787("# #")
            .m_16651950("has_stone_slab", this.m_04657628(Blocks.STONE_SLAB))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.BLAST_FURNACE)
            .m_43077635('#', Blocks.SMOOTH_STONE)
            .m_43077635('X', Blocks.FURNACE)
            .m_43077635('I', Items.IRON_INGOT)
            .m_40798787("III")
            .m_40798787("IXI")
            .m_40798787("###")
            .m_16651950("has_smooth_stone", this.m_04657628(Blocks.SMOOTH_STONE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SMOKER)
            .m_13762063('#', ItemTags.LOGS)
            .m_43077635('X', Blocks.FURNACE)
            .m_40798787(" # ")
            .m_40798787("#X#")
            .m_40798787(" # ")
            .m_16651950("has_furnace", this.m_04657628(Blocks.FURNACE))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.CARTOGRAPHY_TABLE)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('@', Items.PAPER)
            .m_40798787("@@")
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_string", this.m_04657628(Items.STRING))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.SMITHING_TABLE)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('@', Items.IRON_INGOT)
            .m_40798787("@@")
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_iron_ingot", this.m_04657628(Items.IRON_INGOT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.FLETCHING_TABLE)
            .m_13762063('#', ItemTags.PLANKS)
            .m_43077635('@', Items.FLINT)
            .m_40798787("@@")
            .m_40798787("##")
            .m_40798787("##")
            .m_16651950("has_flint", this.m_04657628(Items.FLINT))
            .m_41812560(consumer);
        C_16925493.m_82278975(Blocks.STONECUTTER)
            .m_43077635('I', Items.IRON_INGOT)
            .m_43077635('#', Blocks.STONE)
            .m_40798787(" I ")
            .m_40798787("###")
            .m_16651950("has_stone", this.m_04657628(Blocks.STONE))
            .m_41812560(consumer);
        C_24015032.m_58159006(RecipeSerializers.DYE_ARMOR).m_49424474(consumer, "armor_dye");
        C_24015032.m_58159006(RecipeSerializers.BANNER_DUPLICATE).m_49424474(consumer, "banner_duplicate");
        C_24015032.m_58159006(RecipeSerializers.CLONE_BOOK).m_49424474(consumer, "book_cloning");
        C_24015032.m_58159006(RecipeSerializers.FIREWORKS).m_49424474(consumer, "firework_rocket");
        C_24015032.m_58159006(RecipeSerializers.FIREWORKS_STAR).m_49424474(consumer, "firework_star");
        C_24015032.m_58159006(RecipeSerializers.FIREWORKS_STAR_FADE).m_49424474(consumer, "firework_star_fade");
        C_24015032.m_58159006(RecipeSerializers.CLONE_MAP).m_49424474(consumer, "map_cloning");
        C_24015032.m_58159006(RecipeSerializers.UPSCALE_MAP).m_49424474(consumer, "map_extending");
        C_24015032.m_58159006(RecipeSerializers.REPAIR_ITEM).m_49424474(consumer, "repair_item");
        C_24015032.m_58159006(RecipeSerializers.SHIELD_DECORATION).m_49424474(consumer, "shield_decoration");
        C_24015032.m_58159006(RecipeSerializers.SHULKER_BOX_COLORING).m_49424474(consumer, "shulker_box_coloring");
        C_24015032.m_58159006(RecipeSerializers.TIPPED_ARROW).m_49424474(consumer, "tipped_arrow");
        C_24015032.m_58159006(RecipeSerializers.SUSPICIOUS_STEW).m_49424474(consumer, "suspicious_stew");
        C_23548635.m_54784044(Ingredient.of(Items.POTATO), Items.BAKED_POTATO, 0.35F, 200)
            .m_39716207("has_potato", this.m_04657628(Items.POTATO))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.CLAY_BALL), Items.BRICK, 0.3F, 200)
            .m_39716207("has_clay_ball", this.m_04657628(Items.CLAY_BALL))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(ItemTags.LOGS), Items.CHARCOAL, 0.15F, 200)
            .m_39716207("has_log", this.m_53363402(ItemTags.LOGS))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.CHORUS_FRUIT), Items.CHORUS_FRUIT_POPPED, 0.1F, 200)
            .m_39716207("has_chorus_fruit", this.m_04657628(Items.CHORUS_FRUIT))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.COAL_ORE.asItem()), Items.COAL, 0.1F, 200)
            .m_39716207("has_coal_ore", this.m_04657628(Blocks.COAL_ORE))
            .m_46466647(consumer, "coal_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Items.BEEF), Items.COOKED_BEEF, 0.35F, 200)
            .m_39716207("has_beef", this.m_04657628(Items.BEEF))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.CHICKEN), Items.COOKED_CHICKEN, 0.35F, 200)
            .m_39716207("has_chicken", this.m_04657628(Items.CHICKEN))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.COD), Items.COOKED_COD, 0.35F, 200).m_39716207("has_cod", this.m_04657628(Items.COD)).m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.KELP), Items.DRIED_KELP, 0.1F, 200)
            .m_39716207("has_kelp", this.m_04657628(Blocks.KELP))
            .m_46466647(consumer, "dried_kelp_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Items.SALMON), Items.COOKED_SALMON, 0.35F, 200)
            .m_39716207("has_salmon", this.m_04657628(Items.SALMON))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.MUTTON), Items.COOKED_MUTTON, 0.35F, 200)
            .m_39716207("has_mutton", this.m_04657628(Items.MUTTON))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.PORKCHOP), Items.COOKED_PORKCHOP, 0.35F, 200)
            .m_39716207("has_porkchop", this.m_04657628(Items.PORKCHOP))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Items.RABBIT), Items.COOKED_RABBIT, 0.35F, 200)
            .m_39716207("has_rabbit", this.m_04657628(Items.RABBIT))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.DIAMOND_ORE.asItem()), Items.DIAMOND, 1.0F, 200)
            .m_39716207("has_diamond_ore", this.m_04657628(Blocks.DIAMOND_ORE))
            .m_46466647(consumer, "diamond_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Blocks.LAPIS_ORE.asItem()), Items.LAPIS_LAZULI, 0.2F, 200)
            .m_39716207("has_lapis_ore", this.m_04657628(Blocks.LAPIS_ORE))
            .m_46466647(consumer, "lapis_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Blocks.EMERALD_ORE.asItem()), Items.EMERALD, 1.0F, 200)
            .m_39716207("has_emerald_ore", this.m_04657628(Blocks.EMERALD_ORE))
            .m_46466647(consumer, "emerald_from_smelting");
        C_23548635.m_54784044(Ingredient.of(ItemTags.SAND), Blocks.GLASS.asItem(), 0.1F, 200)
            .m_39716207("has_sand", this.m_53363402(ItemTags.SAND))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.GOLD_ORE.asItem()), Items.GOLD_INGOT, 1.0F, 200)
            .m_39716207("has_gold_ore", this.m_04657628(Blocks.GOLD_ORE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.SEA_PICKLE.asItem()), Items.LIME_DYE, 0.1F, 200)
            .m_39716207("has_sea_pickle", this.m_04657628(Blocks.SEA_PICKLE))
            .m_46466647(consumer, "lime_dye_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Blocks.CACTUS.asItem()), Items.GREEN_DYE, 1.0F, 200)
            .m_39716207("has_cactus", this.m_04657628(Blocks.CACTUS))
            .m_10647447(consumer);
        C_23548635.m_54784044(
                Ingredient.of(
                    Items.GOLDEN_PICKAXE,
                    Items.GOLDEN_SHOVEL,
                    Items.GOLDEN_AXE,
                    Items.GOLDEN_HOE,
                    Items.GOLDEN_SWORD,
                    Items.GOLDEN_HELMET,
                    Items.GOLDEN_CHESTPLATE,
                    Items.GOLDEN_LEGGINGS,
                    Items.GOLDEN_BOOTS,
                    Items.GOLDEN_HORSE_ARMOR
                ),
                Items.GOLD_NUGGET,
                0.1F,
                200
            )
            .m_39716207("has_golden_pickaxe", this.m_04657628(Items.GOLDEN_PICKAXE))
            .m_39716207("has_golden_shovel", this.m_04657628(Items.GOLDEN_SHOVEL))
            .m_39716207("has_golden_axe", this.m_04657628(Items.GOLDEN_AXE))
            .m_39716207("has_golden_hoe", this.m_04657628(Items.GOLDEN_HOE))
            .m_39716207("has_golden_sword", this.m_04657628(Items.GOLDEN_SWORD))
            .m_39716207("has_golden_helmet", this.m_04657628(Items.GOLDEN_HELMET))
            .m_39716207("has_golden_chestplate", this.m_04657628(Items.GOLDEN_CHESTPLATE))
            .m_39716207("has_golden_leggings", this.m_04657628(Items.GOLDEN_LEGGINGS))
            .m_39716207("has_golden_boots", this.m_04657628(Items.GOLDEN_BOOTS))
            .m_39716207("has_golden_horse_armor", this.m_04657628(Items.GOLDEN_HORSE_ARMOR))
            .m_46466647(consumer, "gold_nugget_from_smelting");
        C_23548635.m_54784044(
                Ingredient.of(
                    Items.IRON_PICKAXE,
                    Items.IRON_SHOVEL,
                    Items.IRON_AXE,
                    Items.IRON_HOE,
                    Items.IRON_SWORD,
                    Items.IRON_HELMET,
                    Items.IRON_CHESTPLATE,
                    Items.IRON_LEGGINGS,
                    Items.IRON_BOOTS,
                    Items.IRON_HORSE_ARMOR,
                    Items.CHAINMAIL_HELMET,
                    Items.CHAINMAIL_CHESTPLATE,
                    Items.CHAINMAIL_LEGGINGS,
                    Items.CHAINMAIL_BOOTS
                ),
                Items.IRON_NUGGET,
                0.1F,
                200
            )
            .m_39716207("has_iron_pickaxe", this.m_04657628(Items.IRON_PICKAXE))
            .m_39716207("has_iron_shovel", this.m_04657628(Items.IRON_SHOVEL))
            .m_39716207("has_iron_axe", this.m_04657628(Items.IRON_AXE))
            .m_39716207("has_iron_hoe", this.m_04657628(Items.IRON_HOE))
            .m_39716207("has_iron_sword", this.m_04657628(Items.IRON_SWORD))
            .m_39716207("has_iron_helmet", this.m_04657628(Items.IRON_HELMET))
            .m_39716207("has_iron_chestplate", this.m_04657628(Items.IRON_CHESTPLATE))
            .m_39716207("has_iron_leggings", this.m_04657628(Items.IRON_LEGGINGS))
            .m_39716207("has_iron_boots", this.m_04657628(Items.IRON_BOOTS))
            .m_39716207("has_iron_horse_armor", this.m_04657628(Items.IRON_HORSE_ARMOR))
            .m_39716207("has_chainmail_helmet", this.m_04657628(Items.CHAINMAIL_HELMET))
            .m_39716207("has_chainmail_chestplate", this.m_04657628(Items.CHAINMAIL_CHESTPLATE))
            .m_39716207("has_chainmail_leggings", this.m_04657628(Items.CHAINMAIL_LEGGINGS))
            .m_39716207("has_chainmail_boots", this.m_04657628(Items.CHAINMAIL_BOOTS))
            .m_46466647(consumer, "iron_nugget_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Blocks.IRON_ORE.asItem()), Items.IRON_INGOT, 0.7F, 200)
            .m_39716207("has_iron_ore", this.m_04657628(Blocks.IRON_ORE.asItem()))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.CLAY), Blocks.HARDENED_CLAY.asItem(), 0.35F, 200)
            .m_39716207("has_clay_block", this.m_04657628(Blocks.CLAY))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.NETHERRACK), Items.NETHER_BRICK, 0.1F, 200)
            .m_39716207("has_netherrack", this.m_04657628(Blocks.NETHERRACK))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.QUARTZ_ORE), Items.QUARTZ, 0.2F, 200)
            .m_39716207("has_nether_quartz_ore", this.m_04657628(Blocks.QUARTZ_ORE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.REDSTONE_ORE), Items.REDSTONE, 0.7F, 200)
            .m_39716207("has_redstone_ore", this.m_04657628(Blocks.REDSTONE_ORE))
            .m_46466647(consumer, "redstone_from_smelting");
        C_23548635.m_54784044(Ingredient.of(Blocks.WET_SPONGE), Blocks.SPONGE.asItem(), 0.15F, 200)
            .m_39716207("has_wet_sponge", this.m_04657628(Blocks.WET_SPONGE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.COBBLESTONE), Blocks.STONE.asItem(), 0.1F, 200)
            .m_39716207("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.STONE), Blocks.SMOOTH_STONE.asItem(), 0.1F, 200)
            .m_39716207("has_stone", this.m_04657628(Blocks.STONE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.SANDSTONE), Blocks.SMOOTH_SANDSTONE.asItem(), 0.1F, 200)
            .m_39716207("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.SMOOTH_RED_SANDSTONE.asItem(), 0.1F, 200)
            .m_39716207("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.SMOOTH_QUARTZ.asItem(), 0.1F, 200)
            .m_39716207("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.STONE_BRICKS), Blocks.CRACKED_STONE_BRICKS.asItem(), 0.1F, 200)
            .m_39716207("has_stone_bricks", this.m_04657628(Blocks.STONE_BRICKS))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.BLACK_TERRACOTTA), Blocks.BLACK_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_black_terracotta", this.m_04657628(Blocks.BLACK_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.BLUE_TERRACOTTA), Blocks.BLUE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_blue_terracotta", this.m_04657628(Blocks.BLUE_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.BROWN_TERRACOTTA), Blocks.BROWN_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_brown_terracotta", this.m_04657628(Blocks.BROWN_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.CYAN_TERRACOTTA), Blocks.CYAN_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_cyan_terracotta", this.m_04657628(Blocks.CYAN_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.GRAY_TERRACOTTA), Blocks.GRAY_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_gray_terracotta", this.m_04657628(Blocks.GRAY_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.GREEN_TERRACOTTA), Blocks.GREEN_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_green_terracotta", this.m_04657628(Blocks.GREEN_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.LIGHT_BLUE_TERRACOTTA), Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_light_blue_terracotta", this.m_04657628(Blocks.LIGHT_BLUE_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.LIGHT_GRAY_TERRACOTTA), Blocks.SILVER_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_light_gray_terracotta", this.m_04657628(Blocks.LIGHT_GRAY_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.LIME_TERRACOTTA), Blocks.LIME_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_lime_terracotta", this.m_04657628(Blocks.LIME_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.MAGENTA_TERRACOTTA), Blocks.MAGENTA_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_magenta_terracotta", this.m_04657628(Blocks.MAGENTA_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.ORANGE_TERRACOTTA), Blocks.ORANGE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_orange_terracotta", this.m_04657628(Blocks.ORANGE_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.PINK_TERRACOTTA), Blocks.PINK_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_pink_terracotta", this.m_04657628(Blocks.PINK_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.PURPLE_TERRACOTTA), Blocks.PURPLE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_purple_terracotta", this.m_04657628(Blocks.PURPLE_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.RED_TERRACOTTA), Blocks.RED_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_red_terracotta", this.m_04657628(Blocks.RED_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.WHITE_TERRACOTTA), Blocks.WHITE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_white_terracotta", this.m_04657628(Blocks.WHITE_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_54784044(Ingredient.of(Blocks.YELLOW_TERRACOTTA), Blocks.YELLOW_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_39716207("has_yellow_terracotta", this.m_04657628(Blocks.YELLOW_TERRACOTTA))
            .m_10647447(consumer);
        C_23548635.m_99865122(Ingredient.of(Blocks.IRON_ORE.asItem()), Items.IRON_INGOT, 0.7F, 100)
            .m_39716207("has_iron_ore", this.m_04657628(Blocks.IRON_ORE.asItem()))
            .m_46466647(consumer, "iron_ingot_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.GOLD_ORE.asItem()), Items.GOLD_INGOT, 1.0F, 100)
            .m_39716207("has_gold_ore", this.m_04657628(Blocks.GOLD_ORE))
            .m_46466647(consumer, "gold_ingot_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.DIAMOND_ORE.asItem()), Items.DIAMOND, 1.0F, 100)
            .m_39716207("has_diamond_ore", this.m_04657628(Blocks.DIAMOND_ORE))
            .m_46466647(consumer, "diamond_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.LAPIS_ORE.asItem()), Items.LAPIS_LAZULI, 0.2F, 100)
            .m_39716207("has_lapis_ore", this.m_04657628(Blocks.LAPIS_ORE))
            .m_46466647(consumer, "lapis_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.REDSTONE_ORE), Items.REDSTONE, 0.7F, 100)
            .m_39716207("has_redstone_ore", this.m_04657628(Blocks.REDSTONE_ORE))
            .m_46466647(consumer, "redstone_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.COAL_ORE.asItem()), Items.COAL, 0.1F, 100)
            .m_39716207("has_coal_ore", this.m_04657628(Blocks.COAL_ORE))
            .m_46466647(consumer, "coal_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.EMERALD_ORE.asItem()), Items.EMERALD, 1.0F, 100)
            .m_39716207("has_emerald_ore", this.m_04657628(Blocks.EMERALD_ORE))
            .m_46466647(consumer, "emerald_from_blasting");
        C_23548635.m_99865122(Ingredient.of(Blocks.QUARTZ_ORE), Items.QUARTZ, 0.2F, 100)
            .m_39716207("has_nether_quartz_ore", this.m_04657628(Blocks.QUARTZ_ORE))
            .m_46466647(consumer, "quartz_from_blasting");
        C_23548635.m_99865122(
                Ingredient.of(
                    Items.GOLDEN_PICKAXE,
                    Items.GOLDEN_SHOVEL,
                    Items.GOLDEN_AXE,
                    Items.GOLDEN_HOE,
                    Items.GOLDEN_SWORD,
                    Items.GOLDEN_HELMET,
                    Items.GOLDEN_CHESTPLATE,
                    Items.GOLDEN_LEGGINGS,
                    Items.GOLDEN_BOOTS,
                    Items.GOLDEN_HORSE_ARMOR
                ),
                Items.GOLD_NUGGET,
                0.1F,
                100
            )
            .m_39716207("has_golden_pickaxe", this.m_04657628(Items.GOLDEN_PICKAXE))
            .m_39716207("has_golden_shovel", this.m_04657628(Items.GOLDEN_SHOVEL))
            .m_39716207("has_golden_axe", this.m_04657628(Items.GOLDEN_AXE))
            .m_39716207("has_golden_hoe", this.m_04657628(Items.GOLDEN_HOE))
            .m_39716207("has_golden_sword", this.m_04657628(Items.GOLDEN_SWORD))
            .m_39716207("has_golden_helmet", this.m_04657628(Items.GOLDEN_HELMET))
            .m_39716207("has_golden_chestplate", this.m_04657628(Items.GOLDEN_CHESTPLATE))
            .m_39716207("has_golden_leggings", this.m_04657628(Items.GOLDEN_LEGGINGS))
            .m_39716207("has_golden_boots", this.m_04657628(Items.GOLDEN_BOOTS))
            .m_39716207("has_golden_horse_armor", this.m_04657628(Items.GOLDEN_HORSE_ARMOR))
            .m_46466647(consumer, "gold_nugget_from_blasting");
        C_23548635.m_99865122(
                Ingredient.of(
                    Items.IRON_PICKAXE,
                    Items.IRON_SHOVEL,
                    Items.IRON_AXE,
                    Items.IRON_HOE,
                    Items.IRON_SWORD,
                    Items.IRON_HELMET,
                    Items.IRON_CHESTPLATE,
                    Items.IRON_LEGGINGS,
                    Items.IRON_BOOTS,
                    Items.IRON_HORSE_ARMOR,
                    Items.CHAINMAIL_HELMET,
                    Items.CHAINMAIL_CHESTPLATE,
                    Items.CHAINMAIL_LEGGINGS,
                    Items.CHAINMAIL_BOOTS
                ),
                Items.IRON_NUGGET,
                0.1F,
                100
            )
            .m_39716207("has_iron_pickaxe", this.m_04657628(Items.IRON_PICKAXE))
            .m_39716207("has_iron_shovel", this.m_04657628(Items.IRON_SHOVEL))
            .m_39716207("has_iron_axe", this.m_04657628(Items.IRON_AXE))
            .m_39716207("has_iron_hoe", this.m_04657628(Items.IRON_HOE))
            .m_39716207("has_iron_sword", this.m_04657628(Items.IRON_SWORD))
            .m_39716207("has_iron_helmet", this.m_04657628(Items.IRON_HELMET))
            .m_39716207("has_iron_chestplate", this.m_04657628(Items.IRON_CHESTPLATE))
            .m_39716207("has_iron_leggings", this.m_04657628(Items.IRON_LEGGINGS))
            .m_39716207("has_iron_boots", this.m_04657628(Items.IRON_BOOTS))
            .m_39716207("has_iron_horse_armor", this.m_04657628(Items.IRON_HORSE_ARMOR))
            .m_39716207("has_chainmail_helmet", this.m_04657628(Items.CHAINMAIL_HELMET))
            .m_39716207("has_chainmail_chestplate", this.m_04657628(Items.CHAINMAIL_CHESTPLATE))
            .m_39716207("has_chainmail_leggings", this.m_04657628(Items.CHAINMAIL_LEGGINGS))
            .m_39716207("has_chainmail_boots", this.m_04657628(Items.CHAINMAIL_BOOTS))
            .m_46466647(consumer, "iron_nugget_from_blasting");
        this.m_41257398(consumer, "smoking", RecipeSerializers.SMOKING, 100);
        this.m_41257398(consumer, "campfire_cooking", RecipeSerializers.CAMPFIRE, 600);
        C_93758058.m_21186597(Ingredient.of(Blocks.STONE), Blocks.STONE_SLAB, 2)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "stone_slab_from_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE), Blocks.STONE_STAIRS)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "stone_stairs_from_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICKS)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "stone_bricks_from_stone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICK_SLAB, 2)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "stone_brick_slab_from_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICK_STAIRS)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "stone_brick_stairs_from_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE), Blocks.CHISELED_STONE_BRICKS)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "chiseled_stone_bricks_stone_from_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICK_WALL)
            .m_47554903("has_stone", this.m_04657628(Blocks.STONE))
            .m_93021517(consumer, "stone_brick_walls_from_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SANDSTONE), Blocks.CUT_SANDSTONE)
            .m_47554903("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "cut_sandstone_from_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.SANDSTONE), Blocks.SANDSTONE_SLAB, 2)
            .m_47554903("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "sandstone_slab_from_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.SANDSTONE), Blocks.CUT_SANDSTONE_SLAB, 2)
            .m_47554903("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "cut_sandstone_slab_from_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.CUT_SANDSTONE), Blocks.CUT_SANDSTONE_SLAB, 2)
            .m_47554903("has_cut_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "cut_sandstone_slab_from_cut_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SANDSTONE), Blocks.SANDSTONE_STAIRS)
            .m_47554903("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "sandstone_stairs_from_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SANDSTONE), Blocks.SANDSTONE_WALL)
            .m_47554903("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "sandstone_wall_from_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SANDSTONE), Blocks.CHISELED_SANDSTONE)
            .m_47554903("has_sandstone", this.m_04657628(Blocks.SANDSTONE))
            .m_93021517(consumer, "chiseled_sandstone_from_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.CUT_RED_SANDSTONE)
            .m_47554903("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "cut_red_sandstone_from_red_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.RED_SANDSTONE_SLAB, 2)
            .m_47554903("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "red_sandstone_slab_from_red_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.CUT_RED_SANDSTONE_SLAB, 2)
            .m_47554903("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "cut_red_sandstone_slab_from_red_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.CUT_RED_SANDSTONE), Blocks.CUT_RED_SANDSTONE_SLAB, 2)
            .m_47554903("has_cut_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "cut_red_sandstone_slab_from_cut_red_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.RED_SANDSTONE_STAIRS)
            .m_47554903("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "red_sandstone_stairs_from_red_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.RED_SANDSTONE_WALL)
            .m_47554903("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "red_sandstone_wall_from_red_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.CHISELED_RED_SANDSTONE)
            .m_47554903("has_red_sandstone", this.m_04657628(Blocks.RED_SANDSTONE))
            .m_93021517(consumer, "chiseled_red_sandstone_from_red_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.QUARTZ_SLAB, 2)
            .m_47554903("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_93021517(consumer, "quartz_slab_from_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.QUARTZ_STAIRS)
            .m_47554903("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_93021517(consumer, "quartz_stairs_from_quartz_block_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.QUARTZ_PILLAR)
            .m_47554903("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_93021517(consumer, "quartz_pillar_from_quartz_block_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.CHISELED_QUARTZ_BLOCK)
            .m_47554903("has_quartz_block", this.m_04657628(Blocks.QUARTZ_BLOCK))
            .m_93021517(consumer, "chiseled_quartz_block_from_quartz_block_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.COBBLESTONE), Blocks.COBBLESTONE_STAIRS)
            .m_47554903("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_93021517(consumer, "cobblestone_stairs_from_cobblestone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.COBBLESTONE), Blocks.COBBLESTONE_SLAB, 2)
            .m_47554903("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_93021517(consumer, "cobblestone_slab_from_cobblestone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.COBBLESTONE), Blocks.COBBLESTONE_WALL)
            .m_47554903("has_cobblestone", this.m_04657628(Blocks.COBBLESTONE))
            .m_93021517(consumer, "cobblestone_wall_from_cobblestone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_SLAB, 2)
            .m_47554903("has_stone_bricks", this.m_04657628(Blocks.STONE_BRICKS))
            .m_93021517(consumer, "stone_brick_slab_from_stone_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_STAIRS)
            .m_47554903("has_stone_bricks", this.m_04657628(Blocks.STONE_BRICKS))
            .m_93021517(consumer, "stone_brick_stairs_from_stone_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_WALL)
            .m_47554903("has_stone_bricks", this.m_04657628(Blocks.STONE_BRICKS))
            .m_93021517(consumer, "stone_brick_wall_from_stone_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.STONE_BRICKS), Blocks.CHISELED_STONE_BRICKS)
            .m_47554903("has_stone_bricks", this.m_04657628(Blocks.STONE_BRICKS))
            .m_93021517(consumer, "chiseled_stone_bricks_from_stone_bricks_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.BRICKS), Blocks.BRICK_SLAB, 2)
            .m_47554903("has_bricks", this.m_04657628(Blocks.BRICKS))
            .m_93021517(consumer, "brick_slab_from_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.BRICKS), Blocks.BRICK_STAIRS)
            .m_47554903("has_bricks", this.m_04657628(Blocks.BRICKS))
            .m_93021517(consumer, "brick_stairs_from_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.BRICKS), Blocks.BRICK_WALL)
            .m_47554903("has_bricks", this.m_04657628(Blocks.BRICKS))
            .m_93021517(consumer, "brick_wall_from_bricks_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_SLAB, 2)
            .m_47554903("has_nether_bricks", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_93021517(consumer, "nether_brick_slab_from_nether_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_STAIRS)
            .m_47554903("has_nether_bricks", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_93021517(consumer, "nether_brick_stairs_from_nether_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_WALL)
            .m_47554903("has_nether_bricks", this.m_04657628(Blocks.NETHER_BRICKS))
            .m_93021517(consumer, "nether_brick_wall_from_nether_bricks_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.RED_NETHER_BRICK), Blocks.RED_NETHER_BRICK_SLAB, 2)
            .m_47554903("has_nether_bricks", this.m_04657628(Blocks.RED_NETHER_BRICK))
            .m_93021517(consumer, "red_nether_brick_slab_from_red_nether_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.RED_NETHER_BRICK), Blocks.RED_NETHER_BRICK_STAIRS)
            .m_47554903("has_nether_bricks", this.m_04657628(Blocks.RED_NETHER_BRICK))
            .m_93021517(consumer, "red_nether_brick_stairs_from_red_nether_bricks_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.RED_NETHER_BRICK), Blocks.RED_NETHER_BRICK_WALL)
            .m_47554903("has_nether_bricks", this.m_04657628(Blocks.RED_NETHER_BRICK))
            .m_93021517(consumer, "red_nether_brick_wall_from_red_nether_bricks_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.PURPUR_BLOCK), Blocks.PURPUR_SLAB, 2)
            .m_47554903("has_purpur_block", this.m_04657628(Blocks.PURPUR_BLOCK))
            .m_93021517(consumer, "purpur_slab_from_purpur_block_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.PURPUR_BLOCK), Blocks.PURPUR_STAIRS)
            .m_47554903("has_purpur_block", this.m_04657628(Blocks.PURPUR_BLOCK))
            .m_93021517(consumer, "purpur_stairs_from_purpur_block_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.PURPUR_BLOCK), Blocks.PURPUR_PILLAR)
            .m_47554903("has_purpur_block", this.m_04657628(Blocks.PURPUR_BLOCK))
            .m_93021517(consumer, "purpur_pillar_from_purpur_block_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.PRISMARINE), Blocks.PRISMARINE_SLAB, 2)
            .m_47554903("has_prismarine", this.m_04657628(Blocks.PRISMARINE))
            .m_93021517(consumer, "prismarine_slab_from_prismarine_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.PRISMARINE), Blocks.PRISMARINE_STAIRS)
            .m_47554903("has_prismarine", this.m_04657628(Blocks.PRISMARINE))
            .m_93021517(consumer, "prismarine_stairs_from_prismarine_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.PRISMARINE), Blocks.PRISMARINE_WALL)
            .m_47554903("has_prismarine", this.m_04657628(Blocks.PRISMARINE))
            .m_93021517(consumer, "prismarine_wall_from_prismarine_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.PRISMARINE_BRICKS), Blocks.PRISMARINE_BRICK_SLAB, 2)
            .m_47554903("has_prismarine_brick", this.m_04657628(Blocks.PRISMARINE_BRICKS))
            .m_93021517(consumer, "prismarine_brick_slab_from_prismarine_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.PRISMARINE_BRICKS), Blocks.PRISMARINE_BRICK_STAIRS)
            .m_47554903("has_prismarine_brick", this.m_04657628(Blocks.PRISMARINE_BRICKS))
            .m_93021517(consumer, "prismarine_brick_stairs_from_prismarine_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.DARK_PRISMARINE), Blocks.DARK_PRISMARINE_SLAB, 2)
            .m_47554903("has_dark_prismarine", this.m_04657628(Blocks.DARK_PRISMARINE))
            .m_93021517(consumer, "dark_prismarine_slab_from_dark_prismarine_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.DARK_PRISMARINE), Blocks.DARK_PRISMARINE_STAIRS)
            .m_47554903("has_dark_prismarine", this.m_04657628(Blocks.DARK_PRISMARINE))
            .m_93021517(consumer, "dark_prismarine_stairs_from_dark_prismarine_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.ANDESITE), Blocks.ANDESITE_SLAB, 2)
            .m_47554903("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_93021517(consumer, "andesite_slab_from_andesite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.ANDESITE), Blocks.ANDESITE_STAIRS)
            .m_47554903("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_93021517(consumer, "andesite_stairs_from_andesite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.ANDESITE), Blocks.ANDESITE_WALL)
            .m_47554903("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_93021517(consumer, "andesite_wall_from_andesite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.ANDESITE), Blocks.POLISHED_ANDESITE)
            .m_47554903("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_93021517(consumer, "polished_andesite_from_andesite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.ANDESITE), Blocks.POLISHED_ANDESITE_SLAB, 2)
            .m_47554903("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_93021517(consumer, "polished_andesite_slab_from_andesite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.ANDESITE), Blocks.POLISHED_ANDESITE_STAIRS)
            .m_47554903("has_andesite", this.m_04657628(Blocks.ANDESITE))
            .m_93021517(consumer, "polished_andesite_stairs_from_andesite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.POLISHED_ANDESITE), Blocks.POLISHED_ANDESITE_SLAB, 2)
            .m_47554903("has_polished_andesite", this.m_04657628(Blocks.POLISHED_ANDESITE))
            .m_93021517(consumer, "polished_andesite_slab_from_polished_andesite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.POLISHED_ANDESITE), Blocks.POLISHED_ANDESITE_STAIRS)
            .m_47554903("has_polished_andesite", this.m_04657628(Blocks.POLISHED_ANDESITE))
            .m_93021517(consumer, "polished_andesite_stairs_from_polished_andesite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.GRANITE), Blocks.GRANITE_SLAB, 2)
            .m_47554903("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_93021517(consumer, "granite_slab_from_granite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.GRANITE), Blocks.GRANITE_STAIRS)
            .m_47554903("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_93021517(consumer, "granite_stairs_from_granite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.GRANITE), Blocks.GRANITE_WALL)
            .m_47554903("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_93021517(consumer, "granite_wall_from_granite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.GRANITE), Blocks.POLISHED_GRANITE)
            .m_47554903("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_93021517(consumer, "polished_granite_from_granite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.GRANITE), Blocks.POLISHED_GRANITE_SLAB, 2)
            .m_47554903("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_93021517(consumer, "polished_granite_slab_from_granite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.GRANITE), Blocks.POLISHED_GRANITE_STAIRS)
            .m_47554903("has_granite", this.m_04657628(Blocks.GRANITE))
            .m_93021517(consumer, "polished_granite_stairs_from_granite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.POLISHED_GRANITE), Blocks.POLISHED_GRANITE_SLAB, 2)
            .m_47554903("has_polished_granite", this.m_04657628(Blocks.POLISHED_GRANITE))
            .m_93021517(consumer, "polished_granite_slab_from_polished_granite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.POLISHED_GRANITE), Blocks.POLISHED_GRANITE_STAIRS)
            .m_47554903("has_polished_granite", this.m_04657628(Blocks.POLISHED_GRANITE))
            .m_93021517(consumer, "polished_granite_stairs_from_polished_granite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.DIORITE), Blocks.DIORITE_SLAB, 2)
            .m_47554903("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_93021517(consumer, "diorite_slab_from_diorite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.DIORITE), Blocks.DIORITE_STAIRS)
            .m_47554903("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_93021517(consumer, "diorite_stairs_from_diorite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.DIORITE), Blocks.DIORITE_WALL)
            .m_47554903("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_93021517(consumer, "diorite_wall_from_diorite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.DIORITE), Blocks.POLISHED_DIORITE)
            .m_47554903("has_diorite", this.m_04657628(Blocks.DIORITE))
            .m_93021517(consumer, "polished_diorite_from_diorite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.DIORITE), Blocks.POLISHED_DIORITE_SLAB, 2)
            .m_47554903("has_diorite", this.m_04657628(Blocks.POLISHED_DIORITE))
            .m_93021517(consumer, "polished_diorite_slab_from_diorite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.DIORITE), Blocks.POLISHED_DIORITE_STAIRS)
            .m_47554903("has_diorite", this.m_04657628(Blocks.POLISHED_DIORITE))
            .m_93021517(consumer, "polished_diorite_stairs_from_diorite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.POLISHED_DIORITE), Blocks.POLISHED_DIORITE_SLAB, 2)
            .m_47554903("has_polished_diorite", this.m_04657628(Blocks.POLISHED_DIORITE))
            .m_93021517(consumer, "polished_diorite_slab_from_polished_diorite_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.POLISHED_DIORITE), Blocks.POLISHED_DIORITE_STAIRS)
            .m_47554903("has_polished_diorite", this.m_04657628(Blocks.POLISHED_DIORITE))
            .m_93021517(consumer, "polished_diorite_stairs_from_polished_diorite_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.MOSSY_STONE_BRICKS), Blocks.MOSSY_STONE_BRICK_SLAB, 2)
            .m_47554903("has_mossy_stone_bricks", this.m_04657628(Blocks.MOSSY_STONE_BRICKS))
            .m_93021517(consumer, "mossy_stone_brick_slab_from_mossy_stone_brick_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.MOSSY_STONE_BRICKS), Blocks.MOSSY_STONE_BRICK_STAIRS)
            .m_47554903("has_mossy_stone_bricks", this.m_04657628(Blocks.MOSSY_STONE_BRICKS))
            .m_93021517(consumer, "mossy_stone_brick_stairs_from_mossy_stone_brick_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.MOSSY_STONE_BRICKS), Blocks.MOSSY_STONE_BRICK_WALL)
            .m_47554903("has_mossy_stone_bricks", this.m_04657628(Blocks.MOSSY_STONE_BRICKS))
            .m_93021517(consumer, "mossy_stone_brick_wall_from_mossy_stone_brick_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.MOSSY_COBBLESTONE), Blocks.MOSSY_COBBLESTONE_SLAB, 2)
            .m_47554903("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_93021517(consumer, "mossy_cobblestone_slab_from_mossy_cobblestone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.MOSSY_COBBLESTONE), Blocks.MOSSY_COBBLESTONE_STAIRS)
            .m_47554903("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_93021517(consumer, "mossy_cobblestone_stairs_from_mossy_cobblestone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.MOSSY_COBBLESTONE), Blocks.MOSSY_COBBLESTONE_WALL)
            .m_47554903("has_mossy_cobblestone", this.m_04657628(Blocks.MOSSY_COBBLESTONE))
            .m_93021517(consumer, "mossy_cobblestone_wall_from_mossy_cobblestone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.SMOOTH_SANDSTONE), Blocks.SMOOTH_SANDSTONE_SLAB, 2)
            .m_47554903("has_smooth_sandstone", this.m_04657628(Blocks.SMOOTH_SANDSTONE))
            .m_93021517(consumer, "smooth_sandstone_slab_from_smooth_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SMOOTH_SANDSTONE), Blocks.SMOOTH_SANDSTONE_STAIRS)
            .m_47554903("has_mossy_cobblestone", this.m_04657628(Blocks.SMOOTH_SANDSTONE))
            .m_93021517(consumer, "smooth_sandstone_stairs_from_smooth_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.SMOOTH_RED_SANDSTONE), Blocks.SMOOTH_RED_SANDSTONE_SLAB, 2)
            .m_47554903("has_smooth_red_sandstone", this.m_04657628(Blocks.SMOOTH_RED_SANDSTONE))
            .m_93021517(consumer, "smooth_red_sandstone_slab_from_smooth_red_sandstone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SMOOTH_RED_SANDSTONE), Blocks.SMOOTH_RED_SANDSTONE_STAIRS)
            .m_47554903("has_smooth_red_sandstone", this.m_04657628(Blocks.SMOOTH_RED_SANDSTONE))
            .m_93021517(consumer, "smooth_red_sandstone_stairs_from_smooth_red_sandstone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.SMOOTH_QUARTZ), Blocks.SMOOTH_QUARTZ_SLAB, 2)
            .m_47554903("has_smooth_quartz", this.m_04657628(Blocks.SMOOTH_QUARTZ))
            .m_93021517(consumer, "smooth_quartz_slab_from_smooth_quartz_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.SMOOTH_QUARTZ), Blocks.SMOOTH_QUARTZ_STAIRS)
            .m_47554903("has_smooth_quartz", this.m_04657628(Blocks.SMOOTH_QUARTZ))
            .m_93021517(consumer, "smooth_quartz_stairs_from_smooth_quartz_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.END_BRICKS), Blocks.END_STONE_BRICK_SLAB, 2)
            .m_47554903("has_end_stone_brick", this.m_04657628(Blocks.END_BRICKS))
            .m_93021517(consumer, "end_stone_brick_slab_from_end_stone_brick_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.END_BRICKS), Blocks.END_STONE_BRICK_STAIRS)
            .m_47554903("has_end_stone_brick", this.m_04657628(Blocks.END_BRICKS))
            .m_93021517(consumer, "end_stone_brick_stairs_from_end_stone_brick_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.END_BRICKS), Blocks.END_STONE_BRICK_WALL)
            .m_47554903("has_end_stone_brick", this.m_04657628(Blocks.END_BRICKS))
            .m_93021517(consumer, "end_stone_brick_wall_from_end_stone_brick_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.END_STONE), Blocks.END_BRICKS)
            .m_47554903("has_end_stone", this.m_04657628(Blocks.END_STONE))
            .m_93021517(consumer, "end_stone_bricks_from_end_stone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.END_STONE), Blocks.END_STONE_BRICK_SLAB, 2)
            .m_47554903("has_end_stone", this.m_04657628(Blocks.END_STONE))
            .m_93021517(consumer, "end_stone_brick_slab_from_end_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.END_STONE), Blocks.END_STONE_BRICK_STAIRS)
            .m_47554903("has_end_stone", this.m_04657628(Blocks.END_STONE))
            .m_93021517(consumer, "end_stone_brick_stairs_from_end_stone_stonecutting");
        C_93758058.m_05071778(Ingredient.of(Blocks.END_STONE), Blocks.END_STONE_BRICK_WALL)
            .m_47554903("has_end_stone", this.m_04657628(Blocks.END_STONE))
            .m_93021517(consumer, "end_stone_brick_wall_from_end_stone_stonecutting");
        C_93758058.m_21186597(Ingredient.of(Blocks.SMOOTH_STONE), Blocks.SMOOTH_STONE_SLAB, 2)
            .m_47554903("has_smooth_stone", this.m_04657628(Blocks.SMOOTH_STONE))
            .m_93021517(consumer, "smooth_stone_slab_from_smooth_stone_stonecutting");
    }

    private void m_41257398(Consumer<C_23159014> consumer, String string, C_66998788<?> c_66998788, int i) {
        C_23548635.m_73289977(Ingredient.of(Items.BEEF), Items.COOKED_BEEF, 0.35F, i, c_66998788)
            .m_39716207("has_beef", this.m_04657628(Items.BEEF))
            .m_46466647(consumer, "cooked_beef_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.CHICKEN), Items.COOKED_CHICKEN, 0.35F, i, c_66998788)
            .m_39716207("has_chicken", this.m_04657628(Items.CHICKEN))
            .m_46466647(consumer, "cooked_chicken_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.COD), Items.COOKED_COD, 0.35F, i, c_66998788)
            .m_39716207("has_cod", this.m_04657628(Items.COD))
            .m_46466647(consumer, "cooked_cod_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Blocks.KELP), Items.DRIED_KELP, 0.1F, i, c_66998788)
            .m_39716207("has_kelp", this.m_04657628(Blocks.KELP))
            .m_46466647(consumer, "dried_kelp_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.SALMON), Items.COOKED_SALMON, 0.35F, i, c_66998788)
            .m_39716207("has_salmon", this.m_04657628(Items.SALMON))
            .m_46466647(consumer, "cooked_salmon_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.MUTTON), Items.COOKED_MUTTON, 0.35F, i, c_66998788)
            .m_39716207("has_mutton", this.m_04657628(Items.MUTTON))
            .m_46466647(consumer, "cooked_mutton_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.PORKCHOP), Items.COOKED_PORKCHOP, 0.35F, i, c_66998788)
            .m_39716207("has_porkchop", this.m_04657628(Items.PORKCHOP))
            .m_46466647(consumer, "cooked_porkchop_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.POTATO), Items.BAKED_POTATO, 0.35F, i, c_66998788)
            .m_39716207("has_potato", this.m_04657628(Items.POTATO))
            .m_46466647(consumer, "baked_potato_from_" + string);
        C_23548635.m_73289977(Ingredient.of(Items.RABBIT), Items.COOKED_RABBIT, 0.35F, i, c_66998788)
            .m_39716207("has_rabbit", this.m_04657628(Items.RABBIT))
            .m_46466647(consumer, "cooked_rabbit_from_" + string);
    }

    private EnterBlockTrigger.Instance m_22877789(Block block) {
        return new EnterBlockTrigger.Instance(block, null);
    }

    private InventoryChangedTrigger.Instance m_87855158(NumberPredicate.Ints ints, ItemLike itemLike) {
        return this.m_62209213(ItemPredicate.Builder.item().of(itemLike).withCount(ints).build());
    }

    private InventoryChangedTrigger.Instance m_04657628(ItemLike itemLike) {
        return this.m_62209213(ItemPredicate.Builder.item().of(itemLike).build());
    }

    private InventoryChangedTrigger.Instance m_53363402(Tag<Item> tag) {
        return this.m_62209213(ItemPredicate.Builder.item().of(tag).build());
    }

    private InventoryChangedTrigger.Instance m_62209213(ItemPredicate... itemPredicates) {
        return new InventoryChangedTrigger.Instance(NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, itemPredicates);
    }

    @Override
    public String getName() {
        return "Recipes";
    }
}

