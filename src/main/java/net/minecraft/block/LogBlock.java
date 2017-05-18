package net.minecraft.block;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class LogBlock extends AbstractLogBlock {
    public static final EnumProperty<PlanksBlock.Variant> VARIANT = EnumProperty.of(
        "variant", PlanksBlock.Variant.class, new Predicate<PlanksBlock.Variant>() {
            public boolean apply(@Nullable PlanksBlock.Variant variant) {
                return variant.getId() < 4;
            }
        }
    );

    public LogBlock() {
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock.Variant.OAK).set(LOG_AXIS, AbstractLogBlock.LogAxis.Y));
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        PlanksBlock.Variant variant = blockState.get(VARIANT);
        switch ((AbstractLogBlock.LogAxis)blockState.get(LOG_AXIS)) {
            case X:
            case Z:
            case NONE:
            default:
                switch (variant) {
                    case OAK:
                    default:
                        return PlanksBlock.Variant.SPRUCE.getColor();
                    case SPRUCE:
                        return PlanksBlock.Variant.DARK_OAK.getColor();
                    case BIRCH:
                        return MapColor.QUARTZ;
                    case JUNGLE:
                        return PlanksBlock.Variant.SPRUCE.getColor();
                }
            case Y:
                return variant.getColor();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(this, 1, PlanksBlock.Variant.OAK.getId()));
        defaultedList.add(new ItemStack(this, 1, PlanksBlock.Variant.SPRUCE.getId()));
        defaultedList.add(new ItemStack(this, 1, PlanksBlock.Variant.BIRCH.getId()));
        defaultedList.add(new ItemStack(this, 1, PlanksBlock.Variant.JUNGLE.getId()));
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(VARIANT, PlanksBlock.Variant.byId((i & 3) % 4));
        switch (i & 12) {
            case 0:
                blockState = blockState.set(LOG_AXIS, AbstractLogBlock.LogAxis.Y);
                break;
            case 4:
                blockState = blockState.set(LOG_AXIS, AbstractLogBlock.LogAxis.X);
                break;
            case 8:
                blockState = blockState.set(LOG_AXIS, AbstractLogBlock.LogAxis.Z);
                break;
            default:
                blockState = blockState.set(LOG_AXIS, AbstractLogBlock.LogAxis.NONE);
        }

        return blockState;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(VARIANT).getId();
        switch ((AbstractLogBlock.LogAxis)blockState.get(LOG_AXIS)) {
            case X:
                i |= 4;
                break;
            case Z:
                i |= 8;
                break;
            case NONE:
                i |= 12;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, LOG_AXIS);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(Item.byBlock(this), 1, blockState.get(VARIANT).getId());
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }
}

