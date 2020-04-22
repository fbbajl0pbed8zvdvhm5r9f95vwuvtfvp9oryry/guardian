package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableTestableWorld;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.TreeFeatureConfig;
import net.minecraft.world.gen.trunk.TrunkPlacer;
import net.minecraft.world.gen.trunk.TrunkPlacerType;

public class class_5211 extends TrunkPlacer {
    public class_5211(int i, int j, int k) {
        this(i, j, k, TrunkPlacerType.DARK_OAK_TRUNK_PLACER);
    }

    public class_5211(int i, int j, int k, TrunkPlacerType<? extends class_5211> trunkPlacerType) {
        super(i, j, k, trunkPlacerType);
    }

    public <T> class_5211(Dynamic<T> dynamic) {
        this(dynamic.get("base_height").asInt(0), dynamic.get("height_rand_a").asInt(0), dynamic.get("height_rand_b").asInt(0));
    }

    @Override
    public List<class_4647$class_5208> generate(
        ModifiableTestableWorld world, Random random, int trunkHeight, BlockPos pos, Set<BlockPos> set, BlockBox blockBox, TreeFeatureConfig treeFeatureConfig
    ) {
        List<class_4647$class_5208> list = Lists.newArrayList();
        BlockPos blockPos = pos.down();
        method_27400(world, blockPos);
        method_27400(world, blockPos.east());
        method_27400(world, blockPos.south());
        method_27400(world, blockPos.south().east());
        Direction direction = Direction.Type.HORIZONTAL.random(random);
        int i = trunkHeight - random.nextInt(4);
        int j = 2 - random.nextInt(3);
        int k = pos.getX();
        int l = pos.getY();
        int m = pos.getZ();
        int n = k;
        int o = m;
        int p = l + trunkHeight - 1;

        for (int q = 0; q < trunkHeight; q++) {
            if (q >= i && j > 0) {
                n += direction.getOffsetX();
                o += direction.getOffsetZ();
                j--;
            }

            int r = l + q;
            BlockPos blockPos2 = new BlockPos(n, r, o);
            if (AbstractTreeFeature.isAirOrLeaves(world, blockPos2)) {
                method_27402(world, random, blockPos2, set, blockBox, treeFeatureConfig);
                method_27402(world, random, blockPos2.east(), set, blockBox, treeFeatureConfig);
                method_27402(world, random, blockPos2.south(), set, blockBox, treeFeatureConfig);
                method_27402(world, random, blockPos2.east().south(), set, blockBox, treeFeatureConfig);
            }
        }

        list.add(new class_4647$class_5208(new BlockPos(n, p, o), 0, true));

        for (int s = -1; s <= 2; s++) {
            for (int t = -1; t <= 2; t++) {
                if ((s < 0 || s > 1 || t < 0 || t > 1) && random.nextInt(3) <= 0) {
                    int u = random.nextInt(3) + 2;

                    for (int v = 0; v < u; v++) {
                        method_27402(world, random, new BlockPos(k + s, p - v - 1, m + t), set, blockBox, treeFeatureConfig);
                    }

                    list.add(new class_4647$class_5208(new BlockPos(n + s, p, o + t), 0, false));
                }
            }
        }

        return list;
    }
}

