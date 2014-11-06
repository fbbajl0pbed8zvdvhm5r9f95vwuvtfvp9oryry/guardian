package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class SwimNodeEvaluator extends NodeEvaluator {
    @Override
    public void prepare(WorldView var1, Entity var2) {
        super.prepare(var1, var2);
    }

    @Override
    public void done() {
        super.done();
    }

    @Override
    public PathNode getStart(Entity var1) {
        return this.getNode(MathHelper.floor(var1.getShape().minX), MathHelper.floor(var1.getShape().minY + 0.5), MathHelper.floor(var1.getShape().minZ));
    }

    @Override
    public PathNode getTarget(Entity var1, double var2, double var4, double var6) {
        return this.getNode(MathHelper.floor(var2 - var1.width / 2.0F), MathHelper.floor(var4 + 0.5), MathHelper.floor(var6 - var1.width / 2.0F));
    }

    @Override
    public int getNeighbors(PathNode[] var1, Entity var2, PathNode var3, PathNode var4, float var5) {
        int var6 = 0;

        for (Direction var10 : Direction.values()) {
            PathNode var11 = this.getValidNode(var2, var3.x + var10.getOffsetX(), var3.y + var10.getOffsetY(), var3.z + var10.getOffsetZ());
            if (var11 != null && !var11.visited && var11.distanceTo(var4) < var5) {
                var1[var6++] = var11;
            }
        }

        return var6;
    }

    private PathNode getValidNode(Entity var1, int var2, int var3, int var4) {
        int var5 = this.getBlockingType(var1, var2, var3, var4);
        return var5 == -1 ? this.getNode(var2, var3, var4) : null;
    }

    private int getBlockingType(Entity var1, int var2, int var3, int var4) {
        BlockPos__Mutable var5 = new BlockPos__Mutable();

        for (int var6 = var2; var6 < var2 + this.entityWidth; var6++) {
            for (int var7 = var3; var7 < var3 + this.entityHeight; var7++) {
                for (int var8 = var4; var8 < var4 + this.entityDepth; var8++) {
                    Block var9 = this.world.getBlockState(var5.set(var6, var7, var8)).getBlock();
                    if (var9.getMaterial() != Material.WATER) {
                        return 0;
                    }
                }
            }
        }

        return -1;
    }
}

