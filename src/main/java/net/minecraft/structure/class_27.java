package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;

public class class_27 extends class_26 {
    public class_20 field_51;
    public class_21 field_52;
    public List field_6235 = Lists.newArrayList();

    public class_27() {
    }

    public class_27(int var1, Random var2, int var3, int var4) {
        super(0, var2, var3, var4);
    }

    @Override
    public BlockPos getCenterBlockPos() {
        return this.field_52 != null ? this.field_52.getCenterBlockPos() : super.getCenterBlockPos();
    }
}

