package net.minecraft.block.pattern;

import com.google.common.base.Predicate;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import net.minecraft.class_2237;
import net.minecraft.class_2238;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class BlockPattern {
    private final Predicate[][][] resultPredicates;
    private final int depth;
    private final int height;
    private final int width;

    public BlockPattern(Predicate[][][] var1) {
        this.resultPredicates = var1;
        this.depth = var1.length;
        if (this.depth > 0) {
            this.height = var1[0].length;
            if (this.height > 0) {
                this.width = var1[0][0].length;
            } else {
                this.width = 0;
            }
        } else {
            this.height = 0;
            this.width = 0;
        }
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    private class_2238 method_9046(BlockPos var1, Direction var2, Direction var3, LoadingCache var4) {
        for (int var5 = 0; var5 < this.width; var5++) {
            for (int var6 = 0; var6 < this.height; var6++) {
                for (int var7 = 0; var7 < this.depth; var7++) {
                    if (!this.resultPredicates[var7][var6][var5].apply(var4.getUnchecked(translate(var1, var2, var3, var5, var6, var7)))) {
                        return null;
                    }
                }
            }
        }

        return new class_2238(var1, var2, var3, var4, this.width, this.height, this.depth);
    }

    public class_2238 method_9043(World var1, BlockPos var2) {
        LoadingCache var3 = createLoadingCache(var1, false);
        int var4 = Math.max(Math.max(this.width, this.height), this.depth);

        for (BlockPos var6 : BlockPos.iterate(var2, var2.add(var4 - 1, var4 - 1, var4 - 1))) {
            for (Direction var10 : Direction.values()) {
                for (Direction var14 : Direction.values()) {
                    if (var14 != var10 && var14 != var10.getOpposite()) {
                        class_2238 var15 = this.method_9046(var6, var10, var14, var3);
                        if (var15 != null) {
                            return var15;
                        }
                    }
                }
            }
        }

        return null;
    }

    public static LoadingCache createLoadingCache(World var0, boolean var1) {
        return CacheBuilder.newBuilder().build(new class_2237(var0, var1));
    }

    protected static BlockPos translate(BlockPos var0, Direction var1, Direction var2, int var3, int var4, int var5) {
        if (var1 != var2 && var1 != var2.getOpposite()) {
            Vec3i var6 = new Vec3i(var1.getOffsetX(), var1.getOffsetY(), var1.getOffsetZ());
            Vec3i var7 = new Vec3i(var2.getOffsetX(), var2.getOffsetY(), var2.getOffsetZ());
            Vec3i var8 = var6.crossProduct(var7);
            return var0.add(
                var7.getX() * -var4 + var8.getX() * var3 + var6.getX() * var5,
                var7.getY() * -var4 + var8.getY() * var3 + var6.getY() * var5,
                var7.getZ() * -var4 + var8.getZ() * var3 + var6.getZ() * var5
            );
        } else {
            throw new IllegalArgumentException("Invalid forwards & up combination");
        }
    }
}

