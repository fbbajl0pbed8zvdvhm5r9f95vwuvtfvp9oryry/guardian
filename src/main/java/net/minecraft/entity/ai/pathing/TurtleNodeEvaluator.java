package net.minecraft.entity.ai.pathing;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockLightView;

public class TurtleNodeEvaluator extends WalkNodeEvaluator {
    private float oldWalkableWeight;
    private float oldWaterBorderWeight;

    @Override
    public void prepare(BlockLightView blockLightView, MobEntity mobEntity) {
        super.prepare(blockLightView, mobEntity);
        mobEntity.setPathfindingPenalty(PathBlockingType.WATER, 0.0F);
        this.oldWalkableWeight = mobEntity.getPathfindingPenalty(PathBlockingType.WALKABLE);
        mobEntity.setPathfindingPenalty(PathBlockingType.WALKABLE, 6.0F);
        this.oldWaterBorderWeight = mobEntity.getPathfindingPenalty(PathBlockingType.WATER_BORDER);
        mobEntity.setPathfindingPenalty(PathBlockingType.WATER_BORDER, 4.0F);
    }

    @Override
    public void done() {
        this.mob.setPathfindingPenalty(PathBlockingType.WALKABLE, this.oldWalkableWeight);
        this.mob.setPathfindingPenalty(PathBlockingType.WATER_BORDER, this.oldWaterBorderWeight);
        super.done();
    }

    @Override
    public PathNode getStart() {
        return this.getNode(
            MathHelper.floor(this.mob.getShape().minX), MathHelper.floor(this.mob.getShape().minY + 0.5), MathHelper.floor(this.mob.getShape().minZ)
        );
    }

    @Override
    public PathNode getTarget(double d, double e, double f) {
        return this.getNode(MathHelper.floor(d), MathHelper.floor(e + 0.5), MathHelper.floor(f));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;
        int j = 1;
        BlockPos blockPos = new BlockPos(pathNode.x, pathNode.y, pathNode.z);
        double d = this.m_59979147(blockPos);
        PathNode pathNode3 = this.m_72192747(pathNode.x, pathNode.y, pathNode.z + 1, 1, d);
        PathNode pathNode4 = this.m_72192747(pathNode.x - 1, pathNode.y, pathNode.z, 1, d);
        PathNode pathNode5 = this.m_72192747(pathNode.x + 1, pathNode.y, pathNode.z, 1, d);
        PathNode pathNode6 = this.m_72192747(pathNode.x, pathNode.y, pathNode.z - 1, 1, d);
        PathNode pathNode7 = this.m_72192747(pathNode.x, pathNode.y + 1, pathNode.z, 0, d);
        PathNode pathNode8 = this.m_72192747(pathNode.x, pathNode.y - 1, pathNode.z, 1, d);
        if (pathNode3 != null && !pathNode3.visited && pathNode3.distanceTo(pathNode2) < f) {
            pathNodes[i++] = pathNode3;
        }

        if (pathNode4 != null && !pathNode4.visited && pathNode4.distanceTo(pathNode2) < f) {
            pathNodes[i++] = pathNode4;
        }

        if (pathNode5 != null && !pathNode5.visited && pathNode5.distanceTo(pathNode2) < f) {
            pathNodes[i++] = pathNode5;
        }

        if (pathNode6 != null && !pathNode6.visited && pathNode6.distanceTo(pathNode2) < f) {
            pathNodes[i++] = pathNode6;
        }

        if (pathNode7 != null && !pathNode7.visited && pathNode7.distanceTo(pathNode2) < f) {
            pathNodes[i++] = pathNode7;
        }

        if (pathNode8 != null && !pathNode8.visited && pathNode8.distanceTo(pathNode2) < f) {
            pathNodes[i++] = pathNode8;
        }

        boolean bl = pathNode6 == null || pathNode6.type == PathBlockingType.OPEN || pathNode6.f_34525936 != 0.0F;
        boolean bl2 = pathNode3 == null || pathNode3.type == PathBlockingType.OPEN || pathNode3.f_34525936 != 0.0F;
        boolean bl3 = pathNode5 == null || pathNode5.type == PathBlockingType.OPEN || pathNode5.f_34525936 != 0.0F;
        boolean bl4 = pathNode4 == null || pathNode4.type == PathBlockingType.OPEN || pathNode4.f_34525936 != 0.0F;
        if (bl && bl4) {
            PathNode pathNode9 = this.m_72192747(pathNode.x - 1, pathNode.y, pathNode.z - 1, 1, d);
            if (pathNode9 != null && !pathNode9.visited && pathNode9.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode9;
            }
        }

        if (bl && bl3) {
            PathNode pathNode10 = this.m_72192747(pathNode.x + 1, pathNode.y, pathNode.z - 1, 1, d);
            if (pathNode10 != null && !pathNode10.visited && pathNode10.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode10;
            }
        }

        if (bl2 && bl4) {
            PathNode pathNode11 = this.m_72192747(pathNode.x - 1, pathNode.y, pathNode.z + 1, 1, d);
            if (pathNode11 != null && !pathNode11.visited && pathNode11.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode11;
            }
        }

        if (bl2 && bl3) {
            PathNode pathNode12 = this.m_72192747(pathNode.x + 1, pathNode.y, pathNode.z + 1, 1, d);
            if (pathNode12 != null && !pathNode12.visited && pathNode12.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode12;
            }
        }

        return i;
    }

    private double m_59979147(BlockPos blockPos) {
        if (!this.mob.isInWater()) {
            BlockPos blockPos2 = blockPos.down();
            VoxelShape voxelShape = this.world.getBlockState(blockPos2).getCollisionShape(this.world, blockPos2);
            return blockPos2.getY() + (voxelShape.isEmpty() ? 0.0 : voxelShape.max(Direction.Axis.Y));
        } else {
            return blockPos.getY() + 0.5;
        }
    }

    @Nullable
    private PathNode m_72192747(int i, int j, int k, int l, double d) {
        PathNode pathNode = null;
        BlockPos blockPos = new BlockPos(i, j, k);
        double e = this.m_59979147(blockPos);
        if (e - d > 1.125) {
            return null;
        }

        PathBlockingType pathBlockingType = this.getBlockingType(
            this.world, i, j, k, this.mob, this.entityWidth, this.entityHeight, this.entityDepth, false, false
        );
        float f = this.mob.getPathfindingPenalty(pathBlockingType);
        double g = this.mob.width / 2.0;
        if (f >= 0.0F) {
            pathNode = this.getNode(i, j, k);
            pathNode.type = pathBlockingType;
            pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
        }

        if (pathBlockingType != PathBlockingType.WATER && pathBlockingType != PathBlockingType.WALKABLE) {
            if (pathNode == null && l > 0 && pathBlockingType != PathBlockingType.FENCE && pathBlockingType != PathBlockingType.TRAPDOOR) {
                pathNode = this.m_72192747(i, j + 1, k, l - 1, d);
            }

            if (pathBlockingType == PathBlockingType.OPEN) {
                Box box = new Box(i - g + 0.5, j + 0.001, k - g + 0.5, i + g + 0.5, j + this.mob.height, k + g + 0.5);
                if (!this.mob.world.hasNoCollisions(null, box)) {
                    return null;
                }

                PathBlockingType pathBlockingType2 = this.getBlockingType(
                    this.world, i, j - 1, k, this.mob, this.entityWidth, this.entityHeight, this.entityDepth, false, false
                );
                if (pathBlockingType2 == PathBlockingType.BLOCKED) {
                    pathNode = this.getNode(i, j, k);
                    pathNode.type = PathBlockingType.WALKABLE;
                    pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
                    return pathNode;
                }

                if (pathBlockingType2 == PathBlockingType.WATER) {
                    pathNode = this.getNode(i, j, k);
                    pathNode.type = PathBlockingType.WATER;
                    pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
                    return pathNode;
                }

                int m = 0;

                while (j > 0 && pathBlockingType == PathBlockingType.OPEN) {
                    j--;
                    if (m++ >= this.mob.getSafeFallDistance()) {
                        return null;
                    }

                    pathBlockingType = this.getBlockingType(this.world, i, j, k, this.mob, this.entityWidth, this.entityHeight, this.entityDepth, false, false);
                    f = this.mob.getPathfindingPenalty(pathBlockingType);
                    if (pathBlockingType != PathBlockingType.OPEN && f >= 0.0F) {
                        pathNode = this.getNode(i, j, k);
                        pathNode.type = pathBlockingType;
                        pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
                        break;
                    }

                    if (f < 0.0F) {
                        return null;
                    }
                }
            }

            return pathNode;
        } else {
            if (j < this.mob.world.getSeaLevel() - 10 && pathNode != null) {
                pathNode.f_34525936++;
            }

            return pathNode;
        }
    }

    @Override
    public PathBlockingType getBlockingType(
        BlockLightView blockLightView,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        boolean bl,
        boolean bl2,
        EnumSet<PathBlockingType> enumSet,
        PathBlockingType pathBlockingType,
        BlockPos blockPos
    ) {
        for (int o = 0; o < l; o++) {
            for (int p = 0; p < m; p++) {
                for (int q = 0; q < n; q++) {
                    int r = o + i;
                    int s = p + j;
                    int t = q + k;
                    PathBlockingType pathBlockingType2 = this.getBlockingType(blockLightView, r, s, t);
                    if (pathBlockingType2 == PathBlockingType.RAIL
                        && !(blockLightView.getBlockState(blockPos).getBlock() instanceof AbstractRailBlock)
                        && !(blockLightView.getBlockState(blockPos.down()).getBlock() instanceof AbstractRailBlock)) {
                        pathBlockingType2 = PathBlockingType.FENCE;
                    }

                    if (pathBlockingType2 == PathBlockingType.DOOR_OPEN
                        || pathBlockingType2 == PathBlockingType.DOOR_WOOD_CLOSED
                        || pathBlockingType2 == PathBlockingType.DOOR_IRON_CLOSED) {
                        pathBlockingType2 = PathBlockingType.BLOCKED;
                    }

                    if (o == 0 && p == 0 && q == 0) {
                        pathBlockingType = pathBlockingType2;
                    }

                    enumSet.add(pathBlockingType2);
                }
            }
        }

        return pathBlockingType;
    }

    @Override
    public PathBlockingType getBlockingType(BlockLightView blockLightView, int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getPathBlockingType(blockLightView, i, j, k);
        if (pathBlockingType == PathBlockingType.WATER) {
            for (Direction direction : Direction.values()) {
                PathBlockingType pathBlockingType2 = this.getPathBlockingType(
                    blockLightView, i + direction.getOffsetX(), j + direction.getOffsetY(), k + direction.getOffsetZ()
                );
                if (pathBlockingType2 == PathBlockingType.BLOCKED) {
                    return PathBlockingType.WATER_BORDER;
                }
            }

            return PathBlockingType.WATER;
        } else {
            if (pathBlockingType == PathBlockingType.OPEN && j >= 1) {
                Block block = blockLightView.getBlockState(new BlockPos(i, j - 1, k)).getBlock();
                PathBlockingType pathBlockingType3 = this.getPathBlockingType(blockLightView, i, j - 1, k);
                if (pathBlockingType3 != PathBlockingType.WALKABLE && pathBlockingType3 != PathBlockingType.OPEN && pathBlockingType3 != PathBlockingType.LAVA) {
                    pathBlockingType = PathBlockingType.WALKABLE;
                } else {
                    pathBlockingType = PathBlockingType.OPEN;
                }

                if (pathBlockingType3 == PathBlockingType.DAMAGE_FIRE || block == Blocks.MAGMA) {
                    pathBlockingType = PathBlockingType.DAMAGE_FIRE;
                }

                if (pathBlockingType3 == PathBlockingType.DAMAGE_CACTUS) {
                    pathBlockingType = PathBlockingType.DAMAGE_CACTUS;
                }
            }

            return this.checkDangers(blockLightView, i, j, k, pathBlockingType);
        }
    }
}

