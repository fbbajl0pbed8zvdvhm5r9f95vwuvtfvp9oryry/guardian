package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WalkNodeEvaluator extends NodeEvaluator {
    public static final double SPACE_BETWEEN_WALL_POSTS = 0.5;
    private static final double DEFAULT_MOB_JUMP_HEIGHT = 1.125;
    protected float oldWaterCost;
    private final Long2ObjectMap<BlockPathTypes> pathTypesByPosCache = new Long2ObjectOpenHashMap<>();
    private final Object2BooleanMap<AABB> collisionCache = new Object2BooleanOpenHashMap<>();

    @Override
    public void prepare(PathNavigationRegion level, Mob mob) {
        super.prepare(level, mob);
        this.oldWaterCost = mob.getPathfindingMalus(BlockPathTypes.WATER);
    }

    /**
     * This method is called when all nodes have been processed and PathEntity is created.
     */
    @Override
    public void done() {
        this.mob.setPathfindingMalus(BlockPathTypes.WATER, this.oldWaterCost);
        this.pathTypesByPosCache.clear();
        this.collisionCache.clear();
        super.done();
    }

    @Override
    public Node getStart() {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = this.mob.getBlockY();
        BlockState blockState = this.level.getBlockState(mutableBlockPos.set(this.mob.getX(), i, this.mob.getZ()));
        if (!this.mob.canStandOnFluid(blockState.getFluidState())) {
            if (this.canFloat() && this.mob.isInWater()) {
                while (true) {
                    if (!blockState.is(Blocks.WATER) && blockState.getFluidState() != Fluids.WATER.getSource(false)) {
                        i--;
                        break;
                    }

                    blockState = this.level.getBlockState(mutableBlockPos.set(this.mob.getX(), ++i, this.mob.getZ()));
                }
            } else if (this.mob.isOnGround()) {
                i = Mth.floor(this.mob.getY() + 0.5);
            } else {
                BlockPos blockPos = this.mob.blockPosition();

                while (
                    (
                            this.level.getBlockState(blockPos).isAir()
                                || this.level.getBlockState(blockPos).isPathfindable(this.level, blockPos, PathComputationType.LAND)
                        )
                        && blockPos.getY() > this.mob.level.getMinBuildHeight()
                ) {
                    blockPos = blockPos.below();
                }

                i = blockPos.above().getY();
            }
        } else {
            while (this.mob.canStandOnFluid(blockState.getFluidState())) {
                blockState = this.level.getBlockState(mutableBlockPos.set(this.mob.getX(), ++i, this.mob.getZ()));
            }

            i--;
        }

        BlockPos blockPos2 = this.mob.blockPosition();
        if (!this.canStartAt(mutableBlockPos.set(blockPos2.getX(), i, blockPos2.getZ()))) {
            AABB aABB = this.mob.getBoundingBox();
            if (this.canStartAt(mutableBlockPos.set(aABB.minX, i, aABB.minZ))
                || this.canStartAt(mutableBlockPos.set(aABB.minX, i, aABB.maxZ))
                || this.canStartAt(mutableBlockPos.set(aABB.maxX, i, aABB.minZ))
                || this.canStartAt(mutableBlockPos.set(aABB.maxX, i, aABB.maxZ))) {
                return this.getStartNode(mutableBlockPos);
            }
        }

        return this.getStartNode(new BlockPos(blockPos2.getX(), i, blockPos2.getZ()));
    }

    protected Node getStartNode(BlockPos blockPos) {
        Node node = this.getNode(blockPos);
        node.type = this.getBlockPathType(this.mob, node.asBlockPos());
        node.costMalus = this.mob.getPathfindingMalus(node.type);
        return node;
    }

    protected boolean canStartAt(BlockPos blockPos) {
        BlockPathTypes blockPathTypes = this.getBlockPathType(this.mob, blockPos);
        return blockPathTypes != BlockPathTypes.OPEN && this.mob.getPathfindingMalus(blockPathTypes) >= 0.0F;
    }

    @Override
    public Target getGoal(double x, double y, double z) {
        return this.getTargetFromNode(this.getNode(Mth.floor(x), Mth.floor(y), Mth.floor(z)));
    }

    @Override
    public int getNeighbors(Node[] nodes, Node node) {
        int i = 0;
        int j = 0;
        BlockPathTypes blockPathTypes = this.getCachedBlockType(this.mob, node.x, node.y + 1, node.z);
        BlockPathTypes blockPathTypes2 = this.getCachedBlockType(this.mob, node.x, node.y, node.z);
        if (this.mob.getPathfindingMalus(blockPathTypes) >= 0.0F && blockPathTypes2 != BlockPathTypes.STICKY_HONEY) {
            j = Mth.floor(Math.max(1.0F, this.mob.maxUpStep));
        }

        double d = this.getFloorLevel(new BlockPos(node.x, node.y, node.z));
        Node node2 = this.findAcceptedNode(node.x, node.y, node.z + 1, j, d, Direction.SOUTH, blockPathTypes2);
        if (this.isNeighborValid(node2, node)) {
            nodes[i++] = node2;
        }

        Node node3 = this.findAcceptedNode(node.x - 1, node.y, node.z, j, d, Direction.WEST, blockPathTypes2);
        if (this.isNeighborValid(node3, node)) {
            nodes[i++] = node3;
        }

        Node node4 = this.findAcceptedNode(node.x + 1, node.y, node.z, j, d, Direction.EAST, blockPathTypes2);
        if (this.isNeighborValid(node4, node)) {
            nodes[i++] = node4;
        }

        Node node5 = this.findAcceptedNode(node.x, node.y, node.z - 1, j, d, Direction.NORTH, blockPathTypes2);
        if (this.isNeighborValid(node5, node)) {
            nodes[i++] = node5;
        }

        Node node6 = this.findAcceptedNode(node.x - 1, node.y, node.z - 1, j, d, Direction.NORTH, blockPathTypes2);
        if (this.isDiagonalValid(node, node3, node5, node6)) {
            nodes[i++] = node6;
        }

        Node node7 = this.findAcceptedNode(node.x + 1, node.y, node.z - 1, j, d, Direction.NORTH, blockPathTypes2);
        if (this.isDiagonalValid(node, node4, node5, node7)) {
            nodes[i++] = node7;
        }

        Node node8 = this.findAcceptedNode(node.x - 1, node.y, node.z + 1, j, d, Direction.SOUTH, blockPathTypes2);
        if (this.isDiagonalValid(node, node3, node2, node8)) {
            nodes[i++] = node8;
        }

        Node node9 = this.findAcceptedNode(node.x + 1, node.y, node.z + 1, j, d, Direction.SOUTH, blockPathTypes2);
        if (this.isDiagonalValid(node, node4, node2, node9)) {
            nodes[i++] = node9;
        }

        return i;
    }

    protected boolean isNeighborValid(@Nullable Node node, Node node2) {
        return node != null && !node.closed && (node.costMalus >= 0.0F || node2.costMalus < 0.0F);
    }

    protected boolean isDiagonalValid(Node node, @Nullable Node node2, @Nullable Node node3, @Nullable Node node4) {
        if (node4 == null || node3 == null || node2 == null) {
            return false;
        } else if (node4.closed) {
            return false;
        } else if (node3.y > node.y || node2.y > node.y) {
            return false;
        } else if (node2.type != BlockPathTypes.WALKABLE_DOOR && node3.type != BlockPathTypes.WALKABLE_DOOR && node4.type != BlockPathTypes.WALKABLE_DOOR) {
            boolean bl = node3.type == BlockPathTypes.FENCE && node2.type == BlockPathTypes.FENCE && this.mob.getBbWidth() < 0.5;
            return node4.costMalus >= 0.0F && (node3.y < node.y || node3.costMalus >= 0.0F || bl) && (node2.y < node.y || node2.costMalus >= 0.0F || bl);
        } else {
            return false;
        }
    }

    private static boolean doesBlockHavePartialCollision(BlockPathTypes blockPathTypes) {
        return blockPathTypes == BlockPathTypes.FENCE || blockPathTypes == BlockPathTypes.DOOR_WOOD_CLOSED || blockPathTypes == BlockPathTypes.DOOR_IRON_CLOSED;
    }

    private boolean canReachWithoutCollision(Node node) {
        AABB aABB = this.mob.getBoundingBox();
        Vec3 vec3 = new Vec3(
            node.x - this.mob.getX() + aABB.getXsize() / 2.0,
            node.y - this.mob.getY() + aABB.getYsize() / 2.0,
            node.z - this.mob.getZ() + aABB.getZsize() / 2.0
        );
        int i = Mth.ceil(vec3.length() / aABB.getSize());
        vec3 = vec3.scale(1.0F / i);

        for (int j = 1; j <= i; j++) {
            aABB = aABB.move(vec3);
            if (this.hasCollisions(aABB)) {
                return false;
            }
        }

        return true;
    }

    protected double getFloorLevel(BlockPos pos) {
        return (this.canFloat() || this.isAmphibious()) && this.level.getFluidState(pos).is(FluidTags.WATER)
            ? pos.getY() + 0.5
            : getFloorLevel(this.level, pos);
    }

    public static double getFloorLevel(BlockGetter level, BlockPos pos) {
        BlockPos blockPos = pos.below();
        VoxelShape voxelShape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
        return blockPos.getY() + (voxelShape.isEmpty() ? 0.0 : voxelShape.max(Direction.Axis.Y));
    }

    protected boolean isAmphibious() {
        return false;
    }

    @Nullable
    protected Node findAcceptedNode(int x, int y, int z, int i, double d, Direction direction, BlockPathTypes blockPathTypes) {
        Node node = null;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        double e = this.getFloorLevel(mutableBlockPos.set(x, y, z));
        if (e - d > this.getMobJumpHeight()) {
            return null;
        }

        BlockPathTypes blockPathTypes2 = this.getCachedBlockType(this.mob, x, y, z);
        float f = this.mob.getPathfindingMalus(blockPathTypes2);
        double g = this.mob.getBbWidth() / 2.0;
        if (f >= 0.0F) {
            node = this.getNodeAndUpdateCostToMax(x, y, z, blockPathTypes2, f);
        }

        if (doesBlockHavePartialCollision(blockPathTypes) && node != null && node.costMalus >= 0.0F && !this.canReachWithoutCollision(node)) {
            node = null;
        }

        if (blockPathTypes2 != BlockPathTypes.WALKABLE && (!this.isAmphibious() || blockPathTypes2 != BlockPathTypes.WATER)) {
            if ((node == null || node.costMalus < 0.0F)
                && i > 0
                && (blockPathTypes2 != BlockPathTypes.FENCE || this.canWalkOverFences())
                && blockPathTypes2 != BlockPathTypes.UNPASSABLE_RAIL
                && blockPathTypes2 != BlockPathTypes.TRAPDOOR
                && blockPathTypes2 != BlockPathTypes.POWDER_SNOW) {
                node = this.findAcceptedNode(x, y + 1, z, i - 1, d, direction, blockPathTypes);
                if (node != null && (node.type == BlockPathTypes.OPEN || node.type == BlockPathTypes.WALKABLE) && this.mob.getBbWidth() < 1.0F) {
                    double h = x - direction.getStepX() + 0.5;
                    double j = z - direction.getStepZ() + 0.5;
                    AABB aABB = new AABB(
                        h - g,
                        this.getFloorLevel(mutableBlockPos.set(h, y + 1, j)) + 0.001,
                        j - g,
                        h + g,
                        this.mob.getBbHeight() + this.getFloorLevel(mutableBlockPos.set((double)node.x, (double)node.y, (double)node.z)) - 0.002,
                        j + g
                    );
                    if (this.hasCollisions(aABB)) {
                        node = null;
                    }
                }
            }

            if (!this.isAmphibious() && blockPathTypes2 == BlockPathTypes.WATER && !this.canFloat()) {
                if (this.getCachedBlockType(this.mob, x, y - 1, z) != BlockPathTypes.WATER) {
                    return node;
                }

                while (y > this.mob.level.getMinBuildHeight()) {
                    blockPathTypes2 = this.getCachedBlockType(this.mob, x, --y, z);
                    if (blockPathTypes2 != BlockPathTypes.WATER) {
                        return node;
                    }

                    node = this.getNodeAndUpdateCostToMax(x, y, z, blockPathTypes2, this.mob.getPathfindingMalus(blockPathTypes2));
                }
            }

            if (blockPathTypes2 == BlockPathTypes.OPEN) {
                int k = 0;
                int l = y;

                while (blockPathTypes2 == BlockPathTypes.OPEN) {
                    if (--y < this.mob.level.getMinBuildHeight()) {
                        return this.getBlockedNode(x, l, z);
                    }

                    if (k++ >= this.mob.getMaxFallDistance()) {
                        return this.getBlockedNode(x, y, z);
                    }

                    blockPathTypes2 = this.getCachedBlockType(this.mob, x, y, z);
                    f = this.mob.getPathfindingMalus(blockPathTypes2);
                    if (blockPathTypes2 != BlockPathTypes.OPEN && f >= 0.0F) {
                        node = this.getNodeAndUpdateCostToMax(x, y, z, blockPathTypes2, f);
                        break;
                    }

                    if (f < 0.0F) {
                        return this.getBlockedNode(x, y, z);
                    }
                }
            }

            if (doesBlockHavePartialCollision(blockPathTypes2) && node == null) {
                node = this.getNode(x, y, z);
                node.closed = true;
                node.type = blockPathTypes2;
                node.costMalus = blockPathTypes2.getMalus();
            }

            return node;
        } else {
            return node;
        }
    }

    private double getMobJumpHeight() {
        return Math.max(1.125, this.mob.maxUpStep);
    }

    private Node getNodeAndUpdateCostToMax(int i, int j, int k, BlockPathTypes blockPathTypes, float f) {
        Node node = this.getNode(i, j, k);
        node.type = blockPathTypes;
        node.costMalus = Math.max(node.costMalus, f);
        return node;
    }

    private Node getBlockedNode(int i, int j, int k) {
        Node node = this.getNode(i, j, k);
        node.type = BlockPathTypes.BLOCKED;
        node.costMalus = -1.0F;
        return node;
    }

    private boolean hasCollisions(AABB aABB) {
        return this.collisionCache.computeIfAbsent(aABB, object -> !this.level.noCollision(this.mob, aABB));
    }

    /**
     * Returns the significant (e.g. {@code LAVA} if the entity were half in lava) node type at the location taking the surroundings and the entity size in account
     */
    @Override
    public BlockPathTypes getBlockPathType(
        BlockGetter blockaccess, int x, int y, int z, Mob entityliving, int xSize, int ySize, int zSize, boolean canBreakDoors, boolean canEnterDoors
    ) {
        EnumSet<BlockPathTypes> enumSet = EnumSet.noneOf(BlockPathTypes.class);
        BlockPathTypes blockPathTypes = BlockPathTypes.BLOCKED;
        BlockPos blockPos = entityliving.blockPosition();
        blockPathTypes = this.getBlockPathTypes(blockaccess, x, y, z, xSize, ySize, zSize, canBreakDoors, canEnterDoors, enumSet, blockPathTypes, blockPos);
        if (enumSet.contains(BlockPathTypes.FENCE)) {
            return BlockPathTypes.FENCE;
        }

        if (enumSet.contains(BlockPathTypes.UNPASSABLE_RAIL)) {
            return BlockPathTypes.UNPASSABLE_RAIL;
        }

        BlockPathTypes blockPathTypes2 = BlockPathTypes.BLOCKED;

        for (BlockPathTypes blockPathTypes3 : enumSet) {
            if (entityliving.getPathfindingMalus(blockPathTypes3) < 0.0F) {
                return blockPathTypes3;
            }

            if (entityliving.getPathfindingMalus(blockPathTypes3) >= entityliving.getPathfindingMalus(blockPathTypes2)) {
                blockPathTypes2 = blockPathTypes3;
            }
        }

        return blockPathTypes == BlockPathTypes.OPEN && entityliving.getPathfindingMalus(blockPathTypes2) == 0.0F && xSize <= 1
            ? BlockPathTypes.OPEN
            : blockPathTypes2;
    }

    /**
     * Populates the nodeTypeEnum with all the surrounding node types and returns the center one
     */
    public BlockPathTypes getBlockPathTypes(
        BlockGetter level,
        int x,
        int y,
        int z,
        int xSize,
        int ySize,
        int zSize,
        boolean canOpenDoors,
        boolean canEnterDoors,
        EnumSet<BlockPathTypes> nodeTypeEnum,
        BlockPathTypes nodeType,
        BlockPos pos
    ) {
        for (int i = 0; i < xSize; i++) {
            for (int j = 0; j < ySize; j++) {
                for (int k = 0; k < zSize; k++) {
                    int l = i + x;
                    int m = j + y;
                    int n = k + z;
                    BlockPathTypes blockPathTypes = this.getBlockPathType(level, l, m, n);
                    blockPathTypes = this.evaluateBlockPathType(level, canOpenDoors, canEnterDoors, pos, blockPathTypes);
                    if (i == 0 && j == 0 && k == 0) {
                        nodeType = blockPathTypes;
                    }

                    nodeTypeEnum.add(blockPathTypes);
                }
            }
        }

        return nodeType;
    }

    /**
     * Returns the exact path node type according to abilities and settings of the entity
     */
    protected BlockPathTypes evaluateBlockPathType(BlockGetter level, boolean canOpenDoors, boolean canEnterDoors, BlockPos pos, BlockPathTypes nodeType) {
        if (nodeType == BlockPathTypes.DOOR_WOOD_CLOSED && canOpenDoors && canEnterDoors) {
            nodeType = BlockPathTypes.WALKABLE_DOOR;
        }

        if (nodeType == BlockPathTypes.DOOR_OPEN && !canEnterDoors) {
            nodeType = BlockPathTypes.BLOCKED;
        }

        if (nodeType == BlockPathTypes.RAIL
            && !(level.getBlockState(pos).getBlock() instanceof BaseRailBlock)
            && !(level.getBlockState(pos.below()).getBlock() instanceof BaseRailBlock)) {
            nodeType = BlockPathTypes.UNPASSABLE_RAIL;
        }

        if (nodeType == BlockPathTypes.LEAVES) {
            nodeType = BlockPathTypes.BLOCKED;
        }

        return nodeType;
    }

    /**
     * Returns a significant cached path node type for specified position or calculates it
     */
    protected BlockPathTypes getBlockPathType(Mob entityliving, BlockPos pos) {
        return this.getCachedBlockType(entityliving, pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Returns a cached path node type for specified position or calculates it
     */
    protected BlockPathTypes getCachedBlockType(Mob entity, int x, int y, int z) {
        return this.pathTypesByPosCache
            .computeIfAbsent(
                BlockPos.asLong(x, y, z),
                l -> this.getBlockPathType(
                    this.level, x, y, z, entity, this.entityWidth, this.entityHeight, this.entityDepth, this.canOpenDoors(), this.canPassDoors()
                )
            );
    }

    /**
     * Returns the node type at the specified postion taking the block below into account
     */
    @Override
    public BlockPathTypes getBlockPathType(BlockGetter level, int x, int y, int z) {
        return getBlockPathTypeStatic(level, new BlockPos.MutableBlockPos(x, y, z));
    }

    /**
     * Returns the node type at the specified postion taking the block below into account
     */
    public static BlockPathTypes getBlockPathTypeStatic(BlockGetter level, BlockPos.MutableBlockPos pos) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        BlockPathTypes blockPathTypes = getBlockPathTypeRaw(level, pos);
        if (blockPathTypes == BlockPathTypes.OPEN && j >= level.getMinBuildHeight() + 1) {
            BlockPathTypes blockPathTypes2 = getBlockPathTypeRaw(level, pos.set(i, j - 1, k));
            blockPathTypes = blockPathTypes2 != BlockPathTypes.WALKABLE
                    && blockPathTypes2 != BlockPathTypes.OPEN
                    && blockPathTypes2 != BlockPathTypes.WATER
                    && blockPathTypes2 != BlockPathTypes.LAVA
                ? BlockPathTypes.WALKABLE
                : BlockPathTypes.OPEN;
            if (blockPathTypes2 == BlockPathTypes.DAMAGE_FIRE) {
                blockPathTypes = BlockPathTypes.DAMAGE_FIRE;
            }

            if (blockPathTypes2 == BlockPathTypes.DAMAGE_CACTUS) {
                blockPathTypes = BlockPathTypes.DAMAGE_CACTUS;
            }

            if (blockPathTypes2 == BlockPathTypes.DAMAGE_OTHER) {
                blockPathTypes = BlockPathTypes.DAMAGE_OTHER;
            }

            if (blockPathTypes2 == BlockPathTypes.STICKY_HONEY) {
                blockPathTypes = BlockPathTypes.STICKY_HONEY;
            }

            if (blockPathTypes2 == BlockPathTypes.POWDER_SNOW) {
                blockPathTypes = BlockPathTypes.DANGER_POWDER_SNOW;
            }
        }

        if (blockPathTypes == BlockPathTypes.WALKABLE) {
            blockPathTypes = checkNeighbourBlocks(level, pos.set(i, j, k), blockPathTypes);
        }

        return blockPathTypes;
    }

    /**
     * Returns possible dangers in a 3x3 cube, otherwise nodeType
     */
    public static BlockPathTypes checkNeighbourBlocks(BlockGetter level, BlockPos.MutableBlockPos centerPos, BlockPathTypes nodeType) {
        int i = centerPos.getX();
        int j = centerPos.getY();
        int k = centerPos.getZ();

        for (int l = -1; l <= 1; l++) {
            for (int m = -1; m <= 1; m++) {
                for (int n = -1; n <= 1; n++) {
                    if (l != 0 || n != 0) {
                        centerPos.set(i + l, j + m, k + n);
                        BlockState blockState = level.getBlockState(centerPos);
                        if (blockState.is(Blocks.CACTUS)) {
                            return BlockPathTypes.DANGER_CACTUS;
                        }

                        if (blockState.is(Blocks.SWEET_BERRY_BUSH)) {
                            return BlockPathTypes.DANGER_OTHER;
                        }

                        if (isBurningBlock(blockState)) {
                            return BlockPathTypes.DANGER_FIRE;
                        }

                        if (level.getFluidState(centerPos).is(FluidTags.WATER)) {
                            return BlockPathTypes.WATER_BORDER;
                        }
                    }
                }
            }
        }

        return nodeType;
    }

    protected static BlockPathTypes getBlockPathTypeRaw(BlockGetter level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();
        Material material = blockState.getMaterial();
        if (blockState.isAir()) {
            return BlockPathTypes.OPEN;
        }

        if (blockState.is(BlockTags.TRAPDOORS) || blockState.is(Blocks.LILY_PAD) || blockState.is(Blocks.BIG_DRIPLEAF)) {
            return BlockPathTypes.TRAPDOOR;
        }

        if (blockState.is(Blocks.POWDER_SNOW)) {
            return BlockPathTypes.POWDER_SNOW;
        }

        if (blockState.is(Blocks.CACTUS)) {
            return BlockPathTypes.DAMAGE_CACTUS;
        }

        if (blockState.is(Blocks.SWEET_BERRY_BUSH)) {
            return BlockPathTypes.DAMAGE_OTHER;
        }

        if (blockState.is(Blocks.HONEY_BLOCK)) {
            return BlockPathTypes.STICKY_HONEY;
        }

        if (blockState.is(Blocks.COCOA)) {
            return BlockPathTypes.COCOA;
        }

        FluidState fluidState = level.getFluidState(pos);
        if (fluidState.is(FluidTags.LAVA)) {
            return BlockPathTypes.LAVA;
        }

        if (isBurningBlock(blockState)) {
            return BlockPathTypes.DAMAGE_FIRE;
        }

        if (DoorBlock.isWoodenDoor(blockState) && !blockState.getValue(DoorBlock.OPEN)) {
            return BlockPathTypes.DOOR_WOOD_CLOSED;
        }

        if (block instanceof DoorBlock && material == Material.METAL && !blockState.getValue(DoorBlock.OPEN)) {
            return BlockPathTypes.DOOR_IRON_CLOSED;
        }

        if (block instanceof DoorBlock && blockState.getValue(DoorBlock.OPEN)) {
            return BlockPathTypes.DOOR_OPEN;
        }

        if (block instanceof BaseRailBlock) {
            return BlockPathTypes.RAIL;
        }

        if (block instanceof LeavesBlock) {
            return BlockPathTypes.LEAVES;
        }

        if (!blockState.is(BlockTags.FENCES)
            && !blockState.is(BlockTags.WALLS)
            && (!(block instanceof FenceGateBlock) || blockState.getValue(FenceGateBlock.OPEN))) {
            if (!blockState.isPathfindable(level, pos, PathComputationType.LAND)) {
                return BlockPathTypes.BLOCKED;
            } else {
                return fluidState.is(FluidTags.WATER) ? BlockPathTypes.WATER : BlockPathTypes.OPEN;
            }
        } else {
            return BlockPathTypes.FENCE;
        }
    }

    /**
     * Checks whether the specified block state can cause burn damage
     */
    public static boolean isBurningBlock(BlockState state) {
        return state.is(BlockTags.FIRE)
            || state.is(Blocks.LAVA)
            || state.is(Blocks.MAGMA_BLOCK)
            || CampfireBlock.isLitCampfire(state)
            || state.is(Blocks.LAVA_CAULDRON);
    }
}

