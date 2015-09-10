package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final EnumProperty<WallBlock.Variant> VARIANT = EnumProperty.of("variant", WallBlock.Variant.class);

    public WallBlock(Block block) {
        super(block.material);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(UP, false)
                .set(NORTH, false)
                .set(EAST, false)
                .set(SOUTH, false)
                .set(WEST, false)
                .set(VARIANT, WallBlock.Variant.NORMAL)
        );
        this.setStrength(block.miningTime);
        this.setBlastResistance(block.blastResistance / 3.0F);
        this.setSounds(block.sounds);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + "." + WallBlock.Variant.NORMAL.getName() + ".name");
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        boolean bl = this.shouldConnectTo(worldView, blockPos.north());
        boolean bl2 = this.shouldConnectTo(worldView, blockPos.south());
        boolean bl3 = this.shouldConnectTo(worldView, blockPos.west());
        boolean bl4 = this.shouldConnectTo(worldView, blockPos.east());
        float f = 0.25F;
        float g = 0.75F;
        float h = 0.25F;
        float i = 0.75F;
        float j = 1.0F;
        if (bl) {
            h = 0.0F;
        }

        if (bl2) {
            i = 1.0F;
        }

        if (bl3) {
            f = 0.0F;
        }

        if (bl4) {
            g = 1.0F;
        }

        if (bl && bl2 && !bl3 && !bl4) {
            j = 0.8125F;
            f = 0.3125F;
            g = 0.6875F;
        } else if (!bl && !bl2 && bl3 && bl4) {
            j = 0.8125F;
            h = 0.3125F;
            i = 0.6875F;
        }

        this.setShape(new Box(f, 0.0, h, g, j, i));
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        blockState.getBlock().updateShape(world, blockPos);
        Box box = blockState.getShape();
        this.setShape(new Box(box.minX, box.minY, box.minZ, box.maxX, 1.5, box.maxZ));
        return super.getCollisionShape(blockState, world, blockPos);
    }

    public boolean shouldConnectTo(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block == Blocks.BARRIER) {
            return false;
        } else if (block == this || block instanceof FenceGateBlock) {
            return true;
        } else {
            return block.material.isSolidBlocking() && blockState.isCube() ? block.material != Material.PUMPKIN : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (WallBlock.Variant variant : WallBlock.Variant.values()) {
            list.add(new ItemStack(item, 1, variant.getId()));
        }
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, WallBlock.Variant.byId(i));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? super.shouldRenderFace(blockState, worldView, blockPos, direction) : true;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        boolean bl = this.shouldConnectTo(worldView, blockPos.north());
        boolean bl2 = this.shouldConnectTo(worldView, blockPos.east());
        boolean bl3 = this.shouldConnectTo(worldView, blockPos.south());
        boolean bl4 = this.shouldConnectTo(worldView, blockPos.west());
        boolean bl5 = bl && !bl2 && bl3 && !bl4 || !bl && bl2 && !bl3 && bl4;
        return blockState.set(UP, !bl5 || !worldView.isAir(blockPos.up())).set(NORTH, bl).set(EAST, bl2).set(SOUTH, bl3).set(WEST, bl4);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, WEST, SOUTH, VARIANT);
    }

    public enum Variant implements StringSerializable {
        NORMAL(0, "cobblestone", "normal"),
        MOSSY(1, "mossy_cobblestone", "mossy");

        private static final WallBlock.Variant[] BY_ID = new WallBlock.Variant[values().length];
        private final int id;
        private final String key;
        private String name;

        Variant(int i, String string, String string2) {
            this.id = i;
            this.key = string;
            this.name = string2;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static WallBlock.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        public String getName() {
            return this.name;
        }

        static {
            for (WallBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

