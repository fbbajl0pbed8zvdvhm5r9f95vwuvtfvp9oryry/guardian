package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.DropperBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.KelpBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.client.resource.model.BlockModels;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.client.resource.model.VariantBlockModelProvider;

@Environment(EnvType.CLIENT)
public class BlockModelShaper {
    private final Map<BlockState, BakedModel> modelCache = Maps.newIdentityHashMap();
    private final BlockModels models = new BlockModels();
    private final ModelManager manager;

    public BlockModelShaper(ModelManager modelManager) {
        this.manager = modelManager;
        this.init();
    }

    public BlockModels getModels() {
        return this.models;
    }

    public TextureAtlasSprite getParticleIcon(BlockState blockState) {
        BakedModel bakedModel = this.getModel(blockState);
        if (bakedModel == this.manager.getMissingModel()) {
            Block block = blockState.getBlock();
            if (block == Blocks.WALL_SIGN
                || block == Blocks.STANDING_SIGN
                || block == Blocks.CHEST
                || block == Blocks.TRAPPED_CHEST
                || block instanceof BannerBlock
                || block instanceof BedBlock) {
                bakedModel = this.getModel(Blocks.OAK_PLANKS.defaultState());
            } else if (block == Blocks.ENDER_CHEST) {
                bakedModel = this.getModel(Blocks.OBSIDIAN.defaultState());
            } else {
                if (block == Blocks.LAVA) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/lava_still");
                }

                if (block == Blocks.WATER) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/water_still");
                }

                if (block instanceof SkullBlock) {
                    bakedModel = this.getModel(Blocks.SOUL_SAND.defaultState());
                } else {
                    if (block == Blocks.BARRIER) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:items/barrier");
                    }

                    if (block == Blocks.STRUCTURE_VOID) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:items/structure_void");
                    }

                    if (block == Blocks.SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/shulker_box_top");
                    }

                    if (block == Blocks.WHITE_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/white_shulker_box_top");
                    }

                    if (block == Blocks.ORANGE_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/orange_shulker_box_top");
                    }

                    if (block == Blocks.MAGENTA_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/magenta_shulker_box_top");
                    }

                    if (block == Blocks.LIGHT_BLUE_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/light_blue_shulker_box_top");
                    }

                    if (block == Blocks.YELLOW_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/yellow_shulker_box_top");
                    }

                    if (block == Blocks.LIME_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/lime_shulker_box_top");
                    }

                    if (block == Blocks.PINK_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/pink_shulker_box_top");
                    }

                    if (block == Blocks.GRAY_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/gray_shulker_box_top");
                    }

                    if (block == Blocks.SILVER_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/light_gray_shulker_box_top");
                    }

                    if (block == Blocks.CYAN_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/cyan_shulker_box_top");
                    }

                    if (block == Blocks.PURPLE_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/purple_shulker_box_top");
                    }

                    if (block == Blocks.BLUE_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/blue_shulker_box_top");
                    }

                    if (block == Blocks.BROWN_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/brown_shulker_box_top");
                    }

                    if (block == Blocks.GREEN_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/green_shulker_box_top");
                    }

                    if (block == Blocks.RED_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/red_shulker_box_top");
                    }

                    if (block == Blocks.BLACK_SHULKER_BOX) {
                        return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/black_shulker_box_top");
                    }
                }
            }
        }

        return bakedModel.getParticleIcon();
    }

    public BakedModel getModel(BlockState blockState) {
        BakedModel bakedModel = this.modelCache.get(blockState);
        if (bakedModel == null) {
            bakedModel = this.manager.getMissingModel();
        }

        return bakedModel;
    }

    public ModelManager getManager() {
        return this.manager;
    }

    public void rebuildCache() {
        this.modelCache.clear();

        for (Entry<BlockState, ModelIdentifier> entry : this.models.provide().entrySet()) {
            this.modelCache.put(entry.getKey(), this.manager.getModel(entry.getValue()));
        }
    }

    public void register(Block block, BlockModelProvider blockModelProvider) {
        this.models.register(block, blockModelProvider);
    }

    public void register(Block... blocks) {
        this.models.register(blocks);
    }

    private void init() {
        this.register(
            Blocks.AIR,
            Blocks.BUBBLE_COLUMN,
            Blocks.WATER,
            Blocks.LAVA,
            Blocks.MOVING_BLOCK,
            Blocks.CHEST,
            Blocks.ENDER_CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.STANDING_SIGN,
            Blocks.SKELETON_WALL_SKULL,
            Blocks.SKELETON_SKULL,
            Blocks.WITHER_SKELETON_WALL_SKULL,
            Blocks.WITHER_SKELETON_SKULL,
            Blocks.ZOMBIE_WALL_HEAD,
            Blocks.ZOMBIE_HEAD,
            Blocks.PLAYER_WALL_HEAD,
            Blocks.PLAYER_HEAD,
            Blocks.CREEPER_WALL_HEAD,
            Blocks.CREEPER_HEAD,
            Blocks.DRAGON_WALL_HEAD,
            Blocks.DRAGON_HEAD,
            Blocks.END_PORTAL,
            Blocks.BARRIER,
            Blocks.WALL_SIGN,
            Blocks.WHITE_BANNER,
            Blocks.ORANGE_BANNER,
            Blocks.MAGENTA_BANNER,
            Blocks.LIGHT_BLUE_BANNER,
            Blocks.YELLOW_BANNER,
            Blocks.LIME_BANNER,
            Blocks.PINK_BANNER,
            Blocks.GRAY_BANNER,
            Blocks.LIGHT_GRAY_BANNER,
            Blocks.CYAN_BANNER,
            Blocks.PURPLE_BANNER,
            Blocks.BLUE_BANNER,
            Blocks.BROWN_BANNER,
            Blocks.GREEN_BANNER,
            Blocks.RED_BANNER,
            Blocks.BLACK_BANNER,
            Blocks.WHITE_WALL_BANNER,
            Blocks.ORANGE_WALL_BANNER,
            Blocks.MAGENTA_WALL_BANNER,
            Blocks.LIGHT_BLUE_WALL_BANNER,
            Blocks.YELLOW_WALL_BANNER,
            Blocks.LIME_WALL_BANNER,
            Blocks.PINK_WALL_BANNER,
            Blocks.GRAY_WALL_BANNER,
            Blocks.LIGHT_GRAY_WALL_BANNER,
            Blocks.CYAN_WALL_BANNER,
            Blocks.PURPLE_WALL_BANNER,
            Blocks.BLUE_WALL_BANNER,
            Blocks.BROWN_WALL_BANNER,
            Blocks.GREEN_WALL_BANNER,
            Blocks.RED_WALL_BANNER,
            Blocks.BLACK_WALL_BANNER,
            Blocks.END_GATEWAY,
            Blocks.STRUCTURE_VOID,
            Blocks.SHULKER_BOX,
            Blocks.WHITE_SHULKER_BOX,
            Blocks.ORANGE_SHULKER_BOX,
            Blocks.MAGENTA_SHULKER_BOX,
            Blocks.LIGHT_BLUE_SHULKER_BOX,
            Blocks.YELLOW_SHULKER_BOX,
            Blocks.LIME_SHULKER_BOX,
            Blocks.PINK_SHULKER_BOX,
            Blocks.GRAY_SHULKER_BOX,
            Blocks.SILVER_SHULKER_BOX,
            Blocks.CYAN_SHULKER_BOX,
            Blocks.PURPLE_SHULKER_BOX,
            Blocks.BLUE_SHULKER_BOX,
            Blocks.BROWN_SHULKER_BOX,
            Blocks.GREEN_SHULKER_BOX,
            Blocks.RED_SHULKER_BOX,
            Blocks.BLACK_SHULKER_BOX,
            Blocks.WHITE_BED,
            Blocks.ORANGE_BED,
            Blocks.MAGENTA_BED,
            Blocks.LIGHT_BLUE_BED,
            Blocks.YELLOW_BED,
            Blocks.LIME_BED,
            Blocks.PINK_BED,
            Blocks.GRAY_BED,
            Blocks.LIGHT_GRAY_BED,
            Blocks.CYAN_BED,
            Blocks.PURPLE_BED,
            Blocks.BLUE_BED,
            Blocks.BROWN_BED,
            Blocks.GREEN_BED,
            Blocks.RED_BED,
            Blocks.BLACK_BED,
            Blocks.VOID_AIR,
            Blocks.CAVE_AIR,
            Blocks.CONDUIT
        );
        this.register(Blocks.OAK_LEAVES, new VariantBlockModelProvider.Builder().setUnusedProperties(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE).build());
        this.register(Blocks.SPRUCE_LEAVES, new VariantBlockModelProvider.Builder().setUnusedProperties(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE).build());
        this.register(Blocks.BIRCH_LEAVES, new VariantBlockModelProvider.Builder().setUnusedProperties(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE).build());
        this.register(Blocks.JUNGLE_LEAVES, new VariantBlockModelProvider.Builder().setUnusedProperties(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE).build());
        this.register(Blocks.ACACIA_LEAVES, new VariantBlockModelProvider.Builder().setUnusedProperties(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE).build());
        this.register(
            Blocks.DARK_OAK_LEAVES, new VariantBlockModelProvider.Builder().setUnusedProperties(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE).build()
        );
        this.register(Blocks.CACTUS, new VariantBlockModelProvider.Builder().setUnusedProperties(CactusBlock.AGE).build());
        this.register(Blocks.REEDS, new VariantBlockModelProvider.Builder().setUnusedProperties(SugarCaneBlock.AGE).build());
        this.register(Blocks.KELP, new VariantBlockModelProvider.Builder().setUnusedProperties(KelpBlock.AGE).build());
        this.register(Blocks.JUKEBOX, new VariantBlockModelProvider.Builder().setUnusedProperties(JukeboxBlock.HAS_RECORD).build());
        this.register(Blocks.FENCE_GATE, new VariantBlockModelProvider.Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.SPRUCE_FENCE_GATE, new VariantBlockModelProvider.Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.BIRCH_FENCE_GATE, new VariantBlockModelProvider.Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.JUNGLE_FENCE_GATE, new VariantBlockModelProvider.Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.DARK_OAK_FENCE_GATE, new VariantBlockModelProvider.Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.ACACIA_FENCE_GATE, new VariantBlockModelProvider.Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.TRIPWIRE, new VariantBlockModelProvider.Builder().setUnusedProperties(TripwireBlock.DISARMED, TripwireBlock.POWERED).build());
        this.register(Blocks.FIRE, new VariantBlockModelProvider.Builder().setUnusedProperties(FireBlock.AGE).build());
        this.register(Blocks.REDSTONE_WIRE, new VariantBlockModelProvider.Builder().setUnusedProperties(RedstoneWireBlock.POWER).build());
        this.register(Blocks.WOODEN_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.SPRUCE_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.BIRCH_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.JUNGLE_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.ACACIA_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.DARK_OAK_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.IRON_DOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.WHITE_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.ORANGE_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.MAGENTA_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.LIGHT_BLUE_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.YELLOW_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.LIME_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.PINK_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.GRAY_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.LIGHT_GRAY_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.CYAN_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.PURPLE_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.BLUE_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.BROWN_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.GREEN_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.RED_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.BLACK_BED, new VariantBlockModelProvider.Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.DISPENSER, new VariantBlockModelProvider.Builder().setUnusedProperties(DispenserBlock.TRIGGERED).build());
        this.register(Blocks.DROPPER, new VariantBlockModelProvider.Builder().setUnusedProperties(DropperBlock.TRIGGERED).build());
        this.register(Blocks.HOPPER, new VariantBlockModelProvider.Builder().setUnusedProperties(HopperBlock.ENABLED).build());
        this.register(
            Blocks.IRON_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(
            Blocks.OAK_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(
            Blocks.SPRUCE_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(
            Blocks.BIRCH_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(
            Blocks.JUNGLE_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(
            Blocks.ACACIA_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(
            Blocks.DARK_OAK_TRAPDOOR, new VariantBlockModelProvider.Builder().setUnusedProperties(TrapdoorBlock.POWERED, TrapdoorBlock.WATERLOGGED).build()
        );
        this.register(Blocks.NOTE_BLOCK, new VariantBlockModelProvider.Builder().setUnusedProperties(NoteBlock.POWERED).build());
        this.register(Blocks.NOTE_BLOCK, new VariantBlockModelProvider.Builder().setUnusedProperties(NoteBlock.POWERED).build());
        this.register(Blocks.OAK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.SPRUCE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.BIRCH_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.JUNGLE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.ACACIA_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.DARK_OAK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.STONE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.SANDSTONE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.PETRIFIED_OAK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.COBBLESTONE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.BRICK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.STONE_BRICK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.NETHER_BRICK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.QUARTZ_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.RED_SANDSTONE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.PURPUR_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.PRISMARINE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.PRISMARINE_BRICK_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.DARK_PRISMARINE_SLAB, new VariantBlockModelProvider.Builder().setUnusedProperties(SlabBlock.WATERLOGGED).build());
        this.register(Blocks.OAK_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.COBBLESTONE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.BRICK_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.STONE_BRICK_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.NETHER_BRICK_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.SANDSTONE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.SPRUCE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.BIRCH_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.JUNGLE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.QUARTZ_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.ACACIA_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.DARK_OAK_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.PRISMARINE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.PRISMARINE_BRICK_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.DARK_PRISMARINE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.RED_SANDSTONE_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.PURPUR_STAIRS, new VariantBlockModelProvider.Builder().setUnusedProperties(StairsBlock.WATERLOGGED).build());
        this.register(Blocks.LADDER, new VariantBlockModelProvider.Builder().setUnusedProperties(LadderBlock.WATERLOGGED).build());
    }
}

