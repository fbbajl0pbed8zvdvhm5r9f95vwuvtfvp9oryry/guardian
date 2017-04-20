package net.minecraft.block;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.DefaultedList;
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
    protected static final Box[] SHAPES = new Box[]{
        new Box(0.25, 0.0, 0.25, 0.75, 1.0, 0.75),
        new Box(0.25, 0.0, 0.25, 0.75, 1.0, 1.0),
        new Box(0.0, 0.0, 0.25, 0.75, 1.0, 0.75),
        new Box(0.0, 0.0, 0.25, 0.75, 1.0, 1.0),
        new Box(0.25, 0.0, 0.0, 0.75, 1.0, 0.75),
        new Box(0.3125, 0.0, 0.0, 0.6875, 0.875, 1.0),
        new Box(0.0, 0.0, 0.0, 0.75, 1.0, 0.75),
        new Box(0.0, 0.0, 0.0, 0.75, 1.0, 1.0),
        new Box(0.25, 0.0, 0.25, 1.0, 1.0, 0.75),
        new Box(0.25, 0.0, 0.25, 1.0, 1.0, 1.0),
        new Box(0.0, 0.0, 0.3125, 1.0, 0.875, 0.6875),
        new Box(0.0, 0.0, 0.25, 1.0, 1.0, 1.0),
        new Box(0.25, 0.0, 0.0, 1.0, 1.0, 0.75),
        new Box(0.25, 0.0, 0.0, 1.0, 1.0, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.75),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
    };
    protected static final Box[] COLLISION_SHAPES = new Box[]{
        SHAPES[0].withMaxY(1.5),
        SHAPES[1].withMaxY(1.5),
        SHAPES[2].withMaxY(1.5),
        SHAPES[3].withMaxY(1.5),
        SHAPES[4].withMaxY(1.5),
        SHAPES[5].withMaxY(1.5),
        SHAPES[6].withMaxY(1.5),
        SHAPES[7].withMaxY(1.5),
        SHAPES[8].withMaxY(1.5),
        SHAPES[9].withMaxY(1.5),
        SHAPES[10].withMaxY(1.5),
        SHAPES[11].withMaxY(1.5),
        SHAPES[12].withMaxY(1.5),
        SHAPES[13].withMaxY(1.5),
        SHAPES[14].withMaxY(1.5),
        SHAPES[15].withMaxY(1.5)
    };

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
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        return SHAPES[getShapeIndex(blockState)];
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        if (!bl) {
            blockState = this.resolveVirtualProperties(blockState, world, blockPos);
        }

        addCollision(blockPos, box, list, COLLISION_SHAPES[getShapeIndex(blockState)]);
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        return COLLISION_SHAPES[getShapeIndex(blockState)];
    }

    private static int getShapeIndex(BlockState blockState) {
        int i = 0;
        if (blockState.get(NORTH)) {
            i |= 1 << Direction.NORTH.getIdHorizontal();
        }

        if (blockState.get(EAST)) {
            i |= 1 << Direction.EAST.getIdHorizontal();
        }

        if (blockState.get(SOUTH)) {
            i |= 1 << Direction.SOUTH.getIdHorizontal();
        }

        if (blockState.get(WEST)) {
            i |= 1 << Direction.WEST.getIdHorizontal();
        }

        return i;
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

    private boolean shouldConnectTo(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        FaceShape faceShape = blockState.getFaceShape(worldView, blockPos, direction);
        return !this.m_35648487(block) && faceShape == FaceShape.SOLID
            || faceShape == FaceShape.MIDDLE_POLE_THICK
            || faceShape == FaceShape.MIDDLE_POLE && block instanceof FenceGateBlock;
    }

    private boolean m_35648487(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof AbstractLeavesBlock
            || block == Blocks.BARRIER
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.END_GATEWAY
            || block == Blocks.GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.PISTON
            || block == Blocks.SEA_LANTERN
            || block == Blocks.STAINED_GLASS
            || block == Blocks.TNT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (WallBlock.Variant variant : WallBlock.Variant.values()) {
            defaultedList.add(new ItemStack(item, 1, variant.getId()));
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
        boolean bl = this.shouldConnectTo(worldView, blockPos.north(), Direction.SOUTH);
        boolean bl2 = this.shouldConnectTo(worldView, blockPos.east(), Direction.WEST);
        boolean bl3 = this.shouldConnectTo(worldView, blockPos.south(), Direction.NORTH);
        boolean bl4 = this.shouldConnectTo(worldView, blockPos.west(), Direction.EAST);
        boolean bl5 = bl && !bl2 && bl3 && !bl4 || !bl && bl2 && !bl3 && bl4;
        return blockState.set(UP, !bl5 || !worldView.isAir(blockPos.up())).set(NORTH, bl).set(EAST, bl2).set(SOUTH, bl3).set(WEST, bl4);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, WEST, SOUTH, VARIANT);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction != Direction.UP && direction != Direction.DOWN ? FaceShape.MIDDLE_POLE_THICK : FaceShape.CENTER_BIG;
    }

    public enum Variant implements StringSerializable {
        NORMAL(0, "cobblestone", "normal"),
        MOSSY(1, "mossy_cobblestone", "mossy");

        private static final WallBlock.Variant[] BY_ID = new WallBlock.Variant[values().length];
        private final int id;
        private final String key;
        private final String name;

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

