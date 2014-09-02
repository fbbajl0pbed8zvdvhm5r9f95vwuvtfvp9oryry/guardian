package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.block.BlockState;

final class class_4924 implements Callable {
    class_4924(BlockState var1) {
        this.field_11424 = var1;
    }

    public String call() {
        return this.field_11424.toString();
    }
}

