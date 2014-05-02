package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.item.DyeColor;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private List renderers = Lists.newArrayList();
    private BlockModelRenderer modelRenderer = new BlockModelRenderer();
    private BakedModel model;
    private Sprite sprite = null;
    private boolean missingModel = false;
    private ModelManager modelManager;
    private BlockModelShaper modelShaper;

    public BlockRenderDispatcher(ModelManager var1) {
        this.modelManager = var1;
        this.register(0, new BlockRenderer());
        this.register(2, new AnimatedBlockEntityRenderer());
        this.register(1, new LiquidRenderer());
        this.registerModels();
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }

    private void registerModels() {
        this.modelShaper = new BlockModelShaper(this.modelManager);
        this.modelShaper.register(Blocks.SNOW_LAYER, 0, new ModelIdentifier("snow_layer", "height2"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 1, new ModelIdentifier("snow_layer", "height4"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 2, new ModelIdentifier("snow_layer", "height6"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 3, new ModelIdentifier("snow_layer", "height8"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 4, new ModelIdentifier("snow_layer", "height10"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 5, new ModelIdentifier("snow_layer", "height12"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 6, new ModelIdentifier("snow_layer", "height14"));
        this.modelShaper.register(Blocks.SNOW_LAYER, 7, new ModelIdentifier("snow_layer", "height16"));
        this.modelShaper.register(Blocks.STONE_SLAB, 0, new ModelIdentifier("stone_slab", "stone"));
        this.modelShaper.register(Blocks.STONE_SLAB, 1, new ModelIdentifier("stone_slab", "sandstone"));
        this.modelShaper.register(Blocks.STONE_SLAB, 2, new ModelIdentifier("stone_slab", "wood_old"));
        this.modelShaper.register(Blocks.STONE_SLAB, 3, new ModelIdentifier("stone_slab", "cobble"));
        this.modelShaper.register(Blocks.STONE_SLAB, 4, new ModelIdentifier("stone_slab", "brick"));
        this.modelShaper.register(Blocks.STONE_SLAB, 5, new ModelIdentifier("stone_slab", "stone_brick"));
        this.modelShaper.register(Blocks.STONE_SLAB, 6, new ModelIdentifier("stone_slab", "nether_brick"));
        this.modelShaper.register(Blocks.STONE_SLAB, 7, new ModelIdentifier("stone_slab", "quartz"));
        this.modelShaper.register(Blocks.STONE_SLAB, 8, new ModelIdentifier("stone_slab", "stone_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 9, new ModelIdentifier("stone_slab", "sandstone_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 10, new ModelIdentifier("stone_slab", "wood_old_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 11, new ModelIdentifier("stone_slab", "cobble_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 12, new ModelIdentifier("stone_slab", "brick_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 13, new ModelIdentifier("stone_slab", "stone_brick_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 14, new ModelIdentifier("stone_slab", "nether_brick_upper"));
        this.modelShaper.register(Blocks.STONE_SLAB, 15, new ModelIdentifier("stone_slab", "quartz_upper"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 0, new ModelIdentifier("wooden_slab", "oak"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 1, new ModelIdentifier("wooden_slab", "spruce"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 2, new ModelIdentifier("wooden_slab", "birch"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 3, new ModelIdentifier("wooden_slab", "jungle"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 4, new ModelIdentifier("wooden_slab", "acacia"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 5, new ModelIdentifier("wooden_slab", "dark_oak"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 8, new ModelIdentifier("wooden_slab", "oak_upper"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 9, new ModelIdentifier("wooden_slab", "spruce_upper"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 10, new ModelIdentifier("wooden_slab", "birch_upper"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 11, new ModelIdentifier("wooden_slab", "jungle_upper"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 12, new ModelIdentifier("wooden_slab", "acacia_upper"));
        this.modelShaper.register(Blocks.WOODEN_SLAB, 13, new ModelIdentifier("wooden_slab", "dark_oak_upper"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 0, new ModelIdentifier("double_stone_slab", "stone"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 1, new ModelIdentifier("double_stone_slab", "sandstone"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 2, new ModelIdentifier("double_stone_slab", "wood_old"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 3, new ModelIdentifier("double_stone_slab", "cobble"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 4, new ModelIdentifier("double_stone_slab", "brick"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 5, new ModelIdentifier("double_stone_slab", "stone_brick"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 6, new ModelIdentifier("double_stone_slab", "nether_brick"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 7, new ModelIdentifier("double_stone_slab", "quartz"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 8, new ModelIdentifier("double_stone_slab", "top_stone"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 9, new ModelIdentifier("double_stone_slab", "top_sandstone"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 10, new ModelIdentifier("double_stone_slab", "top_wood_old"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 11, new ModelIdentifier("double_stone_slab", "top_cobble"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 12, new ModelIdentifier("double_stone_slab", "top_brick"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 13, new ModelIdentifier("double_stone_slab", "top_stone_brick"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 14, new ModelIdentifier("double_stone_slab", "top_nether_brick"));
        this.modelShaper.register(Blocks.DOUBLE_STONE_SLAB, 15, new ModelIdentifier("double_stone_slab", "top_quartz"));
        this.modelShaper.register(Blocks.DOUBLE_WOODEN_SLAB, 0, new ModelIdentifier("double_wooden_slab", "oak"));
        this.modelShaper.register(Blocks.DOUBLE_WOODEN_SLAB, 1, new ModelIdentifier("double_wooden_slab", "spruce"));
        this.modelShaper.register(Blocks.DOUBLE_WOODEN_SLAB, 2, new ModelIdentifier("double_wooden_slab", "birch"));
        this.modelShaper.register(Blocks.DOUBLE_WOODEN_SLAB, 3, new ModelIdentifier("double_wooden_slab", "jungle"));
        this.modelShaper.register(Blocks.DOUBLE_WOODEN_SLAB, 4, new ModelIdentifier("double_wooden_slab", "acacia"));
        this.modelShaper.register(Blocks.DOUBLE_WOODEN_SLAB, 5, new ModelIdentifier("double_wooden_slab", "dark_oak"));
        this.modelShaper.register(Blocks.STONE_PRESSURE_PLATE, 0, new ModelIdentifier("stone_pressure_plate", "up"));
        this.modelShaper.register(Blocks.STONE_PRESSURE_PLATE, 1, new ModelIdentifier("stone_pressure_plate", "down"));
        this.modelShaper.register(Blocks.STONE_PRESSURE_PLATE, new ModelIdentifier("stone_pressure_plate", "inventory"));
        this.modelShaper.register(Blocks.WOODEN_PRESSURE_PLATE, 0, new ModelIdentifier("wooden_pressure_plate", "up"));
        this.modelShaper.register(Blocks.WOODEN_PRESSURE_PLATE, 1, new ModelIdentifier("wooden_pressure_plate", "down"));
        this.modelShaper.register(Blocks.WOODEN_PRESSURE_PLATE, new ModelIdentifier("wooden_pressure_plate", "inventory"));
        this.modelShaper.register(Blocks.FARMLAND, 0, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 1, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 2, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 3, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 4, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 5, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 6, new ModelIdentifier("farmland", "dry"));
        this.modelShaper.register(Blocks.FARMLAND, 7, new ModelIdentifier("farmland", "moist"));
        this.modelShaper.register(Blocks.RED_MUSHROOM, 0, new ModelIdentifier("red_mushroom"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM, 0, new ModelIdentifier("brown_mushroom"));
        this.modelShaper.register(Blocks.SAPLING, 0, new ModelIdentifier("sapling", "oak_stage0"));
        this.modelShaper.register(Blocks.SAPLING, 1, new ModelIdentifier("sapling", "spruce_stage0"));
        this.modelShaper.register(Blocks.SAPLING, 2, new ModelIdentifier("sapling", "birch_stage0"));
        this.modelShaper.register(Blocks.SAPLING, 3, new ModelIdentifier("sapling", "jungle_stage0"));
        this.modelShaper.register(Blocks.SAPLING, 4, new ModelIdentifier("sapling", "acacia_stage0"));
        this.modelShaper.register(Blocks.SAPLING, 5, new ModelIdentifier("sapling", "dark_oak_stage0"));
        this.modelShaper.register(Blocks.SAPLING, 8, new ModelIdentifier("sapling", "oak_stage1"));
        this.modelShaper.register(Blocks.SAPLING, 9, new ModelIdentifier("sapling", "spruce_stage1"));
        this.modelShaper.register(Blocks.SAPLING, 10, new ModelIdentifier("sapling", "birch_stage1"));
        this.modelShaper.register(Blocks.SAPLING, 11, new ModelIdentifier("sapling", "jungle_stage1"));
        this.modelShaper.register(Blocks.SAPLING, 12, new ModelIdentifier("sapling", "acacia_stage1"));
        this.modelShaper.register(Blocks.SAPLING, 13, new ModelIdentifier("sapling", "dark_oak_stage1"));
        this.modelShaper.register(Blocks.DEADBUSH, 0, new ModelIdentifier("deadbush"));
        this.modelShaper.register(Blocks.WEB, 0, new ModelIdentifier("web"));
        this.modelShaper.register(Blocks.RED_FLOWER, 0, new ModelIdentifier("red_flower", "rose"));
        this.modelShaper.register(Blocks.RED_FLOWER, 1, new ModelIdentifier("red_flower", "orchid"));
        this.modelShaper.register(Blocks.RED_FLOWER, 2, new ModelIdentifier("red_flower", "allium"));
        this.modelShaper.register(Blocks.RED_FLOWER, 3, new ModelIdentifier("red_flower", "houstonia"));
        this.modelShaper.register(Blocks.RED_FLOWER, 4, new ModelIdentifier("red_flower", "tulip_red"));
        this.modelShaper.register(Blocks.RED_FLOWER, 5, new ModelIdentifier("red_flower", "tulip_orange"));
        this.modelShaper.register(Blocks.RED_FLOWER, 6, new ModelIdentifier("red_flower", "tulip_white"));
        this.modelShaper.register(Blocks.RED_FLOWER, 7, new ModelIdentifier("red_flower", "tulip_pink"));
        this.modelShaper.register(Blocks.RED_FLOWER, 8, new ModelIdentifier("red_flower", "daisy"));
        this.modelShaper.register(Blocks.YELLOW_FLOWER, 0, new ModelIdentifier("yellow_flower", "dandelion"));
        this.modelShaper.register(Blocks.TALLGRASS, 0, new ModelIdentifier("tallgrass", "dead_bush"));
        this.modelShaper.register(Blocks.TALLGRASS, 1, new ModelIdentifier("tallgrass", "tallgrass"));
        this.modelShaper.register(Blocks.TALLGRASS, 2, new ModelIdentifier("tallgrass", "fern"));
        this.modelShaper.register(Blocks.GRASS, 0, new ModelIdentifier("grass"));
        this.modelShaper.register(Blocks.LEAVES, 0, new ModelIdentifier("leaves", "oak"));
        this.modelShaper.register(Blocks.LEAVES, 1, new ModelIdentifier("leaves", "spruce"));
        this.modelShaper.register(Blocks.LEAVES, 2, new ModelIdentifier("leaves", "birch"));
        this.modelShaper.register(Blocks.LEAVES, 3, new ModelIdentifier("leaves", "jungle"));
        this.modelShaper.register(Blocks.LEAVES, 4, new ModelIdentifier("leaves", "oak"));
        this.modelShaper.register(Blocks.LEAVES, 5, new ModelIdentifier("leaves", "spruce"));
        this.modelShaper.register(Blocks.LEAVES, 6, new ModelIdentifier("leaves", "birch"));
        this.modelShaper.register(Blocks.LEAVES, 7, new ModelIdentifier("leaves", "jungle"));
        this.modelShaper.register(Blocks.LEAVES, 8, new ModelIdentifier("leaves", "oak"));
        this.modelShaper.register(Blocks.LEAVES, 9, new ModelIdentifier("leaves", "spruce"));
        this.modelShaper.register(Blocks.LEAVES, 10, new ModelIdentifier("leaves", "birch"));
        this.modelShaper.register(Blocks.LEAVES, 11, new ModelIdentifier("leaves", "jungle"));
        this.modelShaper.register(Blocks.LEAVES, 12, new ModelIdentifier("leaves", "oak"));
        this.modelShaper.register(Blocks.LEAVES, 13, new ModelIdentifier("leaves", "spruce"));
        this.modelShaper.register(Blocks.LEAVES, 14, new ModelIdentifier("leaves", "birch"));
        this.modelShaper.register(Blocks.LEAVES, 15, new ModelIdentifier("leaves", "jungle"));
        this.modelShaper.register(Blocks.LEAVES2, 0, new ModelIdentifier("leaves2", "acacia"));
        this.modelShaper.register(Blocks.LEAVES2, 1, new ModelIdentifier("leaves2", "dark_oak"));
        this.modelShaper.register(Blocks.LEAVES2, 4, new ModelIdentifier("leaves2", "acacia"));
        this.modelShaper.register(Blocks.LEAVES2, 5, new ModelIdentifier("leaves2", "dark_oak"));
        this.modelShaper.register(Blocks.LEAVES2, 8, new ModelIdentifier("leaves2", "acacia"));
        this.modelShaper.register(Blocks.LEAVES2, 9, new ModelIdentifier("leaves2", "dark_oak"));
        this.modelShaper.register(Blocks.LEAVES2, 12, new ModelIdentifier("leaves2", "acacia"));
        this.modelShaper.register(Blocks.LEAVES2, 13, new ModelIdentifier("leaves2", "dark_oak"));
        this.modelShaper.register(Blocks.BREWING_STAND, 0, new ModelIdentifier("brewing_stand", "empty"));
        this.modelShaper.register(Blocks.BREWING_STAND, 1, new ModelIdentifier("brewing_stand", "bottles_1"));
        this.modelShaper.register(Blocks.BREWING_STAND, 2, new ModelIdentifier("brewing_stand", "bottles_2"));
        this.modelShaper.register(Blocks.BREWING_STAND, 3, new ModelIdentifier("brewing_stand", "bottles_3"));
        this.modelShaper.register(Blocks.BREWING_STAND, 4, new ModelIdentifier("brewing_stand", "bottles_12"));
        this.modelShaper.register(Blocks.BREWING_STAND, 5, new ModelIdentifier("brewing_stand", "bottles_13"));
        this.modelShaper.register(Blocks.BREWING_STAND, 6, new ModelIdentifier("brewing_stand", "bottles_23"));
        this.modelShaper.register(Blocks.BREWING_STAND, 7, new ModelIdentifier("brewing_stand", "bottles_123"));
        this.modelShaper.register(Blocks.RAIL, 0, new ModelIdentifier("rail", "flat_ns"));
        this.modelShaper.register(Blocks.RAIL, 1, new ModelIdentifier("rail", "flat_ew"));
        this.modelShaper.register(Blocks.RAIL, 2, new ModelIdentifier("rail", "raised_e"));
        this.modelShaper.register(Blocks.RAIL, 3, new ModelIdentifier("rail", "raised_w"));
        this.modelShaper.register(Blocks.RAIL, 4, new ModelIdentifier("rail", "raised_n"));
        this.modelShaper.register(Blocks.RAIL, 5, new ModelIdentifier("rail", "raised_s"));
        this.modelShaper.register(Blocks.RAIL, 6, new ModelIdentifier("rail", "corner_se"));
        this.modelShaper.register(Blocks.RAIL, 7, new ModelIdentifier("rail", "corner_sw"));
        this.modelShaper.register(Blocks.RAIL, 8, new ModelIdentifier("rail", "corner_nw"));
        this.modelShaper.register(Blocks.RAIL, 9, new ModelIdentifier("rail", "corner_ne"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 0, new ModelIdentifier("activator_rail", "flat_ns"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 1, new ModelIdentifier("activator_rail", "flat_ew"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 2, new ModelIdentifier("activator_rail", "raised_e"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 3, new ModelIdentifier("activator_rail", "raised_w"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 5, new ModelIdentifier("activator_rail", "raised_s"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 4, new ModelIdentifier("activator_rail", "raised_n"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 8, new ModelIdentifier("activator_rail", "active_flat_ns"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 9, new ModelIdentifier("activator_rail", "active_flat_ew"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 10, new ModelIdentifier("activator_rail", "active_raised_e"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 11, new ModelIdentifier("activator_rail", "active_raised_w"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 12, new ModelIdentifier("activator_rail", "active_raised_n"));
        this.modelShaper.register(Blocks.ACTIVATOR_RAIL, 13, new ModelIdentifier("activator_rail", "active_raised_s"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 0, new ModelIdentifier("detector_rail", "flat_ns"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 1, new ModelIdentifier("detector_rail", "flat_ew"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 2, new ModelIdentifier("detector_rail", "raised_e"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 3, new ModelIdentifier("detector_rail", "raised_w"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 4, new ModelIdentifier("detector_rail", "raised_n"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 5, new ModelIdentifier("detector_rail", "raised_s"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 8, new ModelIdentifier("detector_rail", "active_flat_ns"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 9, new ModelIdentifier("detector_rail", "active_flat_ew"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 10, new ModelIdentifier("detector_rail", "active_raised_e"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 11, new ModelIdentifier("detector_rail", "active_raised_w"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 12, new ModelIdentifier("detector_rail", "active_raised_n"));
        this.modelShaper.register(Blocks.DETECTOR_RAIL, 13, new ModelIdentifier("detector_rail", "active_raised_s"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 0, new ModelIdentifier("golden_rail", "flat_ns"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 1, new ModelIdentifier("golden_rail", "flat_ew"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 2, new ModelIdentifier("golden_rail", "raised_e"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 3, new ModelIdentifier("golden_rail", "raised_w"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 4, new ModelIdentifier("golden_rail", "raised_n"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 5, new ModelIdentifier("golden_rail", "raised_s"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 8, new ModelIdentifier("golden_rail", "active_flat_ns"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 9, new ModelIdentifier("golden_rail", "active_flat_ew"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 10, new ModelIdentifier("golden_rail", "active_raised_e"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 11, new ModelIdentifier("golden_rail", "active_raised_w"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 12, new ModelIdentifier("golden_rail", "active_raised_n"));
        this.modelShaper.register(Blocks.POWERED_RAIL, 13, new ModelIdentifier("golden_rail", "active_raised_s"));
        this.modelShaper.register(Blocks.TRAPDOOR, 0, new ModelIdentifier("trapdoor", "bottom"));
        this.modelShaper.register(Blocks.TRAPDOOR, 1, new ModelIdentifier("trapdoor", "bottom"));
        this.modelShaper.register(Blocks.TRAPDOOR, 2, new ModelIdentifier("trapdoor", "bottom"));
        this.modelShaper.register(Blocks.TRAPDOOR, 3, new ModelIdentifier("trapdoor", "bottom"));
        this.modelShaper.register(Blocks.TRAPDOOR, 4, new ModelIdentifier("trapdoor", "open_n"));
        this.modelShaper.register(Blocks.TRAPDOOR, 5, new ModelIdentifier("trapdoor", "open_s"));
        this.modelShaper.register(Blocks.TRAPDOOR, 6, new ModelIdentifier("trapdoor", "open_w"));
        this.modelShaper.register(Blocks.TRAPDOOR, 7, new ModelIdentifier("trapdoor", "open_e"));
        this.modelShaper.register(Blocks.TRAPDOOR, 12, new ModelIdentifier("trapdoor", "open_n"));
        this.modelShaper.register(Blocks.TRAPDOOR, 13, new ModelIdentifier("trapdoor", "open_s"));
        this.modelShaper.register(Blocks.TRAPDOOR, 14, new ModelIdentifier("trapdoor", "open_w"));
        this.modelShaper.register(Blocks.TRAPDOOR, 15, new ModelIdentifier("trapdoor", "open_e"));
        this.modelShaper.register(Blocks.TRAPDOOR, 8, new ModelIdentifier("trapdoor", "top"));
        this.modelShaper.register(Blocks.TRAPDOOR, 9, new ModelIdentifier("trapdoor", "top"));
        this.modelShaper.register(Blocks.TRAPDOOR, 10, new ModelIdentifier("trapdoor", "top"));
        this.modelShaper.register(Blocks.TRAPDOOR, 11, new ModelIdentifier("trapdoor", "top"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 0, new ModelIdentifier("iron_trapdoor", "bottom"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 1, new ModelIdentifier("iron_trapdoor", "bottom"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 2, new ModelIdentifier("iron_trapdoor", "bottom"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 3, new ModelIdentifier("iron_trapdoor", "bottom"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 4, new ModelIdentifier("iron_trapdoor", "open_n"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 5, new ModelIdentifier("iron_trapdoor", "open_s"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 6, new ModelIdentifier("iron_trapdoor", "open_w"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 7, new ModelIdentifier("iron_trapdoor", "open_e"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 12, new ModelIdentifier("iron_trapdoor", "open_n"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 13, new ModelIdentifier("iron_trapdoor", "open_s"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 14, new ModelIdentifier("iron_trapdoor", "open_w"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 15, new ModelIdentifier("iron_trapdoor", "open_e"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 8, new ModelIdentifier("iron_trapdoor", "top"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 9, new ModelIdentifier("iron_trapdoor", "top"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 10, new ModelIdentifier("iron_trapdoor", "top"));
        this.modelShaper.register(Blocks.IRON_TRAPDOOR, 11, new ModelIdentifier("iron_trapdoor", "top"));
        this.modelShaper.register(Blocks.CAULDRON, 0, new ModelIdentifier("cauldron", "empty"));
        this.modelShaper.register(Blocks.CAULDRON, 1, new ModelIdentifier("cauldron", "level1"));
        this.modelShaper.register(Blocks.CAULDRON, 2, new ModelIdentifier("cauldron", "level2"));
        this.modelShaper.register(Blocks.CAULDRON, 3, new ModelIdentifier("cauldron", "level3"));
        this.modelShaper.register(Blocks.COCOA, 0, new ModelIdentifier("cocoa", "age0_s"));
        this.modelShaper.register(Blocks.COCOA, 1, new ModelIdentifier("cocoa", "age0_w"));
        this.modelShaper.register(Blocks.COCOA, 2, new ModelIdentifier("cocoa", "age0_n"));
        this.modelShaper.register(Blocks.COCOA, 3, new ModelIdentifier("cocoa", "age0_e"));
        this.modelShaper.register(Blocks.COCOA, 4, new ModelIdentifier("cocoa", "age1_s"));
        this.modelShaper.register(Blocks.COCOA, 5, new ModelIdentifier("cocoa", "age1_w"));
        this.modelShaper.register(Blocks.COCOA, 6, new ModelIdentifier("cocoa", "age1_n"));
        this.modelShaper.register(Blocks.COCOA, 7, new ModelIdentifier("cocoa", "age1_e"));
        this.modelShaper.register(Blocks.COCOA, 8, new ModelIdentifier("cocoa", "age2_s"));
        this.modelShaper.register(Blocks.COCOA, 9, new ModelIdentifier("cocoa", "age2_w"));
        this.modelShaper.register(Blocks.COCOA, 10, new ModelIdentifier("cocoa", "age2_n"));
        this.modelShaper.register(Blocks.COCOA, 11, new ModelIdentifier("cocoa", "age2_e"));
        this.modelShaper.register(Blocks.BEACON, 0, new ModelIdentifier("beacon"));
        this.modelShaper.register(Blocks.DRAGON_EGG, 0, new ModelIdentifier("dragon_egg"));
        this.modelShaper.register(Blocks.SLIME, 0, new ModelIdentifier("slime"));
        this.modelShaper.register(Blocks.LADDER, 2, new ModelIdentifier("ladder", "north"));
        this.modelShaper.register(Blocks.LADDER, 3, new ModelIdentifier("ladder", "south"));
        this.modelShaper.register(Blocks.LADDER, 4, new ModelIdentifier("ladder", "west"));
        this.modelShaper.register(Blocks.LADDER, 5, new ModelIdentifier("ladder", "east"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 0, new ModelIdentifier("end_portal_frame", "empty_n"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 1, new ModelIdentifier("end_portal_frame", "empty_e"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 2, new ModelIdentifier("end_portal_frame", "empty_s"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 3, new ModelIdentifier("end_portal_frame", "empty_w"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 4, new ModelIdentifier("end_portal_frame", "filled_n"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 5, new ModelIdentifier("end_portal_frame", "filled_e"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 6, new ModelIdentifier("end_portal_frame", "filled_s"));
        this.modelShaper.register(Blocks.END_PORTAL_FRAME, 7, new ModelIdentifier("end_portal_frame", "filled_w"));
        this.modelShaper.register(Blocks.HOPPER, 0, new ModelIdentifier("hopper", "down"));
        this.modelShaper.register(Blocks.HOPPER, 8, new ModelIdentifier("hopper", "down"));
        this.modelShaper.register(Blocks.HOPPER, 2, new ModelIdentifier("hopper", "north"));
        this.modelShaper.register(Blocks.HOPPER, 3, new ModelIdentifier("hopper", "south"));
        this.modelShaper.register(Blocks.HOPPER, 4, new ModelIdentifier("hopper", "west"));
        this.modelShaper.register(Blocks.HOPPER, 5, new ModelIdentifier("hopper", "east"));
        this.modelShaper.register(Blocks.HOPPER, 10, new ModelIdentifier("hopper", "north"));
        this.modelShaper.register(Blocks.HOPPER, 11, new ModelIdentifier("hopper", "south"));
        this.modelShaper.register(Blocks.HOPPER, 12, new ModelIdentifier("hopper", "west"));
        this.modelShaper.register(Blocks.HOPPER, 13, new ModelIdentifier("hopper", "east"));
        this.modelShaper.register(Blocks.QUARTZ_BLOCK, 0, new ModelIdentifier("quartz_block", "normal"));
        this.modelShaper.register(Blocks.QUARTZ_BLOCK, 1, new ModelIdentifier("quartz_block", "chiseled"));
        this.modelShaper.register(Blocks.QUARTZ_BLOCK, 2, new ModelIdentifier("quartz_block", "upright"));
        this.modelShaper.register(Blocks.QUARTZ_BLOCK, 3, new ModelIdentifier("quartz_block", "side_e"));
        this.modelShaper.register(Blocks.QUARTZ_BLOCK, 4, new ModelIdentifier("quartz_block", "side_n"));
        this.modelShaper.register(Blocks.LOG, 0, new ModelIdentifier("log", "upright"));
        this.modelShaper.register(Blocks.LOG, 1, new ModelIdentifier("log", "upright"));
        this.modelShaper.register(Blocks.LOG, 2, new ModelIdentifier("log", "upright"));
        this.modelShaper.register(Blocks.LOG, 3, new ModelIdentifier("log", "upright"));
        this.modelShaper.register(Blocks.LOG, 4, new ModelIdentifier("log", "side_e"));
        this.modelShaper.register(Blocks.LOG, 5, new ModelIdentifier("log", "side_e"));
        this.modelShaper.register(Blocks.LOG, 6, new ModelIdentifier("log", "side_e"));
        this.modelShaper.register(Blocks.LOG, 7, new ModelIdentifier("log", "side_e"));
        this.modelShaper.register(Blocks.LOG, 8, new ModelIdentifier("log", "side_n"));
        this.modelShaper.register(Blocks.LOG, 9, new ModelIdentifier("log", "side_n"));
        this.modelShaper.register(Blocks.LOG, 10, new ModelIdentifier("log", "side_n"));
        this.modelShaper.register(Blocks.LOG, 11, new ModelIdentifier("log", "side_n"));
        this.modelShaper.register(Blocks.LOG, 12, new ModelIdentifier("log", "all_bark"));
        this.modelShaper.register(Blocks.LOG, 13, new ModelIdentifier("log", "all_bark"));
        this.modelShaper.register(Blocks.LOG, 14, new ModelIdentifier("log", "all_bark"));
        this.modelShaper.register(Blocks.LOG, 15, new ModelIdentifier("log", "all_bark"));
        this.modelShaper.register(Blocks.LOG2, 0, new ModelIdentifier("log2", "upright"));
        this.modelShaper.register(Blocks.LOG2, 1, new ModelIdentifier("log2", "upright"));
        this.modelShaper.register(Blocks.LOG2, 4, new ModelIdentifier("log2", "side_e"));
        this.modelShaper.register(Blocks.LOG2, 5, new ModelIdentifier("log2", "side_e"));
        this.modelShaper.register(Blocks.LOG2, 8, new ModelIdentifier("log2", "side_n"));
        this.modelShaper.register(Blocks.LOG2, 9, new ModelIdentifier("log2", "side_n"));
        this.modelShaper.register(Blocks.LOG2, 12, new ModelIdentifier("log2", "all_bark"));
        this.modelShaper.register(Blocks.LOG2, 13, new ModelIdentifier("log2", "all_bark"));
        this.modelShaper.register(Blocks.HAY, 0, new ModelIdentifier("hay_block", "upright"));
        this.modelShaper.register(Blocks.HAY, 1, new ModelIdentifier("hay_block", "upright"));
        this.modelShaper.register(Blocks.HAY, 2, new ModelIdentifier("hay_block", "upright"));
        this.modelShaper.register(Blocks.HAY, 3, new ModelIdentifier("hay_block", "upright"));
        this.modelShaper.register(Blocks.HAY, 4, new ModelIdentifier("hay_block", "side_e"));
        this.modelShaper.register(Blocks.HAY, 5, new ModelIdentifier("hay_block", "side_e"));
        this.modelShaper.register(Blocks.HAY, 6, new ModelIdentifier("hay_block", "side_e"));
        this.modelShaper.register(Blocks.HAY, 7, new ModelIdentifier("hay_block", "side_e"));
        this.modelShaper.register(Blocks.HAY, 8, new ModelIdentifier("hay_block", "side_n"));
        this.modelShaper.register(Blocks.HAY, 9, new ModelIdentifier("hay_block", "side_n"));
        this.modelShaper.register(Blocks.HAY, 10, new ModelIdentifier("hay_block", "side_n"));
        this.modelShaper.register(Blocks.HAY, 11, new ModelIdentifier("hay_block", "side_n"));
        this.modelShaper.register(Blocks.LEVER, 0, new ModelIdentifier("lever", "off_ceil_e"));
        this.modelShaper.register(Blocks.LEVER, 1, new ModelIdentifier("lever", "off_wall_e"));
        this.modelShaper.register(Blocks.LEVER, 2, new ModelIdentifier("lever", "off_wall_w"));
        this.modelShaper.register(Blocks.LEVER, 3, new ModelIdentifier("lever", "off_wall_s"));
        this.modelShaper.register(Blocks.LEVER, 4, new ModelIdentifier("lever", "off_wall_n"));
        this.modelShaper.register(Blocks.LEVER, 5, new ModelIdentifier("lever", "off_floor_n"));
        this.modelShaper.register(Blocks.LEVER, 6, new ModelIdentifier("lever", "off_floor_e"));
        this.modelShaper.register(Blocks.LEVER, 7, new ModelIdentifier("lever", "off_ceil_n"));
        this.modelShaper.register(Blocks.LEVER, 8, new ModelIdentifier("lever", "on_ceil_e"));
        this.modelShaper.register(Blocks.LEVER, 9, new ModelIdentifier("lever", "on_wall_e"));
        this.modelShaper.register(Blocks.LEVER, 10, new ModelIdentifier("lever", "on_wall_w"));
        this.modelShaper.register(Blocks.LEVER, 11, new ModelIdentifier("lever", "on_wall_s"));
        this.modelShaper.register(Blocks.LEVER, 12, new ModelIdentifier("lever", "on_wall_n"));
        this.modelShaper.register(Blocks.LEVER, 13, new ModelIdentifier("lever", "on_floor_n"));
        this.modelShaper.register(Blocks.LEVER, 14, new ModelIdentifier("lever", "on_floor_e"));
        this.modelShaper.register(Blocks.LEVER, 15, new ModelIdentifier("lever", "on_ceil_n"));
        this.modelShaper.register(Blocks.ANVIL, 0, new ModelIdentifier("anvil", "undamaged_s"));
        this.modelShaper.register(Blocks.ANVIL, 1, new ModelIdentifier("anvil", "undamaged_w"));
        this.modelShaper.register(Blocks.ANVIL, 2, new ModelIdentifier("anvil", "undamaged_n"));
        this.modelShaper.register(Blocks.ANVIL, 3, new ModelIdentifier("anvil", "undamaged_e"));
        this.modelShaper.register(Blocks.ANVIL, 4, new ModelIdentifier("anvil", "slightly_damaged_s"));
        this.modelShaper.register(Blocks.ANVIL, 5, new ModelIdentifier("anvil", "slightly_damaged_w"));
        this.modelShaper.register(Blocks.ANVIL, 6, new ModelIdentifier("anvil", "slightly_damaged_n"));
        this.modelShaper.register(Blocks.ANVIL, 7, new ModelIdentifier("anvil", "slightly_damaged_e"));
        this.modelShaper.register(Blocks.ANVIL, 8, new ModelIdentifier("anvil", "very_damaged_s"));
        this.modelShaper.register(Blocks.ANVIL, 9, new ModelIdentifier("anvil", "very_damaged_w"));
        this.modelShaper.register(Blocks.ANVIL, 10, new ModelIdentifier("anvil", "very_damaged_n"));
        this.modelShaper.register(Blocks.ANVIL, 11, new ModelIdentifier("anvil", "very_damaged_e"));
        this.modelShaper.register(Blocks.PLANKS, 0, new ModelIdentifier("planks", "oak"));
        this.modelShaper.register(Blocks.PLANKS, 1, new ModelIdentifier("planks", "spruce"));
        this.modelShaper.register(Blocks.PLANKS, 2, new ModelIdentifier("planks", "birch"));
        this.modelShaper.register(Blocks.PLANKS, 3, new ModelIdentifier("planks", "jungle"));
        this.modelShaper.register(Blocks.PLANKS, 4, new ModelIdentifier("planks", "acacia"));
        this.modelShaper.register(Blocks.PLANKS, 5, new ModelIdentifier("planks", "dark_oak"));
        this.modelShaper.register(Blocks.BEDROCK, 0, new ModelIdentifier("bedrock"));
        this.modelShaper.register(Blocks.SAND, 0, new ModelIdentifier("sand", "normal"));
        this.modelShaper.register(Blocks.SAND, 1, new ModelIdentifier("sand", "red"));
        this.modelShaper.register(Blocks.DISPENSER, 0, new ModelIdentifier("dispenser", "down"));
        this.modelShaper.register(Blocks.DISPENSER, 1, new ModelIdentifier("dispenser", "up"));
        this.modelShaper.register(Blocks.DISPENSER, 2, new ModelIdentifier("dispenser", "north"));
        this.modelShaper.register(Blocks.DISPENSER, 3, new ModelIdentifier("dispenser", "south"));
        this.modelShaper.register(Blocks.DISPENSER, 4, new ModelIdentifier("dispenser", "west"));
        this.modelShaper.register(Blocks.DISPENSER, 5, new ModelIdentifier("dispenser", "east"));
        this.modelShaper.register(Blocks.DISPENSER, 8, new ModelIdentifier("dispenser", "down"));
        this.modelShaper.register(Blocks.DISPENSER, 9, new ModelIdentifier("dispenser", "up"));
        this.modelShaper.register(Blocks.DISPENSER, 10, new ModelIdentifier("dispenser", "north"));
        this.modelShaper.register(Blocks.DISPENSER, 11, new ModelIdentifier("dispenser", "south"));
        this.modelShaper.register(Blocks.DISPENSER, 12, new ModelIdentifier("dispenser", "west"));
        this.modelShaper.register(Blocks.DISPENSER, 13, new ModelIdentifier("dispenser", "east"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 0, new ModelIdentifier("piston_head", "down"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 1, new ModelIdentifier("piston_head", "up"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 2, new ModelIdentifier("piston_head", "north"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 3, new ModelIdentifier("piston_head", "south"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 4, new ModelIdentifier("piston_head", "west"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 5, new ModelIdentifier("piston_head", "east"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 8, new ModelIdentifier("piston_head", "sticky_down"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 9, new ModelIdentifier("piston_head", "sticky_up"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 10, new ModelIdentifier("piston_head", "sticky_north"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 11, new ModelIdentifier("piston_head", "sticky_south"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 12, new ModelIdentifier("piston_head", "sticky_west"));
        this.modelShaper.register(Blocks.PISTON_HEAD, 13, new ModelIdentifier("piston_head", "sticky_east"));
        this.modelShaper.register(Blocks.PISTON, 0, new ModelIdentifier("piston", "down"));
        this.modelShaper.register(Blocks.PISTON, 1, new ModelIdentifier("piston", "up"));
        this.modelShaper.register(Blocks.PISTON, 2, new ModelIdentifier("piston", "north"));
        this.modelShaper.register(Blocks.PISTON, 3, new ModelIdentifier("piston", "south"));
        this.modelShaper.register(Blocks.PISTON, 4, new ModelIdentifier("piston", "west"));
        this.modelShaper.register(Blocks.PISTON, 5, new ModelIdentifier("piston", "east"));
        this.modelShaper.register(Blocks.PISTON, 8, new ModelIdentifier("piston", "extended_down"));
        this.modelShaper.register(Blocks.PISTON, 9, new ModelIdentifier("piston", "extended_up"));
        this.modelShaper.register(Blocks.PISTON, 10, new ModelIdentifier("piston", "extended_north"));
        this.modelShaper.register(Blocks.PISTON, 11, new ModelIdentifier("piston", "extended_south"));
        this.modelShaper.register(Blocks.PISTON, 12, new ModelIdentifier("piston", "extended_west"));
        this.modelShaper.register(Blocks.PISTON, 13, new ModelIdentifier("piston", "extended_east"));
        this.modelShaper.register(Blocks.PISTON, new ModelIdentifier("piston", "inventory"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 0, new ModelIdentifier("sticky_piston", "down"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 1, new ModelIdentifier("sticky_piston", "up"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 2, new ModelIdentifier("sticky_piston", "north"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 3, new ModelIdentifier("sticky_piston", "south"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 4, new ModelIdentifier("sticky_piston", "west"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 5, new ModelIdentifier("sticky_piston", "east"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 8, new ModelIdentifier("sticky_piston", "extended_down"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 9, new ModelIdentifier("sticky_piston", "extended_up"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 10, new ModelIdentifier("sticky_piston", "extended_north"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 11, new ModelIdentifier("sticky_piston", "extended_south"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 12, new ModelIdentifier("sticky_piston", "extended_west"));
        this.modelShaper.register(Blocks.STICKY_PISTON, 13, new ModelIdentifier("sticky_piston", "extended_east"));
        this.modelShaper.register(Blocks.STICKY_PISTON, new ModelIdentifier("sticky_piston", "inventory"));
        this.modelShaper.register(Blocks.DROPPER, 0, new ModelIdentifier("dropper", "down"));
        this.modelShaper.register(Blocks.DROPPER, 1, new ModelIdentifier("dropper", "up"));
        this.modelShaper.register(Blocks.DROPPER, 2, new ModelIdentifier("dropper", "north"));
        this.modelShaper.register(Blocks.DROPPER, 3, new ModelIdentifier("dropper", "south"));
        this.modelShaper.register(Blocks.DROPPER, 4, new ModelIdentifier("dropper", "west"));
        this.modelShaper.register(Blocks.DROPPER, 5, new ModelIdentifier("dropper", "east"));
        this.modelShaper.register(Blocks.DROPPER, 8, new ModelIdentifier("dropper", "down"));
        this.modelShaper.register(Blocks.DROPPER, 9, new ModelIdentifier("dropper", "up"));
        this.modelShaper.register(Blocks.DROPPER, 10, new ModelIdentifier("dropper", "north"));
        this.modelShaper.register(Blocks.DROPPER, 11, new ModelIdentifier("dropper", "south"));
        this.modelShaper.register(Blocks.DROPPER, 12, new ModelIdentifier("dropper", "west"));
        this.modelShaper.register(Blocks.DROPPER, 13, new ModelIdentifier("dropper", "east"));
        this.modelShaper.register(Blocks.FURNACE, 0, new ModelIdentifier("furnace", "south"));
        this.modelShaper.register(Blocks.FURNACE, 2, new ModelIdentifier("furnace", "north"));
        this.modelShaper.register(Blocks.FURNACE, 3, new ModelIdentifier("furnace", "south"));
        this.modelShaper.register(Blocks.FURNACE, 4, new ModelIdentifier("furnace", "west"));
        this.modelShaper.register(Blocks.FURNACE, 5, new ModelIdentifier("furnace", "east"));
        this.modelShaper.register(Blocks.BED, 0, new ModelIdentifier("bed", "foot_south"));
        this.modelShaper.register(Blocks.BED, 1, new ModelIdentifier("bed", "foot_west"));
        this.modelShaper.register(Blocks.BED, 2, new ModelIdentifier("bed", "foot_north"));
        this.modelShaper.register(Blocks.BED, 3, new ModelIdentifier("bed", "foot_east"));
        this.modelShaper.register(Blocks.BED, 4, new ModelIdentifier("bed", "foot_south"));
        this.modelShaper.register(Blocks.BED, 5, new ModelIdentifier("bed", "foot_west"));
        this.modelShaper.register(Blocks.BED, 6, new ModelIdentifier("bed", "foot_north"));
        this.modelShaper.register(Blocks.BED, 7, new ModelIdentifier("bed", "foot_east"));
        this.modelShaper.register(Blocks.BED, 8, new ModelIdentifier("bed", "head_south"));
        this.modelShaper.register(Blocks.BED, 9, new ModelIdentifier("bed", "head_west"));
        this.modelShaper.register(Blocks.BED, 10, new ModelIdentifier("bed", "head_north"));
        this.modelShaper.register(Blocks.BED, 11, new ModelIdentifier("bed", "head_east"));
        this.modelShaper.register(Blocks.BED, 12, new ModelIdentifier("bed", "head_south"));
        this.modelShaper.register(Blocks.BED, 13, new ModelIdentifier("bed", "head_west"));
        this.modelShaper.register(Blocks.BED, 14, new ModelIdentifier("bed", "head_north"));
        this.modelShaper.register(Blocks.BED, 15, new ModelIdentifier("bed", "head_east"));
        this.modelShaper.register(Blocks.LIT_FURNACE, 0, new ModelIdentifier("lit_furnace", "south"));
        this.modelShaper.register(Blocks.LIT_FURNACE, 2, new ModelIdentifier("lit_furnace", "north"));
        this.modelShaper.register(Blocks.LIT_FURNACE, 3, new ModelIdentifier("lit_furnace", "south"));
        this.modelShaper.register(Blocks.LIT_FURNACE, 4, new ModelIdentifier("lit_furnace", "west"));
        this.modelShaper.register(Blocks.LIT_FURNACE, 5, new ModelIdentifier("lit_furnace", "east"));
        this.modelShaper.register(Blocks.PUMPKIN, 0, new ModelIdentifier("pumpkin", "south"));
        this.modelShaper.register(Blocks.PUMPKIN, 1, new ModelIdentifier("pumpkin", "west"));
        this.modelShaper.register(Blocks.PUMPKIN, 2, new ModelIdentifier("pumpkin", "north"));
        this.modelShaper.register(Blocks.PUMPKIN, 3, new ModelIdentifier("pumpkin", "east"));
        this.modelShaper.register(Blocks.LIT_PUMPKIN, 0, new ModelIdentifier("lit_pumpkin", "south"));
        this.modelShaper.register(Blocks.LIT_PUMPKIN, 1, new ModelIdentifier("lit_pumpkin", "west"));
        this.modelShaper.register(Blocks.LIT_PUMPKIN, 2, new ModelIdentifier("lit_pumpkin", "north"));
        this.modelShaper.register(Blocks.LIT_PUMPKIN, 3, new ModelIdentifier("lit_pumpkin", "east"));
        this.modelShaper.register(Blocks.STONE_BRICKS, 0, new ModelIdentifier("stonebrick", "normal"));
        this.modelShaper.register(Blocks.STONE_BRICKS, 1, new ModelIdentifier("stonebrick", "mossy"));
        this.modelShaper.register(Blocks.STONE_BRICKS, 2, new ModelIdentifier("stonebrick", "cracked"));
        this.modelShaper.register(Blocks.STONE_BRICKS, 3, new ModelIdentifier("stonebrick", "chiseled"));
        this.modelShaper.register(Blocks.SANDSTONE, 0, new ModelIdentifier("sandstone", "normal"));
        this.modelShaper.register(Blocks.SANDSTONE, 1, new ModelIdentifier("sandstone", "chiseled"));
        this.modelShaper.register(Blocks.SANDSTONE, 2, new ModelIdentifier("sandstone", "smooth"));
        this.modelShaper.register(Blocks.DIRT, 0, new ModelIdentifier("dirt", "dirt"));
        this.modelShaper.register(Blocks.DIRT, 1, new ModelIdentifier("dirt", "dirt"));
        this.modelShaper.register(Blocks.DIRT, 2, new ModelIdentifier("dirt", "podzol"));
        this.modelShaper.register(Blocks.STONE, 0, new ModelIdentifier("stone", "stone"));
        this.modelShaper.register(Blocks.STONE, 1, new ModelIdentifier("stone", "granite"));
        this.modelShaper.register(Blocks.STONE, 2, new ModelIdentifier("stone", "granite_smooth"));
        this.modelShaper.register(Blocks.STONE, 3, new ModelIdentifier("stone", "diorite"));
        this.modelShaper.register(Blocks.STONE, 4, new ModelIdentifier("stone", "diorite_smooth"));
        this.modelShaper.register(Blocks.STONE, 5, new ModelIdentifier("stone", "andesite"));
        this.modelShaper.register(Blocks.STONE, 6, new ModelIdentifier("stone", "andesite_smooth"));
        this.modelShaper.register(Blocks.CAKE, 0, new ModelIdentifier("cake", "uneaten"));
        this.modelShaper.register(Blocks.CAKE, 1, new ModelIdentifier("cake", "slice1"));
        this.modelShaper.register(Blocks.CAKE, 2, new ModelIdentifier("cake", "slice2"));
        this.modelShaper.register(Blocks.CAKE, 3, new ModelIdentifier("cake", "slice3"));
        this.modelShaper.register(Blocks.CAKE, 4, new ModelIdentifier("cake", "slice4"));
        this.modelShaper.register(Blocks.CAKE, 5, new ModelIdentifier("cake", "slice5"));
        this.modelShaper.register(Blocks.CAKE, 6, new ModelIdentifier("cake", "slice6"));
        this.modelShaper.register(Blocks.COBBLESTONE, 0, new ModelIdentifier("cobblestone"));
        this.modelShaper.register(Blocks.GRAVEL, 0, new ModelIdentifier("gravel"));
        this.modelShaper.register(Blocks.GOLD_ORE, 0, new ModelIdentifier("gold_ore"));
        this.modelShaper.register(Blocks.GOLD_BLOCK, 0, new ModelIdentifier("gold_block"));
        this.modelShaper.register(Blocks.IRON_ORE, 0, new ModelIdentifier("iron_ore"));
        this.modelShaper.register(Blocks.IRON_BLOCK, 0, new ModelIdentifier("iron_block"));
        this.modelShaper.register(Blocks.COAL_ORE, 0, new ModelIdentifier("coal_ore"));
        this.modelShaper.register(Blocks.COAL_BLOCK, 0, new ModelIdentifier("coal_block"));
        this.modelShaper.register(Blocks.DIAMOND_ORE, 0, new ModelIdentifier("diamond_ore"));
        this.modelShaper.register(Blocks.DIAMOND_BLOCK, 0, new ModelIdentifier("diamond_block"));
        this.modelShaper.register(Blocks.LAPIS_ORE, 0, new ModelIdentifier("lapis_ore"));
        this.modelShaper.register(Blocks.LAPIS_ORE, DyeColor.BLUE.getMetadata(), new ModelIdentifier("lapis_ore"));
        this.modelShaper.register(Blocks.LAPIS_BLOCK, 0, new ModelIdentifier("lapis_block"));
        this.modelShaper.register(Blocks.EMERALD_ORE, 0, new ModelIdentifier("emerald_ore"));
        this.modelShaper.register(Blocks.EMERALD_BLOCK, 0, new ModelIdentifier("emerald_block"));
        this.modelShaper.register(Blocks.SPONGE, 0, new ModelIdentifier("sponge"));
        this.modelShaper.register(Blocks.GLASS, 0, new ModelIdentifier("glass"));
        this.modelShaper.register(Blocks.NOTEBLOCK, 0, new ModelIdentifier("noteblock"));
        this.modelShaper.register(Blocks.BRICKS, 0, new ModelIdentifier("brick_block"));
        this.modelShaper.register(Blocks.END_STONE, 0, new ModelIdentifier("end_stone"));
        this.modelShaper.register(Blocks.TNT, 0, new ModelIdentifier("tnt"));
        this.modelShaper.register(Blocks.TNT, 1, new ModelIdentifier("tnt"));
        this.modelShaper.register(Blocks.MOSSY_COBBLESTONE, 0, new ModelIdentifier("mossy_cobblestone"));
        this.modelShaper.register(Blocks.OBSIDIAN, 0, new ModelIdentifier("obsidian"));
        this.modelShaper.register(Blocks.CRAFTING_TABLE, 0, new ModelIdentifier("crafting_table"));
        this.modelShaper.register(Blocks.REDSTONE_ORE, 0, new ModelIdentifier("redstone_ore"));
        this.modelShaper.register(Blocks.LIT_REDSTONE_ORE, 0, new ModelIdentifier("lit_redstone_ore"));
        this.modelShaper.register(Blocks.REDSTONE_BLOCK, 0, new ModelIdentifier("redstone_block"));
        this.modelShaper.register(Blocks.ICE, 0, new ModelIdentifier("ice"));
        this.modelShaper.register(Blocks.PACKED_ICE, 0, new ModelIdentifier("packed_ice"));
        this.modelShaper.register(Blocks.SNOW, 0, new ModelIdentifier("snow"));
        this.modelShaper.register(Blocks.CLAY, 0, new ModelIdentifier("clay"));
        this.modelShaper.register(Blocks.JUKEBOX, 0, new ModelIdentifier("jukebox"));
        this.modelShaper.register(Blocks.JUKEBOX, 1, new ModelIdentifier("jukebox"));
        this.modelShaper.register(Blocks.COMMAND_BLOCK, 0, new ModelIdentifier("command_block"));
        this.modelShaper.register(Blocks.COMMAND_BLOCK, 1, new ModelIdentifier("command_block"));
        this.modelShaper.register(Blocks.REDSTONE_LAMP, 0, new ModelIdentifier("redstone_lamp"));
        this.modelShaper.register(Blocks.LIT_REDSTONE_LAMP, 0, new ModelIdentifier("lit_redstone_lamp"));
        this.modelShaper.register(Blocks.NETHER_BRICKS, 0, new ModelIdentifier("nether_brick"));
        this.modelShaper.register(Blocks.MYCELIUM, 0, new ModelIdentifier("mycelium"));
        this.modelShaper.register(Blocks.BOOKSHELF, 0, new ModelIdentifier("bookshelf"));
        this.modelShaper.register(Blocks.GLOWSTONE, 0, new ModelIdentifier("glowstone"));
        this.modelShaper.register(Blocks.SOUL_SAND, 0, new ModelIdentifier("soul_sand"));
        this.modelShaper.register(Blocks.NETHERRACK, 0, new ModelIdentifier("netherrack"));
        this.modelShaper.register(Blocks.MELON_BLOCK, 0, new ModelIdentifier("melon_block"));
        this.modelShaper.register(Blocks.QUARTZ_ORE, 0, new ModelIdentifier("quartz_ore"));
        this.modelShaper.register(Blocks.HARDENED_CLAY, 0, new ModelIdentifier("hardened_clay"));
        this.modelShaper.register(Blocks.ENCHANTING_TABLE, 0, new ModelIdentifier("enchanting_table"));
        this.modelShaper.register(Blocks.MOB_SPAWNER, 0, new ModelIdentifier("mob_spawner"));
        this.modelShaper.register(Blocks.TORCH, 0, new ModelIdentifier("torch", "standing"));
        this.modelShaper.register(Blocks.TORCH, 1, new ModelIdentifier("torch", "wall_n"));
        this.modelShaper.register(Blocks.TORCH, 2, new ModelIdentifier("torch", "wall_s"));
        this.modelShaper.register(Blocks.TORCH, 3, new ModelIdentifier("torch", "wall_e"));
        this.modelShaper.register(Blocks.TORCH, 4, new ModelIdentifier("torch", "wall_w"));
        this.modelShaper.register(Blocks.TORCH, 5, new ModelIdentifier("torch", "standing"));
        this.modelShaper.register(Blocks.TORCH, 15, new ModelIdentifier("torch", "standing"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 0, new ModelIdentifier("powered_comparator", "unlit_north"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 1, new ModelIdentifier("powered_comparator", "unlit_east"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 2, new ModelIdentifier("powered_comparator", "unlit_south"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 3, new ModelIdentifier("powered_comparator", "unlit_west"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 4, new ModelIdentifier("powered_comparator", "unlit_subtract_north"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 5, new ModelIdentifier("powered_comparator", "unlit_subtract_east"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 6, new ModelIdentifier("powered_comparator", "unlit_subtract_south"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 7, new ModelIdentifier("powered_comparator", "unlit_subtract_west"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 8, new ModelIdentifier("powered_comparator", "lit_north"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 9, new ModelIdentifier("powered_comparator", "lit_east"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 10, new ModelIdentifier("powered_comparator", "lit_south"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 11, new ModelIdentifier("powered_comparator", "lit_west"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 12, new ModelIdentifier("powered_comparator", "lit_subtract_north"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 13, new ModelIdentifier("powered_comparator", "lit_subtract_east"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 14, new ModelIdentifier("powered_comparator", "lit_subtract_south"));
        this.modelShaper.register(Blocks.POWERED_COMPARATOR, 15, new ModelIdentifier("powered_comparator", "lit_subtract_west"));
        this.modelShaper.register(Blocks.COMPARATOR, 0, new ModelIdentifier("unpowered_comparator", "unlit_north"));
        this.modelShaper.register(Blocks.COMPARATOR, 1, new ModelIdentifier("unpowered_comparator", "unlit_east"));
        this.modelShaper.register(Blocks.COMPARATOR, 2, new ModelIdentifier("unpowered_comparator", "unlit_south"));
        this.modelShaper.register(Blocks.COMPARATOR, 3, new ModelIdentifier("unpowered_comparator", "unlit_west"));
        this.modelShaper.register(Blocks.COMPARATOR, 4, new ModelIdentifier("unpowered_comparator", "unlit_subtract_north"));
        this.modelShaper.register(Blocks.COMPARATOR, 5, new ModelIdentifier("unpowered_comparator", "unlit_subtract_east"));
        this.modelShaper.register(Blocks.COMPARATOR, 6, new ModelIdentifier("unpowered_comparator", "unlit_subtract_south"));
        this.modelShaper.register(Blocks.COMPARATOR, 7, new ModelIdentifier("unpowered_comparator", "unlit_subtract_west"));
        this.modelShaper.register(Blocks.COMPARATOR, 8, new ModelIdentifier("unpowered_comparator", "lit_north"));
        this.modelShaper.register(Blocks.COMPARATOR, 9, new ModelIdentifier("unpowered_comparator", "lit_east"));
        this.modelShaper.register(Blocks.COMPARATOR, 10, new ModelIdentifier("unpowered_comparator", "lit_south"));
        this.modelShaper.register(Blocks.COMPARATOR, 11, new ModelIdentifier("unpowered_comparator", "lit_west"));
        this.modelShaper.register(Blocks.COMPARATOR, 12, new ModelIdentifier("unpowered_comparator", "lit_subtract_north"));
        this.modelShaper.register(Blocks.COMPARATOR, 13, new ModelIdentifier("unpowered_comparator", "lit_subtract_east"));
        this.modelShaper.register(Blocks.COMPARATOR, 14, new ModelIdentifier("unpowered_comparator", "lit_subtract_south"));
        this.modelShaper.register(Blocks.COMPARATOR, 15, new ModelIdentifier("unpowered_comparator", "lit_subtract_west"));
        this.modelShaper.register(Blocks.REDSTONE_TORCH, 0, new ModelIdentifier("redstone_torch", "standing"));
        this.modelShaper.register(Blocks.REDSTONE_TORCH, 1, new ModelIdentifier("redstone_torch", "wall_n"));
        this.modelShaper.register(Blocks.REDSTONE_TORCH, 2, new ModelIdentifier("redstone_torch", "wall_s"));
        this.modelShaper.register(Blocks.REDSTONE_TORCH, 3, new ModelIdentifier("redstone_torch", "wall_e"));
        this.modelShaper.register(Blocks.REDSTONE_TORCH, 4, new ModelIdentifier("redstone_torch", "wall_w"));
        this.modelShaper.register(Blocks.REDSTONE_TORCH, 5, new ModelIdentifier("redstone_torch", "standing"));
        this.modelShaper.register(Blocks.UNLIT_REDSTONE_TORCH, 0, new ModelIdentifier("unlit_redstone_torch", "standing"));
        this.modelShaper.register(Blocks.UNLIT_REDSTONE_TORCH, 1, new ModelIdentifier("unlit_redstone_torch", "wall_n"));
        this.modelShaper.register(Blocks.UNLIT_REDSTONE_TORCH, 2, new ModelIdentifier("unlit_redstone_torch", "wall_s"));
        this.modelShaper.register(Blocks.UNLIT_REDSTONE_TORCH, 3, new ModelIdentifier("unlit_redstone_torch", "wall_e"));
        this.modelShaper.register(Blocks.UNLIT_REDSTONE_TORCH, 4, new ModelIdentifier("unlit_redstone_torch", "wall_w"));
        this.modelShaper.register(Blocks.UNLIT_REDSTONE_TORCH, 5, new ModelIdentifier("unlit_redstone_torch", "standing"));
        this.modelShaper.register(Blocks.POTATOES, 0, new ModelIdentifier("potatoes", "growth_stage0"));
        this.modelShaper.register(Blocks.POTATOES, 1, new ModelIdentifier("potatoes", "growth_stage1"));
        this.modelShaper.register(Blocks.POTATOES, 2, new ModelIdentifier("potatoes", "growth_stage2"));
        this.modelShaper.register(Blocks.POTATOES, 3, new ModelIdentifier("potatoes", "growth_stage3"));
        this.modelShaper.register(Blocks.POTATOES, 4, new ModelIdentifier("potatoes", "growth_stage4"));
        this.modelShaper.register(Blocks.POTATOES, 5, new ModelIdentifier("potatoes", "growth_stage5"));
        this.modelShaper.register(Blocks.POTATOES, 6, new ModelIdentifier("potatoes", "growth_stage6"));
        this.modelShaper.register(Blocks.POTATOES, 7, new ModelIdentifier("potatoes", "grown"));
        this.modelShaper.register(Blocks.CARROTS, 0, new ModelIdentifier("carrots", "growth_stage0"));
        this.modelShaper.register(Blocks.CARROTS, 1, new ModelIdentifier("carrots", "growth_stage1"));
        this.modelShaper.register(Blocks.CARROTS, 2, new ModelIdentifier("carrots", "growth_stage2"));
        this.modelShaper.register(Blocks.CARROTS, 3, new ModelIdentifier("carrots", "growth_stage3"));
        this.modelShaper.register(Blocks.CARROTS, 4, new ModelIdentifier("carrots", "growth_stage4"));
        this.modelShaper.register(Blocks.CARROTS, 5, new ModelIdentifier("carrots", "growth_stage5"));
        this.modelShaper.register(Blocks.CARROTS, 6, new ModelIdentifier("carrots", "growth_stage6"));
        this.modelShaper.register(Blocks.CARROTS, 7, new ModelIdentifier("carrots", "grown"));
        this.modelShaper.register(Blocks.NETHER_WART, 0, new ModelIdentifier("nether_wart", "growth_stage0"));
        this.modelShaper.register(Blocks.NETHER_WART, 1, new ModelIdentifier("nether_wart", "growth_stage1"));
        this.modelShaper.register(Blocks.NETHER_WART, 2, new ModelIdentifier("nether_wart", "growth_stage2"));
        this.modelShaper.register(Blocks.NETHER_WART, 3, new ModelIdentifier("nether_wart", "grown"));
        this.modelShaper.register(Blocks.WHEAT, 0, new ModelIdentifier("wheat", "growth_stage0"));
        this.modelShaper.register(Blocks.WHEAT, 1, new ModelIdentifier("wheat", "growth_stage1"));
        this.modelShaper.register(Blocks.WHEAT, 2, new ModelIdentifier("wheat", "growth_stage2"));
        this.modelShaper.register(Blocks.WHEAT, 3, new ModelIdentifier("wheat", "growth_stage3"));
        this.modelShaper.register(Blocks.WHEAT, 4, new ModelIdentifier("wheat", "growth_stage4"));
        this.modelShaper.register(Blocks.WHEAT, 5, new ModelIdentifier("wheat", "growth_stage5"));
        this.modelShaper.register(Blocks.WHEAT, 6, new ModelIdentifier("wheat", "growth_stage6"));
        this.modelShaper.register(Blocks.WHEAT, 7, new ModelIdentifier("wheat", "grown"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 0, new ModelIdentifier("stone_button", "down"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 1, new ModelIdentifier("stone_button", "east"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 2, new ModelIdentifier("stone_button", "west"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 3, new ModelIdentifier("stone_button", "south"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 4, new ModelIdentifier("stone_button", "north"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 5, new ModelIdentifier("stone_button", "up"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 6, new ModelIdentifier("stone_button", "inventory"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 8, new ModelIdentifier("stone_button", "pressed_down"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 9, new ModelIdentifier("stone_button", "pressed_east"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 10, new ModelIdentifier("stone_button", "pressed_west"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 11, new ModelIdentifier("stone_button", "pressed_south"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 12, new ModelIdentifier("stone_button", "pressed_north"));
        this.modelShaper.register(Blocks.STONE_BUTTON, 13, new ModelIdentifier("stone_button", "pressed_up"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 0, new ModelIdentifier("wooden_button", "down"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 1, new ModelIdentifier("wooden_button", "east"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 2, new ModelIdentifier("wooden_button", "west"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 3, new ModelIdentifier("wooden_button", "south"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 4, new ModelIdentifier("wooden_button", "north"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 5, new ModelIdentifier("wooden_button", "up"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 6, new ModelIdentifier("wooden_button", "inventory"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 8, new ModelIdentifier("wooden_button", "pressed_down"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 9, new ModelIdentifier("wooden_button", "pressed_east"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 10, new ModelIdentifier("wooden_button", "pressed_west"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 11, new ModelIdentifier("wooden_button", "pressed_south"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 12, new ModelIdentifier("wooden_button", "pressed_north"));
        this.modelShaper.register(Blocks.WOODEN_BUTTON, 13, new ModelIdentifier("wooden_button", "pressed_up"));
        this.modelShaper.register(Blocks.NETHER_PORTAL, new BlockRenderDispatcher__PortalModelProvider());
        this.modelShaper.register(Blocks.REDSTONE_WIRE, new BlockRenderDispatcher__RedstoneWireModelProvider());
        this.modelShaper.register(Blocks.TRIPWIRE_HOOK, new BlockRenderDispatcher__TripwireHookModelProvider());
        this.modelShaper.register(Blocks.TRIPWIRE, new BlockRenderDispatcher__TripwireModelProvider());
        this.modelShaper.register(Blocks.VINE, new BlockRenderDispatcher__VineModelProvider());
        this.modelShaper.register(Blocks.FIRE, new BlockRenderDispatcher__FireModelProvider());
        this.modelShaper.register(Blocks.REPEATER, new BlockRenderDispatcher__DiodeModelProvider(Blocks.REPEATER));
        this.modelShaper.register(Blocks.POWERED_REPEATER, new BlockRenderDispatcher__DiodeModelProvider(Blocks.POWERED_REPEATER));
        this.modelShaper.register(Blocks.WOODEN_DOOR, new BlockRenderDispatcher__DoorModelProvider(Blocks.WOODEN_DOOR));
        this.modelShaper.register(Blocks.IRON_DOOR, new BlockRenderDispatcher__DoorModelProvider(Blocks.IRON_DOOR));
        this.modelShaper.register(Blocks.MELON_STEM, new BlockRenderDispatcher__StemModelProvider(Blocks.MELON_STEM));
        this.modelShaper.register(Blocks.PUMPKIN_STEM, new BlockRenderDispatcher__StemModelProvider(Blocks.PUMPKIN_STEM));
        this.modelShaper.register(Blocks.LILY_PAD, new BlockRenderDispatcher__LilyPadModelProvider());
        this.modelShaper.register(Blocks.STAINED_GLASS_PANE, new BlockRenderDispatcher__PaneModelProvider(Blocks.STAINED_GLASS_PANE));
        this.modelShaper.register(Blocks.GLASS_PANE, new BlockRenderDispatcher__PaneModelProvider(Blocks.GLASS_PANE));
        this.modelShaper.register(Blocks.IRON_BARS, new BlockRenderDispatcher__PaneModelProvider(Blocks.IRON_BARS));
        this.modelShaper.register(Blocks.COBBLESTONE_WALL, new BlockRenderDispatcher__WallModelProvider());
        this.modelShaper.register(Blocks.FENCE, new BlockRenderDispatcher__FenceModelProvider(Blocks.FENCE));
        this.modelShaper.register(Blocks.NETHER_BRICK_FENCE, new BlockRenderDispatcher__FenceModelProvider(Blocks.NETHER_BRICK_FENCE));
        this.modelShaper.register(Blocks.FENCE_GATE, new BlockRenderDispatcher__FenceGateModelProvider());
        this.modelShaper.register(Blocks.FLOWER_POT, new BlockRenderDispatcher__FlowerPotModelProvider());
        this.modelShaper.register(Blocks.DOUBLE_PLANT, new BlockRenderDispatcher__DoublePlantModelProvider());
        this.modelShaper.register(Blocks.OAK_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.OAK_STAIRS));
        this.modelShaper.register(Blocks.STONE_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.STONE_STAIRS));
        this.modelShaper.register(Blocks.BRICK_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.BRICK_STAIRS));
        this.modelShaper.register(Blocks.STONE_BRICK_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.STONE_BRICK_STAIRS));
        this.modelShaper.register(Blocks.NETHER_BRICK_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.NETHER_BRICK_STAIRS));
        this.modelShaper.register(Blocks.SANDSTONE_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.SANDSTONE_STAIRS));
        this.modelShaper.register(Blocks.SPRUCE_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.SPRUCE_STAIRS));
        this.modelShaper.register(Blocks.BIRCH_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.BIRCH_STAIRS));
        this.modelShaper.register(Blocks.JUNGLE_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.JUNGLE_STAIRS));
        this.modelShaper.register(Blocks.QUARTZ_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.QUARTZ_STAIRS));
        this.modelShaper.register(Blocks.ACACIA_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.ACACIA_STAIRS));
        this.modelShaper.register(Blocks.DARK_OAK_STAIRS, new BlockRenderDispatcher__StairsModelProvider(Blocks.DARK_OAK_STAIRS));
        this.registerColoredBlockModels(Blocks.WOOL, "wool");
        this.registerColoredBlockModels(Blocks.STAINED_HARDENED_CLAY, "stained_hardened_clay");
        this.registerColoredBlockModels(Blocks.STAINED_GLASS, "stained_glass");
        this.registerColoredBlockModels(Blocks.CARPET, "carpet");
        this.m_64517924();
        this.sprite = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.BLOCKS_LOCATION)).getSprite("missingno");
        this.model = this.modelShaper.getManager().getModel(new ModelIdentifier("missingno"));
    }

    private void m_64517924() {
        this.modelShaper.register(Blocks.REEDS, 0, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 1, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 2, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 3, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 4, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 5, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 6, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 7, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 8, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 9, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 10, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 11, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 12, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 13, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 14, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.REEDS, 15, new ModelIdentifier("reeds"));
        this.modelShaper.register(Blocks.CACTUS, 0, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 1, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 2, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 3, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 4, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 5, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 6, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 7, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 8, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 9, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 10, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 11, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 12, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 13, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 14, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.CACTUS, 15, new ModelIdentifier("cactus"));
        this.modelShaper.register(Blocks.MONSTER_EGG, 0, new ModelIdentifier("monster_egg", "stone"));
        this.modelShaper.register(Blocks.MONSTER_EGG, 1, new ModelIdentifier("monster_egg", "cobblestone"));
        this.modelShaper.register(Blocks.MONSTER_EGG, 2, new ModelIdentifier("monster_egg", "stone_brick"));
        this.modelShaper.register(Blocks.MONSTER_EGG, 3, new ModelIdentifier("monster_egg", "mossy_brick"));
        this.modelShaper.register(Blocks.MONSTER_EGG, 4, new ModelIdentifier("monster_egg", "cracked"));
        this.modelShaper.register(Blocks.MONSTER_EGG, 5, new ModelIdentifier("monster_egg", "chiseled"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 0, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 1, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 2, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 3, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 4, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 5, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 6, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 7, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 8, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 9, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 10, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 11, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 12, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 13, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 14, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.RED_MUSHROOM_BLOCK, 15, new ModelIdentifier("red_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 0, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 1, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 2, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 3, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 4, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 5, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 6, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 7, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 8, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 9, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 10, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 11, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 12, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 13, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 14, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.BROWN_MUSHROOM_BLOCK, 15, new ModelIdentifier("brown_mushroom_block"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 0, new ModelIdentifier("heavy_weighted_pressure_plate", "up"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 1, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 2, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 3, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 4, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 5, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 6, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 7, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 8, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 9, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 10, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 11, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 12, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 13, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 14, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 15, new ModelIdentifier("heavy_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, new ModelIdentifier("heavy_weighted_pressure_plate", "inventory"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 0, new ModelIdentifier("light_weighted_pressure_plate", "up"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 1, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 2, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 3, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 4, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 5, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 6, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 7, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 8, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 9, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 10, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 11, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 12, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 13, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 14, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 15, new ModelIdentifier("light_weighted_pressure_plate", "down"));
        this.modelShaper.register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, new ModelIdentifier("light_weighted_pressure_plate", "inventory"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 0, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 1, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 2, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 3, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 4, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 5, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 6, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 7, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 8, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 9, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 10, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 11, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 12, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 13, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 14, new ModelIdentifier("daylight_detector"));
        this.modelShaper.register(Blocks.DAYLIGHT_DETECTOR, 15, new ModelIdentifier("daylight_detector"));
    }

    private void registerColoredBlockModels(Block var1, String var2) {
        this.modelShaper.register(var1, 0, new ModelIdentifier(var2, "black"));
        this.modelShaper.register(var1, 1, new ModelIdentifier(var2, "red"));
        this.modelShaper.register(var1, 2, new ModelIdentifier(var2, "green"));
        this.modelShaper.register(var1, 3, new ModelIdentifier(var2, "brown"));
        this.modelShaper.register(var1, 4, new ModelIdentifier(var2, "blue"));
        this.modelShaper.register(var1, 5, new ModelIdentifier(var2, "purple"));
        this.modelShaper.register(var1, 6, new ModelIdentifier(var2, "cyan"));
        this.modelShaper.register(var1, 7, new ModelIdentifier(var2, "silver"));
        this.modelShaper.register(var1, 8, new ModelIdentifier(var2, "gray"));
        this.modelShaper.register(var1, 9, new ModelIdentifier(var2, "pink"));
        this.modelShaper.register(var1, 10, new ModelIdentifier(var2, "lime"));
        this.modelShaper.register(var1, 11, new ModelIdentifier(var2, "yellow"));
        this.modelShaper.register(var1, 12, new ModelIdentifier(var2, "light_blue"));
        this.modelShaper.register(var1, 13, new ModelIdentifier(var2, "magenta"));
        this.modelShaper.register(var1, 14, new ModelIdentifier(var2, "orange"));
        this.modelShaper.register(var1, 15, new ModelIdentifier(var2, "white"));
    }

    public void register(int var1, BlockRenderer var2) {
        if (var1 >= this.renderers.size()) {
            for (int var3 = this.renderers.size(); var3 <= var1; var3++) {
                this.renderers.add(null);
            }
        }

        this.renderers.set(var1, var2);
    }

    public void renderMiningProgress(Block var1, BlockPos var2, Sprite var3, WorldView var4) {
        int var5 = var1.getRenderType();
        if (var5 != -1) {
            BlockRenderer var6 = this.getRenderer(var1, var4.getBlockMetadata(var2), var4, var2);
            var6.setWorld(var4);
            if (this.missingModel) {
                var6.setForcedSprite(this.sprite);
            } else {
                var6.setForcedSprite(var3);
            }

            var6.tesselateInWorld(var1, var2);
            var6.clearForcedSprite();
            this.missingModel = false;
        }
    }

    public boolean render(Block var1, BlockPos var2, WorldView var3) {
        int var4 = var1.getRenderType();
        if (var4 == -1) {
            return false;
        }

        int var5 = var3.getBlockMetadata(var2);

        try {
            BlockRenderer var6 = this.getRenderer(var1, var3.getBlockMetadata(var2), var3, var2);
            if (this.missingModel) {
                var6.setForcedSprite(this.sprite);
            }

            var6.setWorld(var3);
            boolean var10 = var6.tesselateInWorld(var1, var2);
            if (this.missingModel) {
                var6.clearForcedSprite();
                this.missingModel = false;
            }

            return var10;
        } catch (Throwable var9) {
            CrashReport var7 = CrashReport.of(var9, "Tesselating block in world");
            CrashReportCategory var8 = var7.addCategory("Block being tesselated");
            CrashReportCategory.addBlockDetails(var8, var2, var1, var5);
            throw new CrashException(var7);
        }
    }

    public BlockRenderer getModelRenderer() {
        return (BlockRenderer)this.renderers.get(0);
    }

    public BlockRenderer getRenderer(Block var1, int var2, WorldView var3, BlockPos var4) {
        int var5 = var1.getRenderType();
        if (var5 == 3) {
            BakedModel var6 = this.modelShaper.getModel(var1, var2, var3, var4);
            this.missingModel = var6 == null;
            if (this.missingModel) {
                LOGGER.debug("Missing model for block: {}, data {}", Block.REGISTRY.getKey(var1), var2);
            }

            this.modelRenderer.setModel(this.missingModel ? this.model : var6);
            return this.modelRenderer;
        } else {
            return (BlockRenderer)this.renderers.get(var1.getRenderType());
        }
    }

    public BlockRenderer getRenderer(Block var1, int var2) {
        int var3 = var1.getRenderType();
        if (var3 == 3) {
            BakedModel var4 = this.modelShaper.getModel(var1, var2);
            this.missingModel = var4 == null;
            if (this.missingModel) {
                LOGGER.debug("Missing model for block: {}, data {}", Block.REGISTRY.getKey(var1), var2);
            }

            this.modelRenderer.setModel(this.missingModel ? this.model : var4);
            return this.modelRenderer;
        } else {
            return (BlockRenderer)this.renderers.get(var1.getRenderType());
        }
    }

    public void renderAsItem(Block var1, int var2, float var3) {
        int var4 = var1.getRenderType();
        if (var4 != -1 && (var4 < this.renderers.size() || var4 == 3)) {
            BlockRenderer var5 = this.getRenderer(var1, var2);
            if (this.missingModel) {
                var5.setForcedSprite(this.sprite);
            }

            var5.tesselateAsItem(var1, var2, var3);
            if (this.missingModel) {
                var5.clearForcedSprite();
                this.missingModel = false;
            }
        }
    }

    public boolean isItem3d(Block var1, int var2) {
        int var3 = var1.getRenderType();
        if (var3 == 3) {
            BakedModel var4 = this.modelShaper.getModel(var1, var2);
            return var4 != null ? var4.isGui3d() : false;
        } else if (var3 == 2) {
            return true;
        } else {
            return var3 == -1 ? false : false;
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        this.registerModels();
    }
}

