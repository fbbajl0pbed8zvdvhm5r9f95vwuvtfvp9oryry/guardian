package net.minecraft.entity.ai.pathing;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class WalkNodeEvaluator extends NodeEvaluator {
    private boolean canPassThroughDoors;
    private boolean canOpenDoors;
    private boolean canFloat;
    private float oldWaterWeight;

    @Override
    public void prepare(WorldView worldView, MobEntity mobEntity) {
        super.prepare(worldView, mobEntity);
        this.oldWaterWeight = mobEntity.getPathfindingPenalty(PathBlockingType.WATER);
    }

    @Override
    public void done() {
        super.done();
        this.mob.setPathfindingPenalty(PathBlockingType.WATER, this.oldWaterWeight);
    }

    @Override
    public PathNode getStart() {
        int i;
        if (this.canFloat && this.mob.isInWater()) {
            i = (int)this.mob.getShape().minY;
            BlockPos.Mutable mutable = new BlockPos.Mutable(MathHelper.floor(this.mob.x), i, MathHelper.floor(this.mob.z));

            for (Block block = this.world.getBlockState(mutable).getBlock();
                block == Blocks.FLOWING_WATER || block == Blocks.WATER;
                block = this.world.getBlockState(mutable).getBlock()
            ) {
                mutable.set(MathHelper.floor(this.mob.x), ++i, MathHelper.floor(this.mob.z));
            }
        } else if (!this.mob.onGround) {
            BlockPos blockPos = new BlockPos(this.mob);

            while (
                (
                        this.world.getBlockState(blockPos).getMaterial() == Material.AIR
                            || this.world.getBlockState(blockPos).getBlock().canWalkThrough(this.world, blockPos)
                    )
                    && blockPos.getY() > 0
            ) {
                blockPos = blockPos.down();
            }

            i = blockPos.up().getY();
        } else {
            i = MathHelper.floor(this.mob.getShape().minY + 0.5);
        }

        BlockPos blockPos2 = new BlockPos(this.mob);
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, blockPos2.getX(), i, blockPos2.getZ());
        if (this.mob.getPathfindingPenalty(pathBlockingType) < 0.0F) {
            Set<BlockPos> set = new HashSet<>();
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
        return this.getNode(MathHelper.floor(d - this.mob.width / 2.0F), MathHelper.floor(e), MathHelper.floor(f - this.mob.width / 2.0F));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;
        int j = 0;
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, pathNode.x, pathNode.y + 1, pathNode.z);
        if (this.mob.getPathfindingPenalty(pathBlockingType) >= 0.0F) {
            j = 1;
        }

        BlockPos blockPos = new BlockPos(pathNode.x, pathNode.y, pathNode.z).down();
        double d = pathNode.y - (1.0 - this.world.getBlockState(blockPos).getShape(this.world, blockPos).maxY);
        PathNode pathNode3 = this.getValidNode(pathNode.x, pathNode.y, pathNode.z + 1, j, d);
        PathNode pathNode4 = this.getValidNode(pathNode.x - 1, pathNode.y, pathNode.z, j, d);
        PathNode pathNode5 = this.getValidNode(pathNode.x + 1, pathNode.y, pathNode.z, j, d);
        PathNode pathNode6 = this.getValidNode(pathNode.x, pathNode.y, pathNode.z - 1, j, d);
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

        return i;
    }

    private PathNode getValidNode(int i, int j, int k, int l, double d) {
        PathNode pathNode = null;
        BlockPos blockPos = new BlockPos(i, j, k).down();
        double e = j - (1.0 - this.world.getBlockState(blockPos).getShape(this.world, blockPos).maxY);
        if (e - d > 1.0) {
            return null;
        }

        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, i, j, k);
        float f = this.mob.getPathfindingPenalty(pathBlockingType);
        if (f >= 0.0F) {
            pathNode = this.getNode(i, j, k);
            pathNode.type = pathBlockingType;
            pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
        }

        if (pathBlockingType == PathBlockingType.WALKABLE) {
            return pathNode;
        }

        if (pathNode == null && l > 0 && pathBlockingType != PathBlockingType.FENCE && pathBlockingType != PathBlockingType.TRAPDOOR) {
            pathNode = this.getValidNode(i, j + 1, k, l - 1, d);
        }

        int m = 0;

        while (j > 0 && pathBlockingType == PathBlockingType.OPEN) {
            j--;
            if (m++ >= this.mob.getSafeFallDistance()) {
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

        return pathNode;
    }

    private PathBlockingType getBlockingType(Entity entity, BlockPos blockPos) {
        return getBlockingType(
            this.world,
            entity,
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            this.entityWidth,
            this.entityHeight,
            this.entityDepth,
            this.canOpenDoors,
            this.canPassThroughDoors
        );
    }

    private PathBlockingType getBlockingType(Entity entity, int i, int j, int k) {
        return getBlockingType(this.world, entity, i, j, k, this.entityWidth, this.entityHeight, this.entityDepth, this.canOpenDoors, this.canPassThroughDoors);
    }

    public static PathBlockingType getBlockingType(WorldView worldView, Entity entity, int i, int j, int k, int l, int m, int n, boolean bl, boolean bl2) {
        boolean bl3 = false;
        BlockPos blockPos = new BlockPos(entity);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < i + l; o++) {
            for (int p = j; p < j + m; p++) {
                for (int q = k; q < k + n; q++) {
                    mutable.set(o, p, q);
                    BlockPos blockPos2 = mutable.down();
                    BlockState blockState = worldView.getBlockState(mutable);
                    Block block = blockState.getBlock();
                    Material material = blockState.getMaterial();
                    if (material != Material.AIR) {
                        if (block != Blocks.TRAPDOOR && block != Blocks.IRON_TRAPDOOR && block != Blocks.LILY_PAD) {
                            if (block == Blocks.FLOWING_WATER || block == Blocks.WATER) {
                                return PathBlockingType.WATER;
                            }

                            if (block == Blocks.FIRE) {
                                return PathBlockingType.DAMAGE_FIRE;
                            }

                            if (block == Blocks.CACTUS) {
                                return PathBlockingType.DAMAGE_CACTUS;
                            }

                            if (!bl2 && block instanceof DoorBlock && material == Material.WOOD) {
                                return PathBlockingType.BLOCKED;
                            }
                        } else {
                            bl3 = true;
                        }

                        if (block instanceof AbstractRailBlock) {
                            if (!(worldView.getBlockState(blockPos).getBlock() instanceof AbstractRailBlock)
                                && !(worldView.getBlockState(blockPos.down()).getBlock() instanceof AbstractRailBlock)) {
                                return PathBlockingType.FENCE;
                            }
                        } else if (!block.canWalkThrough(worldView, mutable)) {
                            if (block instanceof FenceBlock || block instanceof FenceGateBlock || block instanceof WallBlock) {
                                return PathBlockingType.FENCE;
                            }

                            if (!bl || !(block instanceof DoorBlock) || material != Material.WOOD) {
                                if (block == Blocks.TRAPDOOR || block == Blocks.IRON_TRAPDOOR) {
                                    return PathBlockingType.TRAPDOOR;
                                }

                                if (material != Material.LAVA) {
                                    return PathBlockingType.BLOCKED;
                                }

                                if (!entity.isInLava()) {
                                    return PathBlockingType.LAVA;
                                }
                            }
                        }
                    }
                }
            }
        }

        for (int r = i - 1; r < i + l + 1; r++) {
            for (int s = k - 1; s < k + n + 1; s++) {
                mutable.set(r, j, s);
                Block block2 = worldView.getBlockState(mutable).getBlock();
                if (block2 == Blocks.FIRE) {
                    return PathBlockingType.DANGER_FIRE;
                }

                if (block2 == Blocks.CACTUS) {
                    return PathBlockingType.DANGER_CACTUS;
                }
            }
        }

        if (!bl3) {
            bl3 = true;

            for (int t = i; t < i + l; t++) {
                for (int u = k; u < k + n; u++) {
                    mutable.set(t, j - 1, u);
                    BlockState blockState2 = worldView.getBlockState(mutable);
                    Material material2 = blockState2.getMaterial();
                    bl3 &= !blockState2.getBlock().canWalkThrough(worldView, mutable);
                    bl3 &= material2 != Material.AIR && material2 != Material.WATER && material2 != Material.LAVA;
                }
            }
        }

        return bl3 ? PathBlockingType.WALKABLE : PathBlockingType.OPEN;
    }

    public void setCanPassThroughDoors(boolean bl) {
        this.canPassThroughDoors = bl;
    }

    public void setCanOpenDoors(boolean bl) {
        this.canOpenDoors = bl;
    }

    public void setCanFloat(boolean bl) {
        this.canFloat = bl;
    }

    public boolean canPassThroughDoors() {
        return this.canPassThroughDoors;
    }

    public boolean canFloat() {
        return this.canFloat;
    }
}

