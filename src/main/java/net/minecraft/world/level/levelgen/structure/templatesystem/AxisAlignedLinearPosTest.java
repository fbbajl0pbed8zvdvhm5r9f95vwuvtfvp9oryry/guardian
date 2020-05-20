package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class AxisAlignedLinearPosTest extends PosRuleTest {
    public static final Codec<AxisAlignedLinearPosTest> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.FLOAT.fieldOf("min_chance").withDefault((Object)0.0F).forGetter((axisAlignedLinearPosTest) -> {
            return axisAlignedLinearPosTest.minChance;
        }), Codec.FLOAT.fieldOf("max_chance").withDefault((Object)0.0F).forGetter((axisAlignedLinearPosTest) -> {
            return axisAlignedLinearPosTest.maxChance;
        }), Codec.INT.fieldOf("min_dist").withDefault((int)0).forGetter((axisAlignedLinearPosTest) -> {
            return axisAlignedLinearPosTest.minDist;
        }), Codec.INT.fieldOf("max_dist").withDefault((int)0).forGetter((axisAlignedLinearPosTest) -> {
            return axisAlignedLinearPosTest.maxDist;
        }), Direction.Axis.CODEC.fieldOf("axis").withDefault((Object)Direction.Axis.Y).forGetter((axisAlignedLinearPosTest) -> {
            return axisAlignedLinearPosTest.axis;
        })).apply(instance, (Function5)(AxisAlignedLinearPosTest::new));
    });
    private final float minChance;
    private final float maxChance;
    private final int minDist;
    private final int maxDist;
    private final Direction.Axis axis;

    public AxisAlignedLinearPosTest(float f, float g, int i, int j, Direction.Axis axis) {
        if (i >= j) {
            throw new IllegalArgumentException("Invalid range: [" + i + "," + j + "]");
        } else {
            this.minChance = f;
            this.maxChance = g;
            this.minDist = i;
            this.maxDist = j;
            this.axis = axis;
        }
    }

    public boolean test(BlockPos blockPos, BlockPos blockPos2, BlockPos blockPos3, Random random) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, this.axis);
        float f = (float)Math.abs((blockPos2.getX() - blockPos3.getX()) * direction.getStepX());
        float g = (float)Math.abs((blockPos2.getY() - blockPos3.getY()) * direction.getStepY());
        float h = (float)Math.abs((blockPos2.getZ() - blockPos3.getZ()) * direction.getStepZ());
        int i = (int)(f + g + h);
        float j = random.nextFloat();
        return (double)j <= Mth.clampedLerp((double)this.minChance, (double)this.maxChance, Mth.inverseLerp((double)i, (double)this.minDist, (double)this.maxDist));
    }

    protected PosRuleTestType<?> getType() {
        return PosRuleTestType.AXIS_ALIGNED_LINEAR_POS_TEST;
    }
}

