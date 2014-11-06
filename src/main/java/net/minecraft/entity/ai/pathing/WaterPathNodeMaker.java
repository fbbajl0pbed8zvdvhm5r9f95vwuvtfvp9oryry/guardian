package net.minecraft.entity.ai.pathing;

import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class WaterPathNodeMaker extends PathNodeMaker {
    @Override
    public void init(BlockView var1, Entity var2) {
        super.init(var1, var2);
    }

    @Override
    public void clear() {
        super.clear();
    }

    @Override
    public PathNode getStart(Entity var1) {
        return this.getNode(
            MathHelper.floor(var1.getBoundingBox().minX), MathHelper.floor(var1.getBoundingBox().minY + 0.5), MathHelper.floor(var1.getBoundingBox().minZ)
        );
    }

    @Override
    public PathNode getNode(Entity var1, double var2, double var4, double var6) {
        return this.getNode(MathHelper.floor(var2 - var1.width / 2.0F), MathHelper.floor(var4 + 0.5), MathHelper.floor(var6 - var1.width / 2.0F));
    }

    @Override
    public int getSuccessors(PathNode[] var1, Entity var2, PathNode var3, PathNode var4, float var5) {
        int var6 = 0;

        for (Direction var10 : Direction.values()) {
            PathNode var11 = this.getNodeInWater(var2, var3.posX + var10.getOffsetX(), var3.posY + var10.getOffsetY(), var3.posZ + var10.getOffsetZ());
            if (var11 != null && !var11.visited && var11.getDistance(var4) < var5) {
                var1[var6++] = var11;
            }
        }

        return var6;
    }

    private PathNode getNodeInWater(Entity var1, int var2, int var3, int var4) {
        int var5 = this.getNodeType(var1, var2, var3, var4);
        return var5 == -1 ? this.getNode(var2, var3, var4) : null;
    }

    private int getNodeType(Entity var1, int var2, int var3, int var4) {
        class_2553 var5 = new class_2553();

        for (int var6 = var2; var6 < var2 + this.entityBlockXSize; var6++) {
            for (int var7 = var3; var7 < var3 + this.entityBlockYSize; var7++) {
                for (int var8 = var4; var8 < var4 + this.entityBlockZSize; var8++) {
                    Block var9 = this.blockView.getBlockState(var5.method_10512(var6, var7, var8)).getBlock();
                    if (var9.getMaterial() != Material.WATER) {
                        return 0;
                    }
                }
            }
        }

        return -1;
    }
}

