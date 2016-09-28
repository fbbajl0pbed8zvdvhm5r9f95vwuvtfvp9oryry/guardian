package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;

public class Generator {
    protected int range = 8;
    protected Random random = new Random();
    protected World world;

    public void place(World world, int i, int j, BlockStateStorage blockStateStorage) {
        int k = this.range;
        this.world = world;
        this.random.setSeed(world.getSeed());
        long l = this.random.nextLong();
        long m = this.random.nextLong();

        for (int n = i - k; n <= i + k; n++) {
            for (int o = j - k; o <= j + k; o++) {
                long p = n * l;
                long q = o * m;
                this.random.setSeed(p ^ q ^ world.getSeed());
                this.place(world, n, o, i, j, blockStateStorage);
            }
        }
    }

    public static void setSeed(long l, Random random, int i, int j) {
        random.setSeed(l);
        long m = random.nextLong();
        long n = random.nextLong();
        long o = i * m;
        long p = j * n;
        random.setSeed(o ^ p ^ l);
    }

    protected void place(World world, int i, int j, int k, int l, BlockStateStorage blockStateStorage) {
    }
}

