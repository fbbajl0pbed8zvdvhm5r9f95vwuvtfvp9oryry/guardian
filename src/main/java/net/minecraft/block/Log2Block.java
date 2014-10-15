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

public class Log2Block extends AbstractLogBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new Log2Block__13099674());

    public Log2Block() {
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock__Variant.ACACIA).set(LOG_AXIS, AbstractLogBlock__LogAxis.Y));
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
                    case ACACIA:
                    default:
                        return MapColor.STONE;
                    case DARK_OAK:
                        return PlanksBlock__Variant.DARK_OAK.getColor();
                }
            case Y:
                return var2.getColor();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.ACACIA.getId() - 4));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.DARK_OAK.getId() - 4));
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        BlockState var2 = this.defaultState().set(VARIANT, PlanksBlock__Variant.byId((var1 & 3) + 4));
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
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId() - 4;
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
        return new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var1.get(VARIANT)).getId() - 4);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getId() - 4;
    }
}

