package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class StructurePiece {
    protected StructureBox bounds;
    private Direction facing;
    private Block.Mirror mirror;
    private Block.Rotation rotation;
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
        this.readNbt(nbtCompound);
    }

    protected abstract void readNbt(NbtCompound nbtCompound);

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

    public BlockPos getCenterPos() {
        return new BlockPos(this.bounds.getCenter());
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
                if (world.getBlockState(mutable.set(o, j, p)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }

                if (world.getBlockState(mutable.set(o, m, p)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int q = i; q <= l; q++) {
            for (int r = j; r <= m; r++) {
                if (world.getBlockState(mutable.set(q, r, k)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }

                if (world.getBlockState(mutable.set(q, r, n)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int s = k; s <= n; s++) {
            for (int t = j; t <= m; t++) {
                if (world.getBlockState(mutable.set(i, t, s)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }

                if (world.getBlockState(mutable.set(l, t, s)).getBlock().getMaterial().isLiquid()) {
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
            if (this.mirror != Block.Mirror.NONE) {
                blockState = blockState.getBlock().mirror(blockState, this.mirror);
            }

            if (this.rotation != Block.Rotation.NONE) {
                blockState = blockState.getBlock().rotate(blockState, this.rotation);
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
                    if (!bl || this.getBlockState(world, p, o, q, structureBox).getBlock().getMaterial() != Material.AIR) {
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
                    if (!bl || this.getBlockState(world, p, o, q, structureBox).getBlock().getMaterial() != Material.AIR) {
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
        boolean bl
    ) {
        for (int o = j; o <= m; o++) {
            for (int p = i; p <= l; p++) {
                for (int q = k; q <= n; q++) {
                    if (!(random.nextFloat() > f) && (!bl || this.getBlockState(world, p, o, q, structureBox).getBlock().getMaterial() != Material.AIR)) {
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
                    if (!bl || this.getBlockState(world, s, q, u, structureBox).getBlock().getMaterial() != Material.AIR) {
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
            while ((world.isAir(new BlockPos(l, m, n)) || world.getBlockState(new BlockPos(l, m, n)).getBlock().getMaterial().isLiquid()) && m > 1) {
                world.setBlockState(new BlockPos(l, m, n), blockState, 2);
                m--;
            }
        }
    }

    protected boolean placeChestWithLoot(World world, StructureBox structureBox, Random random, int i, int j, int k, List<LootEntry> list, int l) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.CHEST) {
            BlockState blockState = Blocks.CHEST.defaultState();
            world.setBlockState(blockPos, Blocks.CHEST.updateFacing(world, blockPos, blockState), 2);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                LootEntry.addLoot(random, list, (ChestBlockEntity)blockEntity, l);
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean placeDispenserWithLoot(
        World world, StructureBox structureBox, Random random, int i, int j, int k, Direction direction, List<LootEntry> list, int l
    ) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.DISPENSER) {
            this.setBlockState(world, Blocks.DISPENSER.defaultState().set(DispenserBlock.FACING, direction), i, j, k, structureBox);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                LootEntry.addLoot(random, list, (DispenserBlockEntity)blockEntity, l);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void placeWoodenDoor(World world, StructureBox structureBox, Random random, int i, int j, int k, Direction direction) {
        this.setBlockState(world, Blocks.WOODEN_DOOR.defaultState().set(DoorBlock.FACING, direction), i, j, k, structureBox);
        this.setBlockState(
            world, Blocks.WOODEN_DOOR.defaultState().set(DoorBlock.FACING, direction).set(DoorBlock.HALF, DoorBlock.Half.UPPER), i, j + 1, k, structureBox
        );
    }

    public void move(int i, int j, int k) {
        this.bounds.move(i, j, k);
    }

    public Direction getFacing() {
        return this.facing;
    }

    public void setFacing(Direction direction) {
        this.facing = direction;
        if (direction == null) {
            this.rotation = Block.Rotation.NONE;
            this.mirror = Block.Mirror.NONE;
        } else {
            switch (direction) {
                case SOUTH:
                    this.mirror = Block.Mirror.LEFT_RIGHT;
                    this.rotation = Block.Rotation.NONE;
                    break;
                case WEST:
                    this.mirror = Block.Mirror.LEFT_RIGHT;
                    this.rotation = Block.Rotation.CLOCKWISE_90;
                    break;
                case EAST:
                    this.mirror = Block.Mirror.NONE;
                    this.rotation = Block.Rotation.CLOCKWISE_90;
                    break;
                default:
                    this.mirror = Block.Mirror.NONE;
                    this.rotation = Block.Rotation.NONE;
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

