package net.minecraft.world.gen.structure.template;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.BitSetVoxelSet;
import net.minecraft.block.shape.VoxelSet;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.unmapped.Clearable;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;

public class StructureTemplate {
    private final List<List<StructureTemplate.StructureBlock>> blocks = Lists.newArrayList();
    private final List<StructureTemplate.StructureEntity> entities = Lists.newArrayList();
    private BlockPos size = BlockPos.ORIGIN;
    private String author = "?";

    public BlockPos getSize() {
        return this.size;
    }

    public void setAuthor(String string) {
        this.author = string;
    }

    public String getAuthor() {
        return this.author;
    }

    public void fill(World world, BlockPos blockPos, BlockPos blockPos2, boolean bl, @Nullable Block block) {
        if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
            BlockPos blockPos3 = blockPos.add(blockPos2).add(-1, -1, -1);
            List<StructureTemplate.StructureBlock> list = Lists.newArrayList();
            List<StructureTemplate.StructureBlock> list2 = Lists.newArrayList();
            List<StructureTemplate.StructureBlock> list3 = Lists.newArrayList();
            BlockPos blockPos4 = new BlockPos(
                Math.min(blockPos.getX(), blockPos3.getX()), Math.min(blockPos.getY(), blockPos3.getY()), Math.min(blockPos.getZ(), blockPos3.getZ())
            );
            BlockPos blockPos5 = new BlockPos(
                Math.max(blockPos.getX(), blockPos3.getX()), Math.max(blockPos.getY(), blockPos3.getY()), Math.max(blockPos.getZ(), blockPos3.getZ())
            );
            this.size = blockPos2;

            for (BlockPos blockPos6 : BlockPos.iterateRegion(blockPos4, blockPos5)) {
                BlockPos blockPos7 = blockPos6.subtract(blockPos4);
                BlockState blockState = world.getBlockState(blockPos6);
                if (block == null || block != blockState.getBlock()) {
                    BlockEntity blockEntity = world.getBlockEntity(blockPos6);
                    if (blockEntity != null) {
                        NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
                        nbtCompound.remove("x");
                        nbtCompound.remove("y");
                        nbtCompound.remove("z");
                        list2.add(new StructureTemplate.StructureBlock(blockPos7, blockState, nbtCompound));
                    } else if (!blockState.isSolidRender(world, blockPos6) && !Block.isShapeFullBlock(blockState.getCollisionShape(world, blockPos6))) {
                        list3.add(new StructureTemplate.StructureBlock(blockPos7, blockState, null));
                    } else {
                        list.add(new StructureTemplate.StructureBlock(blockPos7, blockState, null));
                    }
                }
            }

            List<StructureTemplate.StructureBlock> list4 = Lists.newArrayList();
            list4.addAll(list);
            list4.addAll(list2);
            list4.addAll(list3);
            this.blocks.clear();
            this.blocks.add(list4);
            if (bl) {
                this.fillEntities(world, blockPos4, blockPos5.add(1, 1, 1));
            } else {
                this.entities.clear();
            }
        }
    }

    private void fillEntities(World world, BlockPos blockPos, BlockPos blockPos2) {
        List<Entity> list = world.m_07436051(Entity.class, new Box(blockPos, blockPos2), entityx -> !(entityx instanceof PlayerEntity));
        this.entities.clear();

        for (Entity entity : list) {
            Vec3d vec3d = new Vec3d(entity.x - blockPos.getX(), entity.y - blockPos.getY(), entity.z - blockPos.getZ());
            NbtCompound nbtCompound = new NbtCompound();
            entity.writeNbtIfNotMount(nbtCompound);
            BlockPos blockPos3;
            if (entity instanceof PaintingEntity) {
                blockPos3 = ((PaintingEntity)entity).getBlockPos().subtract(blockPos);
            } else {
                blockPos3 = new BlockPos(vec3d);
            }

            this.entities.add(new StructureTemplate.StructureEntity(vec3d, blockPos3, nbtCompound));
        }
    }

    public List<StructureTemplate.StructureBlock> m_31198703(BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Block block) {
        return this.filterBlocks(blockPos, structurePlaceSettings, block, true);
    }

    public List<StructureTemplate.StructureBlock> filterBlocks(BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Block block, boolean bl) {
        List<StructureTemplate.StructureBlock> list = Lists.newArrayList();
        StructureBox structureBox = structurePlaceSettings.getBox();

        for (StructureTemplate.StructureBlock structureBlock : structurePlaceSettings.m_12334180(this.blocks, blockPos)) {
            BlockPos blockPos2 = bl ? calculateRelativePos(structurePlaceSettings, structureBlock.pos).add(blockPos) : structureBlock.pos;
            if (structureBox == null || structureBox.contains(blockPos2)) {
                BlockState blockState = structureBlock.state;
                if (blockState.getBlock() == block) {
                    list.add(new StructureTemplate.StructureBlock(blockPos2, blockState.rotate(structurePlaceSettings.getRotation()), structureBlock.nbt));
                }
            }
        }

        return list;
    }

    public BlockPos findConnectionPos(
        StructurePlaceSettings structurePlaceSettings, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings2, BlockPos blockPos2
    ) {
        BlockPos blockPos3 = calculateRelativePos(structurePlaceSettings, blockPos);
        BlockPos blockPos4 = calculateRelativePos(structurePlaceSettings2, blockPos2);
        return blockPos3.subtract(blockPos4);
    }

    public static BlockPos calculateRelativePos(StructurePlaceSettings structurePlaceSettings, BlockPos blockPos) {
        return transform(blockPos, structurePlaceSettings.getMirror(), structurePlaceSettings.getRotation(), structurePlaceSettings.getPivot());
    }

    public void placeInChunk(WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        structurePlaceSettings.updateBox();
        this.place(worldAccess, blockPos, structurePlaceSettings);
    }

    public void place(WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        this.place(worldAccess, blockPos, structurePlaceSettings, 2);
    }

    public boolean place(WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, int i) {
        if (this.blocks.isEmpty()) {
            return false;
        }

        List<StructureTemplate.StructureBlock> list = structurePlaceSettings.m_12334180(this.blocks, blockPos);
        if ((!list.isEmpty() || !structurePlaceSettings.ignoreEntities() && !this.entities.isEmpty())
            && this.size.getX() >= 1
            && this.size.getY() >= 1
            && this.size.getZ() >= 1) {
            StructureBox structureBox = structurePlaceSettings.getBox();
            List<BlockPos> list2 = Lists.newArrayListWithCapacity(structurePlaceSettings.keepLiquids() ? list.size() : 0);
            List<Pair<BlockPos, NbtCompound>> list3 = Lists.newArrayListWithCapacity(list.size());
            int j = Integer.MAX_VALUE;
            int k = Integer.MAX_VALUE;
            int l = Integer.MAX_VALUE;
            int m = Integer.MIN_VALUE;
            int n = Integer.MIN_VALUE;
            int o = Integer.MIN_VALUE;

            for (StructureTemplate.StructureBlock structureBlock : m_30298255(worldAccess, blockPos, structurePlaceSettings, list)) {
                BlockPos blockPos2 = structureBlock.pos;
                if (structureBox == null || structureBox.contains(blockPos2)) {
                    FluidState fluidState = structurePlaceSettings.keepLiquids() ? worldAccess.getFluidState(blockPos2) : null;
                    BlockState blockState = structureBlock.state.mirror(structurePlaceSettings.getMirror()).rotate(structurePlaceSettings.getRotation());
                    if (structureBlock.nbt != null) {
                        BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos2);
                        Clearable.clearObject(blockEntity);
                        worldAccess.setBlockState(blockPos2, Blocks.BARRIER.defaultState(), 20);
                    }

                    if (worldAccess.setBlockState(blockPos2, blockState, i)) {
                        j = Math.min(j, blockPos2.getX());
                        k = Math.min(k, blockPos2.getY());
                        l = Math.min(l, blockPos2.getZ());
                        m = Math.max(m, blockPos2.getX());
                        n = Math.max(n, blockPos2.getY());
                        o = Math.max(o, blockPos2.getZ());
                        list3.add(Pair.of(blockPos2, structureBlock.nbt));
                        if (structureBlock.nbt != null) {
                            BlockEntity blockEntity2 = worldAccess.getBlockEntity(blockPos2);
                            if (blockEntity2 != null) {
                                structureBlock.nbt.putInt("x", blockPos2.getX());
                                structureBlock.nbt.putInt("y", blockPos2.getY());
                                structureBlock.nbt.putInt("z", blockPos2.getZ());
                                blockEntity2.readNbt(structureBlock.nbt);
                                blockEntity2.mirror(structurePlaceSettings.getMirror());
                                blockEntity2.rotate(structurePlaceSettings.getRotation());
                            }
                        }

                        if (fluidState != null && blockState.getBlock() instanceof LiquidBlockContainer) {
                            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(worldAccess, blockPos2, blockState, fluidState);
                            if (!fluidState.isSource()) {
                                list2.add(blockPos2);
                            }
                        }
                    }
                }
            }

            boolean bl = true;
            Direction[] directions = new Direction[]{Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

            while (bl && !list2.isEmpty()) {
                bl = false;
                Iterator<BlockPos> iterator = list2.iterator();

                while (iterator.hasNext()) {
                    BlockPos blockPos3 = iterator.next();
                    BlockPos blockPos4 = blockPos3;
                    FluidState fluidState2 = worldAccess.getFluidState(blockPos4);

                    for (int p = 0; p < directions.length && !fluidState2.isSource(); p++) {
                        BlockPos blockPos5 = blockPos4.offset(directions[p]);
                        FluidState fluidState3 = worldAccess.getFluidState(blockPos5);
                        if (fluidState3.getHeight(worldAccess, blockPos5) > fluidState2.getHeight(worldAccess, blockPos4)
                            || fluidState3.isSource() && !fluidState2.isSource()) {
                            fluidState2 = fluidState3;
                            blockPos4 = blockPos5;
                        }
                    }

                    if (fluidState2.isSource()) {
                        BlockState blockState2 = worldAccess.getBlockState(blockPos3);
                        Block block = blockState2.getBlock();
                        if (block instanceof LiquidBlockContainer) {
                            ((LiquidBlockContainer)block).placeLiquid(worldAccess, blockPos3, blockState2, fluidState2);
                            bl = true;
                            iterator.remove();
                        }
                    }
                }
            }

            if (j <= m) {
                if (!structurePlaceSettings.m_43641349()) {
                    VoxelSet voxelSet = new BitSetVoxelSet(m - j + 1, n - k + 1, o - l + 1);
                    int q = j;
                    int r = k;
                    int s = l;

                    for (Pair<BlockPos, NbtCompound> pair : list3) {
                        BlockPos blockPos6 = pair.getFirst();
                        voxelSet.set(blockPos6.getX() - q, blockPos6.getY() - r, blockPos6.getZ() - s, true, true);
                    }

                    m_45089684(worldAccess, i, voxelSet, q, r, s);
                }

                for (Pair<BlockPos, NbtCompound> pair2 : list3) {
                    BlockPos blockPos7 = pair2.getFirst();
                    if (!structurePlaceSettings.m_43641349()) {
                        BlockState blockState3 = worldAccess.getBlockState(blockPos7);
                        BlockState blockState4 = Block.updateFromNeighborShapes(blockState3, worldAccess, blockPos7);
                        if (blockState3 != blockState4) {
                            worldAccess.setBlockState(blockPos7, blockState4, i & -2 | 16);
                        }

                        worldAccess.onBlockChanged(blockPos7, blockState4.getBlock());
                    }

                    if (pair2.getSecond() != null) {
                        BlockEntity blockEntity3 = worldAccess.getBlockEntity(blockPos7);
                        if (blockEntity3 != null) {
                            blockEntity3.markDirty();
                        }
                    }
                }
            }

            if (!structurePlaceSettings.ignoreEntities()) {
                this.placeEntities(
                    worldAccess,
                    blockPos,
                    structurePlaceSettings.getMirror(),
                    structurePlaceSettings.getRotation(),
                    structurePlaceSettings.getPivot(),
                    structureBox
                );
            }

            return true;
        } else {
            return false;
        }
    }

    public static void m_45089684(WorldAccess worldAccess, int i, VoxelSet voxelSet, int j, int k, int l) {
        voxelSet.forEachFace((direction, m, n, o) -> {
            BlockPos blockPos = new BlockPos(j + m, k + n, l + o);
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState = worldAccess.getBlockState(blockPos);
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            BlockState blockState3 = blockState.updateShape(direction, blockState2, worldAccess, blockPos, blockPos2);
            if (blockState != blockState3) {
                worldAccess.setBlockState(blockPos, blockState3, i & -2 | 16);
            }

            BlockState blockState4 = blockState2.updateShape(direction.getOpposite(), blockState3, worldAccess, blockPos2, blockPos);
            if (blockState2 != blockState4) {
                worldAccess.setBlockState(blockPos2, blockState4, i & -2 | 16);
            }
        });
    }

    public static List<StructureTemplate.StructureBlock> m_30298255(
        WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, List<StructureTemplate.StructureBlock> list
    ) {
        List<StructureTemplate.StructureBlock> list2 = Lists.newArrayList();

        for (StructureTemplate.StructureBlock structureBlock : list) {
            BlockPos blockPos2 = calculateRelativePos(structurePlaceSettings, structureBlock.pos).add(blockPos);
            StructureTemplate.StructureBlock structureBlock2 = new StructureTemplate.StructureBlock(blockPos2, structureBlock.state, structureBlock.nbt);
            Iterator<StructureProcessor> iterator = structurePlaceSettings.m_57365272().iterator();

            while (structureBlock2 != null && iterator.hasNext()) {
                structureBlock2 = iterator.next().process(worldAccess, blockPos, structureBlock, structureBlock2, structurePlaceSettings);
            }

            if (structureBlock2 != null) {
                list2.add(structureBlock2);
            }
        }

        return list2;
    }

    private void placeEntities(
        WorldAccess worldAccess,
        BlockPos blockPos,
        BlockMirror blockMirror,
        BlockRotation blockRotation,
        BlockPos blockPos2,
        @Nullable StructureBox structureBox
    ) {
        for (StructureTemplate.StructureEntity structureEntity : this.entities) {
            BlockPos blockPos3 = transform(structureEntity.blockPos, blockMirror, blockRotation, blockPos2).add(blockPos);
            if (structureBox == null || structureBox.contains(blockPos3)) {
                NbtCompound nbtCompound = structureEntity.nbt;
                Vec3d vec3d = transform(structureEntity.pos, blockMirror, blockRotation, blockPos2);
                Vec3d vec3d2 = vec3d.add(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                NbtList nbtList = new NbtList();
                nbtList.add(new NbtDouble(vec3d2.x));
                nbtList.add(new NbtDouble(vec3d2.y));
                nbtList.add(new NbtDouble(vec3d2.z));
                nbtCompound.put("Pos", nbtList);
                nbtCompound.remove("UUIDMost");
                nbtCompound.remove("UUIDLeast");
                m_66420963(worldAccess, nbtCompound).ifPresent(entity -> {
                    float f = entity.mirror(blockMirror);
                    f += entity.yaw - entity.rotate(blockRotation);
                    entity.setPositionAndAngles(vec3d2.x, vec3d2.y, vec3d2.z, f, entity.pitch);
                    worldAccess.addEntity(entity);
                });
            }
        }
    }

    private static Optional<Entity> m_66420963(WorldAccess worldAccess, NbtCompound nbtCompound) {
        try {
            return EntityType.create(nbtCompound, worldAccess.getWorld());
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    public BlockPos getSize(BlockRotation blockRotation) {
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                return new BlockPos(this.size.getZ(), this.size.getY(), this.size.getX());
            default:
                return this.size;
        }
    }

    public static BlockPos transform(BlockPos blockPos, BlockMirror blockMirror, BlockRotation blockRotation, BlockPos blockPos2) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        boolean bl = true;
        switch (blockMirror) {
            case LEFT_RIGHT:
                k = -k;
                break;
            case FRONT_BACK:
                i = -i;
                break;
            default:
                bl = false;
        }

        int l = blockPos2.getX();
        int m = blockPos2.getZ();
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
                return new BlockPos(l - m + k, j, l + m - i);
            case CLOCKWISE_90:
                return new BlockPos(l + m - k, j, m - l + i);
            case CLOCKWISE_180:
                return new BlockPos(l + l - i, j, m + m - k);
            default:
                return bl ? new BlockPos(i, j, k) : blockPos;
        }
    }

    private static Vec3d transform(Vec3d vec3d, BlockMirror blockMirror, BlockRotation blockRotation, BlockPos blockPos) {
        double d = vec3d.x;
        double e = vec3d.y;
        double f = vec3d.z;
        boolean bl = true;
        switch (blockMirror) {
            case LEFT_RIGHT:
                f = 1.0 - f;
                break;
            case FRONT_BACK:
                d = 1.0 - d;
                break;
            default:
                bl = false;
        }

        int i = blockPos.getX();
        int j = blockPos.getZ();
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
                return new Vec3d(i - j + f, e, i + j + 1 - d);
            case CLOCKWISE_90:
                return new Vec3d(i + j + 1 - f, e, j - i + d);
            case CLOCKWISE_180:
                return new Vec3d(i + i + 1 - d, e, j + j + 1 - f);
            default:
                return bl ? new Vec3d(d, e, f) : vec3d;
        }
    }

    public BlockPos getZeroPositionWithTransform(BlockPos blockPos, BlockMirror blockMirror, BlockRotation blockRotation) {
        return getZeroPositionWithTransform(blockPos, blockMirror, blockRotation, this.getSize().getX(), this.getSize().getZ());
    }

    public static BlockPos getZeroPositionWithTransform(BlockPos blockPos, BlockMirror blockMirror, BlockRotation blockRotation, int i, int j) {
        i--;
        j--;
        int k = blockMirror == BlockMirror.FRONT_BACK ? i : 0;
        int l = blockMirror == BlockMirror.LEFT_RIGHT ? j : 0;
        BlockPos blockPos2 = blockPos;
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
                blockPos2 = blockPos.add(l, 0, i - k);
                break;
            case CLOCKWISE_90:
                blockPos2 = blockPos.add(j - l, 0, k);
                break;
            case CLOCKWISE_180:
                blockPos2 = blockPos.add(i - k, 0, j - l);
                break;
            case NONE:
                blockPos2 = blockPos.add(k, 0, l);
        }

        return blockPos2;
    }

    public StructureBox m_66345204(StructurePlaceSettings structurePlaceSettings, BlockPos blockPos) {
        BlockRotation blockRotation = structurePlaceSettings.getRotation();
        BlockPos blockPos2 = structurePlaceSettings.getPivot();
        BlockPos blockPos3 = this.getSize(blockRotation);
        BlockMirror blockMirror = structurePlaceSettings.getMirror();
        int i = blockPos2.getX();
        int j = blockPos2.getZ();
        int k = blockPos3.getX() - 1;
        int l = blockPos3.getY() - 1;
        int m = blockPos3.getZ() - 1;
        StructureBox structureBox = new StructureBox(0, 0, 0, 0, 0, 0);
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
                structureBox = new StructureBox(i - j, 0, i + j - m, i - j + k, l, i + j);
                break;
            case CLOCKWISE_90:
                structureBox = new StructureBox(i + j - k, 0, j - i, i + j, l, j - i + m);
                break;
            case CLOCKWISE_180:
                structureBox = new StructureBox(i + i - k, 0, j + j - m, i + i, l, j + j);
                break;
            case NONE:
                structureBox = new StructureBox(0, 0, 0, k, l, m);
        }

        switch (blockMirror) {
            case LEFT_RIGHT:
                this.m_99944387(blockRotation, m, k, structureBox, Direction.NORTH, Direction.SOUTH);
                break;
            case FRONT_BACK:
                this.m_99944387(blockRotation, k, m, structureBox, Direction.WEST, Direction.EAST);
            case NONE:
        }

        structureBox.move(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return structureBox;
    }

    private void m_99944387(BlockRotation blockRotation, int i, int j, StructureBox structureBox, Direction direction, Direction direction2) {
        BlockPos blockPos = BlockPos.ORIGIN;
        if (blockRotation == BlockRotation.CLOCKWISE_90 || blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
            blockPos = blockPos.offset(blockRotation.apply(direction), j);
        } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
            blockPos = blockPos.offset(direction2, i);
        } else {
            blockPos = blockPos.offset(direction, i);
        }

        structureBox.move(blockPos.getX(), 0, blockPos.getZ());
    }

    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        if (this.blocks.isEmpty()) {
            nbtCompound.put("blocks", new NbtList());
            nbtCompound.put("palette", new NbtList());
        } else {
            List<StructureTemplate.SimplePalette> list = Lists.newArrayList();
            StructureTemplate.SimplePalette simplePalette = new StructureTemplate.SimplePalette();
            list.add(simplePalette);

            for (int i = 1; i < this.blocks.size(); i++) {
                list.add(new StructureTemplate.SimplePalette());
            }

            NbtList nbtList = new NbtList();
            List<StructureTemplate.StructureBlock> list2 = this.blocks.get(0);

            for (int j = 0; j < list2.size(); j++) {
                StructureTemplate.StructureBlock structureBlock = list2.get(j);
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.put("pos", this.newIntList(structureBlock.pos.getX(), structureBlock.pos.getY(), structureBlock.pos.getZ()));
                int k = simplePalette.idFor(structureBlock.state);
                nbtCompound2.putInt("state", k);
                if (structureBlock.nbt != null) {
                    nbtCompound2.put("nbt", structureBlock.nbt);
                }

                nbtList.add(nbtCompound2);

                for (int l = 1; l < this.blocks.size(); l++) {
                    StructureTemplate.SimplePalette simplePalette2 = list.get(l);
                    simplePalette2.addMapping(this.blocks.get(l).get(j).state, k);
                }
            }

            nbtCompound.put("blocks", nbtList);
            if (list.size() == 1) {
                NbtList nbtList2 = new NbtList();

                for (BlockState blockState : simplePalette) {
                    nbtList2.add(NbtUtils.writeBlockState(blockState));
                }

                nbtCompound.put("palette", nbtList2);
            } else {
                NbtList nbtList3 = new NbtList();

                for (StructureTemplate.SimplePalette simplePalette3 : list) {
                    NbtList nbtList4 = new NbtList();

                    for (BlockState blockState2 : simplePalette3) {
                        nbtList4.add(NbtUtils.writeBlockState(blockState2));
                    }

                    nbtList3.add(nbtList4);
                }

                nbtCompound.put("palettes", nbtList3);
            }
        }

        NbtList nbtList5 = new NbtList();

        for (StructureTemplate.StructureEntity structureEntity : this.entities) {
            NbtCompound nbtCompound3 = new NbtCompound();
            nbtCompound3.put("pos", this.newDoubleList(structureEntity.pos.x, structureEntity.pos.y, structureEntity.pos.z));
            nbtCompound3.put("blockPos", this.newIntList(structureEntity.blockPos.getX(), structureEntity.blockPos.getY(), structureEntity.blockPos.getZ()));
            if (structureEntity.nbt != null) {
                nbtCompound3.put("nbt", structureEntity.nbt);
            }

            nbtList5.add(nbtCompound3);
        }

        nbtCompound.put("entities", nbtList5);
        nbtCompound.put("size", this.newIntList(this.size.getX(), this.size.getY(), this.size.getZ()));
        nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.blocks.clear();
        this.entities.clear();
        NbtList nbtList = nbtCompound.getList("size", 3);
        this.size = new BlockPos(nbtList.getInt(0), nbtList.getInt(1), nbtList.getInt(2));
        NbtList nbtList2 = nbtCompound.getList("blocks", 10);
        if (nbtCompound.contains("palettes", 9)) {
            NbtList nbtList3 = nbtCompound.getList("palettes", 9);

            for (int i = 0; i < nbtList3.size(); i++) {
                this.readPaletteFromNbt(nbtList3.getList(i), nbtList2);
            }
        } else {
            this.readPaletteFromNbt(nbtCompound.getList("palette", 10), nbtList2);
        }

        NbtList nbtList4 = nbtCompound.getList("entities", 10);

        for (int j = 0; j < nbtList4.size(); j++) {
            NbtCompound nbtCompound2 = nbtList4.getCompound(j);
            NbtList nbtList5 = nbtCompound2.getList("pos", 6);
            Vec3d vec3d = new Vec3d(nbtList5.getDouble(0), nbtList5.getDouble(1), nbtList5.getDouble(2));
            NbtList nbtList6 = nbtCompound2.getList("blockPos", 3);
            BlockPos blockPos = new BlockPos(nbtList6.getInt(0), nbtList6.getInt(1), nbtList6.getInt(2));
            if (nbtCompound2.contains("nbt")) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("nbt");
                this.entities.add(new StructureTemplate.StructureEntity(vec3d, blockPos, nbtCompound3));
            }
        }
    }

    private void readPaletteFromNbt(NbtList nbtList, NbtList nbtList2) {
        StructureTemplate.SimplePalette simplePalette = new StructureTemplate.SimplePalette();
        List<StructureTemplate.StructureBlock> list = Lists.newArrayList();

        for (int i = 0; i < nbtList.size(); i++) {
            simplePalette.addMapping(NbtUtils.readBlockState(nbtList.getCompound(i)), i);
        }

        for (int j = 0; j < nbtList2.size(); j++) {
            NbtCompound nbtCompound = nbtList2.getCompound(j);
            NbtList nbtList3 = nbtCompound.getList("pos", 3);
            BlockPos blockPos = new BlockPos(nbtList3.getInt(0), nbtList3.getInt(1), nbtList3.getInt(2));
            BlockState blockState = simplePalette.stateFor(nbtCompound.getInt("state"));
            NbtCompound nbtCompound2;
            if (nbtCompound.contains("nbt")) {
                nbtCompound2 = nbtCompound.getCompound("nbt");
            } else {
                nbtCompound2 = null;
            }

            list.add(new StructureTemplate.StructureBlock(blockPos, blockState, nbtCompound2));
        }

        list.sort(Comparator.comparingInt(structureBlock -> structureBlock.pos.getY()));
        this.blocks.add(list);
    }

    private NbtList newIntList(int... is) {
        NbtList nbtList = new NbtList();

        for (int i : is) {
            nbtList.add(new NbtInt(i));
        }

        return nbtList;
    }

    private NbtList newDoubleList(double... ds) {
        NbtList nbtList = new NbtList();

        for (double d : ds) {
            nbtList.add(new NbtDouble(d));
        }

        return nbtList;
    }

    static class SimplePalette implements Iterable<BlockState> {
        public static final BlockState DEFAULT_STATE = Blocks.AIR.defaultState();
        private final Id2ObjectBiMap<BlockState> states = new Id2ObjectBiMap<>(16);
        private int lastId;

        private SimplePalette() {
        }

        public int idFor(BlockState blockState) {
            int i = this.states.getId(blockState);
            if (i == -1) {
                i = this.lastId++;
                this.states.put(blockState, i);
            }

            return i;
        }

        @Nullable
        public BlockState stateFor(int i) {
            BlockState blockState = this.states.get(i);
            return blockState == null ? DEFAULT_STATE : blockState;
        }

        @Override
        public Iterator<BlockState> iterator() {
            return this.states.iterator();
        }

        public void addMapping(BlockState blockState, int i) {
            this.states.put(blockState, i);
        }
    }

    public static class StructureBlock {
        public final BlockPos pos;
        public final BlockState state;
        public final NbtCompound nbt;

        public StructureBlock(BlockPos blockPos, BlockState blockState, @Nullable NbtCompound nbtCompound) {
            this.pos = blockPos;
            this.state = blockState;
            this.nbt = nbtCompound;
        }

        @Override
        public String toString() {
            return String.format("<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
        }
    }

    public static class StructureEntity {
        public final Vec3d pos;
        public final BlockPos blockPos;
        public final NbtCompound nbt;

        public StructureEntity(Vec3d vec3d, BlockPos blockPos, NbtCompound nbtCompound) {
            this.pos = vec3d;
            this.blockPos = blockPos;
            this.nbt = nbtCompound;
        }
    }
}

