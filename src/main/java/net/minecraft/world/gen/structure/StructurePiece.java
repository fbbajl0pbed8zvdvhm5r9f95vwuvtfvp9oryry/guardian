package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16447690;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.HeightMap;

public abstract class StructurePiece {
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultState();
    protected StructureBox bounds;
    @Nullable
    private Direction facing;
    private BlockMirror mirror;
    private BlockRotation rotation;
    protected int generationDepth;
    private final C_16447690 f_33663776;
    private static final Set<Block> BLOCKS_FOR_POST_PROCESSING = ImmutableSet.<Block>builder()
        .add(Blocks.NETHER_BRICK_FENCE)
        .add(Blocks.TORCH)
        .add(Blocks.WALL_TORCH)
        .add(Blocks.FENCE)
        .add(Blocks.SPRUCE_FENCE)
        .add(Blocks.DARK_OAK_FENCE)
        .add(Blocks.ACACIA_FENCE)
        .add(Blocks.BIRCH_FENCE)
        .add(Blocks.JUNGLE_FENCE)
        .add(Blocks.LADDER)
        .add(Blocks.IRON_BARS)
        .build();

    protected StructurePiece(C_16447690 c_16447690, int i) {
        this.f_33663776 = c_16447690;
        this.generationDepth = i;
    }

    public StructurePiece(C_16447690 c_16447690, NbtCompound nbtCompound) {
        this(c_16447690, nbtCompound.getInt("GD"));
        if (nbtCompound.contains("BB")) {
            this.bounds = new StructureBox(nbtCompound.getIntArray("BB"));
        }

        int i = nbtCompound.getInt("O");
        this.setFacing(i == -1 ? null : Direction.byIdHorizontal(i));
    }

    public final NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("id", Registry.STRUCTURE_PIECE.getKey(this.m_86589445()).toString());
        nbtCompound.put("BB", this.bounds.toNbt());
        Direction direction = this.getFacing();
        nbtCompound.putInt("O", direction == null ? -1 : direction.getIdHorizontal());
        nbtCompound.putInt("GD", this.generationDepth);
        this.writeNbt(nbtCompound);
        return nbtCompound;
    }

    protected abstract void writeNbt(NbtCompound nbtCompound);

    public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
    }

    public abstract boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos);

    public StructureBox getBounds() {
        return this.bounds;
    }

    public int getGenerationDepth() {
        return this.generationDepth;
    }

    public boolean m_05144376(ChunkPos chunkPos, int i) {
        int j = chunkPos.x << 4;
        int k = chunkPos.z << 4;
        return this.bounds.intersects(j - i, k - i, j + 15 + i, k + 15 + i);
    }

    public static StructurePiece getIntersectingPiece(List<StructurePiece> list, StructureBox structureBox) {
        for (StructurePiece structurePiece : list) {
            if (structurePiece.getBounds() != null && structurePiece.getBounds().intersects(structureBox)) {
                return structurePiece;
            }
        }

        return null;
    }

    protected boolean bordersOnLiquids(BlockView blockView, StructureBox structureBox) {
        int i = Math.max(this.bounds.minX - 1, structureBox.minX);
        int j = Math.max(this.bounds.minY - 1, structureBox.minY);
        int k = Math.max(this.bounds.minZ - 1, structureBox.minZ);
        int l = Math.min(this.bounds.maxX + 1, structureBox.maxX);
        int m = Math.min(this.bounds.maxY + 1, structureBox.maxY);
        int n = Math.min(this.bounds.maxZ + 1, structureBox.maxZ);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o <= l; o++) {
            for (int p = k; p <= n; p++) {
                if (blockView.getBlockState(mutable.set(o, j, p)).getMaterial().isLiquid()) {
                    return true;
                }

                if (blockView.getBlockState(mutable.set(o, m, p)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int q = i; q <= l; q++) {
            for (int r = j; r <= m; r++) {
                if (blockView.getBlockState(mutable.set(q, r, k)).getMaterial().isLiquid()) {
                    return true;
                }

                if (blockView.getBlockState(mutable.set(q, r, n)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int s = k; s <= n; s++) {
            for (int t = j; t <= m; t++) {
                if (blockView.getBlockState(mutable.set(i, t, s)).getMaterial().isLiquid()) {
                    return true;
                }

                if (blockView.getBlockState(mutable.set(l, t, s)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        return false;
    }

    protected int transformX(int i, int j) {
        Direction direction = this.getFacing();
        if (direction == null) {
            return i;
        }

        switch (direction) {
            case NORTH:
            case SOUTH:
                return this.bounds.minX + i;
            case WEST:
                return this.bounds.maxX - j;
            case EAST:
                return this.bounds.minX + j;
            default:
                return i;
        }
    }

    protected int transformY(int i) {
        return this.getFacing() == null ? i : i + this.bounds.minY;
    }

    protected int transformZ(int i, int j) {
        Direction direction = this.getFacing();
        if (direction == null) {
            return j;
        }

        switch (direction) {
            case NORTH:
                return this.bounds.maxZ - j;
            case SOUTH:
                return this.bounds.minZ + j;
            case WEST:
            case EAST:
                return this.bounds.minZ + i;
            default:
                return j;
        }
    }

    protected void setBlockState(WorldAccess worldAccess, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos)) {
            if (this.mirror != BlockMirror.NONE) {
                blockState = blockState.mirror(this.mirror);
            }

            if (this.rotation != BlockRotation.NONE) {
                blockState = blockState.rotate(this.rotation);
            }

            worldAccess.setBlockState(blockPos, blockState, 2);
            FluidState fluidState = worldAccess.getFluidState(blockPos);
            if (!fluidState.isEmpty()) {
                worldAccess.getFluidTicks().scheduleTick(blockPos, fluidState.getFluid(), 0);
            }

            if (BLOCKS_FOR_POST_PROCESSING.contains(blockState.getBlock())) {
                worldAccess.m_13730734(blockPos).markForPostProcessing(blockPos);
            }
        }
    }

    protected BlockState getBlockState(BlockView blockView, int i, int j, int k, StructureBox structureBox) {
        int l = this.transformX(i, k);
        int m = this.transformY(j);
        int n = this.transformZ(i, k);
        BlockPos blockPos = new BlockPos(l, m, n);
        return !structureBox.contains(blockPos) ? Blocks.AIR.defaultState() : blockView.getBlockState(blockPos);
    }

    protected boolean getLight(WorldView worldView, int i, int j, int k, StructureBox structureBox) {
        int l = this.transformX(i, k);
        int m = this.transformY(j + 1);
        int n = this.transformZ(i, k);
        BlockPos blockPos = new BlockPos(l, m, n);
        return !structureBox.contains(blockPos) ? false : m < worldView.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, l, n);
    }

    protected void fillAir(WorldAccess worldAccess, StructureBox structureBox, int i, int j, int k, int l, int m, int n) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    this.setBlockState(worldAccess, Blocks.AIR.defaultState(), p, o, q, structureBox);
                }
            }
        }
    }

    protected void fillWithOutline(
        WorldAccess worldAccess, StructureBox structureBox, int i, int j, int k, int l, int m, int n, BlockState blockState, BlockState blockState2, boolean bl
    ) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    if (!bl || !this.getBlockState(worldAccess, p, o, q, structureBox).isAir()) {
                        if (o != j && o != m && p != i && p != l && q != k && q != n) {
                            this.setBlockState(worldAccess, blockState2, p, o, q, structureBox);
                        } else {
                            this.setBlockState(worldAccess, blockState, p, o, q, structureBox);
                        }
                    }
                }
            }
        }
    }

    protected void fill(
        WorldAccess worldAccess,
        StructureBox structureBox,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        boolean bl,
        Random random,
        StructurePiece.BlockPicker blockPicker
    ) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    if (!bl || !this.getBlockState(worldAccess, p, o, q, structureBox).isAir()) {
                        blockPicker.pick(random, p, o, q, o == j || o == m || p == i || p == l || q == k || q == n);
                        this.setBlockState(worldAccess, blockPicker.getBlockState(), p, o, q, structureBox);
                    }
                }
            }
        }
    }

    protected void fillRandomlyWithOutline(
        WorldAccess worldAccess,
        StructureBox structureBox,
        Random random,
        float f,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        BlockState blockState,
        BlockState blockState2,
        boolean bl,
        boolean bl2
    ) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    if (!(random.nextFloat() > f)
                        && (!bl || !this.getBlockState(worldAccess, p, o, q, structureBox).isAir())
                        && (!bl2 || this.getLight(worldAccess, p, o, q, structureBox))) {
                        if (o != j && o != m && p != i && p != l && q != k && q != n) {
                            this.setBlockState(worldAccess, blockState2, p, o, q, structureBox);
                        } else {
                            this.setBlockState(worldAccess, blockState, p, o, q, structureBox);
                        }
                    }
                }
            }
        }
    }

    protected void setBlockStateWithThreshold(
        WorldAccess worldAccess, StructureBox structureBox, Random random, float f, int i, int j, int k, BlockState blockState
    ) {
        if (random.nextFloat() < f) {
            this.setBlockState(worldAccess, blockState, i, j, k, structureBox);
        }
    }

    protected void placeUpperHemisphere(
        WorldAccess worldAccess, StructureBox structureBox, int i, int j, int k, int l, int m, int n, BlockState blockState, boolean bl
    ) {
        float f = l - i + 1;
        float g = m - j + 1;
        float h = n - k + 1;
        float o = i + f / 2.0F;
        float p = k + h / 2.0F;

        for (int q = j; q <= m; q++) {
            float r = (q - j) / g;

            for (int s = i; s <= l; s++) {
                float t = (s - o) / (f * 0.5F);

                for (int u = k; u <= n; u++) {
                    float v = (u - p) / (h * 0.5F);
                    if (!bl || !this.getBlockState(worldAccess, s, q, u, structureBox).isAir()) {
                        float w = t * t + r * r + v * v;
                        if (w <= 1.05F) {
                            this.setBlockState(worldAccess, blockState, s, q, u, structureBox);
                        }
                    }
                }
            }
        }
    }

    protected void fillAirColumnUp(WorldAccess worldAccess, int i, int j, int k, StructureBox structureBox) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos)) {
            while (!worldAccess.isAir(blockPos) && blockPos.getY() < 255) {
                worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
                blockPos = blockPos.up();
            }
        }
    }

    protected void fillColumnDown(WorldAccess worldAccess, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
        int l = this.transformX(i, k);
        int m = this.transformY(j);
        int n = this.transformZ(i, k);
        if (structureBox.contains(new BlockPos(l, m, n))) {
            while ((worldAccess.isAir(new BlockPos(l, m, n)) || worldAccess.getBlockState(new BlockPos(l, m, n)).getMaterial().isLiquid()) && m > 1) {
                worldAccess.setBlockState(new BlockPos(l, m, n), blockState, 2);
                m--;
            }
        }
    }

    protected boolean placeChestWithLoot(WorldAccess worldAccess, StructureBox structureBox, Random random, int i, int j, int k, Identifier identifier) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        return this.placeChestWithLoot(worldAccess, structureBox, random, blockPos, identifier, null);
    }

    public static BlockState orientBonusChest(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        Direction direction = null;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction2);
            BlockState blockState2 = blockView.getBlockState(blockPos2);
            if (blockState2.getBlock() == Blocks.CHEST) {
                return blockState;
            }

            if (blockState2.isSolidRender(blockView, blockPos2)) {
                if (direction != null) {
                    direction = null;
                    break;
                }

                direction = direction2;
            }
        }

        if (direction != null) {
            return blockState.set(HorizontalFacingBlock.FACING, direction.getOpposite());
        }

        Direction direction3 = blockState.get(HorizontalFacingBlock.FACING);
        BlockPos blockPos3 = blockPos.offset(direction3);
        if (blockView.getBlockState(blockPos3).isSolidRender(blockView, blockPos3)) {
            direction3 = direction3.getOpposite();
            blockPos3 = blockPos.offset(direction3);
        }

        if (blockView.getBlockState(blockPos3).isSolidRender(blockView, blockPos3)) {
            direction3 = direction3.clockwiseY();
            blockPos3 = blockPos.offset(direction3);
        }

        if (blockView.getBlockState(blockPos3).isSolidRender(blockView, blockPos3)) {
            direction3 = direction3.getOpposite();
            blockPos3 = blockPos.offset(direction3);
        }

        return blockState.set(HorizontalFacingBlock.FACING, direction3);
    }

    protected boolean placeChestWithLoot(
        WorldAccess worldAccess, StructureBox structureBox, Random random, BlockPos blockPos, Identifier identifier, @Nullable BlockState blockState
    ) {
        if (structureBox.contains(blockPos) && worldAccess.getBlockState(blockPos).getBlock() != Blocks.CHEST) {
            if (blockState == null) {
                blockState = orientBonusChest(worldAccess, blockPos, Blocks.CHEST.defaultState());
            }

            worldAccess.setBlockState(blockPos, blockState, 2);
            BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                ((ChestBlockEntity)blockEntity).setLootTable(identifier, random.nextLong());
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean placeDispenserWithLoot(
        WorldAccess worldAccess, StructureBox structureBox, Random random, int i, int j, int k, Direction direction, Identifier identifier
    ) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos) && worldAccess.getBlockState(blockPos).getBlock() != Blocks.DISPENSER) {
            this.setBlockState(worldAccess, Blocks.DISPENSER.defaultState().set(DispenserBlock.FACING, direction), i, j, k, structureBox);
            BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)blockEntity).setLootTable(identifier, random.nextLong());
            }

            return true;
        } else {
            return false;
        }
    }

    protected void placeDoor(WorldAccess worldAccess, StructureBox structureBox, Random random, int i, int j, int k, Direction direction, DoorBlock doorBlock) {
        this.setBlockState(worldAccess, doorBlock.defaultState().set(DoorBlock.FACING, direction), i, j, k, structureBox);
        this.setBlockState(worldAccess, doorBlock.defaultState().set(DoorBlock.FACING, direction).set(DoorBlock.HALF, Half.UPPER), i, j + 1, k, structureBox);
    }

    public void move(int i, int j, int k) {
        this.bounds.move(i, j, k);
    }

    @Nullable
    public Direction getFacing() {
        return this.facing;
    }

    public void setFacing(@Nullable Direction direction) {
        this.facing = direction;
        if (direction == null) {
            this.rotation = BlockRotation.NONE;
            this.mirror = BlockMirror.NONE;
        } else {
            switch (direction) {
                case SOUTH:
                    this.mirror = BlockMirror.LEFT_RIGHT;
                    this.rotation = BlockRotation.NONE;
                    break;
                case WEST:
                    this.mirror = BlockMirror.LEFT_RIGHT;
                    this.rotation = BlockRotation.CLOCKWISE_90;
                    break;
                case EAST:
                    this.mirror = BlockMirror.NONE;
                    this.rotation = BlockRotation.CLOCKWISE_90;
                    break;
                default:
                    this.mirror = BlockMirror.NONE;
                    this.rotation = BlockRotation.NONE;
            }
        }
    }

    public BlockRotation m_03338396() {
        return this.rotation;
    }

    public C_16447690 m_86589445() {
        return this.f_33663776;
    }

    public abstract static class BlockPicker {
        protected BlockState state = Blocks.AIR.defaultState();

        protected BlockPicker() {
        }

        public abstract void pick(Random random, int i, int j, int k, boolean bl);

        public BlockState getBlockState() {
            return this.state;
        }
    }
}

