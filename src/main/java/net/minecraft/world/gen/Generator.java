package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkSource;

public class Generator {
    protected int range = 8;
    protected Random random = new Random();
    protected World world;

    public void place(ChunkSource var1, World var2, int var3, int var4, BlockStateStorage var5) {
        int var6 = this.range;
        this.world = var2;
        this.random.setSeed(var2.getSeed());
        long var7 = this.random.nextLong();
        long var9 = this.random.nextLong();

        for (int var11 = var3 - var6; var11 <= var3 + var6; var11++) {
            for (int var12 = var4 - var6; var12 <= var4 + var6; var12++) {
                long var13 = var11 * var7;
                long var15 = var12 * var9;
                this.random.setSeed(var13 ^ var15 ^ var2.getSeed());
                this.place(var2, var11, var12, var3, var4, var5);
            }
        }
    }

    protected void place(World var1, int var2, int var3, int var4, int var5, BlockStateStorage var6) {
    }
}

