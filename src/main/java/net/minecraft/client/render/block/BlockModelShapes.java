package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2469;
import net.minecraft.class_4787;
import net.minecraft.class_4788;
import net.minecraft.class_4789;
import net.minecraft.class_4790;
import net.minecraft.class_4791;
import net.minecraft.class_4792;
import net.minecraft.class_4793;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.DropperBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.Leaves1Block;
import net.minecraft.block.Leaves2Block;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.Log1Block;
import net.minecraft.block.Log2Block;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.RedSandstoneBlock;
import net.minecraft.block.RedSandstoneSlabBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.StoneBrickBlock;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.WoolBlock;
import net.minecraft.client.BlockStateMapper;
import net.minecraft.client.render.BlockStateIdentifierMapAccess;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
public class BlockModelShapes {
    private final Map models = Maps.newIdentityHashMap();
    private final BlockStateMapper blockStateMapper = new BlockStateMapper();
    private final BakedModelManager bakedModelManager;

    public BlockModelShapes(BakedModelManager var1) {
        this.bakedModelManager = var1;
        this.init();
    }

    public BlockStateMapper getBlockStateMapper() {
        return this.blockStateMapper;
    }

    public Sprite getParticleSprite(BlockState var1) {
        Block var2 = var1.getBlock();
        BakedModel var3 = this.getBakedModel(var1);
        if (var3 == null || var3 == this.bakedModelManager.getBakedModel()) {
            if (var2 == Blocks.WALL_SIGN
                || var2 == Blocks.STANDING_SIGN
                || var2 == Blocks.CHEST
                || var2 == Blocks.TRAPPED_CHEST
                || var2 == Blocks.STANDING_BANNER
                || var2 == Blocks.WALL_BANNER) {
                return this.bakedModelManager.getAtlas().getSprite("minecraft:blocks/planks_oak");
            }

            if (var2 == Blocks.ENDERCHEST) {
                return this.bakedModelManager.getAtlas().getSprite("minecraft:blocks/obsidian");
            }

            if (var2 == Blocks.FLOWING_LAVA || var2 == Blocks.LAVA) {
                return this.bakedModelManager.getAtlas().getSprite("minecraft:blocks/lava_still");
            }

            if (var2 == Blocks.FLOWING_WATER || var2 == Blocks.WATER) {
                return this.bakedModelManager.getAtlas().getSprite("minecraft:blocks/water_still");
            }

            if (var2 == Blocks.SKULL) {
                return this.bakedModelManager.getAtlas().getSprite("minecraft:blocks/soul_sand");
            }

            if (var2 == Blocks.BARRIER) {
                return this.bakedModelManager.getAtlas().getSprite("minecraft:items/barrier");
            }
        }

        if (var3 == null) {
            var3 = this.bakedModelManager.getBakedModel();
        }

        return var3.getParticleSprite();
    }

    public BakedModel getBakedModel(BlockState var1) {
        BakedModel var2 = (BakedModel)this.models.get(var1);
        if (var2 == null) {
            var2 = this.bakedModelManager.getBakedModel();
        }

        return var2;
    }

    public BakedModelManager getBakedModelManager() {
        return this.bakedModelManager;
    }

    public void reload() {
        this.models.clear();

        for (Entry var2 : this.blockStateMapper.getBlockStateMap().entrySet()) {
            this.models.put(var2.getKey(), this.bakedModelManager.getByIdentifier((ModelIdentifier)var2.getValue()));
        }
    }

    public void putBlock(Block var1, BlockStateIdentifierMapAccess var2) {
        this.blockStateMapper.putBlock(var1, var2);
    }

    public void addBlocks(Block... var1) {
        this.blockStateMapper.putBlocks(var1);
    }

    private void init() {
        this.addBlocks(
            Blocks.AIR,
            Blocks.FLOWING_WATER,
            Blocks.WATER,
            Blocks.FLOWING_LAVA,
            Blocks.LAVA,
            Blocks.PISTON_EXTENSION,
            Blocks.CHEST,
            Blocks.ENDERCHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.STANDING_SIGN,
            Blocks.SKULL,
            Blocks.END_PORTAL,
            Blocks.BARRIER,
            Blocks.WALL_SIGN,
            Blocks.WALL_BANNER,
            Blocks.STANDING_BANNER
        );
        this.putBlock(Blocks.STONE, new class_2469().method_10093(StoneBlock.VARIANT).method_10092());
        this.putBlock(Blocks.PRISMARINE, new class_2469().method_10093(PrismarineBlock.VARIANT).method_10092());
        this.putBlock(
            Blocks.LEAVES,
            new class_2469()
                .method_10093(Leaves1Block.VARIANT)
                .method_10094("_leaves")
                .method_10095(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE)
                .method_10092()
        );
        this.putBlock(
            Blocks.LEAVES2,
            new class_2469()
                .method_10093(Leaves2Block.VARIANT)
                .method_10094("_leaves")
                .method_10095(LeavesBlock.CHECK_DECAY, LeavesBlock.DECAYABLE)
                .method_10092()
        );
        this.putBlock(Blocks.CACTUS, new class_2469().method_10095(CactusBlock.AGE).method_10092());
        this.putBlock(Blocks.SUGARCANE, new class_2469().method_10095(SugarCaneBlock.AGE).method_10092());
        this.putBlock(Blocks.JUKEBOX, new class_2469().method_10095(JukeboxBlock.HAS_RECORD).method_10092());
        this.putBlock(Blocks.COMMAND_BLOCK, new class_2469().method_10095(CommandBlock.TRIGGERED).method_10092());
        this.putBlock(Blocks.COBBLESTONE_WALL, new class_2469().method_10093(WallBlock.VARIANT).method_10094("_wall").method_10092());
        this.putBlock(Blocks.DOUBLE_PLANT, new class_2469().method_10093(DoublePlantBlock.VARIANT).method_10095(DoublePlantBlock.FACING).method_10092());
        this.putBlock(Blocks.OAK_FENCE_GATE, new class_2469().method_10095(FenceGateBlock.POWERED).method_10092());
        this.putBlock(Blocks.SPRUCE_FENCE_GATE, new class_2469().method_10095(FenceGateBlock.POWERED).method_10092());
        this.putBlock(Blocks.BIRCH_FENCE_GATE, new class_2469().method_10095(FenceGateBlock.POWERED).method_10092());
        this.putBlock(Blocks.JUNGLE_FENCE_GATE, new class_2469().method_10095(FenceGateBlock.POWERED).method_10092());
        this.putBlock(Blocks.DARK_OAK_FENCE_GATE, new class_2469().method_10095(FenceGateBlock.POWERED).method_10092());
        this.putBlock(Blocks.ACACIA_FENCE_GATE, new class_2469().method_10095(FenceGateBlock.POWERED).method_10092());
        this.putBlock(Blocks.TRIPWIRE, new class_2469().method_10095(TripwireBlock.DISARMED, TripwireBlock.POWERED).method_10092());
        this.putBlock(Blocks.DOUBLE_WOODEN_SLAB, new class_2469().method_10093(PlanksBlock.VARIANT).method_10094("_double_slab").method_10092());
        this.putBlock(Blocks.WOODEN_SLAB, new class_2469().method_10093(PlanksBlock.VARIANT).method_10094("_slab").method_10092());
        this.putBlock(Blocks.TNT, new class_2469().method_10095(TntBlock.EXPLODE).method_10092());
        this.putBlock(Blocks.FIRE, new class_2469().method_10095(FireBlock.AGE).method_10092());
        this.putBlock(Blocks.REDSTONE_WIRE, new class_2469().method_10095(RedstoneWireBlock.POWER).method_10092());
        this.putBlock(Blocks.OAK_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.SPRUCE_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.BIRCH_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.JUNGLE_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.ACACIA_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.DARK_OAK_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.IRON_DOOR, new class_2469().method_10095(DoorBlock.POWERED).method_10092());
        this.putBlock(Blocks.WOOL, new class_2469().method_10093(WoolBlock.COLOR).method_10094("_wool").method_10092());
        this.putBlock(Blocks.CARPET, new class_2469().method_10093(WoolBlock.COLOR).method_10094("_carpet").method_10092());
        this.putBlock(Blocks.STAINED_TERRACOTTA, new class_2469().method_10093(WoolBlock.COLOR).method_10094("_stained_hardened_clay").method_10092());
        this.putBlock(Blocks.STAINED_GLASS_PANE, new class_2469().method_10093(WoolBlock.COLOR).method_10094("_stained_glass_pane").method_10092());
        this.putBlock(Blocks.STAINED_GLASS, new class_2469().method_10093(WoolBlock.COLOR).method_10094("_stained_glass").method_10092());
        this.putBlock(Blocks.SANDSTONE, new class_2469().method_10093(SandstoneBlock.VARIANT).method_10092());
        this.putBlock(Blocks.RED_SANDSTONE, new class_2469().method_10093(RedSandstoneBlock.TYPE).method_10092());
        this.putBlock(Blocks.TALLGRASS, new class_2469().method_10093(TallPlantBlock.TYPE).method_10092());
        this.putBlock(Blocks.BED, new class_2469().method_10095(BedBlock.OCCUPIED).method_10092());
        this.putBlock(Blocks.YELLOW_FLOWER, new class_2469().method_10093(Blocks.YELLOW_FLOWER.getFlowerProperties()).method_10092());
        this.putBlock(Blocks.RED_FLOWER, new class_2469().method_10093(Blocks.RED_FLOWER.getFlowerProperties()).method_10092());
        this.putBlock(Blocks.STONE_SLAB, new class_2469().method_10093(StoneSlabBlock.VARIANT).method_10094("_slab").method_10092());
        this.putBlock(Blocks.STONE_SLAB2, new class_2469().method_10093(RedSandstoneSlabBlock.VARIANT).method_10094("_slab").method_10092());
        this.putBlock(Blocks.MONSTER_EGG, new class_2469().method_10093(InfestedBlock.VARIANT).method_10094("_monster_egg").method_10092());
        this.putBlock(Blocks.STONE_BRICKS, new class_2469().method_10093(StoneBrickBlock.VARIANT).method_10092());
        this.putBlock(Blocks.DISPENSER, new class_2469().method_10095(DispenserBlock.TRIGGERED).method_10092());
        this.putBlock(Blocks.DROPPER, new class_2469().method_10095(DropperBlock.TRIGGERED).method_10092());
        this.putBlock(Blocks.LOG, new class_2469().method_10093(Log1Block.VARIANT).method_10094("_log").method_10092());
        this.putBlock(Blocks.LOG2, new class_2469().method_10093(Log2Block.VARIANT).method_10094("_log").method_10092());
        this.putBlock(Blocks.PLANKS, new class_2469().method_10093(PlanksBlock.VARIANT).method_10094("_planks").method_10092());
        this.putBlock(Blocks.SAPLING, new class_2469().method_10093(SaplingBlock.TYPE).method_10094("_sapling").method_10092());
        this.putBlock(Blocks.SAND, new class_2469().method_10093(SandBlock.sandType).method_10092());
        this.putBlock(Blocks.HOPPER, new class_2469().method_10095(HopperBlock.ENABLED).method_10092());
        this.putBlock(Blocks.FLOWER_POT, new class_2469().method_10095(FlowerPotBlock.LEGACY_DATA).method_10092());
        this.putBlock(Blocks.QUARTZ_BLOCK, new class_4787(this));
        this.putBlock(Blocks.DEADBUSH, new class_4788(this));
        this.putBlock(Blocks.PUMPKIN_STEM, new class_4789(this));
        this.putBlock(Blocks.MELON_STEM, new class_4790(this));
        this.putBlock(Blocks.DIRT, new class_4791(this));
        this.putBlock(Blocks.DOUBLE_STONE_SLAB, new class_4792(this));
        this.putBlock(Blocks.DOUBLE_STONE_SLAB2, new class_4793(this));
    }
}

