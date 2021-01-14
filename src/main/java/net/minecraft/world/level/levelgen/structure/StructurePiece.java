package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.material.FluidState;

public abstract class StructurePiece {
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
    protected BoundingBox boundingBox;
    @Nullable
    private Direction orientation;
    private Mirror mirror;
    private Rotation rotation;
    protected int genDepth;
    private final StructurePieceType type;
    private static final Set<Block> SHAPE_CHECK_BLOCKS = ImmutableSet.<Block>builder()
        .add(Blocks.NETHER_BRICK_FENCE)
        .add(Blocks.TORCH)
        .add(Blocks.WALL_TORCH)
        .add(Blocks.OAK_FENCE)
        .add(Blocks.SPRUCE_FENCE)
        .add(Blocks.DARK_OAK_FENCE)
        .add(Blocks.ACACIA_FENCE)
        .add(Blocks.BIRCH_FENCE)
        .add(Blocks.JUNGLE_FENCE)
        .add(Blocks.LADDER)
        .add(Blocks.IRON_BARS)
        .build();

    protected StructurePiece(StructurePieceType structurePieceType, int i) {
        this.type = structurePieceType;
        this.genDepth = i;
    }

    public StructurePiece(StructurePieceType type, CompoundTag tag) {
        this(type, tag.getInt("GD"));
        if (tag.contains("BB")) {
            this.boundingBox = new BoundingBox(tag.getIntArray("BB"));
        }

        int i = tag.getInt("O");
        this.setOrientation(i == -1 ? null : Direction.from2DDataValue(i));
    }

    public final CompoundTag createTag() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", Registry.STRUCTURE_PIECE.getKey(this.getType()).toString());
        compoundTag.put("BB", this.boundingBox.createTag());
        Direction direction = this.getOrientation();
        compoundTag.putInt("O", direction == null ? -1 : direction.get2DDataValue());
        compoundTag.putInt("GD", this.genDepth);
        this.addAdditionalSaveData(compoundTag);
        return compoundTag;
    }

    protected abstract void addAdditionalSaveData(CompoundTag compoundTag);

    public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
    }

    public abstract boolean postProcess(
        WorldGenLevel level,
        StructureFeatureManager structureManager,
        ChunkGenerator chunkGenerator,
        Random random,
        BoundingBox box,
        ChunkPos chunkPos,
        BlockPos pos
    );

    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    /**
     * Returns the component type ID of this component.
     */
    public int getGenDepth() {
        return this.genDepth;
    }

    public boolean isCloseToChunk(ChunkPos chunkPos, int distance) {
        int i = chunkPos.x << 4;
        int j = chunkPos.z << 4;
        return this.boundingBox.intersects(i - distance, j - distance, i + 15 + distance, j + 15 + distance);
    }

    public static StructurePiece findCollisionPiece(List<StructurePiece> list, BoundingBox boundingBox) {
        for (StructurePiece structurePiece : list) {
            if (structurePiece.getBoundingBox() != null && structurePiece.getBoundingBox().intersects(boundingBox)) {
                return structurePiece;
            }
        }

        return null;
    }

    protected boolean edgesLiquid(BlockGetter blockGetter, BoundingBox boundingBox) {
        int i = Math.max(this.boundingBox.x0 - 1, boundingBox.x0);
        int j = Math.max(this.boundingBox.y0 - 1, boundingBox.y0);
        int k = Math.max(this.boundingBox.z0 - 1, boundingBox.z0);
        int l = Math.min(this.boundingBox.x1 + 1, boundingBox.x1);
        int m = Math.min(this.boundingBox.y1 + 1, boundingBox.y1);
        int n = Math.min(this.boundingBox.z1 + 1, boundingBox.z1);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int o = i; o <= l; o++) {
            for (int p = k; p <= n; p++) {
                if (blockGetter.getBlockState(mutableBlockPos.set(o, j, p)).getMaterial().isLiquid()) {
                    return true;
                }

                if (blockGetter.getBlockState(mutableBlockPos.set(o, m, p)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int q = i; q <= l; q++) {
            for (int r = j; r <= m; r++) {
                if (blockGetter.getBlockState(mutableBlockPos.set(q, r, k)).getMaterial().isLiquid()) {
                    return true;
                }

                if (blockGetter.getBlockState(mutableBlockPos.set(q, r, n)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int s = k; s <= n; s++) {
            for (int t = j; t <= m; t++) {
                if (blockGetter.getBlockState(mutableBlockPos.set(i, t, s)).getMaterial().isLiquid()) {
                    return true;
                }

                if (blockGetter.getBlockState(mutableBlockPos.set(l, t, s)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        return false;
    }

    protected int getWorldX(int x, int z) {
        Direction direction = this.getOrientation();
        if (direction == null) {
            return x;
        }

        switch (direction) {
            case NORTH:
            case SOUTH:
                return this.boundingBox.x0 + x;
            case WEST:
                return this.boundingBox.x1 - z;
            case EAST:
                return this.boundingBox.x0 + z;
            default:
                return x;
        }
    }

    protected int getWorldY(int y) {
        return this.getOrientation() == null ? y : y + this.boundingBox.y0;
    }

    protected int getWorldZ(int x, int z) {
        Direction direction = this.getOrientation();
        if (direction == null) {
            return z;
        }

        switch (direction) {
            case NORTH:
                return this.boundingBox.z1 - z;
            case SOUTH:
                return this.boundingBox.z0 + z;
            case WEST:
            case EAST:
                return this.boundingBox.z0 + x;
            default:
                return z;
        }
    }

    protected void placeBlock(WorldGenLevel level, BlockState blockstate, int x, int y, int z, BoundingBox boundingbox) {
        BlockPos blockPos = new BlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z));
        if (boundingbox.isInside(blockPos)) {
            if (this.mirror != Mirror.NONE) {
                blockstate = blockstate.mirror(this.mirror);
            }

            if (this.rotation != Rotation.NONE) {
                blockstate = blockstate.rotate(this.rotation);
            }

            level.setBlock(blockPos, blockstate, 2);
            FluidState fluidState = level.getFluidState(blockPos);
            if (!fluidState.isEmpty()) {
                level.getLiquidTicks().scheduleTick(blockPos, fluidState.getType(), 0);
            }

            if (SHAPE_CHECK_BLOCKS.contains(blockstate.getBlock())) {
                level.getChunk(blockPos).markPosForPostprocessing(blockPos);
            }
        }
    }

    protected BlockState getBlock(BlockGetter level, int x, int y, int z, BoundingBox boundingbox) {
        int i = this.getWorldX(x, z);
        int j = this.getWorldY(y);
        int k = this.getWorldZ(x, z);
        BlockPos blockPos = new BlockPos(i, j, k);
        return !boundingbox.isInside(blockPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(blockPos);
    }

    protected boolean isInterior(LevelReader level, int x, int y, int z, BoundingBox boundingbox) {
        int i = this.getWorldX(x, z);
        int j = this.getWorldY(y + 1);
        int k = this.getWorldZ(x, z);
        BlockPos blockPos = new BlockPos(i, j, k);
        return !boundingbox.isInside(blockPos) ? false : j < level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, i, k);
    }

    /**
     * arguments: (World worldObj, StructureBoundingBox structBB, int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
     */
    protected void generateAirBox(WorldGenLevel level, BoundingBox structurebb, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int i = minY; i <= maxY; i++) {
            for (int j = minX; j <= maxX; j++) {
                for (int k = minZ; k <= maxZ; k++) {
                    this.placeBlock(level, Blocks.AIR.defaultBlockState(), j, i, k, structurebb);
                }
            }
        }
    }

    /**
     * Fill the given area with the selected blocks
     */
    protected void generateBox(
        WorldGenLevel level,
        BoundingBox boundingbox,
        int xMin,
        int yMin,
        int zMin,
        int xMax,
        int yMax,
        int zMax,
        BlockState boundaryBlockState,
        BlockState insideBlockState,
        boolean existingOnly
    ) {
        for (int i = yMin; i <= yMax; i++) {
            for (int j = xMin; j <= xMax; j++) {
                for (int k = zMin; k <= zMax; k++) {
                    if (!existingOnly || !this.getBlock(level, j, i, k, boundingbox).isAir()) {
                        if (i != yMin && i != yMax && j != xMin && j != xMax && k != zMin && k != zMax) {
                            this.placeBlock(level, insideBlockState, j, i, k, boundingbox);
                        } else {
                            this.placeBlock(level, boundaryBlockState, j, i, k, boundingbox);
                        }
                    }
                }
            }
        }
    }

    /**
     * arguments: World worldObj, StructureBoundingBox structBB, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean alwaysreplace, Random rand, StructurePieceBlockSelector blockselector
     */
    protected void generateBox(
        WorldGenLevel level,
        BoundingBox boundingbox,
        int minX,
        int minY,
        int minZ,
        int maxX,
        int maxY,
        int maxZ,
        boolean alwaysReplace,
        Random random,
        StructurePiece.BlockSelector blockselector
    ) {
        for (int i = minY; i <= maxY; i++) {
            for (int j = minX; j <= maxX; j++) {
                for (int k = minZ; k <= maxZ; k++) {
                    if (!alwaysReplace || !this.getBlock(level, j, i, k, boundingbox).isAir()) {
                        blockselector.next(random, j, i, k, i == minY || i == maxY || j == minX || j == maxX || k == minZ || k == maxZ);
                        this.placeBlock(level, blockselector.getNext(), j, i, k, boundingbox);
                    }
                }
            }
        }
    }

    protected void generateMaybeBox(
        WorldGenLevel level,
        BoundingBox sbb,
        Random random,
        float chance,
        int x1,
        int y1,
        int z1,
        int x2,
        int y2,
        int z2,
        BlockState edgeState,
        BlockState state,
        boolean requireNonAir,
        boolean requiredSkylight
    ) {
        for (int i = y1; i <= y2; i++) {
            for (int j = x1; j <= x2; j++) {
                for (int k = z1; k <= z2; k++) {
                    if (!(random.nextFloat() > chance)
                        && (!requireNonAir || !this.getBlock(level, j, i, k, sbb).isAir())
                        && (!requiredSkylight || this.isInterior(level, j, i, k, sbb))) {
                        if (i != y1 && i != y2 && j != x1 && j != x2 && k != z1 && k != z2) {
                            this.placeBlock(level, state, j, i, k, sbb);
                        } else {
                            this.placeBlock(level, edgeState, j, i, k, sbb);
                        }
                    }
                }
            }
        }
    }

    protected void maybeGenerateBlock(WorldGenLevel level, BoundingBox boundingbox, Random random, float chance, int x, int y, int z, BlockState blockstate) {
        if (random.nextFloat() < chance) {
            this.placeBlock(level, blockstate, x, y, z, boundingbox);
        }
    }

    protected void generateUpperHalfSphere(
        WorldGenLevel level, BoundingBox boundingbox, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, BlockState blockstate, boolean excludeAir
    ) {
        float f = maxX - minX + 1;
        float g = maxY - minY + 1;
        float h = maxZ - minZ + 1;
        float i = minX + f / 2.0F;
        float j = minZ + h / 2.0F;

        for (int k = minY; k <= maxY; k++) {
            float l = (k - minY) / g;

            for (int m = minX; m <= maxX; m++) {
                float n = (m - i) / (f * 0.5F);

                for (int o = minZ; o <= maxZ; o++) {
                    float p = (o - j) / (h * 0.5F);
                    if (!excludeAir || !this.getBlock(level, m, k, o, boundingbox).isAir()) {
                        float q = n * n + l * l + p * p;
                        if (q <= 1.05F) {
                            this.placeBlock(level, blockstate, m, k, o, boundingbox);
                        }
                    }
                }
            }
        }
    }

    /**
     * Replaces air and liquid from given position downwards. Stops when hitting anything else than air or liquid
     */
    protected void fillColumnDown(WorldGenLevel level, BlockState blockstate, int x, int y, int z, BoundingBox boundingbox) {
        int i = this.getWorldX(x, z);
        int j = this.getWorldY(y);
        int k = this.getWorldZ(x, z);
        if (boundingbox.isInside(new BlockPos(i, j, k))) {
            while ((level.isEmptyBlock(new BlockPos(i, j, k)) || level.getBlockState(new BlockPos(i, j, k)).getMaterial().isLiquid()) && j > 1) {
                level.setBlock(new BlockPos(i, j, k), blockstate, 2);
                j--;
            }
        }
    }

    /**
     * Adds chest to the structure and sets its contents
     */
    protected boolean createChest(WorldGenLevel level, BoundingBox structurebb, Random random, int x, int y, int z, ResourceLocation loot) {
        BlockPos blockPos = new BlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z));
        return this.createChest(level, structurebb, random, blockPos, loot, null);
    }

    public static BlockState reorient(BlockGetter level, BlockPos pos, BlockState blockState) {
        Direction direction = null;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction2);
            BlockState blockState2 = level.getBlockState(blockPos);
            if (blockState2.is(Blocks.CHEST)) {
                return blockState;
            }

            if (blockState2.isSolidRender(level, blockPos)) {
                if (direction != null) {
                    direction = null;
                    break;
                }

                direction = direction2;
            }
        }

        if (direction != null) {
            return blockState.setValue(HorizontalDirectionalBlock.FACING, direction.getOpposite());
        }

        Direction direction3 = blockState.getValue(HorizontalDirectionalBlock.FACING);
        BlockPos blockPos2 = pos.relative(direction3);
        if (level.getBlockState(blockPos2).isSolidRender(level, blockPos2)) {
            direction3 = direction3.getOpposite();
            blockPos2 = pos.relative(direction3);
        }

        if (level.getBlockState(blockPos2).isSolidRender(level, blockPos2)) {
            direction3 = direction3.getClockWise();
            blockPos2 = pos.relative(direction3);
        }

        if (level.getBlockState(blockPos2).isSolidRender(level, blockPos2)) {
            direction3 = direction3.getOpposite();
            blockPos2 = pos.relative(direction3);
        }

        return blockState.setValue(HorizontalDirectionalBlock.FACING, direction3);
    }

    protected boolean createChest(
        ServerLevelAccessor level, BoundingBox bounds, Random random, BlockPos pos, ResourceLocation resourceLocation, @Nullable BlockState state
    ) {
        if (bounds.isInside(pos) && !level.getBlockState(pos).is(Blocks.CHEST)) {
            if (state == null) {
                state = reorient(level, pos, Blocks.CHEST.defaultBlockState());
            }

            level.setBlock(pos, state, 2);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ChestBlockEntity) {
                ((ChestBlockEntity)blockEntity).setLootTable(resourceLocation, random.nextLong());
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean createDispenser(WorldGenLevel level, BoundingBox sbb, Random random, int x, int y, int z, Direction facing, ResourceLocation lootTable) {
        BlockPos blockPos = new BlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z));
        if (sbb.isInside(blockPos) && !level.getBlockState(blockPos).is(Blocks.DISPENSER)) {
            this.placeBlock(level, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, facing), x, y, z, sbb);
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)blockEntity).setLootTable(lootTable, random.nextLong());
            }

            return true;
        } else {
            return false;
        }
    }

    public void move(int x, int y, int z) {
        this.boundingBox.move(x, y, z);
    }

    @Nullable
    public Direction getOrientation() {
        return this.orientation;
    }

    public void setOrientation(@Nullable Direction facing) {
        this.orientation = facing;
        if (facing == null) {
            this.rotation = Rotation.NONE;
            this.mirror = Mirror.NONE;
        } else {
            switch (facing) {
                case SOUTH:
                    this.mirror = Mirror.LEFT_RIGHT;
                    this.rotation = Rotation.NONE;
                    break;
                case WEST:
                    this.mirror = Mirror.LEFT_RIGHT;
                    this.rotation = Rotation.CLOCKWISE_90;
                    break;
                case EAST:
                    this.mirror = Mirror.NONE;
                    this.rotation = Rotation.CLOCKWISE_90;
                    break;
                default:
                    this.mirror = Mirror.NONE;
                    this.rotation = Rotation.NONE;
            }
        }
    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public StructurePieceType getType() {
        return this.type;
    }

    public abstract static class BlockSelector {
        protected BlockState next = Blocks.AIR.defaultBlockState();

        protected BlockSelector() {
        }

        /**
         * picks Block Ids and Metadata (Silverfish)
         */
        public abstract void next(Random random, int x, int y, int z, boolean wall);

        public BlockState getNext() {
            return this.next;
        }
    }
}

