package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.util.math.Direction__Axis;

public abstract class AxisBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("upright", "side_n", "side_e");
    protected static final EnumProperty AXIS = EnumProperty.of("axis", Direction__Axis.class);

    protected AxisBlock(Material var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return MODEL_VARIANTS;
    }

    protected static Direction__Axis getAxis(int var0) {
        var0 &= 12;
        switch (var0) {
            case 0:
            default:
                return Direction__Axis.Y;
            case 4:
                return Direction__Axis.X;
            case 8:
                return Direction__Axis.Z;
        }
    }

    protected static int getMetadata(Direction__Axis var0) {
        switch (var0) {
            case X:
                return 4;
            case Z:
                return 8;
            case Y:
            default:
                return 0;
        }
    }
}

