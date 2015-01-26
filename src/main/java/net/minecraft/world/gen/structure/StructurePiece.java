package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.DoorItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class StructurePiece {
    protected StructureBox bounds;
    protected Direction facing;
    protected int generationDepth;

    public StructurePiece() {
    }

    protected StructurePiece(int i) {
        this.generationDepth = i;
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("id", StructureRegistry.getId(this));
        nbtCompound.put("BB", this.bounds.toNbt());
        nbtCompound.putInt("O", this.facing == null ? -1 : this.facing.getIdHorizontal());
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
        this.facing = i == -1 ? null : Direction.byIdHorizontal(i);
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
        if (this.facing == null) {
            return i;
        }

        switch (this.facing) {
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
        return this.facing == null ? i : i + this.bounds.minY;
    }

    protected int transformZ(int i, int j) {
        if (this.facing == null) {
            return j;
        }

        switch (this.facing) {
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

    protected int postProcessBlockMetadata(Block block, int i) {
        if (block == Blocks.RAIL) {
            if (this.facing == Direction.WEST || this.facing == Direction.EAST) {
                if (i == 1) {
                    return 0;
                }

                return 1;
            }
        } else if (block instanceof DoorBlock) {
            if (this.facing == Direction.SOUTH) {
                if (i == 0) {
                    return 2;
                }

                if (i == 2) {
                    return 0;
                }
            } else {
                if (this.facing == Direction.WEST) {
                    return i + 1 & 3;
                }

                if (this.facing == Direction.EAST) {
                    return i + 3 & 3;
                }
            }
        } else if (block != Blocks.STONE_STAIRS
            && block != Blocks.OAK_STAIRS
            && block != Blocks.NETHER_BRICK_STAIRS
            && block != Blocks.STONE_BRICK_STAIRS
            && block != Blocks.SANDSTONE_STAIRS) {
            if (block == Blocks.LADDER) {
                if (this.facing == Direction.SOUTH) {
                    if (i == Direction.NORTH.getId()) {
                        return Direction.SOUTH.getId();
                    }

                    if (i == Direction.SOUTH.getId()) {
                        return Direction.NORTH.getId();
                    }
                } else if (this.facing == Direction.WEST) {
                    if (i == Direction.NORTH.getId()) {
                        return Direction.WEST.getId();
                    }

                    if (i == Direction.SOUTH.getId()) {
                        return Direction.EAST.getId();
                    }

                    if (i == Direction.WEST.getId()) {
                        return Direction.NORTH.getId();
                    }

                    if (i == Direction.EAST.getId()) {
                        return Direction.SOUTH.getId();
                    }
                } else if (this.facing == Direction.EAST) {
                    if (i == Direction.NORTH.getId()) {
                        return Direction.EAST.getId();
                    }

                    if (i == Direction.SOUTH.getId()) {
                        return Direction.WEST.getId();
                    }

                    if (i == Direction.WEST.getId()) {
                        return Direction.NORTH.getId();
                    }

                    if (i == Direction.EAST.getId()) {
                        return Direction.SOUTH.getId();
                    }
                }
            } else if (block == Blocks.STONE_BUTTON) {
                if (this.facing == Direction.SOUTH) {
                    if (i == 3) {
                        return 4;
                    }

                    if (i == 4) {
                        return 3;
                    }
                } else if (this.facing == Direction.WEST) {
                    if (i == 3) {
                        return 1;
                    }

                    if (i == 4) {
                        return 2;
                    }

                    if (i == 2) {
                        return 3;
                    }

                    if (i == 1) {
                        return 4;
                    }
                } else if (this.facing == Direction.EAST) {
                    if (i == 3) {
                        return 2;
                    }

                    if (i == 4) {
                        return 1;
                    }

                    if (i == 2) {
                        return 3;
                    }

                    if (i == 1) {
                        return 4;
                    }
                }
            } else if (block == Blocks.TRIPWIRE_HOOK || block instanceof HorizontalFacingBlock) {
                Direction direction = Direction.byIdHorizontal(i);
                if (this.facing == Direction.SOUTH) {
                    if (direction == Direction.SOUTH || direction == Direction.NORTH) {
                        return direction.getOpposite().getIdHorizontal();
                    }
                } else if (this.facing == Direction.WEST) {
                    if (direction == Direction.NORTH) {
                        return Direction.WEST.getIdHorizontal();
                    }

                    if (direction == Direction.SOUTH) {
                        return Direction.EAST.getIdHorizontal();
                    }

                    if (direction == Direction.WEST) {
                        return Direction.NORTH.getIdHorizontal();
                    }

                    if (direction == Direction.EAST) {
                        return Direction.SOUTH.getIdHorizontal();
                    }
                } else if (this.facing == Direction.EAST) {
                    if (direction == Direction.NORTH) {
                        return Direction.EAST.getIdHorizontal();
                    }

                    if (direction == Direction.SOUTH) {
                        return Direction.WEST.getIdHorizontal();
                    }

                    if (direction == Direction.WEST) {
                        return Direction.NORTH.getIdHorizontal();
                    }

                    if (direction == Direction.EAST) {
                        return Direction.SOUTH.getIdHorizontal();
                    }
                }
            } else if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON || block == Blocks.LEVER || block == Blocks.DISPENSER) {
                if (this.facing == Direction.SOUTH) {
                    if (i == Direction.NORTH.getId() || i == Direction.SOUTH.getId()) {
                        return Direction.byId(i).getOpposite().getId();
                    }
                } else if (this.facing == Direction.WEST) {
                    if (i == Direction.NORTH.getId()) {
                        return Direction.WEST.getId();
                    }

                    if (i == Direction.SOUTH.getId()) {
                        return Direction.EAST.getId();
                    }

                    if (i == Direction.WEST.getId()) {
                        return Direction.NORTH.getId();
                    }

                    if (i == Direction.EAST.getId()) {
                        return Direction.SOUTH.getId();
                    }
                } else if (this.facing == Direction.EAST) {
                    if (i == Direction.NORTH.getId()) {
                        return Direction.EAST.getId();
                    }

                    if (i == Direction.SOUTH.getId()) {
                        return Direction.WEST.getId();
                    }

                    if (i == Direction.WEST.getId()) {
                        return Direction.NORTH.getId();
                    }

                    if (i == Direction.EAST.getId()) {
                        return Direction.SOUTH.getId();
                    }
                }
            }
        } else if (this.facing == Direction.SOUTH) {
            if (i == 2) {
                return 3;
            }

            if (i == 3) {
                return 2;
            }
        } else if (this.facing == Direction.WEST) {
            if (i == 0) {
                return 2;
            }

            if (i == 1) {
                return 3;
            }

            if (i == 2) {
                return 0;
            }

            if (i == 3) {
                return 1;
            }
        } else if (this.facing == Direction.EAST) {
            if (i == 0) {
                return 2;
            }

            if (i == 1) {
                return 3;
            }

            if (i == 2) {
                return 1;
            }

            if (i == 3) {
                return 0;
            }
        }

        return i;
    }

    protected void setBlockState(World world, BlockState blockState, int i, int j, int k, StructureBox structureBox) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos)) {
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

    protected boolean placeDispenserWithLoot(World world, StructureBox structureBox, Random random, int i, int j, int k, int l, List<LootEntry> list, int m) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.DISPENSER) {
            world.setBlockState(blockPos, Blocks.DISPENSER.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.DISPENSER, l)), 2);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                LootEntry.addLoot(random, list, (DispenserBlockEntity)blockEntity, m);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void placeWoodenDoor(World world, StructureBox structureBox, Random random, int i, int j, int k, Direction direction) {
        BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
        if (structureBox.contains(blockPos)) {
            DoorItem.place(world, blockPos, direction.counterClockwiseY(), Blocks.WOODEN_DOOR);
        }
    }

    public void move(int i, int j, int k) {
        this.bounds.move(i, j, k);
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

