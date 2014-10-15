package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class LogBlock extends AbstractLogBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new LogBlock__16510981());

    public LogBlock() {
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock__Variant.OAK).set(LOG_AXIS, AbstractLogBlock__LogAxis.Y));
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        PlanksBlock__Variant var2 = (PlanksBlock__Variant)var1.get(VARIANT);
        switch ((AbstractLogBlock__LogAxis)var1.get(LOG_AXIS)) {
            case X:
            case Z:
            case NONE:
            default:
                switch (var2) {
                    case OAK:
                    default:
                        return PlanksBlock__Variant.SPRUCE.getColor();
                    case SPRUCE:
                        return PlanksBlock__Variant.DARK_OAK.getColor();
                    case BIRCH:
                        return MapColor.QUARTZ;
                    case JUNGLE:
                        return PlanksBlock__Variant.SPRUCE.getColor();
                }
            case Y:
                return var2.getColor();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.OAK.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.SPRUCE.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.BIRCH.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.JUNGLE.getId()));
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        BlockState var2 = this.defaultState().set(VARIANT, PlanksBlock__Variant.byId((var1 & 3) % 4));
        switch (var1 & 12) {
            case 0:
                var2 = var2.set(LOG_AXIS, AbstractLogBlock__LogAxis.Y);
                break;
            case 4:
                var2 = var2.set(LOG_AXIS, AbstractLogBlock__LogAxis.X);
                break;
            case 8:
                var2 = var2.set(LOG_AXIS, AbstractLogBlock__LogAxis.Z);
                break;
            default:
                var2 = var2.set(LOG_AXIS, AbstractLogBlock__LogAxis.NONE);
        }

        return var2;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
        switch ((AbstractLogBlock__LogAxis)var1.get(LOG_AXIS)) {
            case X:
                var2 |= 4;
                break;
            case Z:
                var2 |= 8;
                break;
            case NONE:
                var2 |= 12;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, LOG_AXIS);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var1.get(VARIANT)).getId());
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
    }
}

