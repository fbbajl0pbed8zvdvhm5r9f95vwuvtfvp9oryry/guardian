package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.WitherSkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class FortressStructure extends StructureFeature {
    private final List<Biome.SpawnEntry> monsterSpawnEntries = Lists.newArrayList();

    public FortressStructure() {
        this.monsterSpawnEntries.add(new Biome.SpawnEntry(BlazeEntity.class, 10, 2, 3));
        this.monsterSpawnEntries.add(new Biome.SpawnEntry(ZombiePigmanEntity.class, 5, 4, 4));
        this.monsterSpawnEntries.add(new Biome.SpawnEntry(WitherSkeletonEntity.class, 10, 4, 4));
        this.monsterSpawnEntries.add(new Biome.SpawnEntry(SkeletonEntity.class, 10, 1, 1));
        this.monsterSpawnEntries.add(new Biome.SpawnEntry(MagmaCubeEntity.class, 3, 4, 4));
    }

    @Override
    public String getName() {
        return "Fortress";
    }

    public List<Biome.SpawnEntry> getMonsterSpawnEntries() {
        return this.monsterSpawnEntries;
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        int k = i >> 4;
        int l = j >> 4;
        this.random.setSeed(k ^ l << 4 ^ this.world.getSeed());
        this.random.nextInt();
        if (this.random.nextInt(3) != 0) {
            return false;
        } else {
            return i != (k << 4) + 4 + this.random.nextInt(8) ? false : j == (l << 4) + 4 + this.random.nextInt(8);
        }
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new FortressStructure.Start(this.world, this.random, i, j);
    }

    @Override
    public BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl) {
        int i = 1000;
        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;

        for (int l = 0; l <= 1000; l++) {
            for (int m = -l; m <= l; m++) {
                boolean bl2 = m == -l || m == l;

                for (int n = -l; n <= l; n++) {
                    boolean bl3 = n == -l || n == l;
                    if (bl2 || bl3) {
                        int o = j + m;
                        int p = k + n;
                        if (this.isFeatureChunk(o, p) && (!bl || !world.doesChunkExist(o, p))) {
                            return new BlockPos((o << 4) + 8, 64, (p << 4) + 8);
                        }
                    }
                }
            }
        }

        return null;
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int i, int j) {
            super(i, j);
            FortressPieces.Start start = new FortressPieces.Start(random, (i << 4) + 2, (j << 4) + 2);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, random);
            List<StructurePiece> list = start.children;

            while (!list.isEmpty()) {
                int k = random.nextInt(list.size());
                StructurePiece structurePiece = list.remove(k);
                structurePiece.addChildren(start, this.pieces, random);
            }

            this.findBounds();
            this.moveBetweenYCoords(world, random, 48, 70);
        }
    }
}

