package net.minecraft.block.pattern;

import com.google.common.base.Predicate;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class BlockPattern {
    private final Predicate[][][] pattern;
    private final int depth;
    private final int width;
    private final int height;

    public BlockPattern(Predicate[][][] var1) {
        this.pattern = var1;
        this.depth = var1.length;
        if (this.depth > 0) {
            this.width = var1[0].length;
            if (this.width > 0) {
                this.height = var1[0][0].length;
            } else {
                this.height = 0;
            }
        } else {
            this.width = 0;
            this.height = 0;
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public BlockPattern__Match matches(World var1, BlockPos var2, Direction var3, Direction var4, LoadingCache var5) {
        for (int var6 = 0; var6 < this.height; var6++) {
            for (int var7 = 0; var7 < this.width; var7++) {
                for (int var8 = 0; var8 < this.depth; var8++) {
                    if (!this.pattern[var8][var7][var6].apply(var5.getUnchecked(transform(var2, var3, var4, var6, var7, var8)))) {
                        return null;
                    }
                }
            }
        }

        return new BlockPattern__Match(var1, var2, var3, var4, var5);
    }

    public BlockPattern__Match find(World var1, BlockPos var2) {
        LoadingCache var3 = CacheBuilder.newBuilder().build(new BlockPattern__BlockCacheLoader(var1));
        int var4 = Math.max(Math.max(this.height, this.width), this.depth);

        for (int var5 = 0; var5 < var4; var5++) {
            for (int var6 = 0; var6 < var4; var6++) {
                for (int var7 = 0; var7 < var4; var7++) {
                    BlockPos var8 = var2.add(var5, var6, var7);

                    for (Direction var12 : Direction.values()) {
                        for (Direction var16 : Direction.values()) {
                            if (var16 != var12 && var16 != var12.getOpposite()) {
                                BlockPattern__Match var17 = this.matches(var1, var8, var12, var16, var3);
                                if (var17 != null) {
                                    return var17;
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    protected static BlockPos transform(BlockPos var0, Direction var1, Direction var2, int var3, int var4, int var5) {
        if (var1 != var2 && var1 != var2.getOpposite()) {
            Vec3i var6 = new Vec3i(var1.getOffsetX(), var1.getOffsetY(), var1.getOffsetZ());
            Vec3i var7 = new Vec3i(var2.getOffsetX(), var2.getOffsetY(), var2.getOffsetZ());
            Vec3i var8 = var6.cross(var7);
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

