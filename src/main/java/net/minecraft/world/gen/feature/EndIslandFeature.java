package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.StructureWorldAccess;

public class EndIslandFeature extends Feature<DefaultFeatureConfig> {
    public EndIslandFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<DefaultFeatureConfig> lvt1) {
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        Random random = lvt1.method_33654();
        BlockPos blockPos = lvt1.method_33655();
        float f = random.nextInt(3) + 4;

        for (int i = 0; f > 0.5F; i--) {
            for (int j = MathHelper.floor(-f); j <= MathHelper.ceil(f); j++) {
                for (int k = MathHelper.floor(-f); k <= MathHelper.ceil(f); k++) {
                    if (j * j + k * k <= (f + 1.0F) * (f + 1.0F)) {
                        this.setBlockState(structureWorldAccess, blockPos.add(j, i, k), Blocks.END_STONE.getDefaultState());
                    }
                }
            }

            f = (float)(f - (random.nextInt(2) + 0.5));
        }

        return true;
    }
}

