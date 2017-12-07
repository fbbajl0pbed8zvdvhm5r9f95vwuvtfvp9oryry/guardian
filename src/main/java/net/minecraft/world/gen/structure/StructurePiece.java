package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.StructureManager;

public abstract class StructurePiece {
    protected StructureBox bounds;
    @Nullable
    private Direction facing;
    private BlockMirror mirror;
    private BlockRotation rotation;
    protected int generationDepth;

    public StructurePiece() {
    }

    protected StructurePiece(int i) {
        this.generationDepth = i;
    }

    public final NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("id", StructureRegistry.getId(this));
        nbtCompound.put("BB", this.bounds.toNbt());
        Direction direction = this.getFacing();
        nbtCompound.putInt("O", direction == null ? -1 : direction.getIdHorizontal());
        nbtCompound.putInt("GD", this.generationDepth);
        this.writeNbt(nbtCompound);
        return nbtCompound;
    }

    protected abstract void writeNbt(NbtCompound nbtCompound);

    public void readNbt(World world, NbtCompound nbtCompound) {
        if (nbtCompound.contains("BB")) {
            this.bounds = new StructureBox(nbtCompound.getIntArray("BB"));
        }

        int i = nbtCompound.getInt("O");
        this.setFacing(i == -1 ? null : Direction.byIdHorizontal(i));
        this.generationDepth = nbtCompound.getInt("GD");
        this.readNbt(nbtCompound, world.getStorage().getStructureManager());
    }

    protected abstract void readNbt(NbtCompound nbtCompound, StructureManager structureManager);

    public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
    }

    public abstract boolean postProcess(World world, Random random, StructureBox structureBox);

    public StructureBox getBounds() {
        return this.bounds;
    }

    public int getGenerationDepth() {
        return this.generationDepth;
    }

    public static StructurePiece getIntersectingPiece(List<StructurePiece> list, StructureBox structureBox) {
        for (StructurePiece structurePiece : list) {
            if (structurePiece.getBounds() != null && structurePiece.getBounds().intersects(structureBox)) {
                return structurePiece;
            }
        }

        return null;
    }

    protected boolean bordersOnLiquids(World world, StructureBox structureBox) {
        int i = Math.max(this.bounds.minX - 1, structureBox.minX);
        int j = Math.max(this.bounds.minY - 1, structureBox.minY);
        int k = Math.max(this.bounds.minZ - 1, structureBox.minZ);
        int l = Math.min(this.bounds.maxX + 1, structureBox.maxX);
        int m = Math.min(this.bounds.maxY + 1, structureBox.maxY);
        int n = Math.min(this.bounds.maxZ + 1, structureBox.maxZ);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o <= l; o++) {
            for (int p = k; p <= n; p++) {
                if (world.getBlockState(mutable.set(o, j, p)).getMaterial().isLiquid()) {
                    return true;
                }

                if (world.getBlockState(mutable.set(o, m, p)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int q = i; q <= l; q++) {
            for (int r = j; r <= m; r++) {
                if (world.getBlockState(mutable.set(q, r, k)).getMaterial().isLiquid()) {
                    return true;
                }

                if (world.getBlockState(mutable.set(q, r, n)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int s = k; s <= n; s++) {
            for (int t = j; t <= m; t++) {
                if (world.getBlockState(mutable.set(i, t, s)).getMaterial().isLiquid()) {
                    return true;
                }

                if (world.getBlockState(mutable.set(l, t, s)).getMaterial().isLiquid()) {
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

    protected void setBlockState(World world, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos)) {
            if (this.mirror != BlockMirror.NONE) {
                blockState = blockState.mirror(this.mirror);
            }

            if (this.rotation != BlockRotation.NONE) {
                blockState = blockState.rotate(this.rotation);
            }

            world.setBlockState(blockPos, blockState, 2);
        }
    }

    protected BlockState getBlockState(World world, int i, int j, int k, StructureBox structureBox) {
        int l = this.transformX(i, k);
        int m = this.transformY(j);
        int n = this.transformZ(i, k);
        BlockPos blockPos = new BlockPos(l, m, n);
        return !structureBox.contains(blockPos) ? Blocks.AIR.defaultState() : world.getBlockState(blockPos);
    }

    protected int getLight(World world, int i, int j, int k, StructureBox structureBox) {
        int l = this.transformX(i, k);
        int m = this.transformY(j + 1);
        int n = this.transformZ(i, k);
        BlockPos blockPos = new BlockPos(l, m, n);
        return !structureBox.contains(blockPos) ? LightType.SKY.defaultValue : world.getLight(LightType.SKY, blockPos);
    }

    protected void fillAir(World world, StructureBox structureBox, int i, int j, int k, int l, int m, int n) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    this.setBlockState(world, Blocks.AIR.defaultState(), p, o, q, structureBox);
                }
            }
        }
    }

    protected void fillWithOutline(
        World world, StructureBox structureBox, int i, int j, int k, int l, int m, int n, BlockState blockState, BlockState blockState2, boolean bl
    ) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    if (!bl || !this.getBlockState(world, p, o, q, structureBox).isAir()) {
                        if (o != j && o != m && p != i && p != l && q != k && q != n) {
                            this.setBlockState(world, blockState2, p, o, q, structureBox);
                        } else {
                            this.setBlockState(world, blockState, p, o, q, structureBox);
                        }
                    }
                }
            }
        }
    }

    protected void fill(
        World world, StructureBox structureBox, int i, int j, int k, int l, int m, int n, boolean bl, Random random, StructurePiece.BlockPicker blockPicker
    ) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    if (!bl || !this.getBlockState(world, p, o, q, structureBox).isAir()) {
                        blockPicker.pick(random, p, o, q, o == j || o == m || p == i || p == l || q == k || q == n);
                        this.setBlockState(world, blockPicker.getBlockState(), p, o, q, structureBox);
                    }
                }
            }
        }
    }

    protected void fillRandomlyWithOutline(
        World world,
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
        int o
    ) {
        for (int p = j; p <= m; p++) {
            for (int q = i; q <= l; q++) {
                for (int r = k; r <= n; r++) {
                    if (!(random.nextFloat() > f)
                        && (!bl || !this.getBlockState(world, q, p, r, structureBox).isAir())
                        && (o <= 0 || this.getLight(world, q, p, r, structureBox) < o)) {
                        if (p != j && p != m && q != i && q != l && r != k && r != n) {
                            this.setBlockState(world, blockState2, q, p, r, structureBox);
                        } else {
                            this.setBlockState(world, blockState, q, p, r, structureBox);
                        }
                    }
                }
            }
        }
    }

    protected void setBlockStateWithThreshold(World world, StructureBox structureBox, Random random, float f, int i, int j, int k, BlockState blockState) {
        if (random.nextFloat() < f) {
            this.setBlockState(world, blockState, i, j, k, structureBox);
        }
    }

    protected void placeUpperHemisphere(World world, StructureBox structureBox, int i, int j, int k, int l, int m, int n, BlockState blockState, boolean bl) {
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
                    if (!bl || !this.getBlockState(world, s, q, u, structureBox).isAir()) {
                        float w = t * t + r * r + v * v;
                        if (w <= 1.05F) {
                            this.setBlockState(world, blockState, s, q, u, structureBox);
                        }
                    }
                }
            }
        }
    }

    protected void fillAirColumnUp(World world, int i, int j, int k, StructureBox structureBox) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos)) {
            while (!world.isAir(blockPos) && blockPos.getY() < 255) {
                world.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
                blockPos = blockPos.up();
            }
        }
    }

    protected void fillColumnDown(World world, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
        int l = this.transformX(i, k);
        int m = this.transformY(j);
        int n = this.transformZ(i, k);
        if (structureBox.contains(new BlockPos(l, m, n))) {
            while ((world.isAir(new BlockPos(l, m, n)) || world.getBlockState(new BlockPos(l, m, n)).getMaterial().isLiquid()) && m > 1) {
                world.setBlockState(new BlockPos(l, m, n), blockState, 2);
                m--;
            }
        }
    }

    protected boolean placeChestWithLoot(World world, StructureBox structureBox, Random random, int i, int j, int k, Identifier identifier) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        return this.placeChestWithLoot(world, structureBox, random, blockPos, identifier, null);
    }

    public static BlockState orientBonusChest(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = null;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction2);
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (blockState2.getBlock() == Blocks.CHEST) {
                return blockState;
            }

            if (blockState2.isSolidRender(world, blockPos2)) {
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
        if (world.getBlockState(blockPos3).isSolidRender(world, blockPos3)) {
            direction3 = direction3.getOpposite();
            blockPos3 = blockPos.offset(direction3);
        }

        if (world.getBlockState(blockPos3).isSolidRender(world, blockPos3)) {
            direction3 = direction3.clockwiseY();
            blockPos3 = blockPos.offset(direction3);
        }

        if (world.getBlockState(blockPos3).isSolidRender(world, blockPos3)) {
            direction3 = direction3.getOpposite();
            blockPos3 = blockPos.offset(direction3);
        }

        return blockState.set(HorizontalFacingBlock.FACING, direction3);
    }

    protected boolean placeChestWithLoot(
        World world, StructureBox structureBox, Random random, BlockPos blockPos, Identifier identifier, @Nullable BlockState blockState
    ) {
        if (structureBox.contains(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.CHEST) {
            if (blockState == null) {
                blockState = orientBonusChest(world, blockPos, Blocks.CHEST.defaultState());
            }

            world.setBlockState(blockPos, blockState, 2);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                ((ChestBlockEntity)blockEntity).setLootTable(identifier, random.nextLong());
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean placeDispenserWithLoot(
        World world, StructureBox structureBox, Random random, int i, int j, int k, Direction direction, Identifier identifier
    ) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.DISPENSER) {
            this.setBlockState(world, Blocks.DISPENSER.defaultState().set(DispenserBlock.FACING, direction), i, j, k, structureBox);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)blockEntity).setLootTable(identifier, random.nextLong());
            }

            return true;
        } else {
            return false;
        }
    }

    protected void placeDoor(World world, StructureBox structureBox, Random random, int i, int j, int k, Direction direction, DoorBlock doorBlock) {
        this.setBlockState(world, doorBlock.defaultState().set(DoorBlock.FACING, direction), i, j, k, structureBox);
        this.setBlockState(
            world, doorBlock.defaultState().set(DoorBlock.FACING, direction).set(DoorBlock.HALF, DoorBlock.Half.UPPER), i, j + 1, k, structureBox
        );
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

