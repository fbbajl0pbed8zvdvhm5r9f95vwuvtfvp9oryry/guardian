package net.minecraft;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

public class class_4018 extends class_4017 {
    @Override
    public LightType method_17742() {
        return LightType.BLOCK;
    }

    public void method_17741(class_4441 iWorld, class_3781 blockView) {
        for (BlockPos blockPos : blockView.method_17010()) {
            this.method_17734(iWorld, blockPos, this.method_17737(iWorld, blockPos));
            this.method_17731(blockView.method_3920(), blockPos, this.method_17733(iWorld, blockPos));
        }

        this.method_17732(iWorld, blockView.method_3920());
    }
}

