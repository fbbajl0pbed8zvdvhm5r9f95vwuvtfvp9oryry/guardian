package net.minecraft;

import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;

public class class_3727$class_11898 extends EntityShapeContext {
    protected static final ShapeContext field_62546 = new class_3727$class_11898(false);
    protected static final ShapeContext field_62547 = new class_3727$class_11898(true);

    public class_3727$class_11898(boolean bl) {
        super(false, false, -Double.MAX_VALUE, ItemStack.EMPTY, bl, null);
    }

    @Override
    public boolean isAbove(VoxelShape shape, BlockPos pos, boolean defaultValue) {
        return defaultValue;
    }
}

