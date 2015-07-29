package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class QuartzBlock extends Block {
    public static final EnumProperty<QuartzBlock.Variant> VARIANT = EnumProperty.of("variant", QuartzBlock.Variant.class);

    public QuartzBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, QuartzBlock.Variant.DEFAULT));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        if (i == QuartzBlock.Variant.LINES_Y.getId()) {
            switch (direction.getAxis()) {
                case Z:
                    return this.defaultState().set(VARIANT, QuartzBlock.Variant.LINES_Z);
                case X:
                    return this.defaultState().set(VARIANT, QuartzBlock.Variant.LINES_X);
                case Y:
                default:
                    return this.defaultState().set(VARIANT, QuartzBlock.Variant.LINES_Y);
            }
        } else {
            return i == QuartzBlock.Variant.CHISELED.getId()
                ? this.defaultState().set(VARIANT, QuartzBlock.Variant.CHISELED)
                : this.defaultState().set(VARIANT, QuartzBlock.Variant.DEFAULT);
        }
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        QuartzBlock.Variant variant = blockState.get(VARIANT);
        return variant != QuartzBlock.Variant.LINES_X && variant != QuartzBlock.Variant.LINES_Z ? variant.getId() : QuartzBlock.Variant.LINES_Y.getId();
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        QuartzBlock.Variant variant = blockState.get(VARIANT);
        return variant != QuartzBlock.Variant.LINES_X && variant != QuartzBlock.Variant.LINES_Z
            ? super.getSilkTouchDrop(blockState)
            : new ItemStack(Item.byBlock(this), 1, QuartzBlock.Variant.LINES_Y.getId());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, QuartzBlock.Variant.DEFAULT.getId()));
        list.add(new ItemStack(item, 1, QuartzBlock.Variant.CHISELED.getId()));
        list.add(new ItemStack(item, 1, QuartzBlock.Variant.LINES_Y.getId()));
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return MapColor.QUARTZ;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, QuartzBlock.Variant.byId(i));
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
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                switch ((QuartzBlock.Variant)blockState.get(VARIANT)) {
                    case LINES_X:
                        return blockState.set(VARIANT, QuartzBlock.Variant.LINES_Z);
                    case LINES_Z:
                        return blockState.set(VARIANT, QuartzBlock.Variant.LINES_X);
                    default:
                        return blockState;
                }
            default:
                return blockState;
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    public enum Variant implements StringSerializable {
        DEFAULT(0, "default", "default"),
        CHISELED(1, "chiseled", "chiseled"),
        LINES_Y(2, "lines_y", "lines"),
        LINES_X(3, "lines_x", "lines"),
        LINES_Z(4, "lines_z", "lines");

        private static final QuartzBlock.Variant[] BY_ID = new QuartzBlock.Variant[values().length];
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
            return this.name;
        }

        public static QuartzBlock.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        static {
            for (QuartzBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

