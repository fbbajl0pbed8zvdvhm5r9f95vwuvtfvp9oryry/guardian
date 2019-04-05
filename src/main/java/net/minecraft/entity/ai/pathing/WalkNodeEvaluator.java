package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class WalkNodeEvaluator extends NodeEvaluator {
    protected float oldWaterWeight;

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

            i--;
        } else if (this.mob.onGround) {
            i = MathHelper.floor(this.mob.getShape().minY + 0.5);
        } else {
            BlockPos blockPos = new BlockPos(this.mob);

            while (
                (
                        this.world.getBlockState(blockPos).isAir()
                            || this.world.getBlockState(blockPos).canWalkThrough(this.world, blockPos, EntityNavigationType.LAND)
                    )
                    && blockPos.getY() > 0
            ) {
                blockPos = blockPos.down();
            }

            i = blockPos.up().getY();
        }

        BlockPos blockPos2 = new BlockPos(this.mob);
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, blockPos2.getX(), i, blockPos2.getZ());
        if (this.mob.getPathfindingPenalty(pathBlockingType) < 0.0F) {
            Set<BlockPos> set = Sets.newHashSet();
            set.add(new BlockPos(this.mob.getShape().minX, i, this.mob.getShape().minZ));
            set.add(new BlockPos(this.mob.getShape().minX, i, this.mob.getShape().maxZ));
            set.add(new BlockPos(this.mob.getShape().maxX, i, this.mob.getShape().minZ));
            set.add(new BlockPos(this.mob.getShape().maxX, i, this.mob.getShape().maxZ));

            for (BlockPos blockPos3 : set) {
                PathBlockingType pathBlockingType2 = this.getBlockingType(this.mob, blockPos3);
                if (this.mob.getPathfindingPenalty(pathBlockingType2) >= 0.0F) {
                    return this.getNode(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ());
                }
            }
        }

        return this.getNode(blockPos2.getX(), i, blockPos2.getZ());
    }

    @Override
    public PathNode getTarget(double d, double e, double f) {
        return this.getNode(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;
        int j = 0;
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, pathNode.x, pathNode.y + 1, pathNode.z);
        if (this.mob.getPathfindingPenalty(pathBlockingType) >= 0.0F) {
            j = MathHelper.floor(Math.max(1.0F, this.mob.stepHeight));
        }

        double d = m_32138905(this.world, new BlockPos(pathNode.x, pathNode.y, pathNode.z));
        PathNode pathNode3 = this.getValidNode(pathNode.x, pathNode.y, pathNode.z + 1, j, d, Direction.SOUTH);
        PathNode pathNode4 = this.getValidNode(pathNode.x - 1, pathNode.y, pathNode.z, j, d, Direction.WEST);
        PathNode pathNode5 = this.getValidNode(pathNode.x + 1, pathNode.y, pathNode.z, j, d, Direction.EAST);
        PathNode pathNode6 = this.getValidNode(pathNode.x, pathNode.y, pathNode.z - 1, j, d, Direction.NORTH);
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

        boolean bl = pathNode6 == null || pathNode6.type == PathBlockingType.OPEN || pathNode6.f_34525936 != 0.0F;
        boolean bl2 = pathNode3 == null || pathNode3.type == PathBlockingType.OPEN || pathNode3.f_34525936 != 0.0F;
        boolean bl3 = pathNode5 == null || pathNode5.type == PathBlockingType.OPEN || pathNode5.f_34525936 != 0.0F;
        boolean bl4 = pathNode4 == null || pathNode4.type == PathBlockingType.OPEN || pathNode4.f_34525936 != 0.0F;
        if (bl && bl4) {
            PathNode pathNode7 = this.getValidNode(pathNode.x - 1, pathNode.y, pathNode.z - 1, j, d, Direction.NORTH);
            if (pathNode7 != null && !pathNode7.visited && pathNode7.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode7;
            }
        }

        if (bl && bl3) {
            PathNode pathNode8 = this.getValidNode(pathNode.x + 1, pathNode.y, pathNode.z - 1, j, d, Direction.NORTH);
            if (pathNode8 != null && !pathNode8.visited && pathNode8.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode8;
            }
        }

        if (bl2 && bl4) {
            PathNode pathNode9 = this.getValidNode(pathNode.x - 1, pathNode.y, pathNode.z + 1, j, d, Direction.SOUTH);
            if (pathNode9 != null && !pathNode9.visited && pathNode9.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode9;
            }
        }

        if (bl2 && bl3) {
            PathNode pathNode10 = this.getValidNode(pathNode.x + 1, pathNode.y, pathNode.z + 1, j, d, Direction.SOUTH);
            if (pathNode10 != null && !pathNode10.visited && pathNode10.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode10;
            }
        }

        return i;
    }

    @Nullable
    private PathNode getValidNode(int i, int j, int k, int l, double d, Direction direction) {
        PathNode pathNode = null;
        BlockPos blockPos = new BlockPos(i, j, k);
        double e = m_32138905(this.world, blockPos);
        if (e - d > 1.125) {
            return null;
        }

        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, i, j, k);
        float f = this.mob.getPathfindingPenalty(pathBlockingType);
        double g = this.mob.m_64705399() / 2.0;
        if (f >= 0.0F) {
            pathNode = this.getNode(i, j, k);
            pathNode.type = pathBlockingType;
            pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
        }

        if (pathBlockingType == PathBlockingType.WALKABLE) {
            return pathNode;
        }

        if (pathNode == null && l > 0 && pathBlockingType != PathBlockingType.FENCE && pathBlockingType != PathBlockingType.TRAPDOOR) {
            pathNode = this.getValidNode(i, j + 1, k, l - 1, d, direction);
            if (pathNode != null && (pathNode.type == PathBlockingType.OPEN || pathNode.type == PathBlockingType.WALKABLE) && this.mob.m_64705399() < 1.0F) {
                double h = i - direction.getOffsetX() + 0.5;
                double m = k - direction.getOffsetZ() + 0.5;
                Box box = new Box(
                    h - g,
                    m_32138905(this.world, new BlockPos(h, j + 1, m)) + 0.001,
                    m - g,
                    h + g,
                    this.mob.m_94915055() + m_32138905(this.world, blockPos.up()) - 0.002,
                    m + g
                );
                if (!this.mob.world.hasNoCollisions(this.mob, box)) {
                    pathNode = null;
                }
            }
        }

        if (pathBlockingType == PathBlockingType.WATER && !this.canFloat()) {
            if (this.getBlockingType(this.mob, i, j - 1, k) != PathBlockingType.WATER) {
                return pathNode;
            }

            while (j > 0) {
                pathBlockingType = this.getBlockingType(this.mob, i, --j, k);
                if (pathBlockingType != PathBlockingType.WATER) {
                    return pathNode;
                }

                pathNode = this.getNode(i, j, k);
                pathNode.type = pathBlockingType;
                pathNode.f_34525936 = Math.max(pathNode.f_34525936, this.mob.getPathfindingPenalty(pathBlockingType));
            }
        }

        if (pathBlockingType == PathBlockingType.OPEN) {
            Box box2 = new Box(i - g + 0.5, j + 0.001, k - g + 0.5, i + g + 0.5, j + this.mob.m_94915055(), k + g + 0.5);
            if (!this.mob.world.hasNoCollisions(this.mob, box2)) {
                return null;
            }

            if (this.mob.m_64705399() >= 1.0F) {
                PathBlockingType pathBlockingType2 = this.getBlockingType(this.mob, i, j - 1, k);
                if (pathBlockingType2 == PathBlockingType.BLOCKED) {
                    pathNode = this.getNode(i, j, k);
                    pathNode.type = PathBlockingType.WALKABLE;
                    pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
                    return pathNode;
                }
            }

            int n = 0;

            while (j > 0 && pathBlockingType == PathBlockingType.OPEN) {
                j--;
                if (n++ >= this.mob.getSafeFallDistance()) {
                    return null;
                }

                pathBlockingType = this.getBlockingType(this.mob, i, j, k);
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
    }

    public static double m_32138905(BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        VoxelShape voxelShape = blockView.getBlockState(blockPos2).getCollisionShape(blockView, blockPos2);
        return blockPos2.getY() + (voxelShape.isEmpty() ? 0.0 : voxelShape.max(Direction.Axis.Y));
    }

    @Override
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2) {
        EnumSet<PathBlockingType> enumSet = EnumSet.noneOf(PathBlockingType.class);
        PathBlockingType pathBlockingType = PathBlockingType.BLOCKED;
        double d = mobEntity.m_64705399() / 2.0;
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

    public PathBlockingType m_85455948(
        BlockView blockView,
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
                    PathBlockingType pathBlockingType2 = this.getBlockingType(blockView, r, s, t);
                    pathBlockingType2 = this.getBlockingType(blockView, bl, bl2, blockPos, pathBlockingType2);
                    if (o == 0 && p == 0 && q == 0) {
                        pathBlockingType = pathBlockingType2;
                    }

                    enumSet.add(pathBlockingType2);
                }
            }
        }

        return pathBlockingType;
    }

    protected PathBlockingType getBlockingType(BlockView blockView, boolean bl, boolean bl2, BlockPos blockPos, PathBlockingType pathBlockingType) {
        if (pathBlockingType == PathBlockingType.DOOR_WOOD_CLOSED && bl && bl2) {
            pathBlockingType = PathBlockingType.WALKABLE;
        }

        if (pathBlockingType == PathBlockingType.DOOR_OPEN && !bl2) {
            pathBlockingType = PathBlockingType.BLOCKED;
        }

        if (pathBlockingType == PathBlockingType.RAIL
            && !(blockView.getBlockState(blockPos).getBlock() instanceof AbstractRailBlock)
            && !(blockView.getBlockState(blockPos.down()).getBlock() instanceof AbstractRailBlock)) {
            pathBlockingType = PathBlockingType.FENCE;
        }

        if (pathBlockingType == PathBlockingType.LEAVES) {
            pathBlockingType = PathBlockingType.BLOCKED;
        }

        return pathBlockingType;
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
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getPathBlockingType(blockView, i, j, k);
        if (pathBlockingType == PathBlockingType.OPEN && j >= 1) {
            Block block = blockView.getBlockState(new BlockPos(i, j - 1, k)).getBlock();
            PathBlockingType pathBlockingType2 = this.getPathBlockingType(blockView, i, j - 1, k);
            pathBlockingType = pathBlockingType2 != PathBlockingType.WALKABLE
                    && pathBlockingType2 != PathBlockingType.OPEN
                    && pathBlockingType2 != PathBlockingType.WATER
                    && pathBlockingType2 != PathBlockingType.LAVA
                ? PathBlockingType.WALKABLE
                : PathBlockingType.OPEN;
            if (pathBlockingType2 == PathBlockingType.DAMAGE_FIRE || block == Blocks.MAGMA || block == Blocks.CAMPFIRE) {
                pathBlockingType = PathBlockingType.DAMAGE_FIRE;
            }

            if (pathBlockingType2 == PathBlockingType.DAMAGE_CACTUS) {
                pathBlockingType = PathBlockingType.DAMAGE_CACTUS;
            }

            if (pathBlockingType2 == PathBlockingType.DAMAGE_OTHER) {
                pathBlockingType = PathBlockingType.DAMAGE_OTHER;
            }
        }

        return this.checkDangers(blockView, i, j, k, pathBlockingType);
    }

    public PathBlockingType checkDangers(BlockView blockView, int i, int j, int k, PathBlockingType pathBlockingType) {
        if (pathBlockingType == PathBlockingType.WALKABLE) {
            try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
                for (int l = -1; l <= 1; l++) {
                    for (int m = -1; m <= 1; m++) {
                        if (l != 0 || m != 0) {
                            Block block = blockView.getBlockState(pooledMutable.set(l + i, j, m + k)).getBlock();
                            if (block == Blocks.CACTUS) {
                                pathBlockingType = PathBlockingType.DANGER_CACTUS;
                            } else if (block == Blocks.FIRE) {
                                pathBlockingType = PathBlockingType.DANGER_FIRE;
                            } else if (block == Blocks.SWEET_BERRY_BUSH) {
                                pathBlockingType = PathBlockingType.DANGER_OTHER;
                            }
                        }
                    }
                }
            }
        }

        return pathBlockingType;
    }

    protected PathBlockingType getPathBlockingType(BlockView blockView, int i, int j, int k) {
        BlockPos blockPos = new BlockPos(i, j, k);
        BlockState blockState = blockView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        Material material = blockState.getMaterial();
        if (blockState.isAir()) {
            return PathBlockingType.OPEN;
        }

        if (block.is(BlockTags.TRAPDOORS) || block == Blocks.LILY_PAD) {
            return PathBlockingType.TRAPDOOR;
        }

        if (block == Blocks.FIRE) {
            return PathBlockingType.DAMAGE_FIRE;
        }

        if (block == Blocks.CACTUS) {
            return PathBlockingType.DAMAGE_CACTUS;
        }

        if (block == Blocks.SWEET_BERRY_BUSH) {
            return PathBlockingType.DAMAGE_OTHER;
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

        if (block instanceof LeavesBlock) {
            return PathBlockingType.LEAVES;
        }

        if (!block.is(BlockTags.FENCES) && !block.is(BlockTags.WALLS) && (!(block instanceof FenceGateBlock) || blockState.get(FenceGateBlock.OPEN))) {
            FluidState fluidState = blockView.getFluidState(blockPos);
            if (fluidState.is(FluidTags.WATER)) {
                return PathBlockingType.WATER;
            } else if (fluidState.is(FluidTags.LAVA)) {
                return PathBlockingType.LAVA;
            } else {
                return blockState.canWalkThrough(blockView, blockPos, EntityNavigationType.LAND) ? PathBlockingType.OPEN : PathBlockingType.BLOCKED;
            }
        } else {
            return PathBlockingType.FENCE;
        }
    }
}

