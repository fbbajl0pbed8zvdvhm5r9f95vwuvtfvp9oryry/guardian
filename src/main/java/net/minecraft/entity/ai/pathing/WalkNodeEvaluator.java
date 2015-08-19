package net.minecraft.entity.ai.pathing;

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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class WalkNodeEvaluator extends NodeEvaluator {
    private boolean canPassThroughDoors;
    private boolean canOpenDoors;
    private boolean canSwim;
    private boolean canFloat;
    private boolean savedCanSwim;

    @Override
    public void prepare(WorldView worldView, Entity entity) {
        super.prepare(worldView, entity);
        this.savedCanSwim = this.canSwim;
    }

    @Override
    public void done() {
        super.done();
        this.canSwim = this.savedCanSwim;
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

            this.canSwim = false;
        } else {
            i = MathHelper.floor(this.mob.getShape().minY + 0.5);
        }

        return this.getNode(MathHelper.floor(this.mob.getShape().minX), i, MathHelper.floor(this.mob.getShape().minZ));
    }

    @Override
    public PathNode getTarget(double d, double e, double f) {
        return this.getNode(MathHelper.floor(d - this.mob.width / 2.0F), MathHelper.floor(e), MathHelper.floor(f - this.mob.width / 2.0F));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;
        int j = 0;
        if (this.getBlockingType(this.mob, pathNode.x, pathNode.y + 1, pathNode.z) == PathBlockingType.OPEN) {
            j = 1;
        }

        PathNode pathNode3 = this.getValidNode(pathNode.x, pathNode.y, pathNode.z + 1, j);
        PathNode pathNode4 = this.getValidNode(pathNode.x - 1, pathNode.y, pathNode.z, j);
        PathNode pathNode5 = this.getValidNode(pathNode.x + 1, pathNode.y, pathNode.z, j);
        PathNode pathNode6 = this.getValidNode(pathNode.x, pathNode.y, pathNode.z - 1, j);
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

    private PathNode getValidNode(int i, int j, int k, int l) {
        PathNode pathNode = null;
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob, i, j, k);
        if (pathBlockingType == PathBlockingType.WALKABLE) {
            return this.getNode(i, j, k);
        }

        if (pathBlockingType == PathBlockingType.OPEN) {
            pathNode = this.getNode(i, j, k);
        }

        if (pathNode == null
            && l > 0
            && pathBlockingType != PathBlockingType.FENCE
            && pathBlockingType != PathBlockingType.TRAPDOOR
            && this.getBlockingType(this.mob, i, j + l, k) == PathBlockingType.OPEN) {
            pathNode = this.getNode(i, j + l, k);
            j += l;
        }

        if (pathNode != null) {
            int m = 0;
            PathBlockingType pathBlockingType2 = PathBlockingType.BLOCKED;

            while (j > 0) {
                pathBlockingType2 = this.getBlockingType(this.mob, i, j - 1, k);
                if (this.canSwim && pathBlockingType2 == PathBlockingType.WATER) {
                    return null;
                }

                if (pathBlockingType2 != PathBlockingType.OPEN) {
                    break;
                }

                if (m++ >= this.mob.getSafeFallDistance()) {
                    return null;
                }

                if (--j <= 0) {
                    return null;
                }

                pathNode = this.getNode(i, j, k);
            }

            if (pathBlockingType2 == PathBlockingType.LAVA) {
                return null;
            }
        }

        return pathNode;
    }

    private PathBlockingType getBlockingType(Entity entity, int i, int j, int k) {
        return getBlockingType(
            this.world, entity, i, j, k, this.entityWidth, this.entityHeight, this.entityDepth, this.canSwim, this.canOpenDoors, this.canPassThroughDoors
        );
    }

    public static PathBlockingType getBlockingType(
        WorldView worldView, Entity entity, int i, int j, int k, int l, int m, int n, boolean bl, boolean bl2, boolean bl3
    ) {
        boolean bl4 = false;
        BlockPos blockPos = new BlockPos(entity);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < i + l; o++) {
            for (int p = j; p < j + m; p++) {
                for (int q = k; q < k + n; q++) {
                    mutable.set(o, p, q);
                    BlockState blockState = worldView.getBlockState(mutable);
                    Block block = blockState.getBlock();
                    if (block.getMaterial() != Material.AIR) {
                        if (block == Blocks.TRAPDOOR || block == Blocks.IRON_TRAPDOOR) {
                            bl4 = true;
                        } else if (block != Blocks.FLOWING_WATER && block != Blocks.WATER) {
                            if (!bl3 && block instanceof DoorBlock && block.getMaterial() == Material.WOOD) {
                                return PathBlockingType.BLOCKED;
                            }
                        } else {
                            if (bl) {
                                return PathBlockingType.WATER;
                            }

                            bl4 = true;
                        }

                        if (block instanceof AbstractRailBlock) {
                            if (!(worldView.getBlockState(blockPos).getBlock() instanceof AbstractRailBlock)
                                && !(worldView.getBlockState(blockPos.down()).getBlock() instanceof AbstractRailBlock)) {
                                return PathBlockingType.FENCE;
                            }
                        } else if (!block.canWalkThrough(worldView, mutable) && (!bl2 || !(block instanceof DoorBlock) || block.getMaterial() != Material.WOOD)
                            )
                         {
                            if (block instanceof FenceBlock || block instanceof FenceGateBlock || block instanceof WallBlock) {
                                return PathBlockingType.FENCE;
                            }

                            if (block == Blocks.TRAPDOOR || block == Blocks.IRON_TRAPDOOR) {
                                return PathBlockingType.TRAPDOOR;
                            }

                            Material material = block.getMaterial();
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

        return bl4 ? PathBlockingType.WALKABLE : PathBlockingType.OPEN;
    }

    public void setCanPassThroughDoors(boolean bl) {
        this.canPassThroughDoors = bl;
    }

    public void setCanOpenDoors(boolean bl) {
        this.canOpenDoors = bl;
    }

    public void setCanSwim(boolean bl) {
        this.canSwim = bl;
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

    public boolean canSwim() {
        return this.canSwim;
    }
}

