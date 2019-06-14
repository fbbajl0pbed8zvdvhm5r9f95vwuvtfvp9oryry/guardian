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
import net.minecraft.unmapped.C_3234215;
import net.minecraft.unmapped.C_3539396;
import net.minecraft.unmapped.C_3861755;
import net.minecraft.unmapped.C_3944992;
import net.minecraft.unmapped.C_5668481;
import net.minecraft.unmapped.C_7652794;
import net.minecraft.unmapped.C_8892821;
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
            c_3539396 -> {
                if (!set.add(c_3539396.m_9683583())) {
                    throw new IllegalStateException("Duplicate recipe " + c_3539396.m_9683583());
                }

                this.save(
                    hashCache,
                    c_3539396.m_7923528(),
                    path.resolve("data/" + c_3539396.m_9683583().getNamespace() + "/recipes/" + c_3539396.m_9683583().getPath() + ".json")
                );
                JsonObject jsonObject = c_3539396.m_3561945();
                if (jsonObject != null) {
                    this.saveAdvancement(
                        hashCache,
                        jsonObject,
                        path.resolve("data/" + c_3539396.m_9683583().getNamespace() + "/advancements/" + c_3539396.m_6423619().getPath() + ".json")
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

    private void buildShapelessRecipes(Consumer<C_3539396> consumer) {
        C_3944992.m_8302682(Blocks.ACACIA_WOOD, 3)
            .m_4915488('#', Blocks.ACACIA_LOG)
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("bark")
            .m_9422627("has_log", this.m_6256906(Blocks.ACACIA_LOG))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.ACACIA_BOAT)
            .m_4915488('#', Blocks.ACACIA_PLANKS)
            .m_9416427("# #")
            .m_9416427("###")
            .m_8894323("boat")
            .m_9422627("in_water", this.m_3563200(Blocks.WATER))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.ACACIA_BUTTON)
            .m_6921980(Blocks.ACACIA_PLANKS)
            .m_9804888("wooden_button")
            .m_6387205("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.ACACIA_DOOR, 3)
            .m_4915488('#', Blocks.ACACIA_PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("wooden_door")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ACACIA_FENCE, 3)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.ACACIA_PLANKS)
            .m_9416427("W#W")
            .m_9416427("W#W")
            .m_8894323("wooden_fence")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.ACACIA_FENCE_GATE)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.ACACIA_PLANKS)
            .m_9416427("#W#")
            .m_9416427("#W#")
            .m_8894323("wooden_fence_gate")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.ACACIA_PLANKS, 4)
            .m_9262276(ItemTags.ACACIA_LOGS)
            .m_9804888("planks")
            .m_6387205("has_logs", this.m_2207642(ItemTags.ACACIA_LOGS))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.ACACIA_PRESSURE_PLATE)
            .m_4915488('#', Blocks.ACACIA_PLANKS)
            .m_9416427("##")
            .m_8894323("wooden_pressure_plate")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ACACIA_SLAB, 6)
            .m_4915488('#', Blocks.ACACIA_PLANKS)
            .m_9416427("###")
            .m_8894323("wooden_slab")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ACACIA_STAIRS, 4)
            .m_4915488('#', Blocks.ACACIA_PLANKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_8894323("wooden_stairs")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ACACIA_TRAPDOOR, 2)
            .m_4915488('#', Blocks.ACACIA_PLANKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("wooden_trapdoor")
            .m_9422627("has_planks", this.m_6256906(Blocks.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ACTIVATOR_RAIL, 6)
            .m_4915488('#', Blocks.REDSTONE_TORCH)
            .m_4915488('S', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("XSX")
            .m_9416427("X#X")
            .m_9416427("XSX")
            .m_9422627("has_rail", this.m_6256906(Blocks.RAIL))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.ANDESITE, 2)
            .m_6921980(Blocks.DIORITE)
            .m_6921980(Blocks.COBBLESTONE)
            .m_6387205("has_stone", this.m_6256906(Blocks.DIORITE))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.ANVIL)
            .m_4915488('I', Blocks.IRON_BLOCK)
            .m_4915488('i', Items.IRON_INGOT)
            .m_9416427("III")
            .m_9416427(" i ")
            .m_9416427("iii")
            .m_9422627("has_iron_block", this.m_6256906(Blocks.IRON_BLOCK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.ARMOR_STAND)
            .m_4915488('/', Items.STICK)
            .m_4915488('_', Blocks.SMOOTH_STONE_SLAB)
            .m_9416427("///")
            .m_9416427(" / ")
            .m_9416427("/_/")
            .m_9422627("has_stone_slab", this.m_6256906(Blocks.SMOOTH_STONE_SLAB))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.ARROW, 4)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.FLINT)
            .m_4915488('Y', Items.FEATHER)
            .m_9416427("X")
            .m_9416427("#")
            .m_9416427("Y")
            .m_9422627("has_feather", this.m_6256906(Items.FEATHER))
            .m_9422627("has_flint", this.m_6256906(Items.FLINT))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BARREL, 1)
            .m_7322304('P', ItemTags.PLANKS)
            .m_7322304('S', ItemTags.WOODEN_SLABS)
            .m_9416427("PSP")
            .m_9416427("P P")
            .m_9416427("PSP")
            .m_9422627("has_planks", this.m_2207642(ItemTags.PLANKS))
            .m_9422627("has_wood_slab", this.m_2207642(ItemTags.WOODEN_SLABS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.BEACON)
            .m_4915488('S', Items.NETHER_STAR)
            .m_4915488('G', Blocks.GLASS)
            .m_4915488('O', Blocks.OBSIDIAN)
            .m_9416427("GGG")
            .m_9416427("GSG")
            .m_9416427("OOO")
            .m_9422627("has_nether_star", this.m_6256906(Items.NETHER_STAR))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.BEETROOT_SOUP)
            .m_6921980(Items.BOWL)
            .m_4990792(Items.BEETROOT, 6)
            .m_6387205("has_beetroot", this.m_6256906(Items.BEETROOT))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.BIRCH_WOOD, 3)
            .m_4915488('#', Blocks.BIRCH_LOG)
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("bark")
            .m_9422627("has_log", this.m_6256906(Blocks.BIRCH_LOG))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BIRCH_BOAT)
            .m_4915488('#', Blocks.BIRCH_PLANKS)
            .m_9416427("# #")
            .m_9416427("###")
            .m_8894323("boat")
            .m_9422627("in_water", this.m_3563200(Blocks.WATER))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.BIRCH_BUTTON)
            .m_6921980(Blocks.BIRCH_PLANKS)
            .m_9804888("wooden_button")
            .m_6387205("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.BIRCH_DOOR, 3)
            .m_4915488('#', Blocks.BIRCH_PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("wooden_door")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BIRCH_FENCE, 3)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.BIRCH_PLANKS)
            .m_9416427("W#W")
            .m_9416427("W#W")
            .m_8894323("wooden_fence")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.BIRCH_FENCE_GATE)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.BIRCH_PLANKS)
            .m_9416427("#W#")
            .m_9416427("#W#")
            .m_8894323("wooden_fence_gate")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.BIRCH_PLANKS, 4)
            .m_9262276(ItemTags.BIRCH_LOGS)
            .m_9804888("planks")
            .m_6387205("has_log", this.m_2207642(ItemTags.BIRCH_LOGS))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.BIRCH_PRESSURE_PLATE)
            .m_4915488('#', Blocks.BIRCH_PLANKS)
            .m_9416427("##")
            .m_8894323("wooden_pressure_plate")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BIRCH_SLAB, 6)
            .m_4915488('#', Blocks.BIRCH_PLANKS)
            .m_9416427("###")
            .m_8894323("wooden_slab")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BIRCH_STAIRS, 4)
            .m_4915488('#', Blocks.BIRCH_PLANKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_8894323("wooden_stairs")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BIRCH_TRAPDOOR, 2)
            .m_4915488('#', Blocks.BIRCH_PLANKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("wooden_trapdoor")
            .m_9422627("has_planks", this.m_6256906(Blocks.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BLACK_BANNER)
            .m_4915488('#', Blocks.BLACK_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_black_wool", this.m_6256906(Blocks.BLACK_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BLACK_BED)
            .m_4915488('#', Blocks.BLACK_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_black_wool", this.m_6256906(Blocks.BLACK_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.BLACK_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.BLACK_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "black_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.BLACK_CARPET, 3)
            .m_4915488('#', Blocks.BLACK_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_black_wool", this.m_6256906(Blocks.BLACK_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLACK_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.BLACK_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_black_dye", this.m_6256906(Items.BLACK_DYE))
            .m_3483509(consumer, "black_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.BLACK_CONCRETE_POWDER, 8)
            .m_6921980(Items.BLACK_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.BLACK_DYE)
            .m_6921980(Items.INK_SAC)
            .m_9804888("black_dye")
            .m_6387205("has_ink_sac", this.m_6256906(Items.INK_SAC))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.BLACK_DYE)
            .m_6921980(Blocks.WITHER_ROSE)
            .m_9804888("black_dye")
            .m_6387205("has_black_flower", this.m_6256906(Blocks.WITHER_ROSE))
            .m_7023631(consumer, "black_dye_from_wither_rose");
        C_3944992.m_8302682(Blocks.BLACK_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.BLACK_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLACK_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.BLACK_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLACK_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.BLACK_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_black_dye", this.m_6256906(Items.BLACK_DYE))
            .m_3483509(consumer, "black_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.BLACK_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.BLACK_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.BLACK_WOOL)
            .m_6921980(Items.BLACK_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.BLAZE_POWDER, 2).m_6921980(Items.BLAZE_ROD).m_6387205("has_blaze_rod", this.m_6256906(Items.BLAZE_ROD)).m_8609558(consumer);
        C_3944992.m_5320595(Items.BLUE_BANNER)
            .m_4915488('#', Blocks.BLUE_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_blue_wool", this.m_6256906(Blocks.BLUE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BLUE_BED)
            .m_4915488('#', Blocks.BLUE_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_blue_wool", this.m_6256906(Blocks.BLUE_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.BLUE_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.BLUE_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "blue_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.BLUE_CARPET, 3)
            .m_4915488('#', Blocks.BLUE_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_blue_wool", this.m_6256906(Blocks.BLUE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLUE_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_3483509(consumer, "blue_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.BLUE_CONCRETE_POWDER, 8)
            .m_6921980(Items.BLUE_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.BLUE_DYE)
            .m_6921980(Items.LAPIS_LAZULI)
            .m_9804888("blue_dye")
            .m_6387205("has_lapis_lazuli", this.m_6256906(Items.LAPIS_LAZULI))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.BLUE_DYE)
            .m_6921980(Blocks.CORNFLOWER)
            .m_9804888("blue_dye")
            .m_6387205("has_blue_flower", this.m_6256906(Blocks.CORNFLOWER))
            .m_7023631(consumer, "blue_dye_from_cornflower");
        C_3944992.m_5320595(Blocks.BLUE_ICE)
            .m_4915488('#', Blocks.PACKED_ICE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_packed_ice", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Blocks.PACKED_ICE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLUE_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLUE_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.BLUE_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BLUE_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_3483509(consumer, "blue_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.BLUE_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.BLUE_WOOL)
            .m_6921980(Items.BLUE_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.OAK_BOAT)
            .m_4915488('#', Blocks.OAK_PLANKS)
            .m_9416427("# #")
            .m_9416427("###")
            .m_8894323("boat")
            .m_9422627("in_water", this.m_3563200(Blocks.WATER))
            .m_5257642(consumer);
        Item item = Items.BONE_MEAL;
        C_3944992.m_5320595(Blocks.BONE_BLOCK)
            .m_4915488('X', Items.BONE_MEAL)
            .m_9416427("XXX")
            .m_9416427("XXX")
            .m_9416427("XXX")
            .m_9422627("has_at_least_9_bonemeal", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), item))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.BONE_MEAL, 3)
            .m_6921980(Items.BONE)
            .m_9804888("bonemeal")
            .m_6387205("has_bone", this.m_6256906(Items.BONE))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.BONE_MEAL, 9)
            .m_6921980(Blocks.BONE_BLOCK)
            .m_9804888("bonemeal")
            .m_6387205("has_at_least_9_bonemeal", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.BONE_MEAL))
            .m_6387205("has_bone_block", this.m_6256906(Blocks.BONE_BLOCK))
            .m_7023631(consumer, "bone_meal_from_bone_block");
        C_7652794.m_2172643(Items.BOOK)
            .m_4990792(Items.PAPER, 3)
            .m_6921980(Items.LEATHER)
            .m_6387205("has_paper", this.m_6256906(Items.PAPER))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.BOOKSHELF)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('X', Items.BOOK)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_9416427("###")
            .m_9422627("has_book", this.m_6256906(Items.BOOK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BOW)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.STRING)
            .m_9416427(" #X")
            .m_9416427("# X")
            .m_9416427(" #X")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.BOWL, 4)
            .m_7322304('#', ItemTags.PLANKS)
            .m_9416427("# #")
            .m_9416427(" # ")
            .m_9422627("has_brown_mushroom", this.m_6256906(Blocks.BROWN_MUSHROOM))
            .m_9422627("has_red_mushroom", this.m_6256906(Blocks.RED_MUSHROOM))
            .m_9422627("has_mushroom_stew", this.m_6256906(Items.MUSHROOM_STEW))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BREAD).m_4915488('#', Items.WHEAT).m_9416427("###").m_9422627("has_wheat", this.m_6256906(Items.WHEAT)).m_5257642(consumer);
        C_3944992.m_5320595(Blocks.BREWING_STAND)
            .m_4915488('B', Items.BLAZE_ROD)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427(" B ")
            .m_9416427("###")
            .m_9422627("has_blaze_rod", this.m_6256906(Items.BLAZE_ROD))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.BRICKS)
            .m_4915488('#', Items.BRICK)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_brick", this.m_6256906(Items.BRICK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BRICK_SLAB, 6)
            .m_4915488('#', Blocks.BRICKS)
            .m_9416427("###")
            .m_9422627("has_brick_block", this.m_6256906(Blocks.BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.BRICKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_brick_block", this.m_6256906(Blocks.BRICKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BROWN_BANNER)
            .m_4915488('#', Blocks.BROWN_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_brown_wool", this.m_6256906(Blocks.BROWN_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.BROWN_BED)
            .m_4915488('#', Blocks.BROWN_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_brown_wool", this.m_6256906(Blocks.BROWN_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.BROWN_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.BROWN_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "brown_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.BROWN_CARPET, 3)
            .m_4915488('#', Blocks.BROWN_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_brown_wool", this.m_6256906(Blocks.BROWN_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BROWN_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.BROWN_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_brown_dye", this.m_6256906(Items.BROWN_DYE))
            .m_3483509(consumer, "brown_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.BROWN_CONCRETE_POWDER, 8)
            .m_6921980(Items.BROWN_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.BROWN_DYE)
            .m_6921980(Items.COCOA_BEANS)
            .m_9804888("brown_dye")
            .m_6387205("has_cocoa_beans", this.m_6256906(Items.COCOA_BEANS))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.BROWN_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.BROWN_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BROWN_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.BROWN_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BROWN_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.BROWN_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_brown_dye", this.m_6256906(Items.BROWN_DYE))
            .m_3483509(consumer, "brown_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.BROWN_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.BROWN_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.BROWN_WOOL)
            .m_6921980(Items.BROWN_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.BUCKET)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("# #")
            .m_9416427(" # ")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CAKE)
            .m_4915488('A', Items.MILK_BUCKET)
            .m_4915488('B', Items.SUGAR)
            .m_4915488('C', Items.WHEAT)
            .m_4915488('E', Items.EGG)
            .m_9416427("AAA")
            .m_9416427("BEB")
            .m_9416427("CCC")
            .m_9422627("has_egg", this.m_6256906(Items.EGG))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CAMPFIRE)
            .m_7322304('L', ItemTags.LOGS)
            .m_4915488('S', Items.STICK)
            .m_7322304('C', ItemTags.f_8867345)
            .m_9416427(" S ")
            .m_9416427("SCS")
            .m_9416427("LLL")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_9422627("has_coal", this.m_2207642(ItemTags.f_8867345))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.CARROT_ON_A_STICK)
            .m_4915488('#', Items.FISHING_ROD)
            .m_4915488('X', Items.CARROT)
            .m_9416427("# ")
            .m_9416427(" X")
            .m_9422627("has_carrot", this.m_6256906(Items.CARROT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CAULDRON)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("# #")
            .m_9416427("# #")
            .m_9416427("###")
            .m_9422627("has_water_bucket", this.m_6256906(Items.WATER_BUCKET))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.COMPOSTER)
            .m_7322304('F', ItemTags.f_8353655)
            .m_7322304('#', ItemTags.PLANKS)
            .m_9416427("F F")
            .m_9416427("F F")
            .m_9416427("###")
            .m_9422627("has_wooden_fences", this.m_2207642(ItemTags.f_8353655))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CHEST)
            .m_7322304('#', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("# #")
            .m_9416427("###")
            .m_9422627(
                "has_lots_of_items",
                new InventoryChangedTrigger.Instance(
                    NumberPredicate.Ints.ofAtLeast(10), NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, new ItemPredicate[0]
                )
            )
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.CHEST_MINECART)
            .m_4915488('A', Blocks.CHEST)
            .m_4915488('B', Items.MINECART)
            .m_9416427("A")
            .m_9416427("B")
            .m_9422627("has_minecart", this.m_6256906(Items.MINECART))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CHISELED_QUARTZ_BLOCK)
            .m_4915488('#', Blocks.QUARTZ_SLAB)
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_chiseled_quartz_block", this.m_6256906(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_9422627("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9422627("has_quartz_pillar", this.m_6256906(Blocks.QUARTZ_PILLAR))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CHISELED_STONE_BRICKS)
            .m_4915488('#', Blocks.STONE_BRICK_SLAB)
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_stone_bricks", this.m_2207642(ItemTags.STONE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CLAY)
            .m_4915488('#', Items.CLAY_BALL)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_clay_ball", this.m_6256906(Items.CLAY_BALL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.CLOCK)
            .m_4915488('#', Items.GOLD_INGOT)
            .m_4915488('X', Items.REDSTONE)
            .m_9416427(" # ")
            .m_9416427("#X#")
            .m_9416427(" # ")
            .m_9422627("has_redstone", this.m_6256906(Items.REDSTONE))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.COAL, 9)
            .m_6921980(Blocks.COAL_BLOCK)
            .m_6387205("has_at_least_9_coal", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.COAL))
            .m_6387205("has_coal_block", this.m_6256906(Blocks.COAL_BLOCK))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.COAL_BLOCK)
            .m_4915488('#', Items.COAL)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_coal", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.COAL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.COARSE_DIRT, 4)
            .m_4915488('D', Blocks.DIRT)
            .m_4915488('G', Blocks.GRAVEL)
            .m_9416427("DG")
            .m_9416427("GD")
            .m_9422627("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.COBBLESTONE_SLAB, 6)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427("###")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.COBBLESTONE_WALL, 6)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.COMPARATOR)
            .m_4915488('#', Blocks.REDSTONE_TORCH)
            .m_4915488('X', Items.QUARTZ)
            .m_4915488('I', Blocks.STONE)
            .m_9416427(" # ")
            .m_9416427("#X#")
            .m_9416427("III")
            .m_9422627("has_quartz", this.m_6256906(Items.QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.COMPASS)
            .m_4915488('#', Items.IRON_INGOT)
            .m_4915488('X', Items.REDSTONE)
            .m_9416427(" # ")
            .m_9416427("#X#")
            .m_9416427(" # ")
            .m_9422627("has_redstone", this.m_6256906(Items.REDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.COOKIE, 8)
            .m_4915488('#', Items.WHEAT)
            .m_4915488('X', Items.COCOA_BEANS)
            .m_9416427("#X#")
            .m_9422627("has_cocoa", this.m_6256906(Items.COCOA_BEANS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CRAFTING_TABLE)
            .m_7322304('#', ItemTags.PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_planks", this.m_2207642(ItemTags.PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.CROSSBOW)
            .m_4915488('~', Items.STRING)
            .m_4915488('#', Items.STICK)
            .m_4915488('&', Items.IRON_INGOT)
            .m_4915488('$', Blocks.TRIPWIRE_HOOK)
            .m_9416427("#&#")
            .m_9416427("~$~")
            .m_9416427(" # ")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_9422627("has_tripwire_hook", this.m_6256906(Blocks.TRIPWIRE_HOOK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.LOOM)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('@', Items.STRING)
            .m_9416427("@@")
            .m_9416427("##")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CHISELED_RED_SANDSTONE)
            .m_4915488('#', Blocks.RED_SANDSTONE_SLAB)
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9422627("has_chiseled_red_sandstone", this.m_6256906(Blocks.CHISELED_RED_SANDSTONE))
            .m_9422627("has_cut_red_sandstone", this.m_6256906(Blocks.CUT_RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CHISELED_SANDSTONE)
            .m_4915488('#', Blocks.SANDSTONE_SLAB)
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_stone_slab", this.m_6256906(Blocks.SANDSTONE_SLAB))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.CYAN_BANNER)
            .m_4915488('#', Blocks.CYAN_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_cyan_wool", this.m_6256906(Blocks.CYAN_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.CYAN_BED)
            .m_4915488('#', Blocks.CYAN_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_cyan_wool", this.m_6256906(Blocks.CYAN_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.CYAN_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.CYAN_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "cyan_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.CYAN_CARPET, 3)
            .m_4915488('#', Blocks.CYAN_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_cyan_wool", this.m_6256906(Blocks.CYAN_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.CYAN_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.CYAN_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_cyan_dye", this.m_6256906(Items.CYAN_DYE))
            .m_3483509(consumer, "cyan_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.CYAN_CONCRETE_POWDER, 8)
            .m_6921980(Items.CYAN_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.CYAN_DYE, 2)
            .m_6921980(Items.BLUE_DYE)
            .m_6921980(Items.GREEN_DYE)
            .m_6387205("has_green_dye", this.m_6256906(Items.GREEN_DYE))
            .m_6387205("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.CYAN_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.CYAN_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.CYAN_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.CYAN_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.CYAN_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.CYAN_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_cyan_dye", this.m_6256906(Items.CYAN_DYE))
            .m_3483509(consumer, "cyan_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.CYAN_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.CYAN_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.CYAN_WOOL)
            .m_6921980(Items.CYAN_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.DARK_OAK_WOOD, 3)
            .m_4915488('#', Blocks.DARK_OAK_LOG)
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("bark")
            .m_9422627("has_log", this.m_6256906(Blocks.DARK_OAK_LOG))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DARK_OAK_BOAT)
            .m_4915488('#', Blocks.DARK_OAK_PLANKS)
            .m_9416427("# #")
            .m_9416427("###")
            .m_8894323("boat")
            .m_9422627("in_water", this.m_3563200(Blocks.WATER))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.DARK_OAK_BUTTON)
            .m_6921980(Blocks.DARK_OAK_PLANKS)
            .m_9804888("wooden_button")
            .m_6387205("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.DARK_OAK_DOOR, 3)
            .m_4915488('#', Blocks.DARK_OAK_PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("wooden_door")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DARK_OAK_FENCE, 3)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.DARK_OAK_PLANKS)
            .m_9416427("W#W")
            .m_9416427("W#W")
            .m_8894323("wooden_fence")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.DARK_OAK_FENCE_GATE)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.DARK_OAK_PLANKS)
            .m_9416427("#W#")
            .m_9416427("#W#")
            .m_8894323("wooden_fence_gate")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.DARK_OAK_PLANKS, 4)
            .m_9262276(ItemTags.DARK_OAK_LOGS)
            .m_9804888("planks")
            .m_6387205("has_logs", this.m_2207642(ItemTags.DARK_OAK_LOGS))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.DARK_OAK_PRESSURE_PLATE)
            .m_4915488('#', Blocks.DARK_OAK_PLANKS)
            .m_9416427("##")
            .m_8894323("wooden_pressure_plate")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DARK_OAK_SLAB, 6)
            .m_4915488('#', Blocks.DARK_OAK_PLANKS)
            .m_9416427("###")
            .m_8894323("wooden_slab")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DARK_OAK_STAIRS, 4)
            .m_4915488('#', Blocks.DARK_OAK_PLANKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_8894323("wooden_stairs")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DARK_OAK_TRAPDOOR, 2)
            .m_4915488('#', Blocks.DARK_OAK_PLANKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("wooden_trapdoor")
            .m_9422627("has_planks", this.m_6256906(Blocks.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.DARK_PRISMARINE)
            .m_4915488('S', Items.PRISMARINE_SHARD)
            .m_4915488('I', Items.INK_SAC)
            .m_9416427("SSS")
            .m_9416427("SIS")
            .m_9416427("SSS")
            .m_9422627("has_prismarine_shard", this.m_6256906(Items.PRISMARINE_SHARD))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PRISMARINE_STAIRS, 4)
            .m_4915488('#', Blocks.PRISMARINE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_prismarine", this.m_6256906(Blocks.PRISMARINE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PRISMARINE_BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.PRISMARINE_BRICKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_prismarine_bricks", this.m_6256906(Blocks.PRISMARINE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DARK_PRISMARINE_STAIRS, 4)
            .m_4915488('#', Blocks.DARK_PRISMARINE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_dark_prismarine", this.m_6256906(Blocks.DARK_PRISMARINE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.DAYLIGHT_DETECTOR)
            .m_4915488('Q', Items.QUARTZ)
            .m_4915488('G', Blocks.GLASS)
            .m_7921200('W', Ingredient.of(ItemTags.WOODEN_SLABS))
            .m_9416427("GGG")
            .m_9416427("QQQ")
            .m_9416427("WWW")
            .m_9422627("has_quartz", this.m_6256906(Items.QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DETECTOR_RAIL, 6)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('#', Blocks.STONE_PRESSURE_PLATE)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("X X")
            .m_9416427("X#X")
            .m_9416427("XRX")
            .m_9422627("has_rail", this.m_6256906(Blocks.RAIL))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.DIAMOND, 9)
            .m_6921980(Blocks.DIAMOND_BLOCK)
            .m_6387205("has_at_least_9_diamond", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.DIAMOND))
            .m_6387205("has_diamond_block", this.m_6256906(Blocks.DIAMOND_BLOCK))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.DIAMOND_AXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("XX")
            .m_9416427("X#")
            .m_9416427(" #")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.DIAMOND_BLOCK)
            .m_4915488('#', Items.DIAMOND)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_diamond", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_BOOTS)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_CHESTPLATE)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("X X")
            .m_9416427("XXX")
            .m_9416427("XXX")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_HELMET)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_HOE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("XX")
            .m_9416427(" #")
            .m_9416427(" #")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_LEGGINGS)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_PICKAXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("XXX")
            .m_9416427(" # ")
            .m_9416427(" # ")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_SHOVEL)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("X")
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.DIAMOND_SWORD)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("X")
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DIORITE, 2)
            .m_4915488('Q', Items.QUARTZ)
            .m_4915488('C', Blocks.COBBLESTONE)
            .m_9416427("CQ")
            .m_9416427("QC")
            .m_9422627("has_quartz", this.m_6256906(Items.QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.DISPENSER)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_4915488('X', Items.BOW)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("#R#")
            .m_9422627("has_bow", this.m_6256906(Items.BOW))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.DROPPER)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427("###")
            .m_9416427("# #")
            .m_9416427("#R#")
            .m_9422627("has_redstone", this.m_6256906(Items.REDSTONE))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.EMERALD, 9)
            .m_6921980(Blocks.EMERALD_BLOCK)
            .m_6387205("has_at_least_9_emerald", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.EMERALD))
            .m_6387205("has_emerald_block", this.m_6256906(Blocks.EMERALD_BLOCK))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.EMERALD_BLOCK)
            .m_4915488('#', Items.EMERALD)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_emerald", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.EMERALD))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.ENCHANTING_TABLE)
            .m_4915488('B', Items.BOOK)
            .m_4915488('#', Blocks.OBSIDIAN)
            .m_4915488('D', Items.DIAMOND)
            .m_9416427(" B ")
            .m_9416427("D#D")
            .m_9416427("###")
            .m_9422627("has_obsidian", this.m_6256906(Blocks.OBSIDIAN))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.ENDER_CHEST)
            .m_4915488('#', Blocks.OBSIDIAN)
            .m_4915488('E', Items.ENDER_EYE)
            .m_9416427("###")
            .m_9416427("#E#")
            .m_9416427("###")
            .m_9422627("has_ender_eye", this.m_6256906(Items.ENDER_EYE))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.ENDER_EYE)
            .m_6921980(Items.ENDER_PEARL)
            .m_6921980(Items.BLAZE_POWDER)
            .m_6387205("has_blaze_powder", this.m_6256906(Items.BLAZE_POWDER))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.END_BRICKS, 4)
            .m_4915488('#', Blocks.END_STONE)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_end_stone", this.m_6256906(Blocks.END_STONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.END_CRYSTAL)
            .m_4915488('T', Items.GHAST_TEAR)
            .m_4915488('E', Items.ENDER_EYE)
            .m_4915488('G', Blocks.GLASS)
            .m_9416427("GGG")
            .m_9416427("GEG")
            .m_9416427("GTG")
            .m_9422627("has_ender_eye", this.m_6256906(Items.ENDER_EYE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.END_ROD, 4)
            .m_4915488('#', Items.CHORUS_FRUIT_POPPED)
            .m_4915488('/', Items.BLAZE_ROD)
            .m_9416427("/")
            .m_9416427("#")
            .m_9422627("has_chorus_fruit_popped", this.m_6256906(Items.CHORUS_FRUIT_POPPED))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.FENCE, 3)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.OAK_PLANKS)
            .m_9416427("W#W")
            .m_9416427("W#W")
            .m_8894323("wooden_fence")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.FENCE_GATE)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.OAK_PLANKS)
            .m_9416427("#W#")
            .m_9416427("#W#")
            .m_8894323("wooden_fence_gate")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.FERMENTED_SPIDER_EYE)
            .m_6921980(Items.SPIDER_EYE)
            .m_6921980(Blocks.BROWN_MUSHROOM)
            .m_6921980(Items.SUGAR)
            .m_6387205("has_spider_eye", this.m_6256906(Items.SPIDER_EYE))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.FIRE_CHARGE, 3)
            .m_6921980(Items.GUNPOWDER)
            .m_6921980(Items.BLAZE_POWDER)
            .m_3102491(Ingredient.of(Items.COAL, Items.CHARCOAL))
            .m_6387205("has_blaze_powder", this.m_6256906(Items.BLAZE_POWDER))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.FISHING_ROD)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.STRING)
            .m_9416427("  #")
            .m_9416427(" #X")
            .m_9416427("# X")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.FLINT_AND_STEEL)
            .m_6921980(Items.IRON_INGOT)
            .m_6921980(Items.FLINT)
            .m_6387205("has_flint", this.m_6256906(Items.FLINT))
            .m_6387205("has_obsidian", this.m_6256906(Blocks.OBSIDIAN))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.FLOWER_POT)
            .m_4915488('#', Items.BRICK)
            .m_9416427("# #")
            .m_9416427(" # ")
            .m_9422627("has_brick", this.m_6256906(Items.BRICK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.FURNACE)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427("###")
            .m_9416427("# #")
            .m_9416427("###")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.FURNACE_MINECART)
            .m_4915488('A', Blocks.FURNACE)
            .m_4915488('B', Items.MINECART)
            .m_9416427("A")
            .m_9416427("B")
            .m_9422627("has_minecart", this.m_6256906(Items.MINECART))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.GLASS_BOTTLE, 3)
            .m_4915488('#', Blocks.GLASS)
            .m_9416427("# #")
            .m_9416427(" # ")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GLASS_PANE, 16)
            .m_4915488('#', Blocks.GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.GLOWSTONE)
            .m_4915488('#', Items.GLOWSTONE_DUST)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_glowstone_dust", this.m_6256906(Items.GLOWSTONE_DUST))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_APPLE)
            .m_4915488('#', Items.GOLD_INGOT)
            .m_4915488('X', Items.APPLE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_AXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("XX")
            .m_9416427("X#")
            .m_9416427(" #")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_BOOTS)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_CARROT)
            .m_4915488('#', Items.GOLD_NUGGET)
            .m_4915488('X', Items.CARROT)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_gold_nugget", this.m_6256906(Items.GOLD_NUGGET))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_CHESTPLATE)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("X X")
            .m_9416427("XXX")
            .m_9416427("XXX")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_HELMET)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_HOE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("XX")
            .m_9416427(" #")
            .m_9416427(" #")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_LEGGINGS)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_PICKAXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("XXX")
            .m_9416427(" # ")
            .m_9416427(" # ")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POWERED_RAIL, 6)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("X X")
            .m_9416427("X#X")
            .m_9416427("XRX")
            .m_9422627("has_rail", this.m_6256906(Blocks.RAIL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_SHOVEL)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("X")
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GOLDEN_SWORD)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.GOLD_INGOT)
            .m_9416427("X")
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.GOLD_BLOCK)
            .m_4915488('#', Items.GOLD_INGOT)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_gold_ingot", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.GOLD_INGOT, 9)
            .m_6921980(Blocks.GOLD_BLOCK)
            .m_9804888("gold_ingot")
            .m_6387205("has_at_least_9_gold_ingot", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_INGOT))
            .m_6387205("has_gold_block", this.m_6256906(Blocks.GOLD_BLOCK))
            .m_7023631(consumer, "gold_ingot_from_gold_block");
        C_3944992.m_5320595(Items.GOLD_INGOT)
            .m_4915488('#', Items.GOLD_NUGGET)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("gold_ingot")
            .m_9422627("has_at_least_9_gold_nugget", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_NUGGET))
            .m_3483509(consumer, "gold_ingot_from_nuggets");
        C_7652794.m_3561562(Items.GOLD_NUGGET, 9)
            .m_6921980(Items.GOLD_INGOT)
            .m_6387205("has_at_least_9_gold_nugget", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.GOLD_NUGGET))
            .m_6387205("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_8609558(consumer);
        C_7652794.m_2172643(Blocks.GRANITE)
            .m_6921980(Blocks.DIORITE)
            .m_6921980(Items.QUARTZ)
            .m_6387205("has_quartz", this.m_6256906(Items.QUARTZ))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.GRAY_BANNER)
            .m_4915488('#', Blocks.GRAY_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_gray_wool", this.m_6256906(Blocks.GRAY_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GRAY_BED)
            .m_4915488('#', Blocks.GRAY_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_gray_wool", this.m_6256906(Blocks.GRAY_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.GRAY_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.GRAY_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "gray_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.GRAY_CARPET, 3)
            .m_4915488('#', Blocks.GRAY_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_gray_wool", this.m_6256906(Blocks.GRAY_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GRAY_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_gray_dye", this.m_6256906(Items.GRAY_DYE))
            .m_3483509(consumer, "gray_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.GRAY_CONCRETE_POWDER, 8)
            .m_6921980(Items.GRAY_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.GRAY_DYE, 2)
            .m_6921980(Items.BLACK_DYE)
            .m_6921980(Items.WHITE_DYE)
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_6387205("has_black_dye", this.m_6256906(Items.BLACK_DYE))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.GRAY_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GRAY_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.GRAY_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GRAY_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_gray_dye", this.m_6256906(Items.GRAY_DYE))
            .m_3483509(consumer, "gray_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.GRAY_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.GRAY_WOOL)
            .m_6921980(Items.GRAY_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.GREEN_BANNER)
            .m_4915488('#', Blocks.GREEN_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_green_wool", this.m_6256906(Blocks.GREEN_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.GREEN_BED)
            .m_4915488('#', Blocks.GREEN_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_green_wool", this.m_6256906(Blocks.GREEN_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.GREEN_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.GREEN_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "green_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.GREEN_CARPET, 3)
            .m_4915488('#', Blocks.GREEN_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_green_wool", this.m_6256906(Blocks.GREEN_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GREEN_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.GREEN_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_green_dye", this.m_6256906(Items.GREEN_DYE))
            .m_3483509(consumer, "green_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.GREEN_CONCRETE_POWDER, 8)
            .m_6921980(Items.GREEN_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.GREEN_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.GREEN_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GREEN_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.GREEN_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GREEN_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.GREEN_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_green_dye", this.m_6256906(Items.GREEN_DYE))
            .m_3483509(consumer, "green_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.GREEN_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.GREEN_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.GREEN_WOOL)
            .m_6921980(Items.GREEN_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.HAY)
            .m_4915488('#', Items.WHEAT)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_wheat", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.WHEAT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("##")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.HOPPER)
            .m_4915488('C', Blocks.CHEST)
            .m_4915488('I', Items.IRON_INGOT)
            .m_9416427("I I")
            .m_9416427("ICI")
            .m_9416427(" I ")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.HOPPER_MINECART)
            .m_4915488('A', Blocks.HOPPER)
            .m_4915488('B', Items.MINECART)
            .m_9416427("A")
            .m_9416427("B")
            .m_9422627("has_minecart", this.m_6256906(Items.MINECART))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_AXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("XX")
            .m_9416427("X#")
            .m_9416427(" #")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.IRON_BARS, 16)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.IRON_BLOCK)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_iron_ingot", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_BOOTS)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_CHESTPLATE)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("X X")
            .m_9416427("XXX")
            .m_9416427("XXX")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.IRON_DOOR, 3)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_HELMET)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_HOE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("XX")
            .m_9416427(" #")
            .m_9416427(" #")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.IRON_INGOT, 9)
            .m_6921980(Blocks.IRON_BLOCK)
            .m_9804888("iron_ingot")
            .m_6387205("has_at_least_9_iron_ingot", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_INGOT))
            .m_6387205("has_iron_block", this.m_6256906(Blocks.IRON_BLOCK))
            .m_7023631(consumer, "iron_ingot_from_iron_block");
        C_3944992.m_5320595(Items.IRON_INGOT)
            .m_4915488('#', Items.IRON_NUGGET)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("iron_ingot")
            .m_9422627("has_at_least_9_iron_nugget", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_NUGGET))
            .m_3483509(consumer, "iron_ingot_from_nuggets");
        C_3944992.m_5320595(Items.IRON_LEGGINGS)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.IRON_NUGGET, 9)
            .m_6921980(Items.IRON_INGOT)
            .m_6387205("has_at_least_9_iron_nugget", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.IRON_NUGGET))
            .m_6387205("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.IRON_PICKAXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("XXX")
            .m_9416427(" # ")
            .m_9416427(" # ")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_SHOVEL)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("X")
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.IRON_SWORD)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("X")
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.IRON_TRAPDOOR)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.ITEM_FRAME)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.LEATHER)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_leather", this.m_6256906(Items.LEATHER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.JUKEBOX)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('X', Items.DIAMOND)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_diamond", this.m_6256906(Items.DIAMOND))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.JUNGLE_WOOD, 3)
            .m_4915488('#', Blocks.JUNGLE_LOG)
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("bark")
            .m_9422627("has_log", this.m_6256906(Blocks.JUNGLE_LOG))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.JUNGLE_BOAT)
            .m_4915488('#', Blocks.JUNGLE_PLANKS)
            .m_9416427("# #")
            .m_9416427("###")
            .m_8894323("boat")
            .m_9422627("in_water", this.m_3563200(Blocks.WATER))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.JUNGLE_BUTTON)
            .m_6921980(Blocks.JUNGLE_PLANKS)
            .m_9804888("wooden_button")
            .m_6387205("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.JUNGLE_DOOR, 3)
            .m_4915488('#', Blocks.JUNGLE_PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("wooden_door")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.JUNGLE_FENCE, 3)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.JUNGLE_PLANKS)
            .m_9416427("W#W")
            .m_9416427("W#W")
            .m_8894323("wooden_fence")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.JUNGLE_FENCE_GATE)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.JUNGLE_PLANKS)
            .m_9416427("#W#")
            .m_9416427("#W#")
            .m_8894323("wooden_fence_gate")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.JUNGLE_PLANKS, 4)
            .m_9262276(ItemTags.JUNGLE_LOGS)
            .m_9804888("planks")
            .m_6387205("has_log", this.m_2207642(ItemTags.JUNGLE_LOGS))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.JUNGLE_PRESSURE_PLATE)
            .m_4915488('#', Blocks.JUNGLE_PLANKS)
            .m_9416427("##")
            .m_8894323("wooden_pressure_plate")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.JUNGLE_SLAB, 6)
            .m_4915488('#', Blocks.JUNGLE_PLANKS)
            .m_9416427("###")
            .m_8894323("wooden_slab")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.JUNGLE_STAIRS, 4)
            .m_4915488('#', Blocks.JUNGLE_PLANKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_8894323("wooden_stairs")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.JUNGLE_TRAPDOOR, 2)
            .m_4915488('#', Blocks.JUNGLE_PLANKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("wooden_trapdoor")
            .m_9422627("has_planks", this.m_6256906(Blocks.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LADDER, 3)
            .m_4915488('#', Items.STICK)
            .m_9416427("# #")
            .m_9416427("###")
            .m_9416427("# #")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.LAPIS_BLOCK)
            .m_4915488('#', Items.LAPIS_LAZULI)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_lapis", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.LAPIS_LAZULI))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.LAPIS_LAZULI, 9)
            .m_6921980(Blocks.LAPIS_BLOCK)
            .m_6387205("has_at_least_9_lapis", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.LAPIS_LAZULI))
            .m_6387205("has_lapis_block", this.m_6256906(Blocks.LAPIS_BLOCK))
            .m_8609558(consumer);
        C_3944992.m_8302682(Items.LEAD, 2)
            .m_4915488('~', Items.STRING)
            .m_4915488('O', Items.SLIME_BALL)
            .m_9416427("~~ ")
            .m_9416427("~O ")
            .m_9416427("  ~")
            .m_9422627("has_slime_ball", this.m_6256906(Items.SLIME_BALL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LEATHER)
            .m_4915488('#', Items.RABBIT_HIDE)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_rabbit_hide", this.m_6256906(Items.RABBIT_HIDE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LEATHER_BOOTS)
            .m_4915488('X', Items.LEATHER)
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_leather", this.m_6256906(Items.LEATHER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LEATHER_CHESTPLATE)
            .m_4915488('X', Items.LEATHER)
            .m_9416427("X X")
            .m_9416427("XXX")
            .m_9416427("XXX")
            .m_9422627("has_leather", this.m_6256906(Items.LEATHER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LEATHER_HELMET)
            .m_4915488('X', Items.LEATHER)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9422627("has_leather", this.m_6256906(Items.LEATHER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LEATHER_LEGGINGS)
            .m_4915488('X', Items.LEATHER)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9416427("X X")
            .m_9422627("has_leather", this.m_6256906(Items.LEATHER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LEATHER_HORSE_ARMOR)
            .m_4915488('X', Items.LEATHER)
            .m_9416427("X X")
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9422627("has_leather", this.m_6256906(Items.LEATHER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.LECTERN)
            .m_7322304('S', ItemTags.WOODEN_SLABS)
            .m_4915488('B', Blocks.BOOKSHELF)
            .m_9416427("SSS")
            .m_9416427(" B ")
            .m_9416427(" S ")
            .m_9422627("has_book", this.m_6256906(Items.BOOK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.LEVER)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_4915488('X', Items.STICK)
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LIGHT_BLUE_BANNER)
            .m_4915488('#', Blocks.LIGHT_BLUE_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_light_blue_wool", this.m_6256906(Blocks.LIGHT_BLUE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LIGHT_BLUE_BED)
            .m_4915488('#', Blocks.LIGHT_BLUE_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_light_blue_wool", this.m_6256906(Blocks.LIGHT_BLUE_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.LIGHT_BLUE_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.LIGHT_BLUE_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "light_blue_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.LIGHT_BLUE_CARPET, 3)
            .m_4915488('#', Blocks.LIGHT_BLUE_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_light_blue_wool", this.m_6256906(Blocks.LIGHT_BLUE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIGHT_BLUE_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.LIGHT_BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_light_blue_dye", this.m_6256906(Items.LIGHT_BLUE_DYE))
            .m_3483509(consumer, "light_blue_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.LIGHT_BLUE_CONCRETE_POWDER, 8)
            .m_6921980(Items.LIGHT_BLUE_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.LIGHT_BLUE_DYE)
            .m_6921980(Blocks.BLUE_ORCHID)
            .m_9804888("light_blue_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.BLUE_ORCHID))
            .m_7023631(consumer, "light_blue_dye_from_blue_orchid");
        C_7652794.m_3561562(Items.LIGHT_BLUE_DYE, 2)
            .m_6921980(Items.BLUE_DYE)
            .m_6921980(Items.WHITE_DYE)
            .m_9804888("light_blue_dye")
            .m_6387205("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_7023631(consumer, "light_blue_dye_from_blue_white_dye");
        C_3944992.m_8302682(Blocks.LIGHT_BLUE_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.LIGHT_BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.LIGHT_BLUE_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.LIGHT_BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_light_blue_dye", this.m_6256906(Items.LIGHT_BLUE_DYE))
            .m_3483509(consumer, "light_blue_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.LIGHT_BLUE_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.LIGHT_BLUE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.LIGHT_BLUE_WOOL)
            .m_6921980(Items.LIGHT_BLUE_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.LIGHT_GRAY_BANNER)
            .m_4915488('#', Blocks.LIGHT_GRAY_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_light_gray_wool", this.m_6256906(Blocks.LIGHT_GRAY_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LIGHT_GRAY_BED)
            .m_4915488('#', Blocks.LIGHT_GRAY_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_light_gray_wool", this.m_6256906(Blocks.LIGHT_GRAY_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.LIGHT_GRAY_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.LIGHT_GRAY_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "light_gray_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.LIGHT_GRAY_CARPET, 3)
            .m_4915488('#', Blocks.LIGHT_GRAY_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_light_gray_wool", this.m_6256906(Blocks.LIGHT_GRAY_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIGHT_GRAY_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.LIGHT_GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_light_gray_dye", this.m_6256906(Items.LIGHT_GRAY_DYE))
            .m_3483509(consumer, "light_gray_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.LIGHT_GRAY_CONCRETE_POWDER, 8)
            .m_6921980(Items.LIGHT_GRAY_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.LIGHT_GRAY_DYE)
            .m_6921980(Blocks.AZURE_BLUET)
            .m_9804888("light_gray_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.AZURE_BLUET))
            .m_7023631(consumer, "light_gray_dye_from_azure_bluet");
        C_7652794.m_3561562(Items.LIGHT_GRAY_DYE, 2)
            .m_6921980(Items.GRAY_DYE)
            .m_6921980(Items.WHITE_DYE)
            .m_9804888("light_gray_dye")
            .m_6387205("has_gray_dye", this.m_6256906(Items.GRAY_DYE))
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_7023631(consumer, "light_gray_dye_from_gray_white_dye");
        C_7652794.m_3561562(Items.LIGHT_GRAY_DYE, 3)
            .m_6921980(Items.BLACK_DYE)
            .m_4990792(Items.WHITE_DYE, 2)
            .m_9804888("light_gray_dye")
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_6387205("has_black_dye", this.m_6256906(Items.BLACK_DYE))
            .m_7023631(consumer, "light_gray_dye_from_black_white_dye");
        C_7652794.m_2172643(Items.LIGHT_GRAY_DYE)
            .m_6921980(Blocks.OXEYE_DAISY)
            .m_9804888("light_gray_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.OXEYE_DAISY))
            .m_7023631(consumer, "light_gray_dye_from_oxeye_daisy");
        C_7652794.m_2172643(Items.LIGHT_GRAY_DYE)
            .m_6921980(Blocks.WHITE_TULIP)
            .m_9804888("light_gray_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.WHITE_TULIP))
            .m_7023631(consumer, "light_gray_dye_from_white_tulip");
        C_3944992.m_8302682(Blocks.LIGHT_GRAY_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.LIGHT_GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.LIGHT_GRAY_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.LIGHT_GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_light_gray_dye", this.m_6256906(Items.LIGHT_GRAY_DYE))
            .m_3483509(consumer, "light_gray_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.LIGHT_GRAY_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.LIGHT_GRAY_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.LIGHT_GRAY_WOOL)
            .m_6921980(Items.LIGHT_GRAY_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE)
            .m_4915488('#', Items.GOLD_INGOT)
            .m_9416427("##")
            .m_9422627("has_gold_ingot", this.m_6256906(Items.GOLD_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LIME_BANNER)
            .m_4915488('#', Blocks.LIME_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_lime_wool", this.m_6256906(Blocks.LIME_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.LIME_BED)
            .m_4915488('#', Blocks.LIME_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_lime_wool", this.m_6256906(Blocks.LIME_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.LIME_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.LIME_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "lime_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.LIME_CARPET, 3)
            .m_4915488('#', Blocks.LIME_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_lime_wool", this.m_6256906(Blocks.LIME_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIME_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.LIME_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_lime_dye", this.m_6256906(Items.LIME_DYE))
            .m_3483509(consumer, "lime_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.LIME_CONCRETE_POWDER, 8)
            .m_6921980(Items.LIME_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.LIME_DYE, 2)
            .m_6921980(Items.GREEN_DYE)
            .m_6921980(Items.WHITE_DYE)
            .m_6387205("has_green_dye", this.m_6256906(Items.GREEN_DYE))
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.LIME_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.LIME_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIME_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.LIME_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.LIME_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.LIME_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_lime_dye", this.m_6256906(Items.LIME_DYE))
            .m_3483509(consumer, "lime_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.LIME_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.LIME_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.LIME_WOOL)
            .m_6921980(Items.LIME_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.LIT_PUMPKIN)
            .m_4915488('A', Blocks.CARVED_PUMPKIN)
            .m_4915488('B', Blocks.TORCH)
            .m_9416427("A")
            .m_9416427("B")
            .m_9422627("has_carved_pumpkin", this.m_6256906(Blocks.CARVED_PUMPKIN))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.MAGENTA_BANNER)
            .m_4915488('#', Blocks.MAGENTA_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_magenta_wool", this.m_6256906(Blocks.MAGENTA_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.MAGENTA_BED)
            .m_4915488('#', Blocks.MAGENTA_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_magenta_wool", this.m_6256906(Blocks.MAGENTA_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.MAGENTA_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.MAGENTA_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "magenta_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.MAGENTA_CARPET, 3)
            .m_4915488('#', Blocks.MAGENTA_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_magenta_wool", this.m_6256906(Blocks.MAGENTA_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MAGENTA_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.MAGENTA_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_magenta_dye", this.m_6256906(Items.MAGENTA_DYE))
            .m_3483509(consumer, "magenta_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.MAGENTA_CONCRETE_POWDER, 8)
            .m_6921980(Items.MAGENTA_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.MAGENTA_DYE)
            .m_6921980(Blocks.ALLIUM)
            .m_9804888("magenta_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.ALLIUM))
            .m_7023631(consumer, "magenta_dye_from_allium");
        C_7652794.m_3561562(Items.MAGENTA_DYE, 4)
            .m_6921980(Items.BLUE_DYE)
            .m_4990792(Items.RED_DYE, 2)
            .m_6921980(Items.WHITE_DYE)
            .m_9804888("magenta_dye")
            .m_6387205("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_6387205("has_rose_red", this.m_6256906(Items.RED_DYE))
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_7023631(consumer, "magenta_dye_from_blue_red_white_dye");
        C_7652794.m_3561562(Items.MAGENTA_DYE, 3)
            .m_6921980(Items.BLUE_DYE)
            .m_6921980(Items.RED_DYE)
            .m_6921980(Items.PINK_DYE)
            .m_9804888("magenta_dye")
            .m_6387205("has_pink_dye", this.m_6256906(Items.PINK_DYE))
            .m_6387205("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_6387205("has_red_dye", this.m_6256906(Items.RED_DYE))
            .m_7023631(consumer, "magenta_dye_from_blue_red_pink");
        C_7652794.m_3561562(Items.MAGENTA_DYE, 2)
            .m_6921980(Blocks.LILAC)
            .m_9804888("magenta_dye")
            .m_6387205("has_double_plant", this.m_6256906(Blocks.LILAC))
            .m_7023631(consumer, "magenta_dye_from_lilac");
        C_7652794.m_3561562(Items.MAGENTA_DYE, 2)
            .m_6921980(Items.PURPLE_DYE)
            .m_6921980(Items.PINK_DYE)
            .m_9804888("magenta_dye")
            .m_6387205("has_pink_dye", this.m_6256906(Items.PINK_DYE))
            .m_6387205("has_purple_dye", this.m_6256906(Items.PURPLE_DYE))
            .m_7023631(consumer, "magenta_dye_from_purple_and_pink");
        C_3944992.m_8302682(Blocks.MAGENTA_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.MAGENTA_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MAGENTA_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.MAGENTA_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MAGENTA_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.MAGENTA_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_magenta_dye", this.m_6256906(Items.MAGENTA_DYE))
            .m_3483509(consumer, "magenta_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.MAGENTA_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.MAGENTA_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.MAGENTA_WOOL)
            .m_6921980(Items.MAGENTA_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.MAGMA)
            .m_4915488('#', Items.MAGMA_CREAM)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_magma_cream", this.m_6256906(Items.MAGMA_CREAM))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.MAGMA_CREAM)
            .m_6921980(Items.BLAZE_POWDER)
            .m_6921980(Items.SLIME_BALL)
            .m_6387205("has_blaze_powder", this.m_6256906(Items.BLAZE_POWDER))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.EMPTY_MAP)
            .m_4915488('#', Items.PAPER)
            .m_4915488('X', Items.COMPASS)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_compass", this.m_6256906(Items.COMPASS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.MELON_BLOCK)
            .m_4915488('M', Items.MELON_SLICE)
            .m_9416427("MMM")
            .m_9416427("MMM")
            .m_9416427("MMM")
            .m_9422627("has_melon", this.m_6256906(Items.MELON_SLICE))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.MELON_SEEDS).m_6921980(Items.MELON_SLICE).m_6387205("has_melon", this.m_6256906(Items.MELON_SLICE)).m_8609558(consumer);
        C_3944992.m_5320595(Items.MINECART)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427("# #")
            .m_9416427("###")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.MOSSY_COBBLESTONE)
            .m_6921980(Blocks.COBBLESTONE)
            .m_6921980(Blocks.VINE)
            .m_6387205("has_vine", this.m_6256906(Blocks.VINE))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.MOSSY_COBBLESTONE_WALL, 6)
            .m_4915488('#', Blocks.MOSSY_COBBLESTONE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.MOSSY_STONE_BRICKS)
            .m_6921980(Blocks.STONE_BRICKS)
            .m_6921980(Blocks.VINE)
            .m_6387205("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.MUSHROOM_STEW)
            .m_6921980(Blocks.BROWN_MUSHROOM)
            .m_6921980(Blocks.RED_MUSHROOM)
            .m_6921980(Items.BOWL)
            .m_6387205("has_mushroom_stew", this.m_6256906(Items.MUSHROOM_STEW))
            .m_6387205("has_bowl", this.m_6256906(Items.BOWL))
            .m_6387205("has_brown_mushroom", this.m_6256906(Blocks.BROWN_MUSHROOM))
            .m_6387205("has_red_mushroom", this.m_6256906(Blocks.RED_MUSHROOM))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.NETHER_BRICKS)
            .m_4915488('N', Items.NETHER_BRICK)
            .m_9416427("NN")
            .m_9416427("NN")
            .m_9422627("has_netherbrick", this.m_6256906(Items.NETHER_BRICK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.NETHER_BRICK_FENCE, 6)
            .m_4915488('#', Blocks.NETHER_BRICKS)
            .m_4915488('-', Items.NETHER_BRICK)
            .m_9416427("#-#")
            .m_9416427("#-#")
            .m_9422627("has_nether_brick", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.NETHER_BRICK_SLAB, 6)
            .m_4915488('#', Blocks.NETHER_BRICKS)
            .m_9416427("###")
            .m_9422627("has_nether_brick", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.NETHER_BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.NETHER_BRICKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_nether_brick", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.NETHER_WART_BLOCK)
            .m_4915488('#', Items.NETHER_WART)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_nether_wart", this.m_6256906(Items.NETHER_WART))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.NOTE_BLOCK)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('X', Items.REDSTONE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_redstone", this.m_6256906(Items.REDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.OAK_WOOD, 3)
            .m_4915488('#', Blocks.OAK_LOG)
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("bark")
            .m_9422627("has_log", this.m_6256906(Blocks.OAK_LOG))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.OAK_BUTTON)
            .m_6921980(Blocks.OAK_PLANKS)
            .m_9804888("wooden_button")
            .m_6387205("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_8609558(consumer);
        C_7652794.m_3561562(Blocks.OAK_PLANKS, 4)
            .m_9262276(ItemTags.OAK_LOGS)
            .m_9804888("planks")
            .m_6387205("has_log", this.m_2207642(ItemTags.OAK_LOGS))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.OAK_PRESSURE_PLATE)
            .m_4915488('#', Blocks.OAK_PLANKS)
            .m_9416427("##")
            .m_8894323("wooden_pressure_plate")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.OAK_SLAB, 6)
            .m_4915488('#', Blocks.OAK_PLANKS)
            .m_9416427("###")
            .m_8894323("wooden_slab")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.OAK_STAIRS, 4)
            .m_4915488('#', Blocks.OAK_PLANKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_8894323("wooden_stairs")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.OAK_TRAPDOOR, 2)
            .m_4915488('#', Blocks.OAK_PLANKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("wooden_trapdoor")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.OBSERVER)
            .m_4915488('Q', Items.QUARTZ)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427("###")
            .m_9416427("RRQ")
            .m_9416427("###")
            .m_9422627("has_quartz", this.m_6256906(Items.QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.ORANGE_BANNER)
            .m_4915488('#', Blocks.ORANGE_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_orange_wool", this.m_6256906(Blocks.ORANGE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.ORANGE_BED)
            .m_4915488('#', Blocks.ORANGE_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_orange_wool", this.m_6256906(Blocks.ORANGE_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.ORANGE_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.ORANGE_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "orange_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.ORANGE_CARPET, 3)
            .m_4915488('#', Blocks.ORANGE_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_orange_wool", this.m_6256906(Blocks.ORANGE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ORANGE_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.ORANGE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_oramge_dye", this.m_6256906(Items.ORANGE_DYE))
            .m_3483509(consumer, "orange_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.ORANGE_CONCRETE_POWDER, 8)
            .m_6921980(Items.ORANGE_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.ORANGE_DYE)
            .m_6921980(Blocks.ORANGE_TULIP)
            .m_9804888("orange_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.ORANGE_TULIP))
            .m_7023631(consumer, "orange_dye_from_orange_tulip");
        C_7652794.m_3561562(Items.ORANGE_DYE, 2)
            .m_6921980(Items.RED_DYE)
            .m_6921980(Items.YELLOW_DYE)
            .m_9804888("orange_dye")
            .m_6387205("has_red_dye", this.m_6256906(Items.RED_DYE))
            .m_6387205("has_yellow_dye", this.m_6256906(Items.YELLOW_DYE))
            .m_7023631(consumer, "orange_dye_from_red_yellow");
        C_3944992.m_8302682(Blocks.ORANGE_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.ORANGE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ORANGE_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.ORANGE_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ORANGE_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.ORANGE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_orange_dye", this.m_6256906(Items.ORANGE_DYE))
            .m_3483509(consumer, "orange_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.ORANGE_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.ORANGE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.ORANGE_WOOL)
            .m_6921980(Items.ORANGE_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.PAINTING)
            .m_4915488('#', Items.STICK)
            .m_7921200('X', Ingredient.of(ItemTags.WOOL))
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_wool", this.m_2207642(ItemTags.WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.PAPER, 3)
            .m_4915488('#', Blocks.REEDS)
            .m_9416427("###")
            .m_9422627("has_reeds", this.m_6256906(Blocks.REEDS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.QUARTZ_PILLAR, 2)
            .m_4915488('#', Blocks.QUARTZ_BLOCK)
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_chiseled_quartz_block", this.m_6256906(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_9422627("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9422627("has_quartz_pillar", this.m_6256906(Blocks.QUARTZ_PILLAR))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.PACKED_ICE)
            .m_4990792(Blocks.ICE, 9)
            .m_6387205("has_at_least_9_ice", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Blocks.ICE))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.PINK_BANNER)
            .m_4915488('#', Blocks.PINK_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_pink_wool", this.m_6256906(Blocks.PINK_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.PINK_BED)
            .m_4915488('#', Blocks.PINK_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_pink_wool", this.m_6256906(Blocks.PINK_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.PINK_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.PINK_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "pink_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.PINK_CARPET, 3)
            .m_4915488('#', Blocks.PINK_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_pink_wool", this.m_6256906(Blocks.PINK_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PINK_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.PINK_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_pink_dye", this.m_6256906(Items.PINK_DYE))
            .m_3483509(consumer, "pink_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.PINK_CONCRETE_POWDER, 8)
            .m_6921980(Items.PINK_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.PINK_DYE, 2)
            .m_6921980(Blocks.PEONY)
            .m_9804888("pink_dye")
            .m_6387205("has_double_plant", this.m_6256906(Blocks.PEONY))
            .m_7023631(consumer, "pink_dye_from_peony");
        C_7652794.m_2172643(Items.PINK_DYE)
            .m_6921980(Blocks.PINK_TULIP)
            .m_9804888("pink_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.PINK_TULIP))
            .m_7023631(consumer, "pink_dye_from_pink_tulip");
        C_7652794.m_3561562(Items.PINK_DYE, 2)
            .m_6921980(Items.RED_DYE)
            .m_6921980(Items.WHITE_DYE)
            .m_9804888("pink_dye")
            .m_6387205("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_6387205("has_red_dye", this.m_6256906(Items.RED_DYE))
            .m_7023631(consumer, "pink_dye_from_red_white_dye");
        C_3944992.m_8302682(Blocks.PINK_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.PINK_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PINK_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.PINK_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PINK_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.PINK_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_pink_dye", this.m_6256906(Items.PINK_DYE))
            .m_3483509(consumer, "pink_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.PINK_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.PINK_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.PINK_WOOL)
            .m_6921980(Items.PINK_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.PISTON)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_7322304('T', ItemTags.PLANKS)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("TTT")
            .m_9416427("#X#")
            .m_9416427("#R#")
            .m_9422627("has_redstone", this.m_6256906(Items.REDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_GRANITE, 4)
            .m_4915488('S', Blocks.GRANITE)
            .m_9416427("SS")
            .m_9416427("SS")
            .m_9422627("has_stone", this.m_6256906(Blocks.GRANITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_DIORITE, 4)
            .m_4915488('S', Blocks.DIORITE)
            .m_9416427("SS")
            .m_9416427("SS")
            .m_9422627("has_stone", this.m_6256906(Blocks.DIORITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_ANDESITE, 4)
            .m_4915488('S', Blocks.ANDESITE)
            .m_9416427("SS")
            .m_9416427("SS")
            .m_9422627("has_stone", this.m_6256906(Blocks.ANDESITE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.PRISMARINE)
            .m_4915488('S', Items.PRISMARINE_SHARD)
            .m_9416427("SS")
            .m_9416427("SS")
            .m_9422627("has_prismarine_shard", this.m_6256906(Items.PRISMARINE_SHARD))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.PRISMARINE_BRICKS)
            .m_4915488('S', Items.PRISMARINE_SHARD)
            .m_9416427("SSS")
            .m_9416427("SSS")
            .m_9416427("SSS")
            .m_9422627("has_prismarine_shard", this.m_6256906(Items.PRISMARINE_SHARD))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PRISMARINE_SLAB, 6)
            .m_4915488('#', Blocks.PRISMARINE)
            .m_9416427("###")
            .m_9422627("has_prismarine", this.m_6256906(Blocks.PRISMARINE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PRISMARINE_BRICK_SLAB, 6)
            .m_4915488('#', Blocks.PRISMARINE_BRICKS)
            .m_9416427("###")
            .m_9422627("has_prismarine_bricks", this.m_6256906(Blocks.PRISMARINE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DARK_PRISMARINE_SLAB, 6)
            .m_4915488('#', Blocks.DARK_PRISMARINE)
            .m_9416427("###")
            .m_9422627("has_dark_prismarine", this.m_6256906(Blocks.DARK_PRISMARINE))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.PUMPKIN_PIE)
            .m_6921980(Blocks.PUMPKIN)
            .m_6921980(Items.SUGAR)
            .m_6921980(Items.EGG)
            .m_6387205("has_carved_pumpkin", this.m_6256906(Blocks.CARVED_PUMPKIN))
            .m_6387205("has_pumpkin", this.m_6256906(Blocks.PUMPKIN))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.PUMPKIN_SEEDS, 4).m_6921980(Blocks.PUMPKIN).m_6387205("has_pumpkin", this.m_6256906(Blocks.PUMPKIN)).m_8609558(consumer);
        C_3944992.m_5320595(Items.PURPLE_BANNER)
            .m_4915488('#', Blocks.PURPLE_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_purple_wool", this.m_6256906(Blocks.PURPLE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.PURPLE_BED)
            .m_4915488('#', Blocks.PURPLE_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_purple_wool", this.m_6256906(Blocks.PURPLE_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.PURPLE_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.PURPLE_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "purple_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.PURPLE_CARPET, 3)
            .m_4915488('#', Blocks.PURPLE_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_purple_wool", this.m_6256906(Blocks.PURPLE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PURPLE_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.PURPLE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_purple_dye", this.m_6256906(Items.PURPLE_DYE))
            .m_3483509(consumer, "purple_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.PURPLE_CONCRETE_POWDER, 8)
            .m_6921980(Items.PURPLE_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.PURPLE_DYE, 2)
            .m_6921980(Items.BLUE_DYE)
            .m_6921980(Items.RED_DYE)
            .m_6387205("has_blue_dye", this.m_6256906(Items.BLUE_DYE))
            .m_6387205("has_red_dye", this.m_6256906(Items.RED_DYE))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.SHULKER_BOX)
            .m_4915488('#', Blocks.CHEST)
            .m_4915488('-', Items.SHULKER_SHELL)
            .m_9416427("-")
            .m_9416427("#")
            .m_9416427("-")
            .m_9422627("has_shulker_shell", this.m_6256906(Items.SHULKER_SHELL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PURPLE_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.PURPLE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PURPLE_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.PURPLE_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PURPLE_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.PURPLE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_purple_dye", this.m_6256906(Items.PURPLE_DYE))
            .m_3483509(consumer, "purple_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.PURPLE_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.PURPLE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.PURPLE_WOOL)
            .m_6921980(Items.PURPLE_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.PURPUR_BLOCK, 4)
            .m_4915488('F', Items.CHORUS_FRUIT_POPPED)
            .m_9416427("FF")
            .m_9416427("FF")
            .m_9422627("has_chorus_fruit_popped", this.m_6256906(Items.CHORUS_FRUIT_POPPED))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.PURPUR_PILLAR)
            .m_4915488('#', Blocks.PURPUR_SLAB)
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_purpur_block", this.m_6256906(Blocks.PURPUR_BLOCK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PURPUR_SLAB, 6)
            .m_7921200('#', Ingredient.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR))
            .m_9416427("###")
            .m_9422627("has_purpur_block", this.m_6256906(Blocks.PURPUR_BLOCK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PURPUR_STAIRS, 4)
            .m_7921200('#', Ingredient.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR))
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_purpur_block", this.m_6256906(Blocks.PURPUR_BLOCK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.QUARTZ_BLOCK)
            .m_4915488('#', Items.QUARTZ)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_quartz", this.m_6256906(Items.QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.QUARTZ_SLAB, 6)
            .m_7921200('#', Ingredient.of(Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR))
            .m_9416427("###")
            .m_9422627("has_chiseled_quartz_block", this.m_6256906(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_9422627("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9422627("has_quartz_pillar", this.m_6256906(Blocks.QUARTZ_PILLAR))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.QUARTZ_STAIRS, 4)
            .m_7921200('#', Ingredient.of(Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR))
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_chiseled_quartz_block", this.m_6256906(Blocks.CHISELED_QUARTZ_BLOCK))
            .m_9422627("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9422627("has_quartz_pillar", this.m_6256906(Blocks.QUARTZ_PILLAR))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.RABBIT_STEW)
            .m_6921980(Items.BAKED_POTATO)
            .m_6921980(Items.COOKED_RABBIT)
            .m_6921980(Items.BOWL)
            .m_6921980(Items.CARROT)
            .m_6921980(Blocks.BROWN_MUSHROOM)
            .m_9804888("rabbit_stew")
            .m_6387205("has_cooked_rabbit", this.m_6256906(Items.COOKED_RABBIT))
            .m_7023631(consumer, "rabbit_stew_from_brown_mushroom");
        C_7652794.m_2172643(Items.RABBIT_STEW)
            .m_6921980(Items.BAKED_POTATO)
            .m_6921980(Items.COOKED_RABBIT)
            .m_6921980(Items.BOWL)
            .m_6921980(Items.CARROT)
            .m_6921980(Blocks.RED_MUSHROOM)
            .m_9804888("rabbit_stew")
            .m_6387205("has_cooked_rabbit", this.m_6256906(Items.COOKED_RABBIT))
            .m_7023631(consumer, "rabbit_stew_from_red_mushroom");
        C_3944992.m_8302682(Blocks.RAIL, 16)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.IRON_INGOT)
            .m_9416427("X X")
            .m_9416427("X#X")
            .m_9416427("X X")
            .m_9422627("has_minecart", this.m_6256906(Items.MINECART))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.REDSTONE, 9)
            .m_6921980(Blocks.REDSTONE_BLOCK)
            .m_6387205("has_redstone_block", this.m_6256906(Blocks.REDSTONE_BLOCK))
            .m_6387205("has_at_least_9_redstone", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.REDSTONE))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.REDSTONE_BLOCK)
            .m_4915488('#', Items.REDSTONE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_redstone", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.REDSTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.REDSTONE_LAMP)
            .m_4915488('R', Items.REDSTONE)
            .m_4915488('G', Blocks.GLOWSTONE)
            .m_9416427(" R ")
            .m_9416427("RGR")
            .m_9416427(" R ")
            .m_9422627("has_glowstone", this.m_6256906(Blocks.GLOWSTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.REDSTONE_TORCH)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Items.REDSTONE)
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_redstone", this.m_6256906(Items.REDSTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.RED_BANNER)
            .m_4915488('#', Blocks.RED_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_red_wool", this.m_6256906(Blocks.RED_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.RED_BED)
            .m_4915488('#', Blocks.RED_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_red_wool", this.m_6256906(Blocks.RED_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.RED_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.RED_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "red_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.RED_CARPET, 3)
            .m_4915488('#', Blocks.RED_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_red_wool", this.m_6256906(Blocks.RED_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.RED_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_red_dye", this.m_6256906(Items.RED_DYE))
            .m_3483509(consumer, "red_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.RED_CONCRETE_POWDER, 8)
            .m_6921980(Items.RED_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.RED_DYE)
            .m_6921980(Items.BEETROOT)
            .m_9804888("red_dye")
            .m_6387205("has_beetroot", this.m_6256906(Items.BEETROOT))
            .m_7023631(consumer, "red_dye_from_beetroot");
        C_7652794.m_2172643(Items.RED_DYE)
            .m_6921980(Blocks.POPPY)
            .m_9804888("red_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.POPPY))
            .m_7023631(consumer, "red_dye_from_poppy");
        C_7652794.m_3561562(Items.RED_DYE, 2)
            .m_6921980(Blocks.ROSE_BUSH)
            .m_9804888("red_dye")
            .m_6387205("has_double_plant", this.m_6256906(Blocks.ROSE_BUSH))
            .m_7023631(consumer, "red_dye_from_rose_bush");
        C_7652794.m_2172643(Items.RED_DYE)
            .m_6921980(Blocks.RED_TULIP)
            .m_9804888("red_dye")
            .m_6387205("has_red_flower", this.m_6256906(Blocks.RED_TULIP))
            .m_7023631(consumer, "red_dye_from_tulip");
        C_3944992.m_5320595(Blocks.RED_NETHER_BRICK)
            .m_4915488('W', Items.NETHER_WART)
            .m_4915488('N', Items.NETHER_BRICK)
            .m_9416427("NW")
            .m_9416427("WN")
            .m_9422627("has_nether_wart", this.m_6256906(Items.NETHER_WART))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.RED_SANDSTONE)
            .m_4915488('#', Blocks.RED_SAND)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_sand", this.m_6256906(Blocks.RED_SAND))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_SANDSTONE_SLAB, 6)
            .m_7921200('#', Ingredient.of(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE))
            .m_9416427("###")
            .m_9422627("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9422627("has_chiseled_red_sandstone", this.m_6256906(Blocks.CHISELED_RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.CUT_RED_SANDSTONE_SLAB, 6)
            .m_4915488('#', Blocks.CUT_RED_SANDSTONE)
            .m_9416427("###")
            .m_9422627("has_cut_red_sandstone", this.m_6256906(Blocks.CUT_RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_SANDSTONE_STAIRS, 4)
            .m_7921200('#', Ingredient.of(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE))
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9422627("has_chiseled_red_sandstone", this.m_6256906(Blocks.CHISELED_RED_SANDSTONE))
            .m_9422627("has_cut_red_sandstone", this.m_6256906(Blocks.CUT_RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.RED_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.RED_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.RED_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_red_dye", this.m_6256906(Items.RED_DYE))
            .m_3483509(consumer, "red_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.RED_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.RED_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.RED_WOOL)
            .m_6921980(Items.RED_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.REPEATER)
            .m_4915488('#', Blocks.REDSTONE_TORCH)
            .m_4915488('X', Items.REDSTONE)
            .m_4915488('I', Blocks.STONE)
            .m_9416427("#X#")
            .m_9416427("III")
            .m_9422627("has_redstone_torch", this.m_6256906(Blocks.REDSTONE_TORCH))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SANDSTONE)
            .m_4915488('#', Blocks.SAND)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_sand", this.m_6256906(Blocks.SAND))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SANDSTONE_SLAB, 6)
            .m_7921200('#', Ingredient.of(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE))
            .m_9416427("###")
            .m_9422627("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9422627("has_chiseled_sandstone", this.m_6256906(Blocks.CHISELED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.CUT_SANDSTONE_SLAB, 6)
            .m_4915488('#', Blocks.CUT_SANDSTONE)
            .m_9416427("###")
            .m_9422627("has_cut_sandstone", this.m_6256906(Blocks.CUT_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SANDSTONE_STAIRS, 4)
            .m_7921200('#', Ingredient.of(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE))
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9422627("has_chiseled_sandstone", this.m_6256906(Blocks.CHISELED_SANDSTONE))
            .m_9422627("has_cut_sandstone", this.m_6256906(Blocks.CUT_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SEA_LANTERN)
            .m_4915488('S', Items.PRISMARINE_SHARD)
            .m_4915488('C', Items.PRISMARINE_CRYSTALS)
            .m_9416427("SCS")
            .m_9416427("CCC")
            .m_9416427("SCS")
            .m_9422627("has_prismarine_crystals", this.m_6256906(Items.PRISMARINE_CRYSTALS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.SHEARS)
            .m_4915488('#', Items.IRON_INGOT)
            .m_9416427(" #")
            .m_9416427("# ")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.SHIELD)
            .m_7322304('W', ItemTags.PLANKS)
            .m_4915488('o', Items.IRON_INGOT)
            .m_9416427("WoW")
            .m_9416427("WWW")
            .m_9416427(" W ")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.OAK_SIGN, 3)
            .m_4915488('#', Items.OAK_PLANKS)
            .m_4915488('X', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" X ")
            .m_9422627("has_oak_planks", this.m_6256906(Items.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.SPRUCE_SIGN, 3)
            .m_4915488('#', Items.SPRUCE_PLANKS)
            .m_4915488('X', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" X ")
            .m_9422627("has_spruce_planks", this.m_6256906(Items.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.BIRCH_SIGN, 3)
            .m_4915488('#', Items.BIRCH_PLANKS)
            .m_4915488('X', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" X ")
            .m_9422627("has_birch_planks", this.m_6256906(Items.BIRCH_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.ACACIA_SIGN, 3)
            .m_4915488('#', Items.ACACIA_PLANKS)
            .m_4915488('X', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" X ")
            .m_9422627("has_acacia_planks", this.m_6256906(Items.ACACIA_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.JUNGLE_SIGN, 3)
            .m_4915488('#', Items.JUNGLE_PLANKS)
            .m_4915488('X', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" X ")
            .m_9422627("has_jungle_planks", this.m_6256906(Items.JUNGLE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.DARK_OAK_SIGN, 3)
            .m_4915488('#', Items.DARK_OAK_PLANKS)
            .m_4915488('X', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" X ")
            .m_9422627("has_dark_oak_planks", this.m_6256906(Items.DARK_OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SLIME)
            .m_4915488('#', Items.SLIME_BALL)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_at_least_9_slime_ball", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.SLIME_BALL))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.SLIME_BALL, 9)
            .m_6921980(Blocks.SLIME)
            .m_6387205("has_at_least_9_slime_ball", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.SLIME_BALL))
            .m_6387205("has_slime", this.m_6256906(Blocks.SLIME))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.CUT_RED_SANDSTONE, 4)
            .m_4915488('#', Blocks.RED_SANDSTONE)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.CUT_SANDSTONE, 4)
            .m_4915488('#', Blocks.SANDSTONE)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SNOW)
            .m_4915488('#', Items.SNOWBALL)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_snowball", this.m_6256906(Items.SNOWBALL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SNOW_LAYER, 6)
            .m_4915488('#', Blocks.SNOW)
            .m_9416427("###")
            .m_9422627("has_snowball", this.m_6256906(Items.SNOWBALL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.SPECKLED_MELON)
            .m_4915488('#', Items.GOLD_NUGGET)
            .m_4915488('X', Items.MELON_SLICE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_melon", this.m_6256906(Items.MELON_SLICE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.SPECTRAL_ARROW, 2)
            .m_4915488('#', Items.GLOWSTONE_DUST)
            .m_4915488('X', Items.ARROW)
            .m_9416427(" # ")
            .m_9416427("#X#")
            .m_9416427(" # ")
            .m_9422627("has_glowstone_dust", this.m_6256906(Items.GLOWSTONE_DUST))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SPRUCE_WOOD, 3)
            .m_4915488('#', Blocks.SPRUCE_LOG)
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("bark")
            .m_9422627("has_log", this.m_6256906(Blocks.SPRUCE_LOG))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.SPRUCE_BOAT)
            .m_4915488('#', Blocks.SPRUCE_PLANKS)
            .m_9416427("# #")
            .m_9416427("###")
            .m_8894323("boat")
            .m_9422627("in_water", this.m_3563200(Blocks.WATER))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.SPRUCE_BUTTON)
            .m_6921980(Blocks.SPRUCE_PLANKS)
            .m_9804888("wooden_button")
            .m_6387205("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.SPRUCE_DOOR, 3)
            .m_4915488('#', Blocks.SPRUCE_PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("wooden_door")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SPRUCE_FENCE, 3)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.SPRUCE_PLANKS)
            .m_9416427("W#W")
            .m_9416427("W#W")
            .m_8894323("wooden_fence")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SPRUCE_FENCE_GATE)
            .m_4915488('#', Items.STICK)
            .m_4915488('W', Blocks.SPRUCE_PLANKS)
            .m_9416427("#W#")
            .m_9416427("#W#")
            .m_8894323("wooden_fence_gate")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.SPRUCE_PLANKS, 4)
            .m_9262276(ItemTags.SPRUCE_LOGS)
            .m_9804888("planks")
            .m_6387205("has_log", this.m_2207642(ItemTags.SPRUCE_LOGS))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.SPRUCE_PRESSURE_PLATE)
            .m_4915488('#', Blocks.SPRUCE_PLANKS)
            .m_9416427("##")
            .m_8894323("wooden_pressure_plate")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SPRUCE_SLAB, 6)
            .m_4915488('#', Blocks.SPRUCE_PLANKS)
            .m_9416427("###")
            .m_8894323("wooden_slab")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SPRUCE_STAIRS, 4)
            .m_4915488('#', Blocks.SPRUCE_PLANKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_8894323("wooden_stairs")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SPRUCE_TRAPDOOR, 2)
            .m_4915488('#', Blocks.SPRUCE_PLANKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("wooden_trapdoor")
            .m_9422627("has_planks", this.m_6256906(Blocks.SPRUCE_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.STICK, 4)
            .m_7322304('#', ItemTags.PLANKS)
            .m_9416427("#")
            .m_9416427("#")
            .m_8894323("sticks")
            .m_9422627("has_planks", this.m_2207642(ItemTags.PLANKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Items.STICK, 1)
            .m_4915488('#', Blocks.BAMBOO)
            .m_9416427("#")
            .m_9416427("#")
            .m_8894323("sticks")
            .m_9422627("has_bamboo", this.m_6256906(Blocks.BAMBOO))
            .m_3483509(consumer, "stick_from_bamboo_item");
        C_3944992.m_5320595(Blocks.STICKY_PISTON)
            .m_4915488('P', Blocks.PISTON)
            .m_4915488('S', Items.SLIME_BALL)
            .m_9416427("S")
            .m_9416427("P")
            .m_9422627("has_slime_ball", this.m_6256906(Items.SLIME_BALL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.STONE_BRICKS, 4)
            .m_4915488('#', Blocks.STONE)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_stone", this.m_6256906(Blocks.STONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.STONE_AXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Blocks.COBBLESTONE)
            .m_9416427("XX")
            .m_9416427("X#")
            .m_9416427(" #")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.STONE_BRICK_SLAB, 6)
            .m_4915488('#', Blocks.STONE_BRICKS)
            .m_9416427("###")
            .m_9422627("has_stone_bricks", this.m_2207642(ItemTags.STONE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.STONE_BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.STONE_BRICKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_stone_bricks", this.m_2207642(ItemTags.STONE_BRICKS))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.STONE_BUTTON).m_6921980(Blocks.STONE).m_6387205("has_stone", this.m_6256906(Blocks.STONE)).m_8609558(consumer);
        C_3944992.m_5320595(Items.STONE_HOE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Blocks.COBBLESTONE)
            .m_9416427("XX")
            .m_9416427(" #")
            .m_9416427(" #")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.STONE_PICKAXE)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Blocks.COBBLESTONE)
            .m_9416427("XXX")
            .m_9416427(" # ")
            .m_9416427(" # ")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.STONE_PRESSURE_PLATE)
            .m_4915488('#', Blocks.STONE)
            .m_9416427("##")
            .m_9422627("has_stone", this.m_6256906(Blocks.STONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.STONE_SHOVEL)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Blocks.COBBLESTONE)
            .m_9416427("X")
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.STONE_SLAB, 6)
            .m_4915488('#', Blocks.STONE)
            .m_9416427("###")
            .m_9422627("has_stone", this.m_6256906(Blocks.STONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_STONE_SLAB, 6)
            .m_4915488('#', Blocks.SMOOTH_STONE)
            .m_9416427("###")
            .m_9422627("has_smooth_stone", this.m_6256906(Blocks.SMOOTH_STONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.COBBLESTONE_STAIRS, 4)
            .m_4915488('#', Blocks.COBBLESTONE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.STONE_SWORD)
            .m_4915488('#', Items.STICK)
            .m_4915488('X', Blocks.COBBLESTONE)
            .m_9416427("X")
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.WHITE_WOOL)
            .m_4915488('#', Items.STRING)
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_3483509(consumer, "white_wool_from_string");
        C_7652794.m_2172643(Items.SUGAR).m_6921980(Blocks.REEDS).m_6387205("has_reeds", this.m_6256906(Blocks.REEDS)).m_8609558(consumer);
        C_3944992.m_5320595(Blocks.TNT)
            .m_7921200('#', Ingredient.of(Blocks.SAND, Blocks.RED_SAND))
            .m_4915488('X', Items.GUNPOWDER)
            .m_9416427("X#X")
            .m_9416427("#X#")
            .m_9416427("X#X")
            .m_9422627("has_gunpowder", this.m_6256906(Items.GUNPOWDER))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.TNT_MINECART)
            .m_4915488('A', Blocks.TNT)
            .m_4915488('B', Items.MINECART)
            .m_9416427("A")
            .m_9416427("B")
            .m_9422627("has_minecart", this.m_6256906(Items.MINECART))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.TORCH, 4)
            .m_4915488('#', Items.STICK)
            .m_7921200('X', Ingredient.of(Items.COAL, Items.CHARCOAL))
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_stone_pickaxe", this.m_6256906(Items.STONE_PICKAXE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.LANTERN)
            .m_4915488('#', Items.TORCH)
            .m_4915488('X', Items.IRON_NUGGET)
            .m_9416427("XXX")
            .m_9416427("X#X")
            .m_9416427("XXX")
            .m_9422627("has_iron_nugget", this.m_6256906(Items.IRON_NUGGET))
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.TRAPPED_CHEST)
            .m_6921980(Blocks.CHEST)
            .m_6921980(Blocks.TRIPWIRE_HOOK)
            .m_6387205("has_tripwire_hook", this.m_6256906(Blocks.TRIPWIRE_HOOK))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.TRIPWIRE_HOOK, 2)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('S', Items.STICK)
            .m_4915488('I', Items.IRON_INGOT)
            .m_9416427("I")
            .m_9416427("S")
            .m_9416427("#")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.TURTLE_HELMET)
            .m_4915488('X', Items.SCUTE)
            .m_9416427("XXX")
            .m_9416427("X X")
            .m_9422627("has_scute", this.m_6256906(Items.SCUTE))
            .m_5257642(consumer);
        C_7652794.m_3561562(Items.WHEAT, 9)
            .m_6921980(Blocks.HAY)
            .m_6387205("has_at_least_9_wheat", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.WHEAT))
            .m_6387205("has_hay_block", this.m_6256906(Blocks.HAY))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.WHITE_BANNER)
            .m_4915488('#', Blocks.WHITE_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.WHITE_BED)
            .m_4915488('#', Blocks.WHITE_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.WHITE_CARPET, 3)
            .m_4915488('#', Blocks.WHITE_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_5257642(consumer);
        C_7652794.m_3561562(Blocks.WHITE_CONCRETE_POWDER, 8)
            .m_6921980(Items.WHITE_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.WHITE_DYE)
            .m_6921980(Items.BONE_MEAL)
            .m_9804888("white_dye")
            .m_6387205("has_bone_meal", this.m_6256906(Items.BONE_MEAL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.WHITE_DYE)
            .m_6921980(Blocks.LILY_OF_THE_VALLEY)
            .m_9804888("white_dye")
            .m_6387205("has_white_flower", this.m_6256906(Blocks.LILY_OF_THE_VALLEY))
            .m_7023631(consumer, "white_dye_from_lily_of_the_valley");
        C_3944992.m_8302682(Blocks.WHITE_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.WHITE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.WHITE_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.WHITE_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.WHITE_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.WHITE_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_white_dye", this.m_6256906(Items.WHITE_DYE))
            .m_3483509(consumer, "white_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.WHITE_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.WHITE_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.WOODEN_AXE)
            .m_4915488('#', Items.STICK)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("XX")
            .m_9416427("X#")
            .m_9416427(" #")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.WOODEN_DOOR, 3)
            .m_4915488('#', Blocks.OAK_PLANKS)
            .m_9416427("##")
            .m_9416427("##")
            .m_9416427("##")
            .m_8894323("wooden_door")
            .m_9422627("has_planks", this.m_6256906(Blocks.OAK_PLANKS))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.WOODEN_HOE)
            .m_4915488('#', Items.STICK)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("XX")
            .m_9416427(" #")
            .m_9416427(" #")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.WOODEN_PICKAXE)
            .m_4915488('#', Items.STICK)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("XXX")
            .m_9416427(" # ")
            .m_9416427(" # ")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.WOODEN_SHOVEL)
            .m_4915488('#', Items.STICK)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("X")
            .m_9416427("#")
            .m_9416427("#")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.WOODEN_SWORD)
            .m_4915488('#', Items.STICK)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("X")
            .m_9416427("X")
            .m_9416427("#")
            .m_9422627("has_stick", this.m_6256906(Items.STICK))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.WRITABLE_BOOK)
            .m_6921980(Items.BOOK)
            .m_6921980(Items.INK_SAC)
            .m_6921980(Items.FEATHER)
            .m_6387205("has_book", this.m_6256906(Items.BOOK))
            .m_8609558(consumer);
        C_3944992.m_5320595(Items.YELLOW_BANNER)
            .m_4915488('#', Blocks.YELLOW_WOOL)
            .m_4915488('|', Items.STICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9416427(" | ")
            .m_8894323("banner")
            .m_9422627("has_yellow_wool", this.m_6256906(Blocks.YELLOW_WOOL))
            .m_5257642(consumer);
        C_3944992.m_5320595(Items.YELLOW_BED)
            .m_4915488('#', Blocks.YELLOW_WOOL)
            .m_7322304('X', ItemTags.PLANKS)
            .m_9416427("###")
            .m_9416427("XXX")
            .m_8894323("bed")
            .m_9422627("has_yellow_wool", this.m_6256906(Blocks.YELLOW_WOOL))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.YELLOW_BED)
            .m_6921980(Items.WHITE_BED)
            .m_6921980(Items.YELLOW_DYE)
            .m_9804888("dyed_bed")
            .m_6387205("has_bed", this.m_6256906(Items.WHITE_BED))
            .m_7023631(consumer, "yellow_bed_from_white_bed");
        C_3944992.m_8302682(Blocks.YELLOW_CARPET, 3)
            .m_4915488('#', Blocks.YELLOW_WOOL)
            .m_9416427("##")
            .m_8894323("carpet")
            .m_9422627("has_yellow_wool", this.m_6256906(Blocks.YELLOW_WOOL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.YELLOW_CARPET, 8)
            .m_4915488('#', Blocks.WHITE_CARPET)
            .m_4915488('$', Items.YELLOW_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("carpet")
            .m_9422627("has_white_carpet", this.m_6256906(Blocks.WHITE_CARPET))
            .m_9422627("has_yellow_dye", this.m_6256906(Items.YELLOW_DYE))
            .m_3483509(consumer, "yellow_carpet_from_white_carpet");
        C_7652794.m_3561562(Blocks.YELLOW_CONCRETE_POWDER, 8)
            .m_6921980(Items.YELLOW_DYE)
            .m_4990792(Blocks.SAND, 4)
            .m_4990792(Blocks.GRAVEL, 4)
            .m_9804888("concrete_powder")
            .m_6387205("has_sand", this.m_6256906(Blocks.SAND))
            .m_6387205("has_gravel", this.m_6256906(Blocks.GRAVEL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.YELLOW_DYE)
            .m_6921980(Blocks.DANDELION)
            .m_9804888("yellow_dye")
            .m_6387205("has_yellow_flower", this.m_6256906(Blocks.DANDELION))
            .m_7023631(consumer, "yellow_dye_from_dandelion");
        C_7652794.m_3561562(Items.YELLOW_DYE, 2)
            .m_6921980(Blocks.SUNFLOWER)
            .m_9804888("yellow_dye")
            .m_6387205("has_double_plant", this.m_6256906(Blocks.SUNFLOWER))
            .m_7023631(consumer, "yellow_dye_from_sunflower");
        C_3944992.m_8302682(Blocks.YELLOW_STAINED_GLASS, 8)
            .m_4915488('#', Blocks.GLASS)
            .m_4915488('X', Items.YELLOW_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_glass")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.YELLOW_STAINED_GLASS_PANE, 16)
            .m_4915488('#', Blocks.YELLOW_STAINED_GLASS)
            .m_9416427("###")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass", this.m_6256906(Blocks.GLASS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.YELLOW_STAINED_GLASS_PANE, 8)
            .m_4915488('#', Blocks.GLASS_PANE)
            .m_4915488('$', Items.YELLOW_DYE)
            .m_9416427("###")
            .m_9416427("#$#")
            .m_9416427("###")
            .m_8894323("stained_glass_pane")
            .m_9422627("has_glass_pane", this.m_6256906(Blocks.GLASS_PANE))
            .m_9422627("has_yellow_dye", this.m_6256906(Items.YELLOW_DYE))
            .m_3483509(consumer, "yellow_stained_glass_pane_from_glass_pane");
        C_3944992.m_8302682(Blocks.YELLOW_TERRACOTTA, 8)
            .m_4915488('#', Blocks.HARDENED_CLAY)
            .m_4915488('X', Items.YELLOW_DYE)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_8894323("stained_terracotta")
            .m_9422627("has_terracotta", this.m_6256906(Blocks.HARDENED_CLAY))
            .m_5257642(consumer);
        C_7652794.m_2172643(Blocks.YELLOW_WOOL)
            .m_6921980(Items.YELLOW_DYE)
            .m_6921980(Blocks.WHITE_WOOL)
            .m_9804888("wool")
            .m_6387205("has_white_wool", this.m_6256906(Blocks.WHITE_WOOL))
            .m_8609558(consumer);
        C_7652794.m_3561562(Items.DRIED_KELP, 9)
            .m_6921980(Blocks.DRIED_KELP_BLOCK)
            .m_6387205("has_at_least_9_dried_kelp", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.DRIED_KELP))
            .m_6387205("has_dried_kelp_block", this.m_6256906(Blocks.DRIED_KELP_BLOCK))
            .m_8609558(consumer);
        C_7652794.m_2172643(Blocks.DRIED_KELP_BLOCK)
            .m_4990792(Items.DRIED_KELP, 9)
            .m_6387205("has_at_least_9_dried_kelp", this.m_5561347(NumberPredicate.Ints.ofAtLeast(9), Items.DRIED_KELP))
            .m_6387205("has_dried_kelp_block", this.m_6256906(Blocks.DRIED_KELP_BLOCK))
            .m_8609558(consumer);
        C_3944992.m_5320595(Blocks.CONDUIT)
            .m_4915488('#', Items.NAUTILUS_SHELL)
            .m_4915488('X', Items.HEART_OF_THE_SEA)
            .m_9416427("###")
            .m_9416427("#X#")
            .m_9416427("###")
            .m_9422627("has_nautilus_core", this.m_6256906(Items.HEART_OF_THE_SEA))
            .m_9422627("has_nautilus_shell", this.m_6256906(Items.NAUTILUS_SHELL))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_GRANITE_STAIRS, 4)
            .m_4915488('#', Blocks.POLISHED_GRANITE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_polished_granite", this.m_6256906(Blocks.POLISHED_GRANITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_RED_SANDSTONE_STAIRS, 4)
            .m_4915488('#', Blocks.SMOOTH_RED_SANDSTONE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_smooth_red_sandstone", this.m_6256906(Blocks.SMOOTH_RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MOSSY_STONE_BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.MOSSY_STONE_BRICKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_mossy_stone_bricks", this.m_6256906(Blocks.MOSSY_STONE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_DIORITE_STAIRS, 4)
            .m_4915488('#', Blocks.POLISHED_DIORITE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_polished_diorite", this.m_6256906(Blocks.POLISHED_DIORITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MOSSY_COBBLESTONE_STAIRS, 4)
            .m_4915488('#', Blocks.MOSSY_COBBLESTONE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.END_STONE_BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.END_BRICKS)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_end_stone_bricks", this.m_6256906(Blocks.END_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.STONE_STAIRS, 4)
            .m_4915488('#', Blocks.STONE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_stone", this.m_6256906(Blocks.STONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_SANDSTONE_STAIRS, 4)
            .m_4915488('#', Blocks.SMOOTH_SANDSTONE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_smooth_sandstone", this.m_6256906(Blocks.SMOOTH_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_QUARTZ_STAIRS, 4)
            .m_4915488('#', Blocks.SMOOTH_QUARTZ)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_smooth_quartz", this.m_6256906(Blocks.SMOOTH_QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GRANITE_STAIRS, 4)
            .m_4915488('#', Blocks.GRANITE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ANDESITE_STAIRS, 4)
            .m_4915488('#', Blocks.ANDESITE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_NETHER_BRICK_STAIRS, 4)
            .m_4915488('#', Blocks.RED_NETHER_BRICK)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_red_nether_bricks", this.m_6256906(Blocks.RED_NETHER_BRICK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_ANDESITE_STAIRS, 4)
            .m_4915488('#', Blocks.POLISHED_ANDESITE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_polished_andesite", this.m_6256906(Blocks.POLISHED_ANDESITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DIORITE_STAIRS, 4)
            .m_4915488('#', Blocks.DIORITE)
            .m_9416427("#  ")
            .m_9416427("## ")
            .m_9416427("###")
            .m_9422627("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_GRANITE_SLAB, 6)
            .m_4915488('#', Blocks.POLISHED_GRANITE)
            .m_9416427("###")
            .m_9422627("has_polished_granite", this.m_6256906(Blocks.POLISHED_GRANITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_RED_SANDSTONE_SLAB, 6)
            .m_4915488('#', Blocks.SMOOTH_RED_SANDSTONE)
            .m_9416427("###")
            .m_9422627("has_smooth_red_sandstone", this.m_6256906(Blocks.SMOOTH_RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MOSSY_STONE_BRICK_SLAB, 6)
            .m_4915488('#', Blocks.MOSSY_STONE_BRICKS)
            .m_9416427("###")
            .m_9422627("has_mossy_stone_bricks", this.m_6256906(Blocks.MOSSY_STONE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_DIORITE_SLAB, 6)
            .m_4915488('#', Blocks.POLISHED_DIORITE)
            .m_9416427("###")
            .m_9422627("has_polished_diorite", this.m_6256906(Blocks.POLISHED_DIORITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MOSSY_COBBLESTONE_SLAB, 6)
            .m_4915488('#', Blocks.MOSSY_COBBLESTONE)
            .m_9416427("###")
            .m_9422627("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.END_STONE_BRICK_SLAB, 6)
            .m_4915488('#', Blocks.END_BRICKS)
            .m_9416427("###")
            .m_9422627("has_end_stone_bricks", this.m_6256906(Blocks.END_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_SANDSTONE_SLAB, 6)
            .m_4915488('#', Blocks.SMOOTH_SANDSTONE)
            .m_9416427("###")
            .m_9422627("has_smooth_sandstone", this.m_6256906(Blocks.SMOOTH_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SMOOTH_QUARTZ_SLAB, 6)
            .m_4915488('#', Blocks.SMOOTH_QUARTZ)
            .m_9416427("###")
            .m_9422627("has_smooth_quartz", this.m_6256906(Blocks.SMOOTH_QUARTZ))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GRANITE_SLAB, 6)
            .m_4915488('#', Blocks.GRANITE)
            .m_9416427("###")
            .m_9422627("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ANDESITE_SLAB, 6)
            .m_4915488('#', Blocks.ANDESITE)
            .m_9416427("###")
            .m_9422627("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_NETHER_BRICK_SLAB, 6)
            .m_4915488('#', Blocks.RED_NETHER_BRICK)
            .m_9416427("###")
            .m_9422627("has_red_nether_bricks", this.m_6256906(Blocks.RED_NETHER_BRICK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.POLISHED_ANDESITE_SLAB, 6)
            .m_4915488('#', Blocks.POLISHED_ANDESITE)
            .m_9416427("###")
            .m_9422627("has_polished_andesite", this.m_6256906(Blocks.POLISHED_ANDESITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DIORITE_SLAB, 6)
            .m_4915488('#', Blocks.DIORITE)
            .m_9416427("###")
            .m_9422627("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.BRICK_WALL, 6)
            .m_4915488('#', Blocks.BRICKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_bricks", this.m_6256906(Blocks.BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.PRISMARINE_WALL, 6)
            .m_4915488('#', Blocks.PRISMARINE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_prismarine", this.m_6256906(Blocks.PRISMARINE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_SANDSTONE_WALL, 6)
            .m_4915488('#', Blocks.RED_SANDSTONE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.MOSSY_STONE_BRICK_WALL, 6)
            .m_4915488('#', Blocks.MOSSY_STONE_BRICKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_mossy_stone_bricks", this.m_6256906(Blocks.MOSSY_STONE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.GRANITE_WALL, 6)
            .m_4915488('#', Blocks.GRANITE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.STONE_BRICK_WALL, 6)
            .m_4915488('#', Blocks.STONE_BRICKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_stone_bricks", this.m_6256906(Blocks.STONE_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.NETHER_BRICK_WALL, 6)
            .m_4915488('#', Blocks.NETHER_BRICKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_nether_bricks", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.ANDESITE_WALL, 6)
            .m_4915488('#', Blocks.ANDESITE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.RED_NETHER_BRICK_WALL, 6)
            .m_4915488('#', Blocks.RED_NETHER_BRICK)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_red_nether_bricks", this.m_6256906(Blocks.RED_NETHER_BRICK))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.SANDSTONE_WALL, 6)
            .m_4915488('#', Blocks.SANDSTONE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.END_STONE_BRICK_WALL, 6)
            .m_4915488('#', Blocks.END_BRICKS)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_end_stone_bricks", this.m_6256906(Blocks.END_BRICKS))
            .m_5257642(consumer);
        C_3944992.m_8302682(Blocks.DIORITE_WALL, 6)
            .m_4915488('#', Blocks.DIORITE)
            .m_9416427("###")
            .m_9416427("###")
            .m_9422627("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_5257642(consumer);
        C_7652794.m_2172643(Items.CREEPER_BANNER_PATTERN)
            .m_6921980(Items.PAPER)
            .m_6921980(Items.CREEPER_HEAD)
            .m_6387205("has_creeper_head", this.m_6256906(Items.CREEPER_HEAD))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.SKULL_BANNER_PATTERN)
            .m_6921980(Items.PAPER)
            .m_6921980(Items.WITHER_SKELETON_SKULL)
            .m_6387205("has_wither_skeleton_skull", this.m_6256906(Items.WITHER_SKELETON_SKULL))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.FLOWER_BANNER_PATTERN)
            .m_6921980(Items.PAPER)
            .m_6921980(Blocks.OXEYE_DAISY)
            .m_6387205("has_oxeye_daisy", this.m_6256906(Blocks.OXEYE_DAISY))
            .m_8609558(consumer);
        C_7652794.m_2172643(Items.MOJANG_BANNER_PATTERN)
            .m_6921980(Items.PAPER)
            .m_6921980(Items.ENCHANTED_GOLDEN_APPLE)
            .m_6387205("has_enchanted_golden_apple", this.m_6256906(Items.ENCHANTED_GOLDEN_APPLE))
            .m_8609558(consumer);
        C_3944992.m_8302682(Blocks.SCAFFOLDING, 6)
            .m_4915488('~', Items.STRING)
            .m_4915488('I', Blocks.BAMBOO)
            .m_9416427("I~I")
            .m_9416427("I I")
            .m_9416427("I I")
            .m_9422627("has_bamboo", this.m_6256906(Blocks.BAMBOO))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.GRINDSTONE)
            .m_4915488('I', Items.STICK)
            .m_4915488('-', Blocks.STONE_SLAB)
            .m_7322304('#', ItemTags.PLANKS)
            .m_9416427("I-I")
            .m_9416427("# #")
            .m_9422627("has_stone_slab", this.m_6256906(Blocks.STONE_SLAB))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.BLAST_FURNACE)
            .m_4915488('#', Blocks.SMOOTH_STONE)
            .m_4915488('X', Blocks.FURNACE)
            .m_4915488('I', Items.IRON_INGOT)
            .m_9416427("III")
            .m_9416427("IXI")
            .m_9416427("###")
            .m_9422627("has_smooth_stone", this.m_6256906(Blocks.SMOOTH_STONE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SMOKER)
            .m_7322304('#', ItemTags.LOGS)
            .m_4915488('X', Blocks.FURNACE)
            .m_9416427(" # ")
            .m_9416427("#X#")
            .m_9416427(" # ")
            .m_9422627("has_furnace", this.m_6256906(Blocks.FURNACE))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.CARTOGRAPHY_TABLE)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('@', Items.PAPER)
            .m_9416427("@@")
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_string", this.m_6256906(Items.STRING))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.SMITHING_TABLE)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('@', Items.IRON_INGOT)
            .m_9416427("@@")
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_iron_ingot", this.m_6256906(Items.IRON_INGOT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.FLETCHING_TABLE)
            .m_7322304('#', ItemTags.PLANKS)
            .m_4915488('@', Items.FLINT)
            .m_9416427("@@")
            .m_9416427("##")
            .m_9416427("##")
            .m_9422627("has_flint", this.m_6256906(Items.FLINT))
            .m_5257642(consumer);
        C_3944992.m_5320595(Blocks.STONECUTTER)
            .m_4915488('I', Items.IRON_INGOT)
            .m_4915488('#', Blocks.STONE)
            .m_9416427(" I ")
            .m_9416427("###")
            .m_9422627("has_stone", this.m_6256906(Blocks.STONE))
            .m_5257642(consumer);
        C_5668481.m_6582269(RecipeSerializers.DYE_ARMOR).m_3522366(consumer, "armor_dye");
        C_5668481.m_6582269(RecipeSerializers.BANNER_DUPLICATE).m_3522366(consumer, "banner_duplicate");
        C_5668481.m_6582269(RecipeSerializers.CLONE_BOOK).m_3522366(consumer, "book_cloning");
        C_5668481.m_6582269(RecipeSerializers.FIREWORKS).m_3522366(consumer, "firework_rocket");
        C_5668481.m_6582269(RecipeSerializers.FIREWORKS_STAR).m_3522366(consumer, "firework_star");
        C_5668481.m_6582269(RecipeSerializers.FIREWORKS_STAR_FADE).m_3522366(consumer, "firework_star_fade");
        C_5668481.m_6582269(RecipeSerializers.CLONE_MAP).m_3522366(consumer, "map_cloning");
        C_5668481.m_6582269(RecipeSerializers.UPSCALE_MAP).m_3522366(consumer, "map_extending");
        C_5668481.m_6582269(RecipeSerializers.REPAIR_ITEM).m_3522366(consumer, "repair_item");
        C_5668481.m_6582269(RecipeSerializers.SHIELD_DECORATION).m_3522366(consumer, "shield_decoration");
        C_5668481.m_6582269(RecipeSerializers.SHULKER_BOX_COLORING).m_3522366(consumer, "shulker_box_coloring");
        C_5668481.m_6582269(RecipeSerializers.TIPPED_ARROW).m_3522366(consumer, "tipped_arrow");
        C_5668481.m_6582269(RecipeSerializers.SUSPICIOUS_STEW).m_3522366(consumer, "suspicious_stew");
        C_3861755.m_1478582(Ingredient.of(Items.POTATO), Items.BAKED_POTATO, 0.35F, 200)
            .m_7390005("has_potato", this.m_6256906(Items.POTATO))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.CLAY_BALL), Items.BRICK, 0.3F, 200)
            .m_7390005("has_clay_ball", this.m_6256906(Items.CLAY_BALL))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(ItemTags.LOGS), Items.CHARCOAL, 0.15F, 200).m_7390005("has_log", this.m_2207642(ItemTags.LOGS)).m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.CHORUS_FRUIT), Items.CHORUS_FRUIT_POPPED, 0.1F, 200)
            .m_7390005("has_chorus_fruit", this.m_6256906(Items.CHORUS_FRUIT))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.COAL_ORE.asItem()), Items.COAL, 0.1F, 200)
            .m_7390005("has_coal_ore", this.m_6256906(Blocks.COAL_ORE))
            .m_2155823(consumer, "coal_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Items.BEEF), Items.COOKED_BEEF, 0.35F, 200).m_7390005("has_beef", this.m_6256906(Items.BEEF)).m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.CHICKEN), Items.COOKED_CHICKEN, 0.35F, 200)
            .m_7390005("has_chicken", this.m_6256906(Items.CHICKEN))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.COD), Items.COOKED_COD, 0.35F, 200).m_7390005("has_cod", this.m_6256906(Items.COD)).m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.KELP), Items.DRIED_KELP, 0.1F, 200)
            .m_7390005("has_kelp", this.m_6256906(Blocks.KELP))
            .m_2155823(consumer, "dried_kelp_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Items.SALMON), Items.COOKED_SALMON, 0.35F, 200)
            .m_7390005("has_salmon", this.m_6256906(Items.SALMON))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.MUTTON), Items.COOKED_MUTTON, 0.35F, 200)
            .m_7390005("has_mutton", this.m_6256906(Items.MUTTON))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.PORKCHOP), Items.COOKED_PORKCHOP, 0.35F, 200)
            .m_7390005("has_porkchop", this.m_6256906(Items.PORKCHOP))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Items.RABBIT), Items.COOKED_RABBIT, 0.35F, 200)
            .m_7390005("has_rabbit", this.m_6256906(Items.RABBIT))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.DIAMOND_ORE.asItem()), Items.DIAMOND, 1.0F, 200)
            .m_7390005("has_diamond_ore", this.m_6256906(Blocks.DIAMOND_ORE))
            .m_2155823(consumer, "diamond_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Blocks.LAPIS_ORE.asItem()), Items.LAPIS_LAZULI, 0.2F, 200)
            .m_7390005("has_lapis_ore", this.m_6256906(Blocks.LAPIS_ORE))
            .m_2155823(consumer, "lapis_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Blocks.EMERALD_ORE.asItem()), Items.EMERALD, 1.0F, 200)
            .m_7390005("has_emerald_ore", this.m_6256906(Blocks.EMERALD_ORE))
            .m_2155823(consumer, "emerald_from_smelting");
        C_3861755.m_1478582(Ingredient.of(ItemTags.SAND), Blocks.GLASS.asItem(), 0.1F, 200)
            .m_7390005("has_sand", this.m_2207642(ItemTags.SAND))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.GOLD_ORE.asItem()), Items.GOLD_INGOT, 1.0F, 200)
            .m_7390005("has_gold_ore", this.m_6256906(Blocks.GOLD_ORE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.SEA_PICKLE.asItem()), Items.LIME_DYE, 0.1F, 200)
            .m_7390005("has_sea_pickle", this.m_6256906(Blocks.SEA_PICKLE))
            .m_2155823(consumer, "lime_dye_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Blocks.CACTUS.asItem()), Items.GREEN_DYE, 1.0F, 200)
            .m_7390005("has_cactus", this.m_6256906(Blocks.CACTUS))
            .m_6989539(consumer);
        C_3861755.m_1478582(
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
            .m_7390005("has_golden_pickaxe", this.m_6256906(Items.GOLDEN_PICKAXE))
            .m_7390005("has_golden_shovel", this.m_6256906(Items.GOLDEN_SHOVEL))
            .m_7390005("has_golden_axe", this.m_6256906(Items.GOLDEN_AXE))
            .m_7390005("has_golden_hoe", this.m_6256906(Items.GOLDEN_HOE))
            .m_7390005("has_golden_sword", this.m_6256906(Items.GOLDEN_SWORD))
            .m_7390005("has_golden_helmet", this.m_6256906(Items.GOLDEN_HELMET))
            .m_7390005("has_golden_chestplate", this.m_6256906(Items.GOLDEN_CHESTPLATE))
            .m_7390005("has_golden_leggings", this.m_6256906(Items.GOLDEN_LEGGINGS))
            .m_7390005("has_golden_boots", this.m_6256906(Items.GOLDEN_BOOTS))
            .m_7390005("has_golden_horse_armor", this.m_6256906(Items.GOLDEN_HORSE_ARMOR))
            .m_2155823(consumer, "gold_nugget_from_smelting");
        C_3861755.m_1478582(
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
            .m_7390005("has_iron_pickaxe", this.m_6256906(Items.IRON_PICKAXE))
            .m_7390005("has_iron_shovel", this.m_6256906(Items.IRON_SHOVEL))
            .m_7390005("has_iron_axe", this.m_6256906(Items.IRON_AXE))
            .m_7390005("has_iron_hoe", this.m_6256906(Items.IRON_HOE))
            .m_7390005("has_iron_sword", this.m_6256906(Items.IRON_SWORD))
            .m_7390005("has_iron_helmet", this.m_6256906(Items.IRON_HELMET))
            .m_7390005("has_iron_chestplate", this.m_6256906(Items.IRON_CHESTPLATE))
            .m_7390005("has_iron_leggings", this.m_6256906(Items.IRON_LEGGINGS))
            .m_7390005("has_iron_boots", this.m_6256906(Items.IRON_BOOTS))
            .m_7390005("has_iron_horse_armor", this.m_6256906(Items.IRON_HORSE_ARMOR))
            .m_7390005("has_chainmail_helmet", this.m_6256906(Items.CHAINMAIL_HELMET))
            .m_7390005("has_chainmail_chestplate", this.m_6256906(Items.CHAINMAIL_CHESTPLATE))
            .m_7390005("has_chainmail_leggings", this.m_6256906(Items.CHAINMAIL_LEGGINGS))
            .m_7390005("has_chainmail_boots", this.m_6256906(Items.CHAINMAIL_BOOTS))
            .m_2155823(consumer, "iron_nugget_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Blocks.IRON_ORE.asItem()), Items.IRON_INGOT, 0.7F, 200)
            .m_7390005("has_iron_ore", this.m_6256906(Blocks.IRON_ORE.asItem()))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.CLAY), Blocks.HARDENED_CLAY.asItem(), 0.35F, 200)
            .m_7390005("has_clay_block", this.m_6256906(Blocks.CLAY))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.NETHERRACK), Items.NETHER_BRICK, 0.1F, 200)
            .m_7390005("has_netherrack", this.m_6256906(Blocks.NETHERRACK))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.QUARTZ_ORE), Items.QUARTZ, 0.2F, 200)
            .m_7390005("has_nether_quartz_ore", this.m_6256906(Blocks.QUARTZ_ORE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.REDSTONE_ORE), Items.REDSTONE, 0.7F, 200)
            .m_7390005("has_redstone_ore", this.m_6256906(Blocks.REDSTONE_ORE))
            .m_2155823(consumer, "redstone_from_smelting");
        C_3861755.m_1478582(Ingredient.of(Blocks.WET_SPONGE), Blocks.SPONGE.asItem(), 0.15F, 200)
            .m_7390005("has_wet_sponge", this.m_6256906(Blocks.WET_SPONGE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.COBBLESTONE), Blocks.STONE.asItem(), 0.1F, 200)
            .m_7390005("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.STONE), Blocks.SMOOTH_STONE.asItem(), 0.1F, 200)
            .m_7390005("has_stone", this.m_6256906(Blocks.STONE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.SANDSTONE), Blocks.SMOOTH_SANDSTONE.asItem(), 0.1F, 200)
            .m_7390005("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.SMOOTH_RED_SANDSTONE.asItem(), 0.1F, 200)
            .m_7390005("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.SMOOTH_QUARTZ.asItem(), 0.1F, 200)
            .m_7390005("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.STONE_BRICKS), Blocks.CRACKED_STONE_BRICKS.asItem(), 0.1F, 200)
            .m_7390005("has_stone_bricks", this.m_6256906(Blocks.STONE_BRICKS))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.BLACK_TERRACOTTA), Blocks.BLACK_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_black_terracotta", this.m_6256906(Blocks.BLACK_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.BLUE_TERRACOTTA), Blocks.BLUE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_blue_terracotta", this.m_6256906(Blocks.BLUE_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.BROWN_TERRACOTTA), Blocks.BROWN_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_brown_terracotta", this.m_6256906(Blocks.BROWN_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.CYAN_TERRACOTTA), Blocks.CYAN_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_cyan_terracotta", this.m_6256906(Blocks.CYAN_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.GRAY_TERRACOTTA), Blocks.GRAY_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_gray_terracotta", this.m_6256906(Blocks.GRAY_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.GREEN_TERRACOTTA), Blocks.GREEN_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_green_terracotta", this.m_6256906(Blocks.GREEN_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.LIGHT_BLUE_TERRACOTTA), Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_light_blue_terracotta", this.m_6256906(Blocks.LIGHT_BLUE_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.LIGHT_GRAY_TERRACOTTA), Blocks.SILVER_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_light_gray_terracotta", this.m_6256906(Blocks.LIGHT_GRAY_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.LIME_TERRACOTTA), Blocks.LIME_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_lime_terracotta", this.m_6256906(Blocks.LIME_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.MAGENTA_TERRACOTTA), Blocks.MAGENTA_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_magenta_terracotta", this.m_6256906(Blocks.MAGENTA_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.ORANGE_TERRACOTTA), Blocks.ORANGE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_orange_terracotta", this.m_6256906(Blocks.ORANGE_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.PINK_TERRACOTTA), Blocks.PINK_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_pink_terracotta", this.m_6256906(Blocks.PINK_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.PURPLE_TERRACOTTA), Blocks.PURPLE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_purple_terracotta", this.m_6256906(Blocks.PURPLE_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.RED_TERRACOTTA), Blocks.RED_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_red_terracotta", this.m_6256906(Blocks.RED_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.WHITE_TERRACOTTA), Blocks.WHITE_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_white_terracotta", this.m_6256906(Blocks.WHITE_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_1478582(Ingredient.of(Blocks.YELLOW_TERRACOTTA), Blocks.YELLOW_GLAZED_TERRACOTTA.asItem(), 0.1F, 200)
            .m_7390005("has_yellow_terracotta", this.m_6256906(Blocks.YELLOW_TERRACOTTA))
            .m_6989539(consumer);
        C_3861755.m_5421162(Ingredient.of(Blocks.IRON_ORE.asItem()), Items.IRON_INGOT, 0.7F, 100)
            .m_7390005("has_iron_ore", this.m_6256906(Blocks.IRON_ORE.asItem()))
            .m_2155823(consumer, "iron_ingot_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.GOLD_ORE.asItem()), Items.GOLD_INGOT, 1.0F, 100)
            .m_7390005("has_gold_ore", this.m_6256906(Blocks.GOLD_ORE))
            .m_2155823(consumer, "gold_ingot_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.DIAMOND_ORE.asItem()), Items.DIAMOND, 1.0F, 100)
            .m_7390005("has_diamond_ore", this.m_6256906(Blocks.DIAMOND_ORE))
            .m_2155823(consumer, "diamond_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.LAPIS_ORE.asItem()), Items.LAPIS_LAZULI, 0.2F, 100)
            .m_7390005("has_lapis_ore", this.m_6256906(Blocks.LAPIS_ORE))
            .m_2155823(consumer, "lapis_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.REDSTONE_ORE), Items.REDSTONE, 0.7F, 100)
            .m_7390005("has_redstone_ore", this.m_6256906(Blocks.REDSTONE_ORE))
            .m_2155823(consumer, "redstone_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.COAL_ORE.asItem()), Items.COAL, 0.1F, 100)
            .m_7390005("has_coal_ore", this.m_6256906(Blocks.COAL_ORE))
            .m_2155823(consumer, "coal_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.EMERALD_ORE.asItem()), Items.EMERALD, 1.0F, 100)
            .m_7390005("has_emerald_ore", this.m_6256906(Blocks.EMERALD_ORE))
            .m_2155823(consumer, "emerald_from_blasting");
        C_3861755.m_5421162(Ingredient.of(Blocks.QUARTZ_ORE), Items.QUARTZ, 0.2F, 100)
            .m_7390005("has_nether_quartz_ore", this.m_6256906(Blocks.QUARTZ_ORE))
            .m_2155823(consumer, "quartz_from_blasting");
        C_3861755.m_5421162(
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
            .m_7390005("has_golden_pickaxe", this.m_6256906(Items.GOLDEN_PICKAXE))
            .m_7390005("has_golden_shovel", this.m_6256906(Items.GOLDEN_SHOVEL))
            .m_7390005("has_golden_axe", this.m_6256906(Items.GOLDEN_AXE))
            .m_7390005("has_golden_hoe", this.m_6256906(Items.GOLDEN_HOE))
            .m_7390005("has_golden_sword", this.m_6256906(Items.GOLDEN_SWORD))
            .m_7390005("has_golden_helmet", this.m_6256906(Items.GOLDEN_HELMET))
            .m_7390005("has_golden_chestplate", this.m_6256906(Items.GOLDEN_CHESTPLATE))
            .m_7390005("has_golden_leggings", this.m_6256906(Items.GOLDEN_LEGGINGS))
            .m_7390005("has_golden_boots", this.m_6256906(Items.GOLDEN_BOOTS))
            .m_7390005("has_golden_horse_armor", this.m_6256906(Items.GOLDEN_HORSE_ARMOR))
            .m_2155823(consumer, "gold_nugget_from_blasting");
        C_3861755.m_5421162(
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
            .m_7390005("has_iron_pickaxe", this.m_6256906(Items.IRON_PICKAXE))
            .m_7390005("has_iron_shovel", this.m_6256906(Items.IRON_SHOVEL))
            .m_7390005("has_iron_axe", this.m_6256906(Items.IRON_AXE))
            .m_7390005("has_iron_hoe", this.m_6256906(Items.IRON_HOE))
            .m_7390005("has_iron_sword", this.m_6256906(Items.IRON_SWORD))
            .m_7390005("has_iron_helmet", this.m_6256906(Items.IRON_HELMET))
            .m_7390005("has_iron_chestplate", this.m_6256906(Items.IRON_CHESTPLATE))
            .m_7390005("has_iron_leggings", this.m_6256906(Items.IRON_LEGGINGS))
            .m_7390005("has_iron_boots", this.m_6256906(Items.IRON_BOOTS))
            .m_7390005("has_iron_horse_armor", this.m_6256906(Items.IRON_HORSE_ARMOR))
            .m_7390005("has_chainmail_helmet", this.m_6256906(Items.CHAINMAIL_HELMET))
            .m_7390005("has_chainmail_chestplate", this.m_6256906(Items.CHAINMAIL_CHESTPLATE))
            .m_7390005("has_chainmail_leggings", this.m_6256906(Items.CHAINMAIL_LEGGINGS))
            .m_7390005("has_chainmail_boots", this.m_6256906(Items.CHAINMAIL_BOOTS))
            .m_2155823(consumer, "iron_nugget_from_blasting");
        this.m_6778192(consumer, "smoking", RecipeSerializers.SMOKING, 100);
        this.m_6778192(consumer, "campfire_cooking", RecipeSerializers.CAMPFIRE, 600);
        C_3234215.m_7942148(Ingredient.of(Blocks.STONE), Blocks.STONE_SLAB, 2)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "stone_slab_from_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE), Blocks.STONE_STAIRS)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "stone_stairs_from_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICKS)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "stone_bricks_from_stone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICK_SLAB, 2)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "stone_brick_slab_from_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICK_STAIRS)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "stone_brick_stairs_from_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE), Blocks.CHISELED_STONE_BRICKS)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "chiseled_stone_bricks_stone_from_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE), Blocks.STONE_BRICK_WALL)
            .m_2992599("has_stone", this.m_6256906(Blocks.STONE))
            .m_9541290(consumer, "stone_brick_walls_from_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SANDSTONE), Blocks.CUT_SANDSTONE)
            .m_2992599("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "cut_sandstone_from_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.SANDSTONE), Blocks.SANDSTONE_SLAB, 2)
            .m_2992599("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "sandstone_slab_from_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.SANDSTONE), Blocks.CUT_SANDSTONE_SLAB, 2)
            .m_2992599("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "cut_sandstone_slab_from_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.CUT_SANDSTONE), Blocks.CUT_SANDSTONE_SLAB, 2)
            .m_2992599("has_cut_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "cut_sandstone_slab_from_cut_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SANDSTONE), Blocks.SANDSTONE_STAIRS)
            .m_2992599("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "sandstone_stairs_from_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SANDSTONE), Blocks.SANDSTONE_WALL)
            .m_2992599("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "sandstone_wall_from_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SANDSTONE), Blocks.CHISELED_SANDSTONE)
            .m_2992599("has_sandstone", this.m_6256906(Blocks.SANDSTONE))
            .m_9541290(consumer, "chiseled_sandstone_from_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.CUT_RED_SANDSTONE)
            .m_2992599("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "cut_red_sandstone_from_red_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.RED_SANDSTONE_SLAB, 2)
            .m_2992599("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "red_sandstone_slab_from_red_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.CUT_RED_SANDSTONE_SLAB, 2)
            .m_2992599("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "cut_red_sandstone_slab_from_red_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.CUT_RED_SANDSTONE), Blocks.CUT_RED_SANDSTONE_SLAB, 2)
            .m_2992599("has_cut_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "cut_red_sandstone_slab_from_cut_red_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.RED_SANDSTONE_STAIRS)
            .m_2992599("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "red_sandstone_stairs_from_red_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.RED_SANDSTONE_WALL)
            .m_2992599("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "red_sandstone_wall_from_red_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.RED_SANDSTONE), Blocks.CHISELED_RED_SANDSTONE)
            .m_2992599("has_red_sandstone", this.m_6256906(Blocks.RED_SANDSTONE))
            .m_9541290(consumer, "chiseled_red_sandstone_from_red_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.QUARTZ_SLAB, 2)
            .m_2992599("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9541290(consumer, "quartz_slab_from_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.QUARTZ_STAIRS)
            .m_2992599("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9541290(consumer, "quartz_stairs_from_quartz_block_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.QUARTZ_PILLAR)
            .m_2992599("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9541290(consumer, "quartz_pillar_from_quartz_block_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.QUARTZ_BLOCK), Blocks.CHISELED_QUARTZ_BLOCK)
            .m_2992599("has_quartz_block", this.m_6256906(Blocks.QUARTZ_BLOCK))
            .m_9541290(consumer, "chiseled_quartz_block_from_quartz_block_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.COBBLESTONE), Blocks.COBBLESTONE_STAIRS)
            .m_2992599("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_9541290(consumer, "cobblestone_stairs_from_cobblestone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.COBBLESTONE), Blocks.COBBLESTONE_SLAB, 2)
            .m_2992599("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_9541290(consumer, "cobblestone_slab_from_cobblestone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.COBBLESTONE), Blocks.COBBLESTONE_WALL)
            .m_2992599("has_cobblestone", this.m_6256906(Blocks.COBBLESTONE))
            .m_9541290(consumer, "cobblestone_wall_from_cobblestone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_SLAB, 2)
            .m_2992599("has_stone_bricks", this.m_6256906(Blocks.STONE_BRICKS))
            .m_9541290(consumer, "stone_brick_slab_from_stone_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_STAIRS)
            .m_2992599("has_stone_bricks", this.m_6256906(Blocks.STONE_BRICKS))
            .m_9541290(consumer, "stone_brick_stairs_from_stone_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_WALL)
            .m_2992599("has_stone_bricks", this.m_6256906(Blocks.STONE_BRICKS))
            .m_9541290(consumer, "stone_brick_wall_from_stone_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.STONE_BRICKS), Blocks.CHISELED_STONE_BRICKS)
            .m_2992599("has_stone_bricks", this.m_6256906(Blocks.STONE_BRICKS))
            .m_9541290(consumer, "chiseled_stone_bricks_from_stone_bricks_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.BRICKS), Blocks.BRICK_SLAB, 2)
            .m_2992599("has_bricks", this.m_6256906(Blocks.BRICKS))
            .m_9541290(consumer, "brick_slab_from_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.BRICKS), Blocks.BRICK_STAIRS)
            .m_2992599("has_bricks", this.m_6256906(Blocks.BRICKS))
            .m_9541290(consumer, "brick_stairs_from_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.BRICKS), Blocks.BRICK_WALL)
            .m_2992599("has_bricks", this.m_6256906(Blocks.BRICKS))
            .m_9541290(consumer, "brick_wall_from_bricks_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_SLAB, 2)
            .m_2992599("has_nether_bricks", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_9541290(consumer, "nether_brick_slab_from_nether_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_STAIRS)
            .m_2992599("has_nether_bricks", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_9541290(consumer, "nether_brick_stairs_from_nether_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_WALL)
            .m_2992599("has_nether_bricks", this.m_6256906(Blocks.NETHER_BRICKS))
            .m_9541290(consumer, "nether_brick_wall_from_nether_bricks_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.RED_NETHER_BRICK), Blocks.RED_NETHER_BRICK_SLAB, 2)
            .m_2992599("has_nether_bricks", this.m_6256906(Blocks.RED_NETHER_BRICK))
            .m_9541290(consumer, "red_nether_brick_slab_from_red_nether_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.RED_NETHER_BRICK), Blocks.RED_NETHER_BRICK_STAIRS)
            .m_2992599("has_nether_bricks", this.m_6256906(Blocks.RED_NETHER_BRICK))
            .m_9541290(consumer, "red_nether_brick_stairs_from_red_nether_bricks_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.RED_NETHER_BRICK), Blocks.RED_NETHER_BRICK_WALL)
            .m_2992599("has_nether_bricks", this.m_6256906(Blocks.RED_NETHER_BRICK))
            .m_9541290(consumer, "red_nether_brick_wall_from_red_nether_bricks_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.PURPUR_BLOCK), Blocks.PURPUR_SLAB, 2)
            .m_2992599("has_purpur_block", this.m_6256906(Blocks.PURPUR_BLOCK))
            .m_9541290(consumer, "purpur_slab_from_purpur_block_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.PURPUR_BLOCK), Blocks.PURPUR_STAIRS)
            .m_2992599("has_purpur_block", this.m_6256906(Blocks.PURPUR_BLOCK))
            .m_9541290(consumer, "purpur_stairs_from_purpur_block_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.PURPUR_BLOCK), Blocks.PURPUR_PILLAR)
            .m_2992599("has_purpur_block", this.m_6256906(Blocks.PURPUR_BLOCK))
            .m_9541290(consumer, "purpur_pillar_from_purpur_block_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.PRISMARINE), Blocks.PRISMARINE_SLAB, 2)
            .m_2992599("has_prismarine", this.m_6256906(Blocks.PRISMARINE))
            .m_9541290(consumer, "prismarine_slab_from_prismarine_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.PRISMARINE), Blocks.PRISMARINE_STAIRS)
            .m_2992599("has_prismarine", this.m_6256906(Blocks.PRISMARINE))
            .m_9541290(consumer, "prismarine_stairs_from_prismarine_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.PRISMARINE), Blocks.PRISMARINE_WALL)
            .m_2992599("has_prismarine", this.m_6256906(Blocks.PRISMARINE))
            .m_9541290(consumer, "prismarine_wall_from_prismarine_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.PRISMARINE_BRICKS), Blocks.PRISMARINE_BRICK_SLAB, 2)
            .m_2992599("has_prismarine_brick", this.m_6256906(Blocks.PRISMARINE_BRICKS))
            .m_9541290(consumer, "prismarine_brick_slab_from_prismarine_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.PRISMARINE_BRICKS), Blocks.PRISMARINE_BRICK_STAIRS)
            .m_2992599("has_prismarine_brick", this.m_6256906(Blocks.PRISMARINE_BRICKS))
            .m_9541290(consumer, "prismarine_brick_stairs_from_prismarine_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.DARK_PRISMARINE), Blocks.DARK_PRISMARINE_SLAB, 2)
            .m_2992599("has_dark_prismarine", this.m_6256906(Blocks.DARK_PRISMARINE))
            .m_9541290(consumer, "dark_prismarine_slab_from_dark_prismarine_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.DARK_PRISMARINE), Blocks.DARK_PRISMARINE_STAIRS)
            .m_2992599("has_dark_prismarine", this.m_6256906(Blocks.DARK_PRISMARINE))
            .m_9541290(consumer, "dark_prismarine_stairs_from_dark_prismarine_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.ANDESITE), Blocks.ANDESITE_SLAB, 2)
            .m_2992599("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_9541290(consumer, "andesite_slab_from_andesite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.ANDESITE), Blocks.ANDESITE_STAIRS)
            .m_2992599("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_9541290(consumer, "andesite_stairs_from_andesite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.ANDESITE), Blocks.ANDESITE_WALL)
            .m_2992599("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_9541290(consumer, "andesite_wall_from_andesite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.ANDESITE), Blocks.POLISHED_ANDESITE)
            .m_2992599("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_9541290(consumer, "polished_andesite_from_andesite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.ANDESITE), Blocks.POLISHED_ANDESITE_SLAB, 2)
            .m_2992599("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_9541290(consumer, "polished_andesite_slab_from_andesite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.ANDESITE), Blocks.POLISHED_ANDESITE_STAIRS)
            .m_2992599("has_andesite", this.m_6256906(Blocks.ANDESITE))
            .m_9541290(consumer, "polished_andesite_stairs_from_andesite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.POLISHED_ANDESITE), Blocks.POLISHED_ANDESITE_SLAB, 2)
            .m_2992599("has_polished_andesite", this.m_6256906(Blocks.POLISHED_ANDESITE))
            .m_9541290(consumer, "polished_andesite_slab_from_polished_andesite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.POLISHED_ANDESITE), Blocks.POLISHED_ANDESITE_STAIRS)
            .m_2992599("has_polished_andesite", this.m_6256906(Blocks.POLISHED_ANDESITE))
            .m_9541290(consumer, "polished_andesite_stairs_from_polished_andesite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.GRANITE), Blocks.GRANITE_SLAB, 2)
            .m_2992599("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_9541290(consumer, "granite_slab_from_granite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.GRANITE), Blocks.GRANITE_STAIRS)
            .m_2992599("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_9541290(consumer, "granite_stairs_from_granite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.GRANITE), Blocks.GRANITE_WALL)
            .m_2992599("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_9541290(consumer, "granite_wall_from_granite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.GRANITE), Blocks.POLISHED_GRANITE)
            .m_2992599("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_9541290(consumer, "polished_granite_from_granite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.GRANITE), Blocks.POLISHED_GRANITE_SLAB, 2)
            .m_2992599("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_9541290(consumer, "polished_granite_slab_from_granite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.GRANITE), Blocks.POLISHED_GRANITE_STAIRS)
            .m_2992599("has_granite", this.m_6256906(Blocks.GRANITE))
            .m_9541290(consumer, "polished_granite_stairs_from_granite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.POLISHED_GRANITE), Blocks.POLISHED_GRANITE_SLAB, 2)
            .m_2992599("has_polished_granite", this.m_6256906(Blocks.POLISHED_GRANITE))
            .m_9541290(consumer, "polished_granite_slab_from_polished_granite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.POLISHED_GRANITE), Blocks.POLISHED_GRANITE_STAIRS)
            .m_2992599("has_polished_granite", this.m_6256906(Blocks.POLISHED_GRANITE))
            .m_9541290(consumer, "polished_granite_stairs_from_polished_granite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.DIORITE), Blocks.DIORITE_SLAB, 2)
            .m_2992599("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_9541290(consumer, "diorite_slab_from_diorite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.DIORITE), Blocks.DIORITE_STAIRS)
            .m_2992599("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_9541290(consumer, "diorite_stairs_from_diorite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.DIORITE), Blocks.DIORITE_WALL)
            .m_2992599("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_9541290(consumer, "diorite_wall_from_diorite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.DIORITE), Blocks.POLISHED_DIORITE)
            .m_2992599("has_diorite", this.m_6256906(Blocks.DIORITE))
            .m_9541290(consumer, "polished_diorite_from_diorite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.DIORITE), Blocks.POLISHED_DIORITE_SLAB, 2)
            .m_2992599("has_diorite", this.m_6256906(Blocks.POLISHED_DIORITE))
            .m_9541290(consumer, "polished_diorite_slab_from_diorite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.DIORITE), Blocks.POLISHED_DIORITE_STAIRS)
            .m_2992599("has_diorite", this.m_6256906(Blocks.POLISHED_DIORITE))
            .m_9541290(consumer, "polished_diorite_stairs_from_diorite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.POLISHED_DIORITE), Blocks.POLISHED_DIORITE_SLAB, 2)
            .m_2992599("has_polished_diorite", this.m_6256906(Blocks.POLISHED_DIORITE))
            .m_9541290(consumer, "polished_diorite_slab_from_polished_diorite_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.POLISHED_DIORITE), Blocks.POLISHED_DIORITE_STAIRS)
            .m_2992599("has_polished_diorite", this.m_6256906(Blocks.POLISHED_DIORITE))
            .m_9541290(consumer, "polished_diorite_stairs_from_polished_diorite_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.MOSSY_STONE_BRICKS), Blocks.MOSSY_STONE_BRICK_SLAB, 2)
            .m_2992599("has_mossy_stone_bricks", this.m_6256906(Blocks.MOSSY_STONE_BRICKS))
            .m_9541290(consumer, "mossy_stone_brick_slab_from_mossy_stone_brick_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.MOSSY_STONE_BRICKS), Blocks.MOSSY_STONE_BRICK_STAIRS)
            .m_2992599("has_mossy_stone_bricks", this.m_6256906(Blocks.MOSSY_STONE_BRICKS))
            .m_9541290(consumer, "mossy_stone_brick_stairs_from_mossy_stone_brick_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.MOSSY_STONE_BRICKS), Blocks.MOSSY_STONE_BRICK_WALL)
            .m_2992599("has_mossy_stone_bricks", this.m_6256906(Blocks.MOSSY_STONE_BRICKS))
            .m_9541290(consumer, "mossy_stone_brick_wall_from_mossy_stone_brick_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.MOSSY_COBBLESTONE), Blocks.MOSSY_COBBLESTONE_SLAB, 2)
            .m_2992599("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_9541290(consumer, "mossy_cobblestone_slab_from_mossy_cobblestone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.MOSSY_COBBLESTONE), Blocks.MOSSY_COBBLESTONE_STAIRS)
            .m_2992599("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_9541290(consumer, "mossy_cobblestone_stairs_from_mossy_cobblestone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.MOSSY_COBBLESTONE), Blocks.MOSSY_COBBLESTONE_WALL)
            .m_2992599("has_mossy_cobblestone", this.m_6256906(Blocks.MOSSY_COBBLESTONE))
            .m_9541290(consumer, "mossy_cobblestone_wall_from_mossy_cobblestone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.SMOOTH_SANDSTONE), Blocks.SMOOTH_SANDSTONE_SLAB, 2)
            .m_2992599("has_smooth_sandstone", this.m_6256906(Blocks.SMOOTH_SANDSTONE))
            .m_9541290(consumer, "smooth_sandstone_slab_from_smooth_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SMOOTH_SANDSTONE), Blocks.SMOOTH_SANDSTONE_STAIRS)
            .m_2992599("has_mossy_cobblestone", this.m_6256906(Blocks.SMOOTH_SANDSTONE))
            .m_9541290(consumer, "smooth_sandstone_stairs_from_smooth_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.SMOOTH_RED_SANDSTONE), Blocks.SMOOTH_RED_SANDSTONE_SLAB, 2)
            .m_2992599("has_smooth_red_sandstone", this.m_6256906(Blocks.SMOOTH_RED_SANDSTONE))
            .m_9541290(consumer, "smooth_red_sandstone_slab_from_smooth_red_sandstone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SMOOTH_RED_SANDSTONE), Blocks.SMOOTH_RED_SANDSTONE_STAIRS)
            .m_2992599("has_smooth_red_sandstone", this.m_6256906(Blocks.SMOOTH_RED_SANDSTONE))
            .m_9541290(consumer, "smooth_red_sandstone_stairs_from_smooth_red_sandstone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.SMOOTH_QUARTZ), Blocks.SMOOTH_QUARTZ_SLAB, 2)
            .m_2992599("has_smooth_quartz", this.m_6256906(Blocks.SMOOTH_QUARTZ))
            .m_9541290(consumer, "smooth_quartz_slab_from_smooth_quartz_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.SMOOTH_QUARTZ), Blocks.SMOOTH_QUARTZ_STAIRS)
            .m_2992599("has_smooth_quartz", this.m_6256906(Blocks.SMOOTH_QUARTZ))
            .m_9541290(consumer, "smooth_quartz_stairs_from_smooth_quartz_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.END_BRICKS), Blocks.END_STONE_BRICK_SLAB, 2)
            .m_2992599("has_end_stone_brick", this.m_6256906(Blocks.END_BRICKS))
            .m_9541290(consumer, "end_stone_brick_slab_from_end_stone_brick_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.END_BRICKS), Blocks.END_STONE_BRICK_STAIRS)
            .m_2992599("has_end_stone_brick", this.m_6256906(Blocks.END_BRICKS))
            .m_9541290(consumer, "end_stone_brick_stairs_from_end_stone_brick_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.END_BRICKS), Blocks.END_STONE_BRICK_WALL)
            .m_2992599("has_end_stone_brick", this.m_6256906(Blocks.END_BRICKS))
            .m_9541290(consumer, "end_stone_brick_wall_from_end_stone_brick_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.END_STONE), Blocks.END_BRICKS)
            .m_2992599("has_end_stone", this.m_6256906(Blocks.END_STONE))
            .m_9541290(consumer, "end_stone_bricks_from_end_stone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.END_STONE), Blocks.END_STONE_BRICK_SLAB, 2)
            .m_2992599("has_end_stone", this.m_6256906(Blocks.END_STONE))
            .m_9541290(consumer, "end_stone_brick_slab_from_end_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.END_STONE), Blocks.END_STONE_BRICK_STAIRS)
            .m_2992599("has_end_stone", this.m_6256906(Blocks.END_STONE))
            .m_9541290(consumer, "end_stone_brick_stairs_from_end_stone_stonecutting");
        C_3234215.m_6980261(Ingredient.of(Blocks.END_STONE), Blocks.END_STONE_BRICK_WALL)
            .m_2992599("has_end_stone", this.m_6256906(Blocks.END_STONE))
            .m_9541290(consumer, "end_stone_brick_wall_from_end_stone_stonecutting");
        C_3234215.m_7942148(Ingredient.of(Blocks.SMOOTH_STONE), Blocks.SMOOTH_STONE_SLAB, 2)
            .m_2992599("has_smooth_stone", this.m_6256906(Blocks.SMOOTH_STONE))
            .m_9541290(consumer, "smooth_stone_slab_from_smooth_stone_stonecutting");
    }

    private void m_6778192(Consumer<C_3539396> consumer, String string, C_8892821<?> c_8892821, int i) {
        C_3861755.m_3738294(Ingredient.of(Items.BEEF), Items.COOKED_BEEF, 0.35F, i, c_8892821)
            .m_7390005("has_beef", this.m_6256906(Items.BEEF))
            .m_2155823(consumer, "cooked_beef_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.CHICKEN), Items.COOKED_CHICKEN, 0.35F, i, c_8892821)
            .m_7390005("has_chicken", this.m_6256906(Items.CHICKEN))
            .m_2155823(consumer, "cooked_chicken_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.COD), Items.COOKED_COD, 0.35F, i, c_8892821)
            .m_7390005("has_cod", this.m_6256906(Items.COD))
            .m_2155823(consumer, "cooked_cod_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Blocks.KELP), Items.DRIED_KELP, 0.1F, i, c_8892821)
            .m_7390005("has_kelp", this.m_6256906(Blocks.KELP))
            .m_2155823(consumer, "dried_kelp_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.SALMON), Items.COOKED_SALMON, 0.35F, i, c_8892821)
            .m_7390005("has_salmon", this.m_6256906(Items.SALMON))
            .m_2155823(consumer, "cooked_salmon_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.MUTTON), Items.COOKED_MUTTON, 0.35F, i, c_8892821)
            .m_7390005("has_mutton", this.m_6256906(Items.MUTTON))
            .m_2155823(consumer, "cooked_mutton_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.PORKCHOP), Items.COOKED_PORKCHOP, 0.35F, i, c_8892821)
            .m_7390005("has_porkchop", this.m_6256906(Items.PORKCHOP))
            .m_2155823(consumer, "cooked_porkchop_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.POTATO), Items.BAKED_POTATO, 0.35F, i, c_8892821)
            .m_7390005("has_potato", this.m_6256906(Items.POTATO))
            .m_2155823(consumer, "baked_potato_from_" + string);
        C_3861755.m_3738294(Ingredient.of(Items.RABBIT), Items.COOKED_RABBIT, 0.35F, i, c_8892821)
            .m_7390005("has_rabbit", this.m_6256906(Items.RABBIT))
            .m_2155823(consumer, "cooked_rabbit_from_" + string);
    }

    private EnterBlockTrigger.Instance m_3563200(Block block) {
        return new EnterBlockTrigger.Instance(block, null);
    }

    private InventoryChangedTrigger.Instance m_5561347(NumberPredicate.Ints ints, ItemLike itemLike) {
        return this.m_8300920(ItemPredicate.Builder.item().of(itemLike).withCount(ints).build());
    }

    private InventoryChangedTrigger.Instance m_6256906(ItemLike itemLike) {
        return this.m_8300920(ItemPredicate.Builder.item().of(itemLike).build());
    }

    private InventoryChangedTrigger.Instance m_2207642(Tag<Item> tag) {
        return this.m_8300920(ItemPredicate.Builder.item().of(tag).build());
    }

    private InventoryChangedTrigger.Instance m_8300920(ItemPredicate... itemPredicates) {
        return new InventoryChangedTrigger.Instance(NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, itemPredicates);
    }

    @Override
    public String getName() {
        return "Recipes";
    }
}

