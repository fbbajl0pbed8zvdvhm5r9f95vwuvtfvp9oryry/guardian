package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class PathNodeNavigator {
    private PathMinHeap minHeap = new PathMinHeap();
    private PathNode[] nodes = new PathNode[32];
    private PathNodeMaker nodeMaker;

    public PathNodeNavigator(PathNodeMaker var1) {
        this.nodeMaker = var1;
    }

    public Path findPathToAny(BlockView var1, Entity var2, Entity var3, float var4) {
        return this.findPathToAny(var1, var2, var3.x, var3.getBoundingBox().minY, var3.z, var4);
    }

    public Path findPathToAny(BlockView var1, Entity var2, BlockPos var3, float var4) {
        return this.findPathToAny(var1, var2, var3.getX() + 0.5F, var3.getY() + 0.5F, var3.getZ() + 0.5F, var4);
    }

    private Path findPathToAny(BlockView var1, Entity var2, double var3, double var5, double var7, float var9) {
        this.minHeap.clear();
        this.nodeMaker.init(var1, var2);
        PathNode var10 = this.nodeMaker.getStart(var2);
        PathNode var11 = this.nodeMaker.getNode(var2, var3, var5, var7);
        Path var12 = this.findPathToAny(var2, var10, var11, var9);
        this.nodeMaker.clear();
        return var12;
    }

    private Path findPathToAny(Entity var1, PathNode var2, PathNode var3, float var4) {
        var2.penalizedPathLength = 0.0F;
        var2.distanceToNearestTarget = var2.getSquaredDistance(var3);
        var2.heapWeight = var2.distanceToNearestTarget;
        this.minHeap.clear();
        this.minHeap.push(var2);
        PathNode var5 = var2;

        while (!this.minHeap.isEmpty()) {
            PathNode var6 = this.minHeap.pop();
            if (var6.equals(var3)) {
                return this.createPath(var2, var3);
            }

            if (var6.getSquaredDistance(var3) < var5.getSquaredDistance(var3)) {
                var5 = var6;
            }

            var6.visited = true;
            int var7 = this.nodeMaker.getSuccessors(this.nodes, var1, var6, var3, var4);

            for (int var8 = 0; var8 < var7; var8++) {
                PathNode var9 = this.nodes[var8];
                float var10 = var6.penalizedPathLength + var6.getSquaredDistance(var9);
                if (var10 < var4 * 2.0F && (!var9.isInHeap() || var10 < var9.penalizedPathLength)) {
                    var9.previous = var6;
                    var9.penalizedPathLength = var10;
                    var9.distanceToNearestTarget = var9.getSquaredDistance(var3);
                    if (var9.isInHeap()) {
                        this.minHeap.setNodeWeight(var9, var9.penalizedPathLength + var9.distanceToNearestTarget);
                    } else {
                        var9.heapWeight = var9.penalizedPathLength + var9.distanceToNearestTarget;
                        this.minHeap.push(var9);
                    }
                }
            }
        }

        return var5 == var2 ? null : this.createPath(var2, var5);
    }

    private Path createPath(PathNode var1, PathNode var2) {
        int var3 = 1;

        for (PathNode var4 = var2; var4.previous != null; var4 = var4.previous) {
            var3++;
        }

        PathNode[] var5 = new PathNode[var3];
        PathNode var7 = var2;

        for (var5[--var3] = var7; var7.previous != null; var5[--var3] = var7) {
            var7 = var7.previous;
        }

        return new Path(var5);
    }
}

