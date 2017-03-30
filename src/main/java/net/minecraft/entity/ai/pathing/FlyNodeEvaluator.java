package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class FlyNodeEvaluator extends NodeEvaluator {
    private float f_97968261;

    @Override
    public void prepare(WorldView worldView, MobEntity mobEntity) {
        super.prepare(worldView, mobEntity);
        this.f_97968261 = mobEntity.getPathfindingPenalty(PathBlockingType.WATER);
    }

    @Override
    public void done() {
        this.mob.setPathfindingPenalty(PathBlockingType.WATER, this.f_97968261);
        super.done();
    }

    @Override
    public PathNode getStart() {
        int i;
        if (this.canFloat() && this.mob.isInWater()) {
            i = (int)this.mob.getShape().minY;
            BlockPos.Mutable mutable = new BlockPos.Mutable(MathHelper.floor(this.mob.x), i, MathHelper.floor(this.mob.z));

            for (Block block = this.world.getBlockState(mutable).getBlock();
                block == Blocks.FLOWING_WATER || block == Blocks.WATER;
                block = this.world.getBlockState(mutable).getBlock()
            ) {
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
    public PathBlockingType getBlockingType(WorldView worldView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2) {
        EnumSet<PathBlockingType> enumSet = EnumSet.noneOf(PathBlockingType.class);
        PathBlockingType pathBlockingType = PathBlockingType.BLOCKED;
        BlockPos blockPos = new BlockPos(mobEntity);

        for (int o = 0; o < l; o++) {
            for (int p = 0; p < m; p++) {
                for (int q = 0; q < n; q++) {
                    int r = o + i;
                    int s = p + j;
                    int t = q + k;
                    PathBlockingType pathBlockingType2 = this.getBlockingType(worldView, r, s, t);
                    if (pathBlockingType2 == PathBlockingType.DOOR_WOOD_CLOSED && bl && bl2) {
                        pathBlockingType2 = PathBlockingType.WALKABLE;
                    }

                    if (pathBlockingType2 == PathBlockingType.DOOR_OPEN && !bl2) {
                        pathBlockingType2 = PathBlockingType.BLOCKED;
                    }

                    if (pathBlockingType2 == PathBlockingType.RAIL
                        && !(worldView.getBlockState(blockPos).getBlock() instanceof AbstractRailBlock)
                        && !(worldView.getBlockState(blockPos.down()).getBlock() instanceof AbstractRailBlock)) {
                        pathBlockingType2 = PathBlockingType.FENCE;
                    }

                    if (o == 0 && p == 0 && q == 0) {
                        pathBlockingType = pathBlockingType2;
                    }

                    enumSet.add(pathBlockingType2);
                }
            }
        }

        if (enumSet.contains(PathBlockingType.FENCE)) {
            return PathBlockingType.FENCE;
        }

        PathBlockingType pathBlockingType3 = PathBlockingType.BLOCKED;

        for (PathBlockingType pathBlockingType4 : enumSet) {
            if (mobEntity.getPathfindingPenalty(pathBlockingType4) < 0.0F) {
                return pathBlockingType4;
            }

            if (mobEntity.getPathfindingPenalty(pathBlockingType4) >= mobEntity.getPathfindingPenalty(pathBlockingType3)) {
                pathBlockingType3 = pathBlockingType4;
            }
        }

        return pathBlockingType == PathBlockingType.OPEN && mobEntity.getPathfindingPenalty(pathBlockingType3) == 0.0F
            ? PathBlockingType.OPEN
            : pathBlockingType3;
    }

    private PathBlockingType getBlockingType(MobEntity mobEntity, BlockPos blockPos) {
        return this.getBlockingType(mobEntity, blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private PathBlockingType getBlockingType(MobEntity mobEntity, int i, int j, int k) {
        return this.getBlockingType(
            this.world, i, j, k, mobEntity, this.entityWidth, this.entityHeight, this.entityDepth, this.canOpenDoors(), this.canPassThroughDoors()
        );
    }

    @Override
    public PathBlockingType getBlockingType(WorldView worldView, int i, int j, int k) {
        PathBlockingType pathBlockingType = this.m_66929526(worldView, i, j, k);
        if (pathBlockingType == PathBlockingType.OPEN && j >= 1) {
            Block block = worldView.getBlockState(new BlockPos(i, j - 1, k)).getBlock();
            PathBlockingType pathBlockingType2 = this.m_66929526(worldView, i, j - 1, k);
            pathBlockingType = pathBlockingType2 != PathBlockingType.WALKABLE
                    && pathBlockingType2 != PathBlockingType.OPEN
                    && pathBlockingType2 != PathBlockingType.WATER
                    && pathBlockingType2 != PathBlockingType.LAVA
                ? PathBlockingType.WALKABLE
                : PathBlockingType.OPEN;
            if (pathBlockingType2 == PathBlockingType.DAMAGE_FIRE || block == Blocks.MAGMA) {
                pathBlockingType = PathBlockingType.DAMAGE_FIRE;
            }

            if (pathBlockingType2 == PathBlockingType.DAMAGE_CACTUS) {
                pathBlockingType = PathBlockingType.DAMAGE_CACTUS;
            }
        }

        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();
        if (pathBlockingType == PathBlockingType.WALKABLE) {
            for (int l = -1; l <= 1; l++) {
                for (int m = -1; m <= 1; m++) {
                    if (l != 0 || m != 0) {
                        Block block2 = worldView.getBlockState(pooledMutable.set(l + i, j, m + k)).getBlock();
                        if (block2 == Blocks.CACTUS) {
                            pathBlockingType = PathBlockingType.DANGER_CACTUS;
                        } else if (block2 == Blocks.FIRE) {
                            pathBlockingType = PathBlockingType.DANGER_FIRE;
                        }
                    }
                }
            }
        }

        pooledMutable.release();
        return pathBlockingType;
    }

    private PathBlockingType m_66929526(WorldView worldView, int i, int j, int k) {
        BlockPos blockPos = new BlockPos(i, j, k);
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        Material material = blockState.getMaterial();
        if (material == Material.AIR) {
            return PathBlockingType.OPEN;
        }

        if (block == Blocks.TRAPDOOR || block == Blocks.IRON_TRAPDOOR || block == Blocks.LILY_PAD) {
            return PathBlockingType.TRAPDOOR;
        }

        if (block == Blocks.FIRE) {
            return PathBlockingType.DAMAGE_FIRE;
        }

        if (block == Blocks.CACTUS) {
            return PathBlockingType.DAMAGE_CACTUS;
        }

        if (block instanceof DoorBlock && material == Material.WOOD && !blockState.get(DoorBlock.OPEN)) {
            return PathBlockingType.DOOR_WOOD_CLOSED;
        }

        if (block instanceof DoorBlock && material == Material.IRON && !blockState.get(DoorBlock.OPEN)) {
            return PathBlockingType.DOOR_IRON_CLOSED;
        }

        if (block instanceof DoorBlock && blockState.get(DoorBlock.OPEN)) {
            return PathBlockingType.DOOR_OPEN;
        }

        if (block instanceof AbstractRailBlock) {
            return PathBlockingType.RAIL;
        }

        if (!(block instanceof FenceBlock) && !(block instanceof WallBlock) && (!(block instanceof FenceGateBlock) || blockState.get(FenceGateBlock.OPEN))) {
            if (material == Material.WATER) {
                return PathBlockingType.WATER;
            } else if (material == Material.LAVA) {
                return PathBlockingType.LAVA;
            } else {
                return block.canWalkThrough(worldView, blockPos) ? PathBlockingType.OPEN : PathBlockingType.BLOCKED;
            }
        } else {
            return PathBlockingType.FENCE;
        }
    }
}

