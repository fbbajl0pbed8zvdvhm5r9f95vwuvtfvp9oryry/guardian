package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class PathFinder {
    private BinaryHeap heap = new BinaryHeap();
    private PathNode[] neighbors = new PathNode[32];
    private NodeEvaluator nodeEvaluator;

    public PathFinder(NodeEvaluator var1) {
        this.nodeEvaluator = var1;
    }

    public Path findPath(WorldView var1, Entity var2, Entity var3, float var4) {
        return this.findPath(var1, var2, var3.x, var3.getShape().minY, var3.z, var4);
    }

    public Path findPath(WorldView var1, Entity var2, BlockPos var3, float var4) {
        return this.findPath(var1, var2, var3.getX() + 0.5F, var3.getY() + 0.5F, var3.getZ() + 0.5F, var4);
    }

    private Path findPath(WorldView var1, Entity var2, double var3, double var5, double var7, float var9) {
        this.heap.clear();
        this.nodeEvaluator.prepare(var1, var2);
        PathNode var10 = this.nodeEvaluator.getStart(var2);
        PathNode var11 = this.nodeEvaluator.getTarget(var2, var3, var5, var7);
        Path var12 = this.buildPath(var2, var10, var11, var9);
        this.nodeEvaluator.done();
        return var12;
    }

    private Path buildPath(Entity var1, PathNode var2, PathNode var3, float var4) {
        var2.distanceFromStart = 0.0F;
        var2.distanceToTarget = var2.squaredDistanceTo(var3);
        var2.weight = var2.distanceToTarget;
        this.heap.clear();
        this.heap.insert(var2);
        PathNode var5 = var2;

        while (!this.heap.isEmpty()) {
            PathNode var6 = this.heap.pop();
            if (var6.equals(var3)) {
                return this.buildPath(var2, var3);
            }

            if (var6.squaredDistanceTo(var3) < var5.squaredDistanceTo(var3)) {
                var5 = var6;
            }

            var6.visited = true;
            int var7 = this.nodeEvaluator.getNeighbors(this.neighbors, var1, var6, var3, var4);

            for (int var8 = 0; var8 < var7; var8++) {
                PathNode var9 = this.neighbors[var8];
                float var10 = var6.distanceFromStart + var6.squaredDistanceTo(var9);
                if (var10 < var4 * 2.0F && (!var9.isInHeap() || var10 < var9.distanceFromStart)) {
                    var9.prev = var6;
                    var9.distanceFromStart = var10;
                    var9.distanceToTarget = var9.squaredDistanceTo(var3);
                    if (var9.isInHeap()) {
                        this.heap.setWeight(var9, var9.distanceFromStart + var9.distanceToTarget);
                    } else {
                        var9.weight = var9.distanceFromStart + var9.distanceToTarget;
                        this.heap.insert(var9);
                    }
                }
            }
        }

        return var5 == var2 ? null : this.buildPath(var2, var5);
    }

    private Path buildPath(PathNode var1, PathNode var2) {
        int var3 = 1;

        for (PathNode var4 = var2; var4.prev != null; var4 = var4.prev) {
            var3++;
        }

        PathNode[] var5 = new PathNode[var3];
        PathNode var7 = var2;

        for (var5[--var3] = var7; var7.prev != null; var5[--var3] = var7) {
            var7 = var7.prev;
        }

        return new Path(var5);
    }
}

