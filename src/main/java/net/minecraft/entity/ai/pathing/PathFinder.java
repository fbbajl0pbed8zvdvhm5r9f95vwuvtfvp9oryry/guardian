package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.unmapped.C_18014577;
import net.minecraft.util.math.BlockPos;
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
    public Path findPath(WorldView worldView, MobEntity mobEntity, Set<BlockPos> set, float f, int i) {
        this.heap.clear();
        this.nodeEvaluator.prepare(worldView, mobEntity);
        PathNode pathNode = this.nodeEvaluator.getStart();
        Map<C_18014577, BlockPos> map = set.stream()
            .collect(Collectors.toMap(blockPos -> this.nodeEvaluator.getTarget(blockPos.getX(), blockPos.getY(), blockPos.getZ()), Function.identity()));
        Path path = this.buildPath(pathNode, map, f, i);
        this.nodeEvaluator.done();
        return path;
    }

    @Nullable
    private Path buildPath(PathNode pathNode, Map<C_18014577, BlockPos> map, float f, int i) {
        Set<C_18014577> set = map.keySet();
        pathNode.distanceFromStart = 0.0F;
        pathNode.distanceToTarget = this.m_14409527(pathNode, set);
        pathNode.weight = pathNode.distanceToTarget;
        this.heap.clear();
        this.nodes.clear();
        this.heap.insert(pathNode);
        int j = 0;

        while (!this.heap.isEmpty() && ++j < this.f_48395483) {
            PathNode pathNode2 = this.heap.pop();
            pathNode2.visited = true;
            set.stream().filter(c_18014577 -> pathNode2.m_75225868(c_18014577) <= i).forEach(C_18014577::m_45757379);
            if (set.stream().anyMatch(C_18014577::m_66043517)) {
                break;
            }

            if (!(pathNode2.distanceTo(pathNode) >= f)) {
                int k = this.nodeEvaluator.getNeighbors(this.neighbors, pathNode2);

                for (int l = 0; l < k; l++) {
                    PathNode pathNode3 = this.neighbors[l];
                    float g = pathNode2.distanceTo(pathNode3);
                    pathNode3.f_91780392 = pathNode2.f_91780392 + g;
                    float h = pathNode2.distanceFromStart + g + pathNode3.f_34525936;
                    if (pathNode3.f_91780392 < f && (!pathNode3.isInHeap() || h < pathNode3.distanceFromStart)) {
                        pathNode3.prev = pathNode2;
                        pathNode3.distanceFromStart = h;
                        pathNode3.distanceToTarget = this.m_14409527(pathNode3, set) * 1.5F;
                        if (pathNode3.isInHeap()) {
                            this.heap.setWeight(pathNode3, pathNode3.distanceFromStart + pathNode3.distanceToTarget);
                        } else {
                            pathNode3.weight = pathNode3.distanceFromStart + pathNode3.distanceToTarget;
                            this.heap.insert(pathNode3);
                        }
                    }
                }
            }
        }

        Stream<Path> stream;
        if (set.stream().anyMatch(C_18014577::m_66043517)) {
            stream = set.stream()
                .filter(C_18014577::m_66043517)
                .map(c_18014577 -> this.buildPath(c_18014577.m_70242072(), map.get(c_18014577), true))
                .sorted(Comparator.comparingInt(Path::length));
        } else {
            stream = set.stream()
                .map(c_18014577 -> this.buildPath(c_18014577.m_70242072(), map.get(c_18014577), false))
                .sorted(Comparator.comparingDouble(Path::m_96477890).thenComparingInt(Path::length));
        }

        Optional<Path> optional = stream.findFirst();
        return !optional.isPresent() ? null : optional.get();
    }

    private float m_14409527(PathNode pathNode, Set<C_18014577> set) {
        float f = Float.MAX_VALUE;

        for (C_18014577 c_18014577 : set) {
            float g = pathNode.distanceTo(c_18014577);
            c_18014577.m_03383374(g, pathNode);
            f = Math.min(g, f);
        }

        return f;
    }

    private Path buildPath(PathNode pathNode, BlockPos blockPos, boolean bl) {
        List<PathNode> list = Lists.newArrayList();
        PathNode pathNode2 = pathNode;
        list.add(0, pathNode2);

        while (pathNode2.prev != null) {
            pathNode2 = pathNode2.prev;
            list.add(0, pathNode2);
        }

        return new Path(list, blockPos, bl);
    }
}

