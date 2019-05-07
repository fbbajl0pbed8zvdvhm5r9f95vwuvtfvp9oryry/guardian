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
import net.minecraft.world.WorldView;

public class WalkNodeEvaluator extends NodeEvaluator {
    protected float oldWaterWeight;

    @Override
    public void prepare(WorldView worldView, MobEntity mobEntity) {
        super.prepare(worldView, mobEntity);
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
            i = MathHelper.floor(this.mob.getShape().minY);
            BlockPos.Mutable mutable = new BlockPos.Mutable(this.mob.x, i, this.mob.z);

            for (Block block = this.world.getBlockState(mutable).getBlock(); block == Blocks.WATER; block = this.world.getBlockState(mutable).getBlock()) {
                mutable.set(this.mob.x, ++i, this.mob.z);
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
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode) {
        int i = 0;
        int j = 0;
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, pathNode.x, pathNode.y + 1, pathNode.z);
        if (this.mob.getPathfindingPenalty(pathBlockingType) >= 0.0F) {
            j = MathHelper.floor(Math.max(1.0F, this.mob.stepHeight));
        }

        double d = m_32138905(this.world, new BlockPos(pathNode.x, pathNode.y, pathNode.z));
        PathNode pathNode2 = this.m_20688829(pathNode.x, pathNode.y, pathNode.z + 1, j, d, Direction.SOUTH);
        if (pathNode2 != null && !pathNode2.visited) {
            pathNodes[i++] = pathNode2;
        }

        PathNode pathNode3 = this.m_20688829(pathNode.x - 1, pathNode.y, pathNode.z, j, d, Direction.WEST);
        if (pathNode3 != null && !pathNode3.visited) {
            pathNodes[i++] = pathNode3;
        }

        PathNode pathNode4 = this.m_20688829(pathNode.x + 1, pathNode.y, pathNode.z, j, d, Direction.EAST);
        if (pathNode4 != null && !pathNode4.visited) {
            pathNodes[i++] = pathNode4;
        }

        PathNode pathNode5 = this.m_20688829(pathNode.x, pathNode.y, pathNode.z - 1, j, d, Direction.NORTH);
        if (pathNode5 != null && !pathNode5.visited) {
            pathNodes[i++] = pathNode5;
        }

        PathNode pathNode6 = this.m_20688829(pathNode.x - 1, pathNode.y, pathNode.z - 1, j, d, Direction.NORTH);
        if (this.m_84906239(pathNode, pathNode3, pathNode5, pathNode6)) {
            pathNodes[i++] = pathNode6;
        }

        PathNode pathNode7 = this.m_20688829(pathNode.x + 1, pathNode.y, pathNode.z - 1, j, d, Direction.NORTH);
        if (this.m_84906239(pathNode, pathNode4, pathNode5, pathNode7)) {
            pathNodes[i++] = pathNode7;
        }

        PathNode pathNode8 = this.m_20688829(pathNode.x - 1, pathNode.y, pathNode.z + 1, j, d, Direction.SOUTH);
        if (this.m_84906239(pathNode, pathNode3, pathNode2, pathNode8)) {
            pathNodes[i++] = pathNode8;
        }

        PathNode pathNode9 = this.m_20688829(pathNode.x + 1, pathNode.y, pathNode.z + 1, j, d, Direction.SOUTH);
        if (this.m_84906239(pathNode, pathNode4, pathNode2, pathNode9)) {
            pathNodes[i++] = pathNode9;
        }

        return i;
    }

    private boolean m_84906239(PathNode pathNode, @Nullable PathNode pathNode2, @Nullable PathNode pathNode3, @Nullable PathNode pathNode4) {
        return pathNode4 != null && !pathNode4.visited && pathNode3 != null && pathNode3.y <= pathNode.y && pathNode2 != null && pathNode2.y <= pathNode.y;
    }

    @Nullable
    private PathNode m_20688829(int i, int j, int k, int l, double d, Direction direction) {
        PathNode pathNode = this.getValidNode(i, j, k, l, d, direction);
        return this.m_83143875(i, j, k, direction, pathNode) ? pathNode : null;
    }

    private boolean m_83143875(int i, int j, int k, Direction direction, @Nullable PathNode pathNode) {
        if (pathNode == null) {
            return false;
        }

        int l = i + direction.getOpposite().getOffsetX();
        int m = k + direction.getOpposite().getOffsetZ();
        double d = m_32138905(this.world, new BlockPos(l, j + direction.getOpposite().getOffsetY(), m)) + 2.0E-7;
        double e = m_32138905(this.world, new BlockPos(pathNode.x, pathNode.y, pathNode.z)) + 2.0E-7;
        double f = Math.max(d, e);
        double g = f + this.mob.m_94915055();
        double h = m_73631524(this.world, new BlockPos(pathNode.x, g, pathNode.z));
        double n = m_73631524(this.world, new BlockPos(l, g, m));
        double o = Math.min(h, n);
        if (g > o - 1.0E-7) {
            return false;
        }

        for (int p = MathHelper.ceil(f); p < MathHelper.floor(g); p++) {
            BlockPos blockPos = new BlockPos(l, p, m);
            BlockPos blockPos2 = new BlockPos(pathNode.x, p, pathNode.z);
            if (!this.world.getBlockState(blockPos).getCollisionShape(this.world, blockPos).isEmpty()
                || !this.world.getBlockState(blockPos2).getCollisionShape(this.world, blockPos2).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public static double m_32138905(BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        double d = blockView.getBlockState(blockPos).getCollisionShape(blockView, blockPos).max(Direction.Axis.Y) + blockPos.getY();
        double e = Math.max(
            blockView.getBlockState(blockPos2).getCollisionShape(blockView, blockPos2).max(Direction.Axis.Y) + blockPos2.getY(), blockPos2.getY()
        );
        return MathHelper.clamp(Math.max(d, e), e, blockPos.getY() + 1);
    }

    public static double m_73631524(BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        double d = blockView.getBlockState(blockPos).getCollisionShape(blockView, blockPos).min(Direction.Axis.Y) + blockPos.getY();
        double e = blockView.getBlockState(blockPos2).getCollisionShape(blockView, blockPos2).min(Direction.Axis.Y) + blockPos2.getY();
        return MathHelper.clamp(Math.min(d, e), blockPos.getY(), blockPos.getY() + 1);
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
            pathNode = this.m_20688829(i, j + 1, k, l - 1, d, direction);
            if (pathNode != null && (pathNode.type == PathBlockingType.OPEN || pathNode.type == PathBlockingType.WALKABLE) && this.mob.m_64705399() < 1.0F) {
                double h = this.mob.m_94915055() + m_32138905(this.world, new BlockPos(pathNode.x, pathNode.y, pathNode.z));
                double m = m_73631524(this.world, new BlockPos(i, h, k));
                if (h > m - 1.0E-7) {
                    pathNode = null;
                } else {
                    for (int n = MathHelper.ceil(d); n < MathHelper.floor(h); n++) {
                        BlockPos blockPos2 = new BlockPos(i + direction.getOpposite().getOffsetX(), n, k + direction.getOpposite().getOffsetZ());
                        if (!this.world.getBlockState(blockPos2).getCollisionShape(this.world, blockPos2).isEmpty()) {
                            pathNode = null;
                            break;
                        }
                    }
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
            Box box = new Box(i - g + 0.5, j + 0.001, k - g + 0.5, i + g + 0.5, j + this.mob.m_94915055(), k + g + 0.5);
            if (!this.world.hasNoCollisions(this.mob, box)) {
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

            int o = 0;

            while (j > 0 && pathBlockingType == PathBlockingType.OPEN) {
                PathNode pathNode2 = this.getNode(i, --j, k);
                if (o++ >= this.mob.getSafeFallDistance()) {
                    pathNode2.type = PathBlockingType.BLOCKED;
                    pathNode2.f_34525936 = -1.0F;
                    return pathNode2;
                }

                pathBlockingType = this.getBlockingType(this.mob, i, j, k);
                f = this.mob.getPathfindingPenalty(pathBlockingType);
                if (pathBlockingType != PathBlockingType.OPEN && f >= 0.0F) {
                    pathNode = pathNode2;
                    pathNode.type = pathBlockingType;
                    pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
                    break;
                }

                if (f < 0.0F) {
                    pathNode2.type = PathBlockingType.BLOCKED;
                    pathNode2.f_34525936 = -1.0F;
                    return pathNode2;
                }
            }
        }

        return pathNode;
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

