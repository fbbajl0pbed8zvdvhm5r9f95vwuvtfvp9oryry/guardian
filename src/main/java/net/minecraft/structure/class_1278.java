package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;

public class class_1278 extends class_1262 {
    public class_1275 field_4928;
    public List field_4929;
    public List field_4930;
    public List field_10187 = Lists.newArrayList();

    public class_1278() {
    }

    public class_1278(Random var1, int var2, int var3) {
        super(var1, var2, var3);
        this.field_4929 = Lists.newArrayList();

        for (class_1275 var7 : NetherFortressPieces.method_4055()) {
            var7.field_4925 = 0;
            this.field_4929.add(var7);
        }

        this.field_4930 = Lists.newArrayList();

        for (class_1275 var11 : NetherFortressPieces.method_4057()) {
            var11.field_4925 = 0;
            this.field_4930.add(var11);
        }
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
    }
}

