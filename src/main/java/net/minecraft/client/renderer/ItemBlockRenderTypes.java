package net.minecraft.client.renderer;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

@Environment(EnvType.CLIENT)
public class ItemBlockRenderTypes {
    private static final Map<Block, RenderType> TYPE_BY_BLOCK = Util.make(Maps.newHashMap(), map -> {
        RenderType renderType = RenderType.tripwire();
        map.put(Blocks.TRIPWIRE, renderType);
        RenderType renderType2 = RenderType.cutoutMipped();
        map.put(Blocks.GRASS_BLOCK, renderType2);
        map.put(Blocks.IRON_BARS, renderType2);
        map.put(Blocks.GLASS_PANE, renderType2);
        map.put(Blocks.TRIPWIRE_HOOK, renderType2);
        map.put(Blocks.HOPPER, renderType2);
        map.put(Blocks.CHAIN, renderType2);
        map.put(Blocks.JUNGLE_LEAVES, renderType2);
        map.put(Blocks.OAK_LEAVES, renderType2);
        map.put(Blocks.SPRUCE_LEAVES, renderType2);
        map.put(Blocks.ACACIA_LEAVES, renderType2);
        map.put(Blocks.BIRCH_LEAVES, renderType2);
        map.put(Blocks.DARK_OAK_LEAVES, renderType2);
        RenderType renderType3 = RenderType.cutout();
        map.put(Blocks.OAK_SAPLING, renderType3);
        map.put(Blocks.SPRUCE_SAPLING, renderType3);
        map.put(Blocks.BIRCH_SAPLING, renderType3);
        map.put(Blocks.JUNGLE_SAPLING, renderType3);
        map.put(Blocks.ACACIA_SAPLING, renderType3);
        map.put(Blocks.DARK_OAK_SAPLING, renderType3);
        map.put(Blocks.GLASS, renderType3);
        map.put(Blocks.WHITE_BED, renderType3);
        map.put(Blocks.ORANGE_BED, renderType3);
        map.put(Blocks.MAGENTA_BED, renderType3);
        map.put(Blocks.LIGHT_BLUE_BED, renderType3);
        map.put(Blocks.YELLOW_BED, renderType3);
        map.put(Blocks.LIME_BED, renderType3);
        map.put(Blocks.PINK_BED, renderType3);
        map.put(Blocks.GRAY_BED, renderType3);
        map.put(Blocks.LIGHT_GRAY_BED, renderType3);
        map.put(Blocks.CYAN_BED, renderType3);
        map.put(Blocks.PURPLE_BED, renderType3);
        map.put(Blocks.BLUE_BED, renderType3);
        map.put(Blocks.BROWN_BED, renderType3);
        map.put(Blocks.GREEN_BED, renderType3);
        map.put(Blocks.RED_BED, renderType3);
        map.put(Blocks.BLACK_BED, renderType3);
        map.put(Blocks.POWERED_RAIL, renderType3);
        map.put(Blocks.DETECTOR_RAIL, renderType3);
        map.put(Blocks.COBWEB, renderType3);
        map.put(Blocks.GRASS, renderType3);
        map.put(Blocks.FERN, renderType3);
        map.put(Blocks.DEAD_BUSH, renderType3);
        map.put(Blocks.SEAGRASS, renderType3);
        map.put(Blocks.TALL_SEAGRASS, renderType3);
        map.put(Blocks.DANDELION, renderType3);
        map.put(Blocks.POPPY, renderType3);
        map.put(Blocks.BLUE_ORCHID, renderType3);
        map.put(Blocks.ALLIUM, renderType3);
        map.put(Blocks.AZURE_BLUET, renderType3);
        map.put(Blocks.RED_TULIP, renderType3);
        map.put(Blocks.ORANGE_TULIP, renderType3);
        map.put(Blocks.WHITE_TULIP, renderType3);
        map.put(Blocks.PINK_TULIP, renderType3);
        map.put(Blocks.OXEYE_DAISY, renderType3);
        map.put(Blocks.CORNFLOWER, renderType3);
        map.put(Blocks.WITHER_ROSE, renderType3);
        map.put(Blocks.LILY_OF_THE_VALLEY, renderType3);
        map.put(Blocks.BROWN_MUSHROOM, renderType3);
        map.put(Blocks.RED_MUSHROOM, renderType3);
        map.put(Blocks.TORCH, renderType3);
        map.put(Blocks.WALL_TORCH, renderType3);
        map.put(Blocks.SOUL_TORCH, renderType3);
        map.put(Blocks.SOUL_WALL_TORCH, renderType3);
        map.put(Blocks.FIRE, renderType3);
        map.put(Blocks.SOUL_FIRE, renderType3);
        map.put(Blocks.SPAWNER, renderType3);
        map.put(Blocks.REDSTONE_WIRE, renderType3);
        map.put(Blocks.WHEAT, renderType3);
        map.put(Blocks.OAK_DOOR, renderType3);
        map.put(Blocks.LADDER, renderType3);
        map.put(Blocks.RAIL, renderType3);
        map.put(Blocks.IRON_DOOR, renderType3);
        map.put(Blocks.REDSTONE_TORCH, renderType3);
        map.put(Blocks.REDSTONE_WALL_TORCH, renderType3);
        map.put(Blocks.CACTUS, renderType3);
        map.put(Blocks.SUGAR_CANE, renderType3);
        map.put(Blocks.REPEATER, renderType3);
        map.put(Blocks.OAK_TRAPDOOR, renderType3);
        map.put(Blocks.SPRUCE_TRAPDOOR, renderType3);
        map.put(Blocks.BIRCH_TRAPDOOR, renderType3);
        map.put(Blocks.JUNGLE_TRAPDOOR, renderType3);
        map.put(Blocks.ACACIA_TRAPDOOR, renderType3);
        map.put(Blocks.DARK_OAK_TRAPDOOR, renderType3);
        map.put(Blocks.CRIMSON_TRAPDOOR, renderType3);
        map.put(Blocks.WARPED_TRAPDOOR, renderType3);
        map.put(Blocks.ATTACHED_PUMPKIN_STEM, renderType3);
        map.put(Blocks.ATTACHED_MELON_STEM, renderType3);
        map.put(Blocks.PUMPKIN_STEM, renderType3);
        map.put(Blocks.MELON_STEM, renderType3);
        map.put(Blocks.VINE, renderType3);
        map.put(Blocks.LILY_PAD, renderType3);
        map.put(Blocks.NETHER_WART, renderType3);
        map.put(Blocks.BREWING_STAND, renderType3);
        map.put(Blocks.COCOA, renderType3);
        map.put(Blocks.BEACON, renderType3);
        map.put(Blocks.FLOWER_POT, renderType3);
        map.put(Blocks.POTTED_OAK_SAPLING, renderType3);
        map.put(Blocks.POTTED_SPRUCE_SAPLING, renderType3);
        map.put(Blocks.POTTED_BIRCH_SAPLING, renderType3);
        map.put(Blocks.POTTED_JUNGLE_SAPLING, renderType3);
        map.put(Blocks.POTTED_ACACIA_SAPLING, renderType3);
        map.put(Blocks.POTTED_DARK_OAK_SAPLING, renderType3);
        map.put(Blocks.POTTED_FERN, renderType3);
        map.put(Blocks.POTTED_DANDELION, renderType3);
        map.put(Blocks.POTTED_POPPY, renderType3);
        map.put(Blocks.POTTED_BLUE_ORCHID, renderType3);
        map.put(Blocks.POTTED_ALLIUM, renderType3);
        map.put(Blocks.POTTED_AZURE_BLUET, renderType3);
        map.put(Blocks.POTTED_RED_TULIP, renderType3);
        map.put(Blocks.POTTED_ORANGE_TULIP, renderType3);
        map.put(Blocks.POTTED_WHITE_TULIP, renderType3);
        map.put(Blocks.POTTED_PINK_TULIP, renderType3);
        map.put(Blocks.POTTED_OXEYE_DAISY, renderType3);
        map.put(Blocks.POTTED_CORNFLOWER, renderType3);
        map.put(Blocks.POTTED_LILY_OF_THE_VALLEY, renderType3);
        map.put(Blocks.POTTED_WITHER_ROSE, renderType3);
        map.put(Blocks.POTTED_RED_MUSHROOM, renderType3);
        map.put(Blocks.POTTED_BROWN_MUSHROOM, renderType3);
        map.put(Blocks.POTTED_DEAD_BUSH, renderType3);
        map.put(Blocks.POTTED_CACTUS, renderType3);
        map.put(Blocks.CARROTS, renderType3);
        map.put(Blocks.POTATOES, renderType3);
        map.put(Blocks.COMPARATOR, renderType3);
        map.put(Blocks.ACTIVATOR_RAIL, renderType3);
        map.put(Blocks.IRON_TRAPDOOR, renderType3);
        map.put(Blocks.SUNFLOWER, renderType3);
        map.put(Blocks.LILAC, renderType3);
        map.put(Blocks.ROSE_BUSH, renderType3);
        map.put(Blocks.PEONY, renderType3);
        map.put(Blocks.TALL_GRASS, renderType3);
        map.put(Blocks.LARGE_FERN, renderType3);
        map.put(Blocks.SPRUCE_DOOR, renderType3);
        map.put(Blocks.BIRCH_DOOR, renderType3);
        map.put(Blocks.JUNGLE_DOOR, renderType3);
        map.put(Blocks.ACACIA_DOOR, renderType3);
        map.put(Blocks.DARK_OAK_DOOR, renderType3);
        map.put(Blocks.END_ROD, renderType3);
        map.put(Blocks.CHORUS_PLANT, renderType3);
        map.put(Blocks.CHORUS_FLOWER, renderType3);
        map.put(Blocks.BEETROOTS, renderType3);
        map.put(Blocks.KELP, renderType3);
        map.put(Blocks.KELP_PLANT, renderType3);
        map.put(Blocks.TURTLE_EGG, renderType3);
        map.put(Blocks.DEAD_TUBE_CORAL, renderType3);
        map.put(Blocks.DEAD_BRAIN_CORAL, renderType3);
        map.put(Blocks.DEAD_BUBBLE_CORAL, renderType3);
        map.put(Blocks.DEAD_FIRE_CORAL, renderType3);
        map.put(Blocks.DEAD_HORN_CORAL, renderType3);
        map.put(Blocks.TUBE_CORAL, renderType3);
        map.put(Blocks.BRAIN_CORAL, renderType3);
        map.put(Blocks.BUBBLE_CORAL, renderType3);
        map.put(Blocks.FIRE_CORAL, renderType3);
        map.put(Blocks.HORN_CORAL, renderType3);
        map.put(Blocks.DEAD_TUBE_CORAL_FAN, renderType3);
        map.put(Blocks.DEAD_BRAIN_CORAL_FAN, renderType3);
        map.put(Blocks.DEAD_BUBBLE_CORAL_FAN, renderType3);
        map.put(Blocks.DEAD_FIRE_CORAL_FAN, renderType3);
        map.put(Blocks.DEAD_HORN_CORAL_FAN, renderType3);
        map.put(Blocks.TUBE_CORAL_FAN, renderType3);
        map.put(Blocks.BRAIN_CORAL_FAN, renderType3);
        map.put(Blocks.BUBBLE_CORAL_FAN, renderType3);
        map.put(Blocks.FIRE_CORAL_FAN, renderType3);
        map.put(Blocks.HORN_CORAL_FAN, renderType3);
        map.put(Blocks.DEAD_TUBE_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.DEAD_BRAIN_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.DEAD_BUBBLE_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.DEAD_FIRE_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.DEAD_HORN_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.TUBE_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.BRAIN_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.BUBBLE_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.FIRE_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.HORN_CORAL_WALL_FAN, renderType3);
        map.put(Blocks.SEA_PICKLE, renderType3);
        map.put(Blocks.CONDUIT, renderType3);
        map.put(Blocks.BAMBOO_SAPLING, renderType3);
        map.put(Blocks.BAMBOO, renderType3);
        map.put(Blocks.POTTED_BAMBOO, renderType3);
        map.put(Blocks.SCAFFOLDING, renderType3);
        map.put(Blocks.STONECUTTER, renderType3);
        map.put(Blocks.LANTERN, renderType3);
        map.put(Blocks.SOUL_LANTERN, renderType3);
        map.put(Blocks.CAMPFIRE, renderType3);
        map.put(Blocks.SOUL_CAMPFIRE, renderType3);
        map.put(Blocks.SWEET_BERRY_BUSH, renderType3);
        map.put(Blocks.WEEPING_VINES, renderType3);
        map.put(Blocks.WEEPING_VINES_PLANT, renderType3);
        map.put(Blocks.TWISTING_VINES, renderType3);
        map.put(Blocks.TWISTING_VINES_PLANT, renderType3);
        map.put(Blocks.NETHER_SPROUTS, renderType3);
        map.put(Blocks.CRIMSON_FUNGUS, renderType3);
        map.put(Blocks.WARPED_FUNGUS, renderType3);
        map.put(Blocks.CRIMSON_ROOTS, renderType3);
        map.put(Blocks.WARPED_ROOTS, renderType3);
        map.put(Blocks.POTTED_CRIMSON_FUNGUS, renderType3);
        map.put(Blocks.POTTED_WARPED_FUNGUS, renderType3);
        map.put(Blocks.POTTED_CRIMSON_ROOTS, renderType3);
        map.put(Blocks.POTTED_WARPED_ROOTS, renderType3);
        map.put(Blocks.CRIMSON_DOOR, renderType3);
        map.put(Blocks.WARPED_DOOR, renderType3);
        RenderType renderType4 = RenderType.translucent();
        map.put(Blocks.ICE, renderType4);
        map.put(Blocks.NETHER_PORTAL, renderType4);
        map.put(Blocks.WHITE_STAINED_GLASS, renderType4);
        map.put(Blocks.ORANGE_STAINED_GLASS, renderType4);
        map.put(Blocks.MAGENTA_STAINED_GLASS, renderType4);
        map.put(Blocks.LIGHT_BLUE_STAINED_GLASS, renderType4);
        map.put(Blocks.YELLOW_STAINED_GLASS, renderType4);
        map.put(Blocks.LIME_STAINED_GLASS, renderType4);
        map.put(Blocks.PINK_STAINED_GLASS, renderType4);
        map.put(Blocks.GRAY_STAINED_GLASS, renderType4);
        map.put(Blocks.LIGHT_GRAY_STAINED_GLASS, renderType4);
        map.put(Blocks.CYAN_STAINED_GLASS, renderType4);
        map.put(Blocks.PURPLE_STAINED_GLASS, renderType4);
        map.put(Blocks.BLUE_STAINED_GLASS, renderType4);
        map.put(Blocks.BROWN_STAINED_GLASS, renderType4);
        map.put(Blocks.GREEN_STAINED_GLASS, renderType4);
        map.put(Blocks.RED_STAINED_GLASS, renderType4);
        map.put(Blocks.BLACK_STAINED_GLASS, renderType4);
        map.put(Blocks.WHITE_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.ORANGE_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.MAGENTA_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.YELLOW_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.LIME_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.PINK_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.GRAY_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.CYAN_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.PURPLE_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.BLUE_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.BROWN_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.GREEN_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.RED_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.BLACK_STAINED_GLASS_PANE, renderType4);
        map.put(Blocks.SLIME_BLOCK, renderType4);
        map.put(Blocks.HONEY_BLOCK, renderType4);
        map.put(Blocks.FROSTED_ICE, renderType4);
        map.put(Blocks.BUBBLE_COLUMN, renderType4);
    });
    private static final Map<Fluid, RenderType> TYPE_BY_FLUID = Util.make(Maps.newHashMap(), hashMap -> {
        RenderType renderType = RenderType.translucent();
        hashMap.put(Fluids.FLOWING_WATER, renderType);
        hashMap.put(Fluids.WATER, renderType);
    });
    private static boolean renderCutout;

    public static RenderType getChunkRenderType(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block instanceof LeavesBlock) {
            return renderCutout ? RenderType.cutoutMipped() : RenderType.solid();
        }

        RenderType renderType = TYPE_BY_BLOCK.get(block);
        return renderType != null ? renderType : RenderType.solid();
    }

    public static RenderType getMovingBlockRenderType(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block instanceof LeavesBlock) {
            return renderCutout ? RenderType.cutoutMipped() : RenderType.solid();
        } else {
            RenderType renderType = TYPE_BY_BLOCK.get(block);
            if (renderType != null) {
                return renderType == RenderType.translucent() ? RenderType.translucentMovingBlock() : renderType;
            } else {
                return RenderType.solid();
            }
        }
    }

    public static RenderType getRenderType(BlockState blockState, boolean bl) {
        RenderType renderType = getChunkRenderType(blockState);
        if (renderType == RenderType.translucent()) {
            if (!Minecraft.useShaderTransparency()) {
                return Sheets.translucentCullBlockSheet();
            } else {
                return bl ? Sheets.translucentCullBlockSheet() : Sheets.translucentItemSheet();
            }
        } else {
            return Sheets.cutoutBlockSheet();
        }
    }

    public static RenderType getRenderType(ItemStack itemStack, boolean bl) {
        Item item = itemStack.getItem();
        if (item instanceof BlockItem) {
            Block block = ((BlockItem)item).getBlock();
            return getRenderType(block.defaultBlockState(), bl);
        } else {
            return bl ? Sheets.translucentCullBlockSheet() : Sheets.translucentItemSheet();
        }
    }

    public static RenderType getRenderLayer(FluidState fluidState) {
        RenderType renderType = TYPE_BY_FLUID.get(fluidState.getType());
        return renderType != null ? renderType : RenderType.solid();
    }

    public static void setFancy(boolean fancy) {
        renderCutout = fancy;
    }
}

