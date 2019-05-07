package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_97772630;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.StructureBox;

public class GroundBushFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private final BlockState leaves;
    private final BlockState log;

    public GroundBushFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, BlockState blockState, BlockState blockState2) {
        super(function, false);
        this.log = blockState;
        this.leaves = blockState2;
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_97772630 c_97772630, Random random, BlockPos blockPos, StructureBox structureBox) {
        blockPos = c_97772630.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos).down();
        if (m_59136815(c_97772630, blockPos)) {
            blockPos = blockPos.up();
            this.setBlockState(set, c_97772630, blockPos, this.log, structureBox);

            for (int i = blockPos.getY(); i <= blockPos.getY() + 2; i++) {
                int j = i - blockPos.getY();
                int k = 2 - j;

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k; l++) {
                    int m = l - blockPos.getX();

                    for (int n = blockPos.getZ() - k; n <= blockPos.getZ() + k; n++) {
                        int o = n - blockPos.getZ();
                        if (Math.abs(m) != k || Math.abs(o) != k || random.nextInt(2) != 0) {
                            BlockPos blockPos2 = new BlockPos(l, i, n);
                            if (m_97620912(c_97772630, blockPos2)) {
                                this.setBlockState(set, c_97772630, blockPos2, this.leaves, structureBox);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

