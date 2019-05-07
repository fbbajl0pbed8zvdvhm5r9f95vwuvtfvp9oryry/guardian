package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.WorldView;

public class PathFinder {
    private final BinaryHeap heap = new BinaryHeap();
    private final Set<PathNode> nodes = Sets.newHashSet();
    private final PathNode[] neighbors = new PathNode[32];
    private final int f_48395483;
    private NodeEvaluator nodeEvaluator;

    public PathFinder(NodeEvaluator nodeEvaluator, int i) {
        this.nodeEvaluator = nodeEvaluator;
        this.f_48395483 = i;
    }

    @Nullable
    public Path findPath(WorldView worldView, MobEntity mobEntity, double d, double e, double f, float g) {
        this.heap.clear();
        this.nodeEvaluator.prepare(worldView, mobEntity);
        PathNode pathNode = this.nodeEvaluator.getStart();
        PathNode pathNode2 = this.nodeEvaluator.getTarget(d, e, f);
        Path path = this.buildPath(pathNode, pathNode2, g);
        this.nodeEvaluator.done();
        return path;
    }

    @Nullable
    private Path buildPath(PathNode pathNode, PathNode pathNode2, float f) {
        pathNode.distanceFromStart = 0.0F;
        pathNode.distanceToTarget = pathNode.distanceTo(pathNode2);
        pathNode.weight = pathNode.distanceToTarget;
        this.heap.clear();
        this.nodes.clear();
        this.heap.insert(pathNode);
        PathNode pathNode3 = pathNode;
        int i = 0;

        while (!this.heap.isEmpty() && ++i < this.f_48395483) {
            PathNode pathNode4 = this.heap.pop();
            pathNode4.visited = true;
            if (pathNode4.equals(pathNode2)) {
                pathNode3 = pathNode2;
                break;
            }

            if (pathNode4.distanceTo(pathNode2) < pathNode3.distanceTo(pathNode2)) {
                pathNode3 = pathNode4;
            }

            if (!(pathNode4.distanceTo(pathNode2) >= f)) {
                int j = this.nodeEvaluator.getNeighbors(this.neighbors, pathNode4);

                for (int k = 0; k < j; k++) {
                    PathNode pathNode5 = this.neighbors[k];
                    float g = pathNode4.distanceTo(pathNode5);
                    pathNode5.f_91780392 = pathNode4.f_91780392 + g;
                    float h = pathNode4.distanceFromStart + g + pathNode5.f_34525936;
                    if (pathNode5.f_91780392 < f && (!pathNode5.isInHeap() || h < pathNode5.distanceFromStart)) {
                        pathNode5.prev = pathNode4;
                        pathNode5.distanceFromStart = h;
                        pathNode5.distanceToTarget = pathNode5.distanceTo(pathNode2) * 1.5F + pathNode5.f_34525936;
                        if (pathNode5.isInHeap()) {
                            this.heap.setWeight(pathNode5, pathNode5.distanceFromStart + pathNode5.distanceToTarget);
                        } else {
                            pathNode5.weight = pathNode5.distanceFromStart + pathNode5.distanceToTarget;
                            this.heap.insert(pathNode5);
                        }
                    }
                }
            }
        }

        return pathNode3.equals(pathNode) ? null : this.buildPath(pathNode3);
    }

    private Path buildPath(PathNode pathNode) {
        List<PathNode> list = Lists.newArrayList();
        PathNode pathNode2 = pathNode;
        list.add(0, pathNode2);

        while (pathNode2.prev != null) {
            pathNode2 = pathNode2.prev;
            list.add(0, pathNode2);
        }

        return new Path(list);
    }
}

