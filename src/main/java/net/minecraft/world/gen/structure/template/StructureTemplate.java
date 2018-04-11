package net.minecraft.world.gen.structure.template;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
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

            for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos4, blockPos5)) {
                BlockPos blockPos6 = mutable.subtract(blockPos4);
                BlockState blockState = world.getBlockState(mutable);
                if (block == null || block != blockState.getBlock()) {
                    BlockEntity blockEntity = world.getBlockEntity(mutable);
                    if (blockEntity != null) {
                        NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
                        nbtCompound.remove("x");
                        nbtCompound.remove("y");
                        nbtCompound.remove("z");
                        list2.add(new StructureTemplate.StructureBlock(blockPos6, blockState, nbtCompound));
                    } else if (!blockState.isSolidRender(world, mutable) && !blockState.isCube()) {
                        list3.add(new StructureTemplate.StructureBlock(blockPos6, blockState, null));
                    } else {
                        list.add(new StructureTemplate.StructureBlock(blockPos6, blockState, null));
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
        List<Entity> list = world.getEntitiesOfType(Entity.class, new Box(blockPos, blockPos2), entityx -> !(entityx instanceof PlayerEntity));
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

    public Map<BlockPos, String> filterBlocks(BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        Map<BlockPos, String> map = Maps.newHashMap();
        StructureBox structureBox = structurePlaceSettings.getBox();

        for (StructureTemplate.StructureBlock structureBlock : structurePlaceSettings.m_12334180(this.blocks, blockPos)) {
            BlockPos blockPos2 = calculateRelativePos(structurePlaceSettings, structureBlock.pos).add(blockPos);
            if (structureBox == null || structureBox.contains(blockPos2)) {
                BlockState blockState = structureBlock.state;
                if (blockState.getBlock() == Blocks.STRUCTURE_BLOCK && structureBlock.nbt != null) {
                    StructureBlockEntity.Mode mode = StructureBlockEntity.Mode.valueOf(structureBlock.nbt.getString("mode"));
                    if (mode == StructureBlockEntity.Mode.DATA) {
                        map.put(blockPos2, structureBlock.nbt.getString("metadata"));
                    }
                }
            }
        }

        return map;
    }

    public BlockPos findConnectionPos(
        StructurePlaceSettings structurePlaceSettings, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings2, BlockPos blockPos2
    ) {
        BlockPos blockPos3 = calculateRelativePos(structurePlaceSettings, blockPos);
        BlockPos blockPos4 = calculateRelativePos(structurePlaceSettings2, blockPos2);
        return blockPos3.subtract(blockPos4);
    }

    public static BlockPos calculateRelativePos(StructurePlaceSettings structurePlaceSettings, BlockPos blockPos) {
        return transform(blockPos, structurePlaceSettings.getMirror(), structurePlaceSettings.getRotation());
    }

    public void placeInChunk(WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        structurePlaceSettings.updateBox();
        this.place(worldAccess, blockPos, structurePlaceSettings);
    }

    public void place(WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        this.place(worldAccess, blockPos, new BlockRotProcessor(blockPos, structurePlaceSettings), structurePlaceSettings, 2);
    }

    public void place(WorldAccess worldAccess, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, int i) {
        this.place(worldAccess, blockPos, new BlockRotProcessor(blockPos, structurePlaceSettings), structurePlaceSettings, i);
    }

    public void place(
        WorldAccess worldAccess, BlockPos blockPos, @Nullable StructureProcessor structureProcessor, StructurePlaceSettings structurePlaceSettings, int i
    ) {
        List<StructureTemplate.StructureBlock> list = structurePlaceSettings.m_12334180(this.blocks, blockPos);
        if ((!list.isEmpty() || !structurePlaceSettings.ignoreEntities() && !this.entities.isEmpty())
            && this.size.getX() >= 1
            && this.size.getY() >= 1
            && this.size.getZ() >= 1) {
            Block block = structurePlaceSettings.getIgnoredBlock();
            StructureBox structureBox = structurePlaceSettings.getBox();
            List<BlockPos> list2 = new ArrayList<>(structurePlaceSettings.keepLiquids() ? list.size() : 0);

            for (StructureTemplate.StructureBlock structureBlock : list) {
                BlockPos blockPos2 = calculateRelativePos(structurePlaceSettings, structureBlock.pos).add(blockPos);
                StructureTemplate.StructureBlock structureBlock2 = structureProcessor != null
                    ? structureProcessor.process(worldAccess, blockPos2, structureBlock)
                    : structureBlock;
                if (structureBlock2 != null) {
                    Block block2 = structureBlock2.state.getBlock();
                    if ((block == null || block != block2)
                        && (!structurePlaceSettings.removeStructureBlocks() || block2 != Blocks.STRUCTURE_BLOCK)
                        && (structureBox == null || structureBox.contains(blockPos2))) {
                        FluidState fluidState = structurePlaceSettings.keepLiquids() ? worldAccess.getFluidState(blockPos2) : null;
                        BlockState blockState = structureBlock2.state.mirror(structurePlaceSettings.getMirror());
                        BlockState blockState2 = blockState.rotate(structurePlaceSettings.getRotation());
                        if (structureBlock2.nbt != null) {
                            BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos2);
                            if (blockEntity instanceof Inventory) {
                                ((Inventory)blockEntity).clear();
                            }

                            worldAccess.setBlockState(blockPos2, Blocks.BARRIER.defaultState(), 4);
                        }

                        if (worldAccess.setBlockState(blockPos2, blockState2, i)) {
                            if (structureBlock2.nbt != null) {
                                BlockEntity blockEntity2 = worldAccess.getBlockEntity(blockPos2);
                                if (blockEntity2 != null) {
                                    structureBlock2.nbt.putInt("x", blockPos2.getX());
                                    structureBlock2.nbt.putInt("y", blockPos2.getY());
                                    structureBlock2.nbt.putInt("z", blockPos2.getZ());
                                    blockEntity2.readNbt(structureBlock2.nbt);
                                    blockEntity2.mirror(structurePlaceSettings.getMirror());
                                    blockEntity2.rotate(structurePlaceSettings.getRotation());
                                }
                            }

                            if (fluidState != null && blockState2.getBlock() instanceof LiquidBlockContainer) {
                                ((LiquidBlockContainer)blockState2.getBlock()).placeLiquid(worldAccess, blockPos2, blockState2, fluidState);
                                if (!fluidState.isFalling()) {
                                    list2.add(blockPos2);
                                }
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
                    FluidState fluidState2 = worldAccess.getFluidState(blockPos3);

                    for (int j = 0; j < directions.length && !fluidState2.isFalling(); j++) {
                        FluidState fluidState3 = worldAccess.getFluidState(blockPos3.offset(directions[j]));
                        if (fluidState3.getHeight() > fluidState2.getHeight() || fluidState3.isFalling() && !fluidState2.isFalling()) {
                            fluidState2 = fluidState3;
                        }
                    }

                    if (fluidState2.isFalling()) {
                        BlockState blockState3 = worldAccess.getBlockState(blockPos3);
                        if (blockState3.getBlock() instanceof LiquidBlockContainer) {
                            ((LiquidBlockContainer)blockState3.getBlock()).placeLiquid(worldAccess, blockPos3, blockState3, fluidState2);
                            bl = true;
                            iterator.remove();
                        }
                    }
                }
            }

            for (StructureTemplate.StructureBlock structureBlock3 : list) {
                if (block == null || block != structureBlock3.state.getBlock()) {
                    BlockPos blockPos4 = calculateRelativePos(structurePlaceSettings, structureBlock3.pos).add(blockPos);
                    if (structureBox == null || structureBox.contains(blockPos4)) {
                        int k = i & -2;
                        BlockState blockState4 = worldAccess.getBlockState(blockPos4);
                        blockState4.updateNeighborShapes(worldAccess, blockPos4, k);
                        blockState4.updateIndirectNeighborShapes(worldAccess, blockPos4, k);
                        worldAccess.onBlockChanged(blockPos4, blockState4.getBlock());
                        if (structureBlock3.nbt != null) {
                            BlockEntity blockEntity3 = worldAccess.getBlockEntity(blockPos4);
                            if (blockEntity3 != null) {
                                blockEntity3.markDirty();
                            }
                        }
                    }
                }
            }

            if (!structurePlaceSettings.ignoreEntities()) {
                this.placeEntities(worldAccess, blockPos, structurePlaceSettings.getMirror(), structurePlaceSettings.getRotation(), structureBox);
            }
        }
    }

    private void placeEntities(
        WorldAccess worldAccess, BlockPos blockPos, BlockMirror blockMirror, BlockRotation blockRotation, @Nullable StructureBox structureBox
    ) {
        for (StructureTemplate.StructureEntity structureEntity : this.entities) {
            BlockPos blockPos2 = transform(structureEntity.blockPos, blockMirror, blockRotation).add(blockPos);
            if (structureBox == null || structureBox.contains(blockPos2)) {
                NbtCompound nbtCompound = structureEntity.nbt;
                Vec3d vec3d = transform(structureEntity.pos, blockMirror, blockRotation);
                Vec3d vec3d2 = vec3d.add(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                NbtList nbtList = new NbtList();
                nbtList.addElement(new NbtDouble(vec3d2.x));
                nbtList.addElement(new NbtDouble(vec3d2.y));
                nbtList.addElement(new NbtDouble(vec3d2.z));
                nbtCompound.put("Pos", nbtList);
                nbtCompound.putUuid("UUID", UUID.randomUUID());

                Entity entity;
                try {
                    entity = EntityType.create(nbtCompound, worldAccess.getWorld());
                } catch (Exception exception) {
                    entity = null;
                }

                if (entity != null) {
                    float f = entity.mirror(blockMirror);
                    f += entity.yaw - entity.rotate(blockRotation);
                    entity.setPositionAndAngles(vec3d2.x, vec3d2.y, vec3d2.z, f, entity.pitch);
                    worldAccess.addEntity(entity);
                }
            }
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

    public static BlockPos transform(BlockPos blockPos, BlockMirror blockMirror, BlockRotation blockRotation) {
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

        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
                return new BlockPos(k, j, -i);
            case CLOCKWISE_90:
                return new BlockPos(-k, j, i);
            case CLOCKWISE_180:
                return new BlockPos(-i, j, -k);
            default:
                return bl ? new BlockPos(i, j, k) : blockPos;
        }
    }

    private static Vec3d transform(Vec3d vec3d, BlockMirror blockMirror, BlockRotation blockRotation) {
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

        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
                return new Vec3d(f, e, 1.0 - d);
            case CLOCKWISE_90:
                return new Vec3d(1.0 - f, e, d);
            case CLOCKWISE_180:
                return new Vec3d(1.0 - d, e, 1.0 - f);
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

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.STRUCTURE, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (nbtCompound.contains("entities", 9)) {
                    NbtList nbtList = nbtCompound.getList("entities", 10);

                    for (int j = 0; j < nbtList.size(); j++) {
                        NbtCompound nbtCompound2 = (NbtCompound)nbtList.getElement(j);
                        if (nbtCompound2.contains("nbt", 10)) {
                            nbtCompound2.put("nbt", dataFixer.run(References.ENTITY, nbtCompound2.getCompound("nbt"), i));
                        }
                    }
                }

                if (nbtCompound.contains("blocks", 9)) {
                    NbtList nbtList2 = nbtCompound.getList("blocks", 10);

                    for (int k = 0; k < nbtList2.size(); k++) {
                        NbtCompound nbtCompound3 = (NbtCompound)nbtList2.getElement(k);
                        if (nbtCompound3.contains("nbt", 10)) {
                            nbtCompound3.put("nbt", dataFixer.run(References.BLOCK_ENTITY, nbtCompound3.getCompound("nbt"), i));
                        }
                    }
                }

                if (nbtCompound.contains("palette", 9)) {
                    NbtList nbtList3 = nbtCompound.getList("palette", 10);

                    for (int l = 0; l < nbtList3.size(); l++) {
                        nbtList3.setElement(l, dataFixer.run(References.BLOCK_STATE_PALETTE, nbtList3.getCompound(l), i));
                    }
                }

                return nbtCompound;
            }
        });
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

                nbtList.addElement(nbtCompound2);

                for (int l = 1; l < this.blocks.size(); l++) {
                    StructureTemplate.SimplePalette simplePalette2 = list.get(l);
                    simplePalette2.addMapping(this.blocks.get(j).get(j).state, k);
                }
            }

            nbtCompound.put("blocks", nbtList);
            if (list.size() == 1) {
                NbtList nbtList2 = new NbtList();

                for (BlockState blockState : simplePalette) {
                    nbtList2.addElement(NbtUtils.writeBlockState(new NbtCompound(), blockState));
                }

                nbtCompound.put("palette", nbtList2);
            } else {
                NbtList nbtList3 = new NbtList();

                for (StructureTemplate.SimplePalette simplePalette3 : list) {
                    NbtList nbtList4 = new NbtList();

                    for (BlockState blockState2 : simplePalette3) {
                        nbtList4.addElement(NbtUtils.writeBlockState(new NbtCompound(), blockState2));
                    }

                    nbtList3.addElement(nbtList4);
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

            nbtList5.addElement(nbtCompound3);
        }

        nbtCompound.put("entities", nbtList5);
        nbtCompound.put("size", this.newIntList(this.size.getX(), this.size.getY(), this.size.getZ()));
        nbtCompound.putString("author", this.author);
        nbtCompound.putInt("DataVersion", 1482);
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.blocks.clear();
        this.entities.clear();
        NbtList nbtList = nbtCompound.getList("size", 3);
        this.size = new BlockPos(nbtList.getInt(0), nbtList.getInt(1), nbtList.getInt(2));
        this.author = nbtCompound.getString("author");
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
        List<StructureTemplate.StructureBlock> list = new ArrayList<>();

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

        this.blocks.add(list);
    }

    private NbtList newIntList(int... is) {
        NbtList nbtList = new NbtList();

        for (int i : is) {
            nbtList.addElement(new NbtInt(i));
        }

        return nbtList;
    }

    private NbtList newDoubleList(double... ds) {
        NbtList nbtList = new NbtList();

        for (double d : ds) {
            nbtList.addElement(new NbtDouble(d));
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

