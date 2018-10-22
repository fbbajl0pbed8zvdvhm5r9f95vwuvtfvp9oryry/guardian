package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3821<F extends class_3845, D extends class_3830> extends class_3844<class_3871> {
    protected final class_3844<F> field_19074;
    protected final F field_19075;
    protected final class_3945<D> field_19076;
    protected final D field_19077;

    public class_3821(class_3844<F> lvt1, F lvt2, class_3945<D> lvt3, D lvt4) {
        this.field_19075 = lvt2;
        this.field_19077 = lvt4;
        this.field_19076 = lvt3;
        this.field_19074 = lvt1;
    }

    public boolean method_17313(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3871 lvt5) {
        return this.field_19076.method_17536(iWorld, chunkGenerator, random, blockPos, this.field_19077, this.field_19074, this.field_19075);
    }

    @Override
    public String toString() {
        return String.format("< %s [%s | %s] >", this.getClass().getSimpleName(), this.field_19076, this.field_19074);
    }

    public class_3844<F> method_17312() {
        return this.field_19074;
    }
}

