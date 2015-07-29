package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    public static final EnumProperty<MushroomBlock.Variant> VARIANT = EnumProperty.of("variant", MushroomBlock.Variant.class);
    private final Block plant;

    public MushroomBlock(Material material, MapColor mapColor, Block block) {
        super(material, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, MushroomBlock.Variant.ALL_OUTSIDE));
        this.plant = block;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return Math.max(0, random.nextInt(10) - 7);
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        switch ((MushroomBlock.Variant)blockState.get(VARIANT)) {
            case ALL_STEM:
                return MapColor.WEB;
            case ALL_INSIDE:
                return MapColor.SAND;
            case STEM:
                return MapColor.SAND;
            default:
                return super.getMapColor(blockState);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(this.plant);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return Item.byBlock(this.plant);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, MushroomBlock.Variant.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
            case CLOCKWISE_180:
                switch ((MushroomBlock.Variant)blockState.get(VARIANT)) {
                    case STEM:
                        break;
                    case NORTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_EAST);
                    case NORTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH);
                    case NORTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_WEST);
                    case WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.EAST);
                    case EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.WEST);
                    case SOUTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_EAST);
                    case SOUTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH);
                    case SOUTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_WEST);
                    default:
                        return blockState;
                }
            case COUNTERCLOCKWISE_90:
                switch ((MushroomBlock.Variant)blockState.get(VARIANT)) {
                    case STEM:
                        break;
                    case NORTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_WEST);
                    case NORTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.WEST);
                    case NORTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_WEST);
                    case WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH);
                    case EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH);
                    case SOUTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_EAST);
                    case SOUTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.EAST);
                    case SOUTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_EAST);
                    default:
                        return blockState;
                }
            case CLOCKWISE_90:
                switch ((MushroomBlock.Variant)blockState.get(VARIANT)) {
                    case STEM:
                        break;
                    case NORTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_EAST);
                    case NORTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.EAST);
                    case NORTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_EAST);
                    case WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH);
                    case EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH);
                    case SOUTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_WEST);
                    case SOUTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.WEST);
                    case SOUTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_WEST);
                    default:
                        return blockState;
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        MushroomBlock.Variant variant = blockState.get(VARIANT);
        switch (mirror) {
            case LEFT_RIGHT:
                switch (variant) {
                    case NORTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_WEST);
                    case NORTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH);
                    case NORTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_EAST);
                    case WEST:
                    case EAST:
                    default:
                        return super.mirror(blockState, mirror);
                    case SOUTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_WEST);
                    case SOUTH:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH);
                    case SOUTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_EAST);
                }
            case FRONT_BACK:
                switch (variant) {
                    case NORTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_EAST);
                    case NORTH:
                    case SOUTH:
                    default:
                        break;
                    case NORTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.NORTH_WEST);
                    case WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.EAST);
                    case EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.WEST);
                    case SOUTH_WEST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_EAST);
                    case SOUTH_EAST:
                        return blockState.set(VARIANT, MushroomBlock.Variant.SOUTH_WEST);
                }
        }

        return super.mirror(blockState, mirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    public enum Variant implements StringSerializable {
        NORTH_WEST(1, "north_west"),
        NORTH(2, "north"),
        NORTH_EAST(3, "north_east"),
        WEST(4, "west"),
        CENTER(5, "center"),
        EAST(6, "east"),
        SOUTH_WEST(7, "south_west"),
        SOUTH(8, "south"),
        SOUTH_EAST(9, "south_east"),
        STEM(10, "stem"),
        ALL_INSIDE(0, "all_inside"),
        ALL_OUTSIDE(14, "all_outside"),
        ALL_STEM(15, "all_stem");

        private static final MushroomBlock.Variant[] BY_ID = new MushroomBlock.Variant[16];
        private final int id;
        private final String key;

        Variant(int i, String string) {
            this.id = i;
            this.key = string;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static MushroomBlock.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            MushroomBlock.Variant variant = BY_ID[i];
            return variant == null ? BY_ID[0] : variant;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        static {
            for (MushroomBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

