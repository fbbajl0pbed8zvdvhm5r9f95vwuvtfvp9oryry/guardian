package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.ColoredBlock;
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
import net.minecraft.block.Leaves2Block;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.Log2Block;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.RedSandstoneBlock;
import net.minecraft.block.RedSandstoneSlab;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.StonebrickBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.client.resource.model.BlockModels;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.client.resource.model.VariantBlockModelProvider__Builder;

@Environment(EnvType.CLIENT)
public class BlockModelShaper {
    private final Map modelCache = Maps.newIdentityHashMap();
    private final BlockModels models = new BlockModels();
    private final ModelManager manager;

    public BlockModelShaper(ModelManager var1) {
        this.manager = var1;
        this.init();
    }

    public BlockModels getModels() {
        return this.models;
    }

    public TextureAtlasSprite getParticleIcon(BlockState var1) {
        Block var2 = var1.getBlock();
        BakedModel var3 = this.getModel(var1);
        if (var3 == null || var3 == this.manager.getMissingModel()) {
            if (var2 == Blocks.WALL_SIGN
                || var2 == Blocks.STANDING_SIGN
                || var2 == Blocks.CHEST
                || var2 == Blocks.TRAPPED_CHEST
                || var2 == Blocks.STANDING_BANNER
                || var2 == Blocks.WALL_BANNER) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/planks_oak");
            }

            if (var2 == Blocks.ENDER_CHEST) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/obsidian");
            }

            if (var2 == Blocks.FLOWING_LAVA || var2 == Blocks.LAVA) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/lava_still");
            }

            if (var2 == Blocks.FLOWING_WATER || var2 == Blocks.WATER) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/water_still");
            }

            if (var2 == Blocks.SKULL) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/soul_sand");
            }

            if (var2 == Blocks.BARRIER) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:items/barrier");
            }
        }

        if (var3 == null) {
            var3 = this.manager.getMissingModel();
        }

        return var3.getParticleIcon();
    }

    public BakedModel getModel(BlockState var1) {
        BakedModel var2 = (BakedModel)this.modelCache.get(var1);
        if (var2 == null) {
            var2 = this.manager.getMissingModel();
        }

        return var2;
    }

    public ModelManager getManager() {
        return this.manager;
    }

    public void rebuildCache() {
        this.modelCache.clear();

        for (Entry var2 : this.models.provide().entrySet()) {
            this.modelCache.put(var2.getKey(), this.manager.getModel((ModelIdentifier)var2.getValue()));
        }
    }

    public void register(Block var1, BlockModelProvider var2) {
        this.models.register(var1, var2);
    }

    public void register(Block... var1) {
        this.models.register(var1);
    }

    private void init() {
        this.register(
            Blocks.AIR,
            Blocks.FLOWING_WATER,
            Blocks.WATER,
            Blocks.FLOWING_LAVA,
            Blocks.LAVA,
            Blocks.MOVING_BLOCK,
            Blocks.CHEST,
            Blocks.ENDER_CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.STANDING_SIGN,
            Blocks.SKULL,
            Blocks.END_PORTAL,
            Blocks.BARRIER,
            Blocks.WALL_SIGN,
            Blocks.WALL_BANNER,
            Blocks.STANDING_BANNER
        );
        this.register(Blocks.STONE, new VariantBlockModelProvider__Builder().setProperty(StoneBlock.VARIANT).build());
        this.register(Blocks.PRISMARINE, new VariantBlockModelProvider__Builder().setProperty(PrismarineBlock.VARIANT).build());
        this.register(
            Blocks.LEAVES,
            new VariantBlockModelProvider__Builder()
                .setProperty(LeavesBlock.VARIANT)
                .setVariant("_leaves")
                .setUnusedProperties(AbstractLeavesBlock.CHECK_DECAY, AbstractLeavesBlock.DECAYABLE)
                .build()
        );
        this.register(
            Blocks.LEAVES2,
            new VariantBlockModelProvider__Builder()
                .setProperty(Leaves2Block.VARIANT)
                .setVariant("_leaves")
                .setUnusedProperties(AbstractLeavesBlock.CHECK_DECAY, AbstractLeavesBlock.DECAYABLE)
                .build()
        );
        this.register(Blocks.CACTUS, new VariantBlockModelProvider__Builder().setUnusedProperties(CactusBlock.AGE).build());
        this.register(Blocks.REEDS, new VariantBlockModelProvider__Builder().setUnusedProperties(SugarCaneBlock.AGE).build());
        this.register(Blocks.JUKEBOX, new VariantBlockModelProvider__Builder().setUnusedProperties(JukeboxBlock.HAS_RECORD).build());
        this.register(Blocks.COMMAND_BLOCK, new VariantBlockModelProvider__Builder().setUnusedProperties(CommandBlock.TRIGGERED).build());
        this.register(Blocks.COBBLESTONE_WALL, new VariantBlockModelProvider__Builder().setProperty(WallBlock.VARIANT).setVariant("_wall").build());
        this.register(
            Blocks.DOUBLE_PLANT,
            new VariantBlockModelProvider__Builder().setProperty(DoublePlantBlock.VARIANT).setUnusedProperties(DoublePlantBlock.FACING).build()
        );
        this.register(Blocks.FENCE_GATE, new VariantBlockModelProvider__Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.SPRUCE_FENCE_GATE, new VariantBlockModelProvider__Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.BIRCH_FENCE_GATE, new VariantBlockModelProvider__Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.JUNGLE_FENCE_GATE, new VariantBlockModelProvider__Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.DARK_OAK_FENCE_GATE, new VariantBlockModelProvider__Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.ACACIA_FENCE_GATE, new VariantBlockModelProvider__Builder().setUnusedProperties(FenceGateBlock.POWERED).build());
        this.register(Blocks.TRIPWIRE, new VariantBlockModelProvider__Builder().setUnusedProperties(TripwireBlock.DISARMED, TripwireBlock.POWERED).build());
        this.register(Blocks.DOUBLE_WOODEN_SLAB, new VariantBlockModelProvider__Builder().setProperty(PlanksBlock.VARIANT).setVariant("_double_slab").build());
        this.register(Blocks.WOODEN_SLAB, new VariantBlockModelProvider__Builder().setProperty(PlanksBlock.VARIANT).setVariant("_slab").build());
        this.register(Blocks.TNT, new VariantBlockModelProvider__Builder().setUnusedProperties(TntBlock.EXPLODE).build());
        this.register(Blocks.FIRE, new VariantBlockModelProvider__Builder().setUnusedProperties(FireBlock.AGE).build());
        this.register(Blocks.REDSTONE_WIRE, new VariantBlockModelProvider__Builder().setUnusedProperties(RedstoneWireBlock.POWER).build());
        this.register(Blocks.WOODEN_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.SPRUCE_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.BIRCH_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.JUNGLE_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.ACACIA_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.DARK_OAK_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.IRON_DOOR, new VariantBlockModelProvider__Builder().setUnusedProperties(DoorBlock.POWERED).build());
        this.register(Blocks.WOOL, new VariantBlockModelProvider__Builder().setProperty(ColoredBlock.COLOR).setVariant("_wool").build());
        this.register(Blocks.CARPET, new VariantBlockModelProvider__Builder().setProperty(ColoredBlock.COLOR).setVariant("_carpet").build());
        this.register(
            Blocks.STAINED_HARDENED_CLAY, new VariantBlockModelProvider__Builder().setProperty(ColoredBlock.COLOR).setVariant("_stained_hardened_clay").build()
        );
        this.register(
            Blocks.STAINED_GLASS_PANE, new VariantBlockModelProvider__Builder().setProperty(ColoredBlock.COLOR).setVariant("_stained_glass_pane").build()
        );
        this.register(Blocks.STAINED_GLASS, new VariantBlockModelProvider__Builder().setProperty(ColoredBlock.COLOR).setVariant("_stained_glass").build());
        this.register(Blocks.SANDSTONE, new VariantBlockModelProvider__Builder().setProperty(SandstoneBlock.TYPE).build());
        this.register(Blocks.RED_SANDSTONE, new VariantBlockModelProvider__Builder().setProperty(RedSandstoneBlock.TYPE).build());
        this.register(Blocks.TALLGRASS, new VariantBlockModelProvider__Builder().setProperty(TallPlantBlock.TYPE).build());
        this.register(Blocks.BED, new VariantBlockModelProvider__Builder().setUnusedProperties(BedBlock.OCCUPIED).build());
        this.register(Blocks.YELLOW_FLOWER, new VariantBlockModelProvider__Builder().setProperty(Blocks.YELLOW_FLOWER.getTypeProperty()).build());
        this.register(Blocks.RED_FLOWER, new VariantBlockModelProvider__Builder().setProperty(Blocks.RED_FLOWER.getTypeProperty()).build());
        this.register(Blocks.STONE_SLAB, new VariantBlockModelProvider__Builder().setProperty(StoneSlabBlock.VARIANT).setVariant("_slab").build());
        this.register(Blocks.RED_SANDSTONE_SLAB, new VariantBlockModelProvider__Builder().setProperty(RedSandstoneSlab.VARIANT).setVariant("_slab").build());
        this.register(Blocks.MONSTER_EGG, new VariantBlockModelProvider__Builder().setProperty(InfestedBlock.VARIANT).setVariant("_monster_egg").build());
        this.register(Blocks.STONE_BRICKS, new VariantBlockModelProvider__Builder().setProperty(StonebrickBlock.VARIANT).build());
        this.register(Blocks.DISPENSER, new VariantBlockModelProvider__Builder().setUnusedProperties(DispenserBlock.TRIGGERED).build());
        this.register(Blocks.DROPPER, new VariantBlockModelProvider__Builder().setUnusedProperties(DropperBlock.TRIGGERED).build());
        this.register(Blocks.LOG, new VariantBlockModelProvider__Builder().setProperty(LogBlock.VARIANT).setVariant("_log").build());
        this.register(Blocks.LOG2, new VariantBlockModelProvider__Builder().setProperty(Log2Block.VARIANT).setVariant("_log").build());
        this.register(Blocks.PLANKS, new VariantBlockModelProvider__Builder().setProperty(PlanksBlock.VARIANT).setVariant("_planks").build());
        this.register(Blocks.SAPLING, new VariantBlockModelProvider__Builder().setProperty(SaplingBlock.TYPE).setVariant("_sapling").build());
        this.register(Blocks.SAND, new VariantBlockModelProvider__Builder().setProperty(SandBlock.VARIANT).build());
        this.register(Blocks.HOPPER, new VariantBlockModelProvider__Builder().setUnusedProperties(HopperBlock.ENABLED).build());
        this.register(Blocks.FLOWER_POT, new VariantBlockModelProvider__Builder().setUnusedProperties(FlowerPotBlock.LEGACY_DATA).build());
        this.register(Blocks.QUARTZ_BLOCK, new BlockModelShaper__50530242(this));
        this.register(Blocks.DEADBUSH, new BlockModelShaper__68766866(this));
        this.register(Blocks.PUMPKIN_STEM, new BlockModelShaper__57216803(this));
        this.register(Blocks.MELON_STEM, new BlockModelShaper__07095970(this));
        this.register(Blocks.DIRT, new BlockModelShaper__65799272(this));
        this.register(Blocks.DOUBLE_STONE_SLAB, new BlockModelShaper__43673028(this));
        this.register(Blocks.DOUBLE_RED_SANDSTONE_SLAB, new BlockModelShaper__98084989(this));
    }
}

