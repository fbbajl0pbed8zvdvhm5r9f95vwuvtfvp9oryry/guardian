package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class FlyNodeEvaluator extends WalkNodeEvaluator {
    @Override
    public void prepare(BlockView blockView, MobEntity mobEntity) {
        super.prepare(blockView, mobEntity);
        this.oldWaterWeight = mobEntity.getPathfindingPenalty(PathBlockingType.WATER);
    }

    @Override
    public void done() {
        this.mob.setPathfindingPenalty(PathBlockingType.WATER, this.oldWaterWeight);
        super.done();
    }

    @Override
    public PathNode getStart() {
        int i;
        if (this.canFloat() && this.mob.isInWater()) {
            i = (int)this.mob.getShape().minY;
            BlockPos.Mutable mutable = new BlockPos.Mutable(MathHelper.floor(this.mob.x), i, MathHelper.floor(this.mob.z));

            for (Block block = this.world.getBlockState(mutable).getBlock(); block == Blocks.WATER; block = this.world.getBlockState(mutable).getBlock()) {
                mutable.set(MathHelper.floor(this.mob.x), ++i, MathHelper.floor(this.mob.z));
            }
        } else {
            i = MathHelper.floor(this.mob.getShape().minY + 0.5);
        }

        BlockPos blockPos = new BlockPos(this.mob);
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, blockPos.getX(), i, blockPos.getZ());
        if (this.mob.getPathfindingPenalty(pathBlockingType) < 0.0F) {
            Set<BlockPos> set = Sets.newHashSet();
            set.add(new BlockPos(this.mob.getShape().minX, i, this.mob.getShape().minZ));
            set.add(new BlockPos(this.mob.getShape().minX, i, this.mob.getShape().maxZ));
            set.add(new BlockPos(this.mob.getShape().maxX, i, this.mob.getShape().minZ));
            set.add(new BlockPos(this.mob.getShape().maxX, i, this.mob.getShape().maxZ));

            for (BlockPos blockPos2 : set) {
                PathBlockingType pathBlockingType2 = this.getBlockingType(this.mob, blockPos2);
                if (this.mob.getPathfindingPenalty(pathBlockingType2) >= 0.0F) {
                    return super.getNode(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                }
            }
        }

        return super.getNode(blockPos.getX(), i, blockPos.getZ());
    }

    @Override
    public PathNode getTarget(double d, double e, double f) {
        return super.getNode(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;
        PathNode pathNode3 = this.getNode(pathNode.x, pathNode.y, pathNode.z + 1);
        PathNode pathNode4 = this.getNode(pathNode.x - 1, pathNode.y, pathNode.z);
        PathNode pathNode5 = this.getNode(pathNode.x + 1, pathNode.y, pathNode.z);
        PathNode pathNode6 = this.getNode(pathNode.x, pathNode.y, pathNode.z - 1);
        PathNode pathNode7 = this.getNode(pathNode.x, pathNode.y + 1, pathNode.z);
        PathNode pathNode8 = this.getNode(pathNode.x, pathNode.y - 1, pathNode.z);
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

        boolean bl = pathNode6 == null || pathNode6.f_34525936 != 0.0F;
        boolean bl2 = pathNode3 == null || pathNode3.f_34525936 != 0.0F;
        boolean bl3 = pathNode5 == null || pathNode5.f_34525936 != 0.0F;
        boolean bl4 = pathNode4 == null || pathNode4.f_34525936 != 0.0F;
        boolean bl5 = pathNode7 == null || pathNode7.f_34525936 != 0.0F;
        boolean bl6 = pathNode8 == null || pathNode8.f_34525936 != 0.0F;
        if (bl && bl4) {
            PathNode pathNode9 = this.getNode(pathNode.x - 1, pathNode.y, pathNode.z - 1);
            if (pathNode9 != null && !pathNode9.visited && pathNode9.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode9;
            }
        }

        if (bl && bl3) {
            PathNode pathNode10 = this.getNode(pathNode.x + 1, pathNode.y, pathNode.z - 1);
            if (pathNode10 != null && !pathNode10.visited && pathNode10.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode10;
            }
        }

        if (bl2 && bl4) {
            PathNode pathNode11 = this.getNode(pathNode.x - 1, pathNode.y, pathNode.z + 1);
            if (pathNode11 != null && !pathNode11.visited && pathNode11.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode11;
            }
        }

        if (bl2 && bl3) {
            PathNode pathNode12 = this.getNode(pathNode.x + 1, pathNode.y, pathNode.z + 1);
            if (pathNode12 != null && !pathNode12.visited && pathNode12.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode12;
            }
        }

        if (bl && bl5) {
            PathNode pathNode13 = this.getNode(pathNode.x, pathNode.y + 1, pathNode.z - 1);
            if (pathNode13 != null && !pathNode13.visited && pathNode13.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode13;
            }
        }

        if (bl2 && bl5) {
            PathNode pathNode14 = this.getNode(pathNode.x, pathNode.y + 1, pathNode.z + 1);
            if (pathNode14 != null && !pathNode14.visited && pathNode14.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode14;
            }
        }

        if (bl3 && bl5) {
            PathNode pathNode15 = this.getNode(pathNode.x + 1, pathNode.y + 1, pathNode.z);
            if (pathNode15 != null && !pathNode15.visited && pathNode15.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode15;
            }
        }

        if (bl4 && bl5) {
            PathNode pathNode16 = this.getNode(pathNode.x - 1, pathNode.y + 1, pathNode.z);
            if (pathNode16 != null && !pathNode16.visited && pathNode16.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode16;
            }
        }

        if (bl && bl6) {
            PathNode pathNode17 = this.getNode(pathNode.x, pathNode.y - 1, pathNode.z - 1);
            if (pathNode17 != null && !pathNode17.visited && pathNode17.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode17;
            }
        }

        if (bl2 && bl6) {
            PathNode pathNode18 = this.getNode(pathNode.x, pathNode.y - 1, pathNode.z + 1);
            if (pathNode18 != null && !pathNode18.visited && pathNode18.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode18;
            }
        }

        if (bl3 && bl6) {
            PathNode pathNode19 = this.getNode(pathNode.x + 1, pathNode.y - 1, pathNode.z);
            if (pathNode19 != null && !pathNode19.visited && pathNode19.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode19;
            }
        }

        if (bl4 && bl6) {
            PathNode pathNode20 = this.getNode(pathNode.x - 1, pathNode.y - 1, pathNode.z);
            if (pathNode20 != null && !pathNode20.visited && pathNode20.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode20;
            }
        }

        return i;
    }

    @Nullable
    @Override
    protected PathNode getNode(int i, int j, int k) {
        PathNode pathNode = null;
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, i, j, k);
        float f = this.mob.getPathfindingPenalty(pathBlockingType);
        if (f >= 0.0F) {
            pathNode = super.getNode(i, j, k);
            pathNode.type = pathBlockingType;
            pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
            if (pathBlockingType == PathBlockingType.WALKABLE) {
                pathNode.f_34525936++;
            }
        }

        return pathBlockingType != PathBlockingType.OPEN && pathBlockingType != PathBlockingType.WALKABLE ? pathNode : pathNode;
    }

    @Override
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2) {
        EnumSet<PathBlockingType> enumSet = EnumSet.noneOf(PathBlockingType.class);
        PathBlockingType pathBlockingType = PathBlockingType.BLOCKED;
        BlockPos blockPos = new BlockPos(mobEntity);
        pathBlockingType = this.m_85455948(blockView, i, j, k, l, m, n, bl, bl2, enumSet, pathBlockingType, blockPos);
        if (enumSet.contains(PathBlockingType.FENCE)) {
            return PathBlockingType.FENCE;
        }

        PathBlockingType pathBlockingType2 = PathBlockingType.BLOCKED;

        for (PathBlockingType pathBlockingType3 : enumSet) {
            if (mobEntity.getPathfindingPenalty(pathBlockingType3) < 0.0F) {
                return pathBlockingType3;
            }

            if (mobEntity.getPathfindingPenalty(pathBlockingType3) >= mobEntity.getPathfindingPenalty(pathBlockingType2)) {
                pathBlockingType2 = pathBlockingType3;
            }
        }

        return pathBlockingType == PathBlockingType.OPEN && mobEntity.getPathfindingPenalty(pathBlockingType2) == 0.0F
            ? PathBlockingType.OPEN
            : pathBlockingType2;
    }

    @Override
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getPathBlockingType(blockView, i, j, k);
        if (pathBlockingType == PathBlockingType.OPEN && j >= 1) {
            Block block = blockView.getBlockState(new BlockPos(i, j - 1, k)).getBlock();
            PathBlockingType pathBlockingType2 = this.getPathBlockingType(blockView, i, j - 1, k);
            if (pathBlockingType2 == PathBlockingType.DAMAGE_FIRE
                || block == Blocks.MAGMA
                || pathBlockingType2 == PathBlockingType.LAVA
                || block == Blocks.CAMPFIRE) {
                pathBlockingType = PathBlockingType.DAMAGE_FIRE;
            } else if (pathBlockingType2 == PathBlockingType.DAMAGE_CACTUS) {
                pathBlockingType = PathBlockingType.DAMAGE_CACTUS;
            } else if (pathBlockingType2 == PathBlockingType.DAMAGE_OTHER) {
                pathBlockingType = PathBlockingType.DAMAGE_OTHER;
            } else {
                pathBlockingType = pathBlockingType2 != PathBlockingType.WALKABLE
                        && pathBlockingType2 != PathBlockingType.OPEN
                        && pathBlockingType2 != PathBlockingType.WATER
                    ? PathBlockingType.WALKABLE
                    : PathBlockingType.OPEN;
            }
        }

        return this.checkDangers(blockView, i, j, k, pathBlockingType);
    }

    private PathBlockingType getBlockingType(MobEntity mobEntity, BlockPos blockPos) {
        return this.getBlockingType(mobEntity, blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private PathBlockingType getBlockingType(MobEntity mobEntity, int i, int j, int k) {
        return this.getBlockingType(
            this.world, i, j, k, mobEntity, this.entityWidth, this.entityHeight, this.entityDepth, this.canOpenDoors(), this.canPassThroughDoors()
        );
    }
}

