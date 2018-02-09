package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockLightView;

public class PathFinder {
    private final BinaryHeap heap = new BinaryHeap();
    private final Set<PathNode> nodes = Sets.newHashSet();
    private final PathNode[] neighbors = new PathNode[32];
    private final NodeEvaluator nodeEvaluator;

    public PathFinder(NodeEvaluator nodeEvaluator) {
        this.nodeEvaluator = nodeEvaluator;
    }

    @Nullable
    public Path findPath(BlockLightView blockLightView, MobEntity mobEntity, Entity entity, float f) {
        return this.findPath(blockLightView, mobEntity, entity.x, entity.getShape().minY, entity.z, f);
    }

    @Nullable
    public Path findPath(BlockLightView blockLightView, MobEntity mobEntity, BlockPos blockPos, float f) {
        return this.findPath(blockLightView, mobEntity, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F, f);
    }

    @Nullable
    private Path findPath(BlockLightView blockLightView, MobEntity mobEntity, double d, double e, double f, float g) {
        this.heap.clear();
        this.nodeEvaluator.prepare(blockLightView, mobEntity);
        PathNode pathNode = this.nodeEvaluator.getStart();
        PathNode pathNode2 = this.nodeEvaluator.getTarget(d, e, f);
        Path path = this.buildPath(pathNode, pathNode2, g);
        this.nodeEvaluator.done();
        return path;
    }

    @Nullable
    private Path buildPath(PathNode pathNode, PathNode pathNode2, float f) {
        pathNode.distanceFromStart = 0.0F;
        pathNode.distanceToTarget = pathNode.manhattanDistanceTo(pathNode2);
        pathNode.weight = pathNode.distanceToTarget;
        this.heap.clear();
        this.nodes.clear();
        this.heap.insert(pathNode);
        PathNode pathNode3 = pathNode;
        int i = 0;

        while (!this.heap.isEmpty() && ++i < 200) {
            PathNode pathNode4 = this.heap.pop();
            if (pathNode4.equals(pathNode2)) {
                pathNode3 = pathNode2;
                break;
            }

            if (pathNode4.manhattanDistanceTo(pathNode2) < pathNode3.manhattanDistanceTo(pathNode2)) {
                pathNode3 = pathNode4;
            }

            pathNode4.visited = true;
            int j = this.nodeEvaluator.getNeighbors(this.neighbors, pathNode4, pathNode2, f);

            for (int k = 0; k < j; k++) {
                PathNode pathNode5 = this.neighbors[k];
                float g = pathNode4.manhattanDistanceTo(pathNode5);
                pathNode5.f_91780392 = pathNode4.f_91780392 + g;
                pathNode5.f_61675163 = g + pathNode5.f_34525936;
                float h = pathNode4.distanceFromStart + pathNode5.f_61675163;
                if (pathNode5.f_91780392 < f && (!pathNode5.isInHeap() || h < pathNode5.distanceFromStart)) {
                    pathNode5.prev = pathNode4;
                    pathNode5.distanceFromStart = h;
                    pathNode5.distanceToTarget = pathNode5.manhattanDistanceTo(pathNode2) + pathNode5.f_34525936;
                    if (pathNode5.isInHeap()) {
                        this.heap.setWeight(pathNode5, pathNode5.distanceFromStart + pathNode5.distanceToTarget);
                    } else {
                        pathNode5.weight = pathNode5.distanceFromStart + pathNode5.distanceToTarget;
                        this.heap.insert(pathNode5);
                    }
                }
            }
        }

        return pathNode3 == pathNode ? null : this.buildPath(pathNode, pathNode3);
    }

    private Path buildPath(PathNode pathNode, PathNode pathNode2) {
        int i = 1;

        for (PathNode pathNode3 = pathNode2; pathNode3.prev != null; pathNode3 = pathNode3.prev) {
            i++;
        }

        PathNode[] pathNodes = new PathNode[i];
        PathNode var7 = pathNode2;

        for (pathNodes[--i] = var7; var7.prev != null; pathNodes[--i] = var7) {
            var7 = var7.prev;
        }

        return new Path(pathNodes);
    }
}

