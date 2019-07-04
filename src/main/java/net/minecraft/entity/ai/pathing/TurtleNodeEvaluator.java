package net.minecraft.entity.ai.pathing;

import javax.annotation.Nullable;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.unmapped.C_18014577;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;

public class TurtleNodeEvaluator extends WalkNodeEvaluator {
    private float oldWalkableWeight;
    private float oldWaterBorderWeight;

    @Override
    public void prepare(WorldView worldView, MobEntity mobEntity) {
        super.prepare(worldView, mobEntity);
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
    public C_18014577 getTarget(double d, double e, double f) {
        return new C_18014577(this.getNode(MathHelper.floor(d), MathHelper.floor(e + 0.5), MathHelper.floor(f)));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode) {
        int i = 0;
        int j = 1;
        BlockPos blockPos = new BlockPos(pathNode.x, pathNode.y, pathNode.z);
        double d = this.m_59979147(blockPos);
        PathNode pathNode2 = this.m_72192747(pathNode.x, pathNode.y, pathNode.z + 1, 1, d);
        PathNode pathNode3 = this.m_72192747(pathNode.x - 1, pathNode.y, pathNode.z, 1, d);
        PathNode pathNode4 = this.m_72192747(pathNode.x + 1, pathNode.y, pathNode.z, 1, d);
        PathNode pathNode5 = this.m_72192747(pathNode.x, pathNode.y, pathNode.z - 1, 1, d);
        PathNode pathNode6 = this.m_72192747(pathNode.x, pathNode.y + 1, pathNode.z, 0, d);
        PathNode pathNode7 = this.m_72192747(pathNode.x, pathNode.y - 1, pathNode.z, 1, d);
        if (pathNode2 != null && !pathNode2.visited) {
            pathNodes[i++] = pathNode2;
        }

        if (pathNode3 != null && !pathNode3.visited) {
            pathNodes[i++] = pathNode3;
        }

        if (pathNode4 != null && !pathNode4.visited) {
            pathNodes[i++] = pathNode4;
        }

        if (pathNode5 != null && !pathNode5.visited) {
            pathNodes[i++] = pathNode5;
        }

        if (pathNode6 != null && !pathNode6.visited) {
            pathNodes[i++] = pathNode6;
        }

        if (pathNode7 != null && !pathNode7.visited) {
            pathNodes[i++] = pathNode7;
        }

        boolean bl = pathNode5 == null || pathNode5.type == PathBlockingType.OPEN || pathNode5.f_34525936 != 0.0F;
        boolean bl2 = pathNode2 == null || pathNode2.type == PathBlockingType.OPEN || pathNode2.f_34525936 != 0.0F;
        boolean bl3 = pathNode4 == null || pathNode4.type == PathBlockingType.OPEN || pathNode4.f_34525936 != 0.0F;
        boolean bl4 = pathNode3 == null || pathNode3.type == PathBlockingType.OPEN || pathNode3.f_34525936 != 0.0F;
        if (bl && bl4) {
            PathNode pathNode8 = this.m_72192747(pathNode.x - 1, pathNode.y, pathNode.z - 1, 1, d);
            if (pathNode8 != null && !pathNode8.visited) {
                pathNodes[i++] = pathNode8;
            }
        }

        if (bl && bl3) {
            PathNode pathNode9 = this.m_72192747(pathNode.x + 1, pathNode.y, pathNode.z - 1, 1, d);
            if (pathNode9 != null && !pathNode9.visited) {
                pathNodes[i++] = pathNode9;
            }
        }

        if (bl2 && bl4) {
            PathNode pathNode10 = this.m_72192747(pathNode.x - 1, pathNode.y, pathNode.z + 1, 1, d);
            if (pathNode10 != null && !pathNode10.visited) {
                pathNodes[i++] = pathNode10;
            }
        }

        if (bl2 && bl3) {
            PathNode pathNode11 = this.m_72192747(pathNode.x + 1, pathNode.y, pathNode.z + 1, 1, d);
            if (pathNode11 != null && !pathNode11.visited) {
                pathNodes[i++] = pathNode11;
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
        double g = this.mob.m_64705399() / 2.0;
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
                Box box = new Box(i - g + 0.5, j + 0.001, k - g + 0.5, i + g + 0.5, j + this.mob.m_94915055(), k + g + 0.5);
                if (!this.mob.world.hasNoCollisions(this.mob, box)) {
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
    protected PathBlockingType getBlockingType(BlockView blockView, boolean bl, boolean bl2, BlockPos blockPos, PathBlockingType pathBlockingType) {
        if (pathBlockingType == PathBlockingType.RAIL
            && !(blockView.getBlockState(blockPos).getBlock() instanceof AbstractRailBlock)
            && !(blockView.getBlockState(blockPos.down()).getBlock() instanceof AbstractRailBlock)) {
            pathBlockingType = PathBlockingType.FENCE;
        }

        if (pathBlockingType == PathBlockingType.DOOR_OPEN
            || pathBlockingType == PathBlockingType.DOOR_WOOD_CLOSED
            || pathBlockingType == PathBlockingType.DOOR_IRON_CLOSED) {
            pathBlockingType = PathBlockingType.BLOCKED;
        }

        if (pathBlockingType == PathBlockingType.LEAVES) {
            pathBlockingType = PathBlockingType.BLOCKED;
        }

        return pathBlockingType;
    }

    @Override
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getPathBlockingType(blockView, i, j, k);
        if (pathBlockingType == PathBlockingType.WATER) {
            for (Direction direction : Direction.values()) {
                PathBlockingType pathBlockingType2 = this.getPathBlockingType(
                    blockView, i + direction.getOffsetX(), j + direction.getOffsetY(), k + direction.getOffsetZ()
                );
                if (pathBlockingType2 == PathBlockingType.BLOCKED) {
                    return PathBlockingType.WATER_BORDER;
                }
            }

            return PathBlockingType.WATER;
        } else {
            if (pathBlockingType == PathBlockingType.OPEN && j >= 1) {
                Block block = blockView.getBlockState(new BlockPos(i, j - 1, k)).getBlock();
                PathBlockingType pathBlockingType3 = this.getPathBlockingType(blockView, i, j - 1, k);
                if (pathBlockingType3 != PathBlockingType.WALKABLE && pathBlockingType3 != PathBlockingType.OPEN && pathBlockingType3 != PathBlockingType.LAVA) {
                    pathBlockingType = PathBlockingType.WALKABLE;
                } else {
                    pathBlockingType = PathBlockingType.OPEN;
                }

                if (pathBlockingType3 == PathBlockingType.DAMAGE_FIRE || block == Blocks.MAGMA || block == Blocks.CAMPFIRE) {
                    pathBlockingType = PathBlockingType.DAMAGE_FIRE;
                }

                if (pathBlockingType3 == PathBlockingType.DAMAGE_CACTUS) {
                    pathBlockingType = PathBlockingType.DAMAGE_CACTUS;
                }

                if (pathBlockingType3 == PathBlockingType.DAMAGE_OTHER) {
                    pathBlockingType = PathBlockingType.DAMAGE_OTHER;
                }
            }

            return this.checkDangers(blockView, i, j, k, pathBlockingType);
        }
    }
}

