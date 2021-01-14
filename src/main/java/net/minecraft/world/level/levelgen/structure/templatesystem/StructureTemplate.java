package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.IdMapper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class StructureTemplate {
    private final List<StructureTemplate.Palette> palettes = Lists.newArrayList();
    private final List<StructureTemplate.StructureEntityInfo> entityInfoList = Lists.newArrayList();
    private BlockPos size = BlockPos.ZERO;
    private String author = "?";

    public BlockPos getSize() {
        return this.size;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthor() {
        return this.author;
    }

    public void fillFromWorld(Level level, BlockPos blockPos, BlockPos blockPos2, boolean bl, @Nullable Block block) {
        if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
            BlockPos blockPos3 = blockPos.offset(blockPos2).offset(-1, -1, -1);
            List<StructureTemplate.StructureBlockInfo> list = Lists.newArrayList();
            List<StructureTemplate.StructureBlockInfo> list2 = Lists.newArrayList();
            List<StructureTemplate.StructureBlockInfo> list3 = Lists.newArrayList();
            BlockPos blockPos4 = new BlockPos(
                Math.min(blockPos.getX(), blockPos3.getX()), Math.min(blockPos.getY(), blockPos3.getY()), Math.min(blockPos.getZ(), blockPos3.getZ())
            );
            BlockPos blockPos5 = new BlockPos(
                Math.max(blockPos.getX(), blockPos3.getX()), Math.max(blockPos.getY(), blockPos3.getY()), Math.max(blockPos.getZ(), blockPos3.getZ())
            );
            this.size = blockPos2;

            for (BlockPos blockPos6 : BlockPos.betweenClosed(blockPos4, blockPos5)) {
                BlockPos blockPos7 = blockPos6.subtract(blockPos4);
                BlockState blockState = level.getBlockState(blockPos6);
                if (block == null || block != blockState.getBlock()) {
                    BlockEntity blockEntity = level.getBlockEntity(blockPos6);
                    StructureTemplate.StructureBlockInfo structureBlockInfo;
                    if (blockEntity != null) {
                        CompoundTag compoundTag = blockEntity.save(new CompoundTag());
                        compoundTag.remove("x");
                        compoundTag.remove("y");
                        compoundTag.remove("z");
                        structureBlockInfo = new StructureTemplate.StructureBlockInfo(blockPos7, blockState, compoundTag.copy());
                    } else {
                        structureBlockInfo = new StructureTemplate.StructureBlockInfo(blockPos7, blockState, null);
                    }

                    addToLists(structureBlockInfo, list, list2, list3);
                }
            }

            List<StructureTemplate.StructureBlockInfo> list4 = buildInfoList(list, list2, list3);
            this.palettes.clear();
            this.palettes.add(new StructureTemplate.Palette(list4));
            if (bl) {
                this.fillEntityList(level, blockPos4, blockPos5.offset(1, 1, 1));
            } else {
                this.entityInfoList.clear();
            }
        }
    }

    private static void addToLists(
        StructureTemplate.StructureBlockInfo blockInfo,
        List<StructureTemplate.StructureBlockInfo> specialBlocks,
        List<StructureTemplate.StructureBlockInfo> blocksWithTag,
        List<StructureTemplate.StructureBlockInfo> normalBlocks
    ) {
        if (blockInfo.nbt != null) {
            blocksWithTag.add(blockInfo);
        } else if (!blockInfo.state.getBlock().hasDynamicShape() && blockInfo.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            specialBlocks.add(blockInfo);
        } else {
            normalBlocks.add(blockInfo);
        }
    }

    private static List<StructureTemplate.StructureBlockInfo> buildInfoList(
        List<StructureTemplate.StructureBlockInfo> specialBlocks,
        List<StructureTemplate.StructureBlockInfo> blocksWithTag,
        List<StructureTemplate.StructureBlockInfo> normalBlocks
    ) {
        Comparator<StructureTemplate.StructureBlockInfo> comparator = Comparator.<StructureTemplate.StructureBlockInfo>comparingInt(
                structureBlockInfo -> structureBlockInfo.pos.getY()
            )
            .thenComparingInt(structureBlockInfo -> structureBlockInfo.pos.getX())
            .thenComparingInt(structureBlockInfo -> structureBlockInfo.pos.getZ());
        specialBlocks.sort(comparator);
        normalBlocks.sort(comparator);
        blocksWithTag.sort(comparator);
        List<StructureTemplate.StructureBlockInfo> list = Lists.newArrayList();
        list.addAll(specialBlocks);
        list.addAll(normalBlocks);
        list.addAll(blocksWithTag);
        return list;
    }

    /**
     * takes blocks from the world and puts the data them into this template
     */
    private void fillEntityList(Level level, BlockPos startPos, BlockPos endPos) {
        List<Entity> list = level.getEntitiesOfClass(Entity.class, new AABB(startPos, endPos), entityx -> !(entityx instanceof Player));
        this.entityInfoList.clear();

        for (Entity entity : list) {
            Vec3 vec3 = new Vec3(entity.getX() - startPos.getX(), entity.getY() - startPos.getY(), entity.getZ() - startPos.getZ());
            CompoundTag compoundTag = new CompoundTag();
            entity.save(compoundTag);
            BlockPos blockPos;
            if (entity instanceof Painting) {
                blockPos = ((Painting)entity).getPos().subtract(startPos);
            } else {
                blockPos = new BlockPos(vec3);
            }

            this.entityInfoList.add(new StructureTemplate.StructureEntityInfo(vec3, blockPos, compoundTag.copy()));
        }
    }

    public List<StructureTemplate.StructureBlockInfo> filterBlocks(BlockPos pos, StructurePlaceSettings settings, Block block) {
        return this.filterBlocks(pos, settings, block, true);
    }

    public List<StructureTemplate.StructureBlockInfo> filterBlocks(BlockPos pos, StructurePlaceSettings settings, Block block, boolean relativePosition) {
        List<StructureTemplate.StructureBlockInfo> list = Lists.newArrayList();
        BoundingBox boundingBox = settings.getBoundingBox();
        if (this.palettes.isEmpty()) {
            return Collections.emptyList();
        }

        for (StructureTemplate.StructureBlockInfo structureBlockInfo : settings.getRandomPalette(this.palettes, pos).blocks(block)) {
            BlockPos blockPos = relativePosition ? calculateRelativePosition(settings, structureBlockInfo.pos).offset(pos) : structureBlockInfo.pos;
            if (boundingBox == null || boundingBox.isInside(blockPos)) {
                list.add(new StructureTemplate.StructureBlockInfo(blockPos, structureBlockInfo.state.rotate(settings.getRotation()), structureBlockInfo.nbt));
            }
        }

        return list;
    }

    public BlockPos calculateConnectedPosition(StructurePlaceSettings decorator, BlockPos blockPos, StructurePlaceSettings settings, BlockPos blockPos2) {
        BlockPos blockPos3 = calculateRelativePosition(decorator, blockPos);
        BlockPos blockPos4 = calculateRelativePosition(settings, blockPos2);
        return blockPos3.subtract(blockPos4);
    }

    public static BlockPos calculateRelativePosition(StructurePlaceSettings decorator, BlockPos pos) {
        return transform(pos, decorator.getMirror(), decorator.getRotation(), decorator.getRotationPivot());
    }

    public void placeInWorldChunk(ServerLevelAccessor serverLevelAccessor, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Random random) {
        structurePlaceSettings.updateBoundingBoxFromChunkPos();
        this.placeInWorld(serverLevelAccessor, blockPos, structurePlaceSettings, random);
    }

    public void placeInWorld(ServerLevelAccessor serverLevelAccessor, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Random random) {
        this.placeInWorld(serverLevelAccessor, blockPos, blockPos, structurePlaceSettings, random, 2);
    }

    public boolean placeInWorld(
        ServerLevelAccessor serverLevel, BlockPos blockPos, BlockPos blockPos2, StructurePlaceSettings settings, Random random, int flags
    ) {
        if (this.palettes.isEmpty()) {
            return false;
        }

        List<StructureTemplate.StructureBlockInfo> list = settings.getRandomPalette(this.palettes, blockPos).blocks();
        if ((!list.isEmpty() || !settings.isIgnoreEntities() && !this.entityInfoList.isEmpty())
            && this.size.getX() >= 1
            && this.size.getY() >= 1
            && this.size.getZ() >= 1) {
            BoundingBox boundingBox = settings.getBoundingBox();
            List<BlockPos> list2 = Lists.newArrayListWithCapacity(settings.shouldKeepLiquids() ? list.size() : 0);
            List<Pair<BlockPos, CompoundTag>> list3 = Lists.newArrayListWithCapacity(list.size());
            int i = Integer.MAX_VALUE;
            int j = Integer.MAX_VALUE;
            int k = Integer.MAX_VALUE;
            int l = Integer.MIN_VALUE;
            int m = Integer.MIN_VALUE;
            int n = Integer.MIN_VALUE;

            for (StructureTemplate.StructureBlockInfo structureBlockInfo : processBlockInfos(serverLevel, blockPos, blockPos2, settings, list)) {
                BlockPos blockPos3 = structureBlockInfo.pos;
                if (boundingBox == null || boundingBox.isInside(blockPos3)) {
                    FluidState fluidState = settings.shouldKeepLiquids() ? serverLevel.getFluidState(blockPos3) : null;
                    BlockState blockState = structureBlockInfo.state.mirror(settings.getMirror()).rotate(settings.getRotation());
                    if (structureBlockInfo.nbt != null) {
                        BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos3);
                        Clearable.tryClear(blockEntity);
                        serverLevel.setBlock(blockPos3, Blocks.BARRIER.defaultBlockState(), 20);
                    }

                    if (serverLevel.setBlock(blockPos3, blockState, flags)) {
                        i = Math.min(i, blockPos3.getX());
                        j = Math.min(j, blockPos3.getY());
                        k = Math.min(k, blockPos3.getZ());
                        l = Math.max(l, blockPos3.getX());
                        m = Math.max(m, blockPos3.getY());
                        n = Math.max(n, blockPos3.getZ());
                        list3.add(Pair.of(blockPos3, structureBlockInfo.nbt));
                        if (structureBlockInfo.nbt != null) {
                            BlockEntity blockEntity2 = serverLevel.getBlockEntity(blockPos3);
                            if (blockEntity2 != null) {
                                structureBlockInfo.nbt.putInt("x", blockPos3.getX());
                                structureBlockInfo.nbt.putInt("y", blockPos3.getY());
                                structureBlockInfo.nbt.putInt("z", blockPos3.getZ());
                                if (blockEntity2 instanceof RandomizableContainerBlockEntity) {
                                    structureBlockInfo.nbt.putLong("LootTableSeed", random.nextLong());
                                }

                                blockEntity2.load(structureBlockInfo.state, structureBlockInfo.nbt);
                                blockEntity2.mirror(settings.getMirror());
                                blockEntity2.rotate(settings.getRotation());
                            }
                        }

                        if (fluidState != null && blockState.getBlock() instanceof LiquidBlockContainer) {
                            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(serverLevel, blockPos3, blockState, fluidState);
                            if (!fluidState.isSource()) {
                                list2.add(blockPos3);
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
                    BlockPos blockPos4 = iterator.next();
                    BlockPos blockPos5 = blockPos4;
                    FluidState fluidState2 = serverLevel.getFluidState(blockPos5);

                    for (int o = 0; o < directions.length && !fluidState2.isSource(); o++) {
                        BlockPos blockPos6 = blockPos5.relative(directions[o]);
                        FluidState fluidState3 = serverLevel.getFluidState(blockPos6);
                        if (fluidState3.getHeight(serverLevel, blockPos6) > fluidState2.getHeight(serverLevel, blockPos5)
                            || fluidState3.isSource() && !fluidState2.isSource()) {
                            fluidState2 = fluidState3;
                            blockPos5 = blockPos6;
                        }
                    }

                    if (fluidState2.isSource()) {
                        BlockState blockState2 = serverLevel.getBlockState(blockPos4);
                        Block block = blockState2.getBlock();
                        if (block instanceof LiquidBlockContainer) {
                            ((LiquidBlockContainer)block).placeLiquid(serverLevel, blockPos4, blockState2, fluidState2);
                            bl = true;
                            iterator.remove();
                        }
                    }
                }
            }

            if (i <= l) {
                if (!settings.getKnownShape()) {
                    DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(l - i + 1, m - j + 1, n - k + 1);
                    int p = i;
                    int q = j;
                    int r = k;

                    for (Pair<BlockPos, CompoundTag> pair : list3) {
                        BlockPos blockPos7 = pair.getFirst();
                        discreteVoxelShape.setFull(blockPos7.getX() - p, blockPos7.getY() - q, blockPos7.getZ() - r, true, true);
                    }

                    updateShapeAtEdge(serverLevel, flags, discreteVoxelShape, p, q, r);
                }

                for (Pair<BlockPos, CompoundTag> pair2 : list3) {
                    BlockPos blockPos8 = pair2.getFirst();
                    if (!settings.getKnownShape()) {
                        BlockState blockState3 = serverLevel.getBlockState(blockPos8);
                        BlockState blockState4 = Block.updateFromNeighbourShapes(blockState3, serverLevel, blockPos8);
                        if (blockState3 != blockState4) {
                            serverLevel.setBlock(blockPos8, blockState4, flags & -2 | 16);
                        }

                        serverLevel.blockUpdated(blockPos8, blockState4.getBlock());
                    }

                    if (pair2.getSecond() != null) {
                        BlockEntity blockEntity3 = serverLevel.getBlockEntity(blockPos8);
                        if (blockEntity3 != null) {
                            blockEntity3.setChanged();
                        }
                    }
                }
            }

            if (!settings.isIgnoreEntities()) {
                this.placeEntities(
                    serverLevel,
                    blockPos,
                    settings.getMirror(),
                    settings.getRotation(),
                    settings.getRotationPivot(),
                    boundingBox,
                    settings.shouldFinalizeEntities()
                );
            }

            return true;
        } else {
            return false;
        }
    }

    public static void updateShapeAtEdge(LevelAccessor level, int i, DiscreteVoxelShape voxelShapePart, int x, int y, int z) {
        voxelShapePart.forAllFaces((direction, m, n, o) -> {
            BlockPos blockPos = new BlockPos(x + m, y + n, z + o);
            BlockPos blockPos2 = blockPos.relative(direction);
            BlockState blockState = level.getBlockState(blockPos);
            BlockState blockState2 = level.getBlockState(blockPos2);
            BlockState blockState3 = blockState.updateShape(direction, blockState2, level, blockPos, blockPos2);
            if (blockState != blockState3) {
                level.setBlock(blockPos, blockState3, i & -2);
            }

            BlockState blockState4 = blockState2.updateShape(direction.getOpposite(), blockState3, level, blockPos2, blockPos);
            if (blockState2 != blockState4) {
                level.setBlock(blockPos2, blockState4, i & -2);
            }
        });
    }

    public static List<StructureTemplate.StructureBlockInfo> processBlockInfos(
        LevelAccessor level, BlockPos blockPos, BlockPos blockPos2, StructurePlaceSettings settings, List<StructureTemplate.StructureBlockInfo> blockInfoList
    ) {
        List<StructureTemplate.StructureBlockInfo> list = Lists.newArrayList();

        for (StructureTemplate.StructureBlockInfo structureBlockInfo : blockInfoList) {
            BlockPos blockPos3 = calculateRelativePosition(settings, structureBlockInfo.pos).offset(blockPos);
            StructureTemplate.StructureBlockInfo structureBlockInfo2 = new StructureTemplate.StructureBlockInfo(
                blockPos3, structureBlockInfo.state, structureBlockInfo.nbt != null ? structureBlockInfo.nbt.copy() : null
            );
            Iterator<StructureProcessor> iterator = settings.getProcessors().iterator();

            while (structureBlockInfo2 != null && iterator.hasNext()) {
                structureBlockInfo2 = iterator.next().processBlock(level, blockPos, blockPos2, structureBlockInfo, structureBlockInfo2, settings);
            }

            if (structureBlockInfo2 != null) {
                list.add(structureBlockInfo2);
            }
        }

        return list;
    }

    private void placeEntities(
        ServerLevelAccessor serverLevel,
        BlockPos blockPos,
        Mirror mirror,
        Rotation rotation,
        BlockPos blockPos2,
        @Nullable BoundingBox boundingBox,
        boolean withEntities
    ) {
        for (StructureTemplate.StructureEntityInfo structureEntityInfo : this.entityInfoList) {
            BlockPos blockPos3 = transform(structureEntityInfo.blockPos, mirror, rotation, blockPos2).offset(blockPos);
            if (boundingBox == null || boundingBox.isInside(blockPos3)) {
                CompoundTag compoundTag = structureEntityInfo.nbt.copy();
                Vec3 vec3 = transform(structureEntityInfo.pos, mirror, rotation, blockPos2);
                Vec3 vec32 = vec3.add(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                ListTag listTag = new ListTag();
                listTag.add(DoubleTag.valueOf(vec32.x));
                listTag.add(DoubleTag.valueOf(vec32.y));
                listTag.add(DoubleTag.valueOf(vec32.z));
                compoundTag.put("Pos", listTag);
                compoundTag.remove("UUID");
                createEntityIgnoreException(serverLevel, compoundTag)
                    .ifPresent(
                        entity -> {
                            float f = entity.mirror(mirror);
                            f += entity.yRot - entity.rotate(rotation);
                            entity.moveTo(vec32.x, vec32.y, vec32.z, f, entity.xRot);
                            if (withEntities && entity instanceof Mob) {
                                ((Mob)entity)
                                    .finalizeSpawn(
                                        serverLevel, serverLevel.getCurrentDifficultyAt(new BlockPos(vec32)), MobSpawnType.STRUCTURE, null, compoundTag
                                    );
                            }

                            serverLevel.addFreshEntityWithPassengers(entity);
                        }
                    );
            }
        }
    }

    private static Optional<Entity> createEntityIgnoreException(ServerLevelAccessor level, CompoundTag tag) {
        try {
            return EntityType.create(tag, level.getLevel());
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    public BlockPos getSize(Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                return new BlockPos(this.size.getZ(), this.size.getY(), this.size.getX());
            default:
                return this.size;
        }
    }

    public static BlockPos transform(BlockPos targetPos, Mirror mirror, Rotation rotation, BlockPos offset) {
        int i = targetPos.getX();
        int j = targetPos.getY();
        int k = targetPos.getZ();
        boolean bl = true;
        switch (mirror) {
            case LEFT_RIGHT:
                k = -k;
                break;
            case FRONT_BACK:
                i = -i;
                break;
            default:
                bl = false;
        }

        int l = offset.getX();
        int m = offset.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                return new BlockPos(l - m + k, j, l + m - i);
            case CLOCKWISE_90:
                return new BlockPos(l + m - k, j, m - l + i);
            case CLOCKWISE_180:
                return new BlockPos(l + l - i, j, m + m - k);
            default:
                return bl ? new BlockPos(i, j, k) : targetPos;
        }
    }

    public static Vec3 transform(Vec3 target, Mirror mirror, Rotation rotation, BlockPos centerOffset) {
        double d = target.x;
        double e = target.y;
        double f = target.z;
        boolean bl = true;
        switch (mirror) {
            case LEFT_RIGHT:
                f = 1.0 - f;
                break;
            case FRONT_BACK:
                d = 1.0 - d;
                break;
            default:
                bl = false;
        }

        int i = centerOffset.getX();
        int j = centerOffset.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                return new Vec3(i - j + f, e, i + j + 1 - d);
            case CLOCKWISE_90:
                return new Vec3(i + j + 1 - f, e, j - i + d);
            case CLOCKWISE_180:
                return new Vec3(i + i + 1 - d, e, j + j + 1 - f);
            default:
                return bl ? new Vec3(d, e, f) : target;
        }
    }

    public BlockPos getZeroPositionWithTransform(BlockPos targetPos, Mirror mirror, Rotation rotation) {
        return getZeroPositionWithTransform(targetPos, mirror, rotation, this.getSize().getX(), this.getSize().getZ());
    }

    public static BlockPos getZeroPositionWithTransform(BlockPos pos, Mirror mirror, Rotation rotation, int sizeX, int sizeZ) {
        sizeX--;
        sizeZ--;
        int i = mirror == Mirror.FRONT_BACK ? sizeX : 0;
        int j = mirror == Mirror.LEFT_RIGHT ? sizeZ : 0;
        BlockPos blockPos = pos;
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                blockPos = pos.offset(j, 0, sizeX - i);
                break;
            case CLOCKWISE_90:
                blockPos = pos.offset(sizeZ - j, 0, i);
                break;
            case CLOCKWISE_180:
                blockPos = pos.offset(sizeX - i, 0, sizeZ - j);
                break;
            case NONE:
                blockPos = pos.offset(i, 0, j);
        }

        return blockPos;
    }

    public BoundingBox getBoundingBox(StructurePlaceSettings settings, BlockPos startPos) {
        return this.getBoundingBox(startPos, settings.getRotation(), settings.getRotationPivot(), settings.getMirror());
    }

    public BoundingBox getBoundingBox(BlockPos startPos, Rotation rotation, BlockPos pivotPos, Mirror mirror) {
        BlockPos blockPos = this.getSize(rotation);
        int i = pivotPos.getX();
        int j = pivotPos.getZ();
        int k = blockPos.getX() - 1;
        int l = blockPos.getY() - 1;
        int m = blockPos.getZ() - 1;
        BoundingBox boundingBox = new BoundingBox(0, 0, 0, 0, 0, 0);
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                boundingBox = new BoundingBox(i - j, 0, i + j - m, i - j + k, l, i + j);
                break;
            case CLOCKWISE_90:
                boundingBox = new BoundingBox(i + j - k, 0, j - i, i + j, l, j - i + m);
                break;
            case CLOCKWISE_180:
                boundingBox = new BoundingBox(i + i - k, 0, j + j - m, i + i, l, j + j);
                break;
            case NONE:
                boundingBox = new BoundingBox(0, 0, 0, k, l, m);
        }

        switch (mirror) {
            case LEFT_RIGHT:
                this.mirrorAABB(rotation, m, k, boundingBox, Direction.NORTH, Direction.SOUTH);
                break;
            case FRONT_BACK:
                this.mirrorAABB(rotation, k, m, boundingBox, Direction.WEST, Direction.EAST);
            case NONE:
        }

        boundingBox.move(startPos.getX(), startPos.getY(), startPos.getZ());
        return boundingBox;
    }

    private void mirrorAABB(Rotation rotation, int i, int j, BoundingBox boundingBox, Direction direction, Direction direction2) {
        BlockPos blockPos = BlockPos.ZERO;
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            blockPos = blockPos.relative(rotation.rotate(direction), j);
        } else if (rotation == Rotation.CLOCKWISE_180) {
            blockPos = blockPos.relative(direction2, i);
        } else {
            blockPos = blockPos.relative(direction, i);
        }

        boundingBox.move(blockPos.getX(), 0, blockPos.getZ());
    }

    public CompoundTag save(CompoundTag tag) {
        if (this.palettes.isEmpty()) {
            tag.put("blocks", new ListTag());
            tag.put("palette", new ListTag());
        } else {
            List<StructureTemplate.SimplePalette> list = Lists.newArrayList();
            StructureTemplate.SimplePalette simplePalette = new StructureTemplate.SimplePalette();
            list.add(simplePalette);

            for (int i = 1; i < this.palettes.size(); i++) {
                list.add(new StructureTemplate.SimplePalette());
            }

            ListTag listTag = new ListTag();
            List<StructureTemplate.StructureBlockInfo> list2 = this.palettes.get(0).blocks();

            for (int j = 0; j < list2.size(); j++) {
                StructureTemplate.StructureBlockInfo structureBlockInfo = list2.get(j);
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.put("pos", this.newIntegerList(structureBlockInfo.pos.getX(), structureBlockInfo.pos.getY(), structureBlockInfo.pos.getZ()));
                int k = simplePalette.idFor(structureBlockInfo.state);
                compoundTag.putInt("state", k);
                if (structureBlockInfo.nbt != null) {
                    compoundTag.put("nbt", structureBlockInfo.nbt);
                }

                listTag.add(compoundTag);

                for (int l = 1; l < this.palettes.size(); l++) {
                    StructureTemplate.SimplePalette simplePalette2 = list.get(l);
                    simplePalette2.addMapping(this.palettes.get(l).blocks().get(j).state, k);
                }
            }

            tag.put("blocks", listTag);
            if (list.size() == 1) {
                ListTag listTag2 = new ListTag();

                for (BlockState blockState : simplePalette) {
                    listTag2.add(NbtUtils.writeBlockState(blockState));
                }

                tag.put("palette", listTag2);
            } else {
                ListTag listTag3 = new ListTag();

                for (StructureTemplate.SimplePalette simplePalette3 : list) {
                    ListTag listTag4 = new ListTag();

                    for (BlockState blockState2 : simplePalette3) {
                        listTag4.add(NbtUtils.writeBlockState(blockState2));
                    }

                    listTag3.add(listTag4);
                }

                tag.put("palettes", listTag3);
            }
        }

        ListTag listTag5 = new ListTag();

        for (StructureTemplate.StructureEntityInfo structureEntityInfo : this.entityInfoList) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.put("pos", this.newDoubleList(structureEntityInfo.pos.x, structureEntityInfo.pos.y, structureEntityInfo.pos.z));
            compoundTag2.put(
                "blockPos", this.newIntegerList(structureEntityInfo.blockPos.getX(), structureEntityInfo.blockPos.getY(), structureEntityInfo.blockPos.getZ())
            );
            if (structureEntityInfo.nbt != null) {
                compoundTag2.put("nbt", structureEntityInfo.nbt);
            }

            listTag5.add(compoundTag2);
        }

        tag.put("entities", listTag5);
        tag.put("size", this.newIntegerList(this.size.getX(), this.size.getY(), this.size.getZ()));
        tag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        return tag;
    }

    public void load(CompoundTag tag) {
        this.palettes.clear();
        this.entityInfoList.clear();
        ListTag listTag = tag.getList("size", 3);
        this.size = new BlockPos(listTag.getInt(0), listTag.getInt(1), listTag.getInt(2));
        ListTag listTag2 = tag.getList("blocks", 10);
        if (tag.contains("palettes", 9)) {
            ListTag listTag3 = tag.getList("palettes", 9);

            for (int i = 0; i < listTag3.size(); i++) {
                this.loadPalette(listTag3.getList(i), listTag2);
            }
        } else {
            this.loadPalette(tag.getList("palette", 10), listTag2);
        }

        ListTag listTag4 = tag.getList("entities", 10);

        for (int j = 0; j < listTag4.size(); j++) {
            CompoundTag compoundTag = listTag4.getCompound(j);
            ListTag listTag5 = compoundTag.getList("pos", 6);
            Vec3 vec3 = new Vec3(listTag5.getDouble(0), listTag5.getDouble(1), listTag5.getDouble(2));
            ListTag listTag6 = compoundTag.getList("blockPos", 3);
            BlockPos blockPos = new BlockPos(listTag6.getInt(0), listTag6.getInt(1), listTag6.getInt(2));
            if (compoundTag.contains("nbt")) {
                CompoundTag compoundTag2 = compoundTag.getCompound("nbt");
                this.entityInfoList.add(new StructureTemplate.StructureEntityInfo(vec3, blockPos, compoundTag2));
            }
        }
    }

    private void loadPalette(ListTag palletesNBT, ListTag blocksNBT) {
        StructureTemplate.SimplePalette simplePalette = new StructureTemplate.SimplePalette();

        for (int i = 0; i < palletesNBT.size(); i++) {
            simplePalette.addMapping(NbtUtils.readBlockState(palletesNBT.getCompound(i)), i);
        }

        List<StructureTemplate.StructureBlockInfo> list = Lists.newArrayList();
        List<StructureTemplate.StructureBlockInfo> list2 = Lists.newArrayList();
        List<StructureTemplate.StructureBlockInfo> list3 = Lists.newArrayList();

        for (int j = 0; j < blocksNBT.size(); j++) {
            CompoundTag compoundTag = blocksNBT.getCompound(j);
            ListTag listTag = compoundTag.getList("pos", 3);
            BlockPos blockPos = new BlockPos(listTag.getInt(0), listTag.getInt(1), listTag.getInt(2));
            BlockState blockState = simplePalette.stateFor(compoundTag.getInt("state"));
            CompoundTag compoundTag2;
            if (compoundTag.contains("nbt")) {
                compoundTag2 = compoundTag.getCompound("nbt");
            } else {
                compoundTag2 = null;
            }

            StructureTemplate.StructureBlockInfo structureBlockInfo = new StructureTemplate.StructureBlockInfo(blockPos, blockState, compoundTag2);
            addToLists(structureBlockInfo, list, list2, list3);
        }

        List<StructureTemplate.StructureBlockInfo> list4 = buildInfoList(list, list2, list3);
        this.palettes.add(new StructureTemplate.Palette(list4));
    }

    private ListTag newIntegerList(int... values) {
        ListTag listTag = new ListTag();

        for (int i : values) {
            listTag.add(IntTag.valueOf(i));
        }

        return listTag;
    }

    private ListTag newDoubleList(double... values) {
        ListTag listTag = new ListTag();

        for (double d : values) {
            listTag.add(DoubleTag.valueOf(d));
        }

        return listTag;
    }

    public static final class Palette {
        private final List<StructureTemplate.StructureBlockInfo> blocks;
        private final Map<Block, List<StructureTemplate.StructureBlockInfo>> cache = Maps.newHashMap();

        private Palette(List<StructureTemplate.StructureBlockInfo> blocks) {
            this.blocks = blocks;
        }

        public List<StructureTemplate.StructureBlockInfo> blocks() {
            return this.blocks;
        }

        public List<StructureTemplate.StructureBlockInfo> blocks(Block block) {
            return this.cache
                .computeIfAbsent(
                    block, blockx -> this.blocks.stream().filter(structureBlockInfo -> structureBlockInfo.state.is(blockx)).collect(Collectors.toList())
                );
        }
    }

    static class SimplePalette implements Iterable<BlockState> {
        public static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        private final IdMapper<BlockState> ids = new IdMapper<>(16);
        private int lastId;

        private SimplePalette() {
        }

        public int idFor(BlockState state) {
            int i = this.ids.getId(state);
            if (i == -1) {
                i = this.lastId++;
                this.ids.addMapping(state, i);
            }

            return i;
        }

        @Nullable
        public BlockState stateFor(int id) {
            BlockState blockState = this.ids.byId(id);
            return blockState == null ? DEFAULT_BLOCK_STATE : blockState;
        }

        @Override
        public Iterator<BlockState> iterator() {
            return this.ids.iterator();
        }

        public void addMapping(BlockState state, int id) {
            this.ids.addMapping(state, id);
        }
    }

    public static class StructureBlockInfo {
        public final BlockPos pos;
        public final BlockState state;
        public final CompoundTag nbt;

        public StructureBlockInfo(BlockPos pos, BlockState state, @Nullable CompoundTag nbt) {
            this.pos = pos;
            this.state = state;
            this.nbt = nbt;
        }

        @Override
        public String toString() {
            return String.format("<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
        }
    }

    public static class StructureEntityInfo {
        public final Vec3 pos;
        public final BlockPos blockPos;
        public final CompoundTag nbt;

        public StructureEntityInfo(Vec3 pos, BlockPos blockPos, CompoundTag nbt) {
            this.pos = pos;
            this.blockPos = blockPos;
            this.nbt = nbt;
        }
    }
}

