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
import net.minecraft.world.entity.SpawnGroupData;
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
    private final List<Palette> palettes = Lists.newArrayList();
    private final List<StructureEntityInfo> entityInfoList = Lists.newArrayList();
    private BlockPos size;
    private String author;

    public StructureTemplate() {
        this.size = BlockPos.ZERO;
        this.author = "?";
    }

    public BlockPos getSize() {
        return this.size;
    }

    public void setAuthor(String string) {
        this.author = string;
    }

    public String getAuthor() {
        return this.author;
    }

    public void fillFromWorld(Level level, BlockPos blockPos, BlockPos blockPos2, boolean bl, @Nullable Block block) {
        if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
            BlockPos blockPos3 = blockPos.offset(blockPos2).offset(-1, -1, -1);
            List<StructureBlockInfo> list = Lists.newArrayList();
            List<StructureBlockInfo> list2 = Lists.newArrayList();
            List<StructureBlockInfo> list3 = Lists.newArrayList();
            BlockPos blockPos4 = new BlockPos(Math.min(blockPos.getX(), blockPos3.getX()), Math.min(blockPos.getY(), blockPos3.getY()), Math.min(blockPos.getZ(), blockPos3.getZ()));
            BlockPos blockPos5 = new BlockPos(Math.max(blockPos.getX(), blockPos3.getX()), Math.max(blockPos.getY(), blockPos3.getY()), Math.max(blockPos.getZ(), blockPos3.getZ()));
            this.size = blockPos2;
            Iterator var12 = BlockPos.betweenClosed(blockPos4, blockPos5).iterator();

            while(true) {
                BlockPos blockPos6;
                BlockPos blockPos7;
                BlockState blockState;
                do {
                    if (!var12.hasNext()) {
                        List<StructureBlockInfo> list4 = buildInfoList(list, list2, list3);
                        this.palettes.clear();
                        this.palettes.add(new Palette(list4));
                        if (bl) {
                            this.fillEntityList(level, blockPos4, blockPos5.offset(1, 1, 1));
                        } else {
                            this.entityInfoList.clear();
                        }

                        return;
                    }

                    blockPos6 = (BlockPos)var12.next();
                    blockPos7 = blockPos6.subtract(blockPos4);
                    blockState = level.getBlockState(blockPos6);
                } while(block != null && block == blockState.getBlock());

                BlockEntity blockEntity = level.getBlockEntity(blockPos6);
                StructureBlockInfo structureBlockInfo2;
                if (blockEntity != null) {
                    CompoundTag compoundTag = blockEntity.save(new CompoundTag());
                    compoundTag.remove("x");
                    compoundTag.remove("y");
                    compoundTag.remove("z");
                    structureBlockInfo2 = new StructureBlockInfo(blockPos7, blockState, compoundTag.copy());
                } else {
                    structureBlockInfo2 = new StructureBlockInfo(blockPos7, blockState, (CompoundTag)null);
                }

                addToLists(structureBlockInfo2, list, list2, list3);
            }
        }
    }

    private static void addToLists(StructureBlockInfo structureBlockInfo, List<StructureBlockInfo> list, List<StructureBlockInfo> list2, List<StructureBlockInfo> list3) {
        if (structureBlockInfo.nbt != null) {
            list2.add(structureBlockInfo);
        } else if (!structureBlockInfo.state.getBlock().hasDynamicShape() && structureBlockInfo.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            list.add(structureBlockInfo);
        } else {
            list3.add(structureBlockInfo);
        }

    }

    private static List<StructureBlockInfo> buildInfoList(List<StructureBlockInfo> list, List<StructureBlockInfo> list2, List<StructureBlockInfo> list3) {
        Comparator<StructureBlockInfo> comparator = Comparator.comparingInt((structureBlockInfo) -> {
            return structureBlockInfo.pos.getY();
        }).thenComparingInt((structureBlockInfo) -> {
            return structureBlockInfo.pos.getX();
        }).thenComparingInt((structureBlockInfo) -> {
            return structureBlockInfo.pos.getZ();
        });
        list.sort(comparator);
        list3.sort(comparator);
        list2.sort(comparator);
        List<StructureBlockInfo> list4 = Lists.newArrayList();
        list4.addAll(list);
        list4.addAll(list3);
        list4.addAll(list2);
        return list4;
    }

    private void fillEntityList(Level level, BlockPos blockPos, BlockPos blockPos2) {
        List<Entity> list = level.getEntitiesOfClass(Entity.class, new AABB(blockPos, blockPos2), (entityx) -> {
            return !(entityx instanceof Player);
        });
        this.entityInfoList.clear();

        Vec3 vec3;
        CompoundTag compoundTag;
        BlockPos blockPos4;
        for(Iterator var5 = list.iterator(); var5.hasNext(); this.entityInfoList.add(new StructureEntityInfo(vec3, blockPos4, compoundTag.copy()))) {
            Entity entity = (Entity)var5.next();
            vec3 = new Vec3(entity.getX() - (double)blockPos.getX(), entity.getY() - (double)blockPos.getY(), entity.getZ() - (double)blockPos.getZ());
            compoundTag = new CompoundTag();
            entity.save(compoundTag);
            if (entity instanceof Painting) {
                blockPos4 = ((Painting)entity).getPos().subtract(blockPos);
            } else {
                blockPos4 = new BlockPos(vec3);
            }
        }

    }

    public List<StructureBlockInfo> filterBlocks(BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Block block) {
        return this.filterBlocks(blockPos, structurePlaceSettings, block, true);
    }

    public List<StructureBlockInfo> filterBlocks(BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Block block, boolean bl) {
        List<StructureBlockInfo> list = Lists.newArrayList();
        BoundingBox boundingBox = structurePlaceSettings.getBoundingBox();
        if (this.palettes.isEmpty()) {
            return Collections.emptyList();
        } else {
            Iterator var7 = structurePlaceSettings.getRandomPalette(this.palettes, blockPos).blocks(block).iterator();

            while(true) {
                StructureBlockInfo structureBlockInfo;
                BlockPos blockPos2;
                do {
                    if (!var7.hasNext()) {
                        return list;
                    }

                    structureBlockInfo = (StructureBlockInfo)var7.next();
                    blockPos2 = bl ? calculateRelativePosition(structurePlaceSettings, structureBlockInfo.pos).offset(blockPos) : structureBlockInfo.pos;
                } while(boundingBox != null && !boundingBox.isInside(blockPos2));

                list.add(new StructureBlockInfo(blockPos2, structureBlockInfo.state.rotate(structurePlaceSettings.getRotation()), structureBlockInfo.nbt));
            }
        }
    }

    public BlockPos calculateConnectedPosition(StructurePlaceSettings structurePlaceSettings, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings2, BlockPos blockPos2) {
        BlockPos blockPos3 = calculateRelativePosition(structurePlaceSettings, blockPos);
        BlockPos blockPos4 = calculateRelativePosition(structurePlaceSettings2, blockPos2);
        return blockPos3.subtract(blockPos4);
    }

    public static BlockPos calculateRelativePosition(StructurePlaceSettings structurePlaceSettings, BlockPos blockPos) {
        return transform(blockPos, structurePlaceSettings.getMirror(), structurePlaceSettings.getRotation(), structurePlaceSettings.getRotationPivot());
    }

    public void placeInWorldChunk(ServerLevelAccessor serverLevelAccessor, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Random random) {
        structurePlaceSettings.updateBoundingBoxFromChunkPos();
        this.placeInWorld(serverLevelAccessor, blockPos, structurePlaceSettings, random);
    }

    public void placeInWorld(ServerLevelAccessor serverLevelAccessor, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings, Random random) {
        this.placeInWorld(serverLevelAccessor, blockPos, blockPos, structurePlaceSettings, random, 2);
    }

    public boolean placeInWorld(ServerLevelAccessor serverLevelAccessor, BlockPos blockPos, BlockPos blockPos2, StructurePlaceSettings structurePlaceSettings, Random random, int i) {
        if (this.palettes.isEmpty()) {
            return false;
        } else {
            List<StructureBlockInfo> list = structurePlaceSettings.getRandomPalette(this.palettes, blockPos).blocks();
            if ((!list.isEmpty() || !structurePlaceSettings.isIgnoreEntities() && !this.entityInfoList.isEmpty()) && this.size.getX() >= 1 && this.size.getY() >= 1 && this.size.getZ() >= 1) {
                BoundingBox boundingBox = structurePlaceSettings.getBoundingBox();
                List<BlockPos> list2 = Lists.newArrayListWithCapacity(structurePlaceSettings.shouldKeepLiquids() ? list.size() : 0);
                List<Pair<BlockPos, CompoundTag>> list3 = Lists.newArrayListWithCapacity(list.size());
                int j = Integer.MAX_VALUE;
                int k = Integer.MAX_VALUE;
                int l = Integer.MAX_VALUE;
                int m = Integer.MIN_VALUE;
                int n = Integer.MIN_VALUE;
                int o = Integer.MIN_VALUE;
                List<StructureBlockInfo> list4 = processBlockInfos(serverLevelAccessor, blockPos, blockPos2, structurePlaceSettings, list);
                Iterator var18 = list4.iterator();

                while(true) {
                    StructureBlockInfo structureBlockInfo;
                    BlockPos blockPos3;
                    BlockEntity blockEntity3;
                    do {
                        if (!var18.hasNext()) {
                            boolean bl = true;
                            Direction[] directions = new Direction[]{Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

                            Iterator iterator;
                            BlockPos blockPos8;
                            BlockState blockState4;
                            while(bl && !list2.isEmpty()) {
                                bl = false;
                                iterator = list2.iterator();

                                while(iterator.hasNext()) {
                                    BlockPos blockPos4 = (BlockPos)iterator.next();
                                    blockPos8 = blockPos4;
                                    FluidState fluidState2 = serverLevelAccessor.getFluidState(blockPos4);

                                    for(int p = 0; p < directions.length && !fluidState2.isSource(); ++p) {
                                        BlockPos blockPos6 = blockPos8.relative(directions[p]);
                                        FluidState fluidState3 = serverLevelAccessor.getFluidState(blockPos6);
                                        if (fluidState3.getHeight(serverLevelAccessor, blockPos6) > fluidState2.getHeight(serverLevelAccessor, blockPos8) || fluidState3.isSource() && !fluidState2.isSource()) {
                                            fluidState2 = fluidState3;
                                            blockPos8 = blockPos6;
                                        }
                                    }

                                    if (fluidState2.isSource()) {
                                        blockState4 = serverLevelAccessor.getBlockState(blockPos4);
                                        Block block = blockState4.getBlock();
                                        if (block instanceof LiquidBlockContainer) {
                                            ((LiquidBlockContainer)block).placeLiquid(serverLevelAccessor, blockPos4, blockState4, fluidState2);
                                            bl = true;
                                            iterator.remove();
                                        }
                                    }
                                }
                            }

                            if (j <= m) {
                                if (!structurePlaceSettings.getKnownShape()) {
                                    DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(m - j + 1, n - k + 1, o - l + 1);
                                    int q = j;
                                    int r = k;
                                    int s = l;
                                    Iterator var40 = list3.iterator();

                                    while(var40.hasNext()) {
                                        Pair<BlockPos, CompoundTag> pair = (Pair)var40.next();
                                        BlockPos blockPos7 = (BlockPos)pair.getFirst();
                                        discreteVoxelShape.setFull(blockPos7.getX() - q, blockPos7.getY() - r, blockPos7.getZ() - s, true, true);
                                    }

                                    updateShapeAtEdge(serverLevelAccessor, i, discreteVoxelShape, q, r, s);
                                }

                                iterator = list3.iterator();

                                while(iterator.hasNext()) {
                                    Pair<BlockPos, CompoundTag> pair2 = (Pair)iterator.next();
                                    blockPos8 = (BlockPos)pair2.getFirst();
                                    if (!structurePlaceSettings.getKnownShape()) {
                                        BlockState blockState3 = serverLevelAccessor.getBlockState(blockPos8);
                                        blockState4 = Block.updateFromNeighbourShapes(blockState3, serverLevelAccessor, blockPos8);
                                        if (blockState3 != blockState4) {
                                            serverLevelAccessor.setBlock(blockPos8, blockState4, i & -2 | 16);
                                        }

                                        serverLevelAccessor.blockUpdated(blockPos8, blockState4.getBlock());
                                    }

                                    if (pair2.getSecond() != null) {
                                        blockEntity3 = serverLevelAccessor.getBlockEntity(blockPos8);
                                        if (blockEntity3 != null) {
                                            blockEntity3.setChanged();
                                        }
                                    }
                                }
                            }

                            if (!structurePlaceSettings.isIgnoreEntities()) {
                                this.placeEntities(serverLevelAccessor, blockPos, structurePlaceSettings.getMirror(), structurePlaceSettings.getRotation(), structurePlaceSettings.getRotationPivot(), boundingBox, structurePlaceSettings.shouldFinalizeEntities());
                            }

                            return true;
                        }

                        structureBlockInfo = (StructureBlockInfo)var18.next();
                        blockPos3 = structureBlockInfo.pos;
                    } while(boundingBox != null && !boundingBox.isInside(blockPos3));

                    FluidState fluidState = structurePlaceSettings.shouldKeepLiquids() ? serverLevelAccessor.getFluidState(blockPos3) : null;
                    BlockState blockState = structureBlockInfo.state.mirror(structurePlaceSettings.getMirror()).rotate(structurePlaceSettings.getRotation());
                    if (structureBlockInfo.nbt != null) {
                        blockEntity3 = serverLevelAccessor.getBlockEntity(blockPos3);
                        Clearable.tryClear(blockEntity3);
                        serverLevelAccessor.setBlock(blockPos3, Blocks.BARRIER.defaultBlockState(), 20);
                    }

                    if (serverLevelAccessor.setBlock(blockPos3, blockState, i)) {
                        j = Math.min(j, blockPos3.getX());
                        k = Math.min(k, blockPos3.getY());
                        l = Math.min(l, blockPos3.getZ());
                        m = Math.max(m, blockPos3.getX());
                        n = Math.max(n, blockPos3.getY());
                        o = Math.max(o, blockPos3.getZ());
                        list3.add(Pair.of(blockPos3, structureBlockInfo.nbt));
                        if (structureBlockInfo.nbt != null) {
                            blockEntity3 = serverLevelAccessor.getBlockEntity(blockPos3);
                            if (blockEntity3 != null) {
                                structureBlockInfo.nbt.putInt("x", blockPos3.getX());
                                structureBlockInfo.nbt.putInt("y", blockPos3.getY());
                                structureBlockInfo.nbt.putInt("z", blockPos3.getZ());
                                if (blockEntity3 instanceof RandomizableContainerBlockEntity) {
                                    structureBlockInfo.nbt.putLong("LootTableSeed", random.nextLong());
                                }

                                blockEntity3.load(structureBlockInfo.state, structureBlockInfo.nbt);
                                blockEntity3.mirror(structurePlaceSettings.getMirror());
                                blockEntity3.rotate(structurePlaceSettings.getRotation());
                            }
                        }

                        if (fluidState != null && blockState.getBlock() instanceof LiquidBlockContainer) {
                            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(serverLevelAccessor, blockPos3, blockState, fluidState);
                            if (!fluidState.isSource()) {
                                list2.add(blockPos3);
                            }
                        }
                    }
                }
            } else {
                return false;
            }
        }
    }

    public static void updateShapeAtEdge(LevelAccessor levelAccessor, int i, DiscreteVoxelShape discreteVoxelShape, int j, int k, int l) {
        discreteVoxelShape.forAllFaces((direction, m, n, o) -> {
            BlockPos blockPos = new BlockPos(j + m, k + n, l + o);
            BlockPos blockPos2 = blockPos.relative(direction);
            BlockState blockState = levelAccessor.getBlockState(blockPos);
            BlockState blockState2 = levelAccessor.getBlockState(blockPos2);
            BlockState blockState3 = blockState.updateShape(direction, blockState2, levelAccessor, blockPos, blockPos2);
            if (blockState != blockState3) {
                levelAccessor.setBlock(blockPos, blockState3, i & -2);
            }

            BlockState blockState4 = blockState2.updateShape(direction.getOpposite(), blockState3, levelAccessor, blockPos2, blockPos);
            if (blockState2 != blockState4) {
                levelAccessor.setBlock(blockPos2, blockState4, i & -2);
            }

        });
    }

    public static List<StructureBlockInfo> processBlockInfos(LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2, StructurePlaceSettings structurePlaceSettings, List<StructureBlockInfo> list) {
        List<StructureBlockInfo> list2 = Lists.newArrayList();
        Iterator var6 = list.iterator();

        while(var6.hasNext()) {
            StructureBlockInfo structureBlockInfo = (StructureBlockInfo)var6.next();
            BlockPos blockPos3 = calculateRelativePosition(structurePlaceSettings, structureBlockInfo.pos).offset(blockPos);
            StructureBlockInfo structureBlockInfo2 = new StructureBlockInfo(blockPos3, structureBlockInfo.state, structureBlockInfo.nbt != null ? structureBlockInfo.nbt.copy() : null);

            for(Iterator<StructureProcessor> iterator = structurePlaceSettings.getProcessors().iterator(); structureBlockInfo2 != null && iterator.hasNext(); structureBlockInfo2 = ((StructureProcessor)iterator.next()).processBlock(levelAccessor, blockPos, blockPos2, structureBlockInfo, structureBlockInfo2, structurePlaceSettings)) {
            }

            if (structureBlockInfo2 != null) {
                list2.add(structureBlockInfo2);
            }
        }

        return list2;
    }

    private void placeEntities(ServerLevelAccessor serverLevelAccessor, BlockPos blockPos, Mirror mirror, Rotation rotation, BlockPos blockPos2, @Nullable BoundingBox boundingBox, boolean bl) {
        Iterator var8 = this.entityInfoList.iterator();

        while(true) {
            StructureEntityInfo structureEntityInfo;
            BlockPos blockPos3;
            do {
                if (!var8.hasNext()) {
                    return;
                }

                structureEntityInfo = (StructureEntityInfo)var8.next();
                blockPos3 = transform(structureEntityInfo.blockPos, mirror, rotation, blockPos2).offset(blockPos);
            } while(boundingBox != null && !boundingBox.isInside(blockPos3));

            CompoundTag compoundTag = structureEntityInfo.nbt.copy();
            Vec3 vec3 = transform(structureEntityInfo.pos, mirror, rotation, blockPos2);
            Vec3 vec32 = vec3.add((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ());
            ListTag listTag = new ListTag();
            listTag.add(DoubleTag.valueOf(vec32.x));
            listTag.add(DoubleTag.valueOf(vec32.y));
            listTag.add(DoubleTag.valueOf(vec32.z));
            compoundTag.put("Pos", listTag);
            compoundTag.remove("UUID");
            createEntityIgnoreException(serverLevelAccessor, compoundTag).ifPresent((entity) -> {
                float f = entity.mirror(mirror);
                f += entity.yRot - entity.rotate(rotation);
                entity.moveTo(vec32.x, vec32.y, vec32.z, f, entity.xRot);
                if (bl && entity instanceof Mob) {
                    ((Mob)entity).finalizeSpawn(serverLevelAccessor, serverLevelAccessor.getCurrentDifficultyAt(new BlockPos(vec32)), MobSpawnType.STRUCTURE, (SpawnGroupData)null, compoundTag);
                }

                serverLevelAccessor.addFreshEntityWithPassengers(entity);
            });
        }
    }

    private static Optional<Entity> createEntityIgnoreException(ServerLevelAccessor serverLevelAccessor, CompoundTag compoundTag) {
        try {
            return EntityType.create((CompoundTag)compoundTag, (Level)serverLevelAccessor.getLevel());
        } catch (Exception var3) {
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

    public static BlockPos transform(BlockPos blockPos, Mirror mirror, Rotation rotation, BlockPos blockPos2) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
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

        int l = blockPos2.getX();
        int m = blockPos2.getZ();
        switch (rotation) {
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

    public static Vec3 transform(Vec3 vec3, Mirror mirror, Rotation rotation, BlockPos blockPos) {
        double d = vec3.x;
        double e = vec3.y;
        double f = vec3.z;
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

        int i = blockPos.getX();
        int j = blockPos.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                return new Vec3((double)(i - j) + f, e, (double)(i + j + 1) - d);
            case CLOCKWISE_90:
                return new Vec3((double)(i + j + 1) - f, e, (double)(j - i) + d);
            case CLOCKWISE_180:
                return new Vec3((double)(i + i + 1) - d, e, (double)(j + j + 1) - f);
            default:
                return bl ? new Vec3(d, e, f) : vec3;
        }
    }

    public BlockPos getZeroPositionWithTransform(BlockPos blockPos, Mirror mirror, Rotation rotation) {
        return getZeroPositionWithTransform(blockPos, mirror, rotation, this.getSize().getX(), this.getSize().getZ());
    }

    public static BlockPos getZeroPositionWithTransform(BlockPos blockPos, Mirror mirror, Rotation rotation, int i, int j) {
        --i;
        --j;
        int k = mirror == Mirror.FRONT_BACK ? i : 0;
        int l = mirror == Mirror.LEFT_RIGHT ? j : 0;
        BlockPos blockPos2 = blockPos;
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                blockPos2 = blockPos.offset(l, 0, i - k);
                break;
            case CLOCKWISE_90:
                blockPos2 = blockPos.offset(j - l, 0, k);
                break;
            case CLOCKWISE_180:
                blockPos2 = blockPos.offset(i - k, 0, j - l);
                break;
            case NONE:
                blockPos2 = blockPos.offset(k, 0, l);
        }

        return blockPos2;
    }

    public BoundingBox getBoundingBox(StructurePlaceSettings structurePlaceSettings, BlockPos blockPos) {
        return this.getBoundingBox(blockPos, structurePlaceSettings.getRotation(), structurePlaceSettings.getRotationPivot(), structurePlaceSettings.getMirror());
    }

    public BoundingBox getBoundingBox(BlockPos blockPos, Rotation rotation, BlockPos blockPos2, Mirror mirror) {
        BlockPos blockPos3 = this.getSize(rotation);
        int i = blockPos2.getX();
        int j = blockPos2.getZ();
        int k = blockPos3.getX() - 1;
        int l = blockPos3.getY() - 1;
        int m = blockPos3.getZ() - 1;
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

        boundingBox.move(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return boundingBox;
    }

    private void mirrorAABB(Rotation rotation, int i, int j, BoundingBox boundingBox, Direction direction, Direction direction2) {
        BlockPos blockPos = BlockPos.ZERO;
        if (rotation != Rotation.CLOCKWISE_90 && rotation != Rotation.COUNTERCLOCKWISE_90) {
            if (rotation == Rotation.CLOCKWISE_180) {
                blockPos = blockPos.relative(direction2, i);
            } else {
                blockPos = blockPos.relative(direction, i);
            }
        } else {
            blockPos = blockPos.relative(rotation.rotate(direction), j);
        }

        boundingBox.move(blockPos.getX(), 0, blockPos.getZ());
    }

    public CompoundTag save(CompoundTag compoundTag) {
        if (this.palettes.isEmpty()) {
            compoundTag.put("blocks", new ListTag());
            compoundTag.put("palette", new ListTag());
        } else {
            List<SimplePalette> list = Lists.newArrayList();
            SimplePalette simplePalette = new SimplePalette();
            list.add(simplePalette);

            for(int i = 1; i < this.palettes.size(); ++i) {
                list.add(new SimplePalette());
            }

            ListTag listTag = new ListTag();
            List<StructureBlockInfo> list2 = ((Palette)this.palettes.get(0)).blocks();

            for(int j = 0; j < list2.size(); ++j) {
                StructureBlockInfo structureBlockInfo = (StructureBlockInfo)list2.get(j);
                CompoundTag compoundTag2 = new CompoundTag();
                compoundTag2.put("pos", this.newIntegerList(structureBlockInfo.pos.getX(), structureBlockInfo.pos.getY(), structureBlockInfo.pos.getZ()));
                int k = simplePalette.idFor(structureBlockInfo.state);
                compoundTag2.putInt("state", k);
                if (structureBlockInfo.nbt != null) {
                    compoundTag2.put("nbt", structureBlockInfo.nbt);
                }

                listTag.add(compoundTag2);

                for(int l = 1; l < this.palettes.size(); ++l) {
                    SimplePalette simplePalette2 = (SimplePalette)list.get(l);
                    simplePalette2.addMapping(((StructureBlockInfo)((Palette)this.palettes.get(l)).blocks().get(j)).state, k);
                }
            }

            compoundTag.put("blocks", listTag);
            ListTag listTag3;
            Iterator var18;
            if (list.size() == 1) {
                listTag3 = new ListTag();
                var18 = simplePalette.iterator();

                while(var18.hasNext()) {
                    BlockState blockState = (BlockState)var18.next();
                    listTag3.add(NbtUtils.writeBlockState(blockState));
                }

                compoundTag.put("palette", listTag3);
            } else {
                listTag3 = new ListTag();
                var18 = list.iterator();

                while(var18.hasNext()) {
                    SimplePalette simplePalette3 = (SimplePalette)var18.next();
                    ListTag listTag4 = new ListTag();
                    Iterator var22 = simplePalette3.iterator();

                    while(var22.hasNext()) {
                        BlockState blockState2 = (BlockState)var22.next();
                        listTag4.add(NbtUtils.writeBlockState(blockState2));
                    }

                    listTag3.add(listTag4);
                }

                compoundTag.put("palettes", listTag3);
            }
        }

        ListTag listTag5 = new ListTag();

        CompoundTag compoundTag3;
        for(Iterator var13 = this.entityInfoList.iterator(); var13.hasNext(); listTag5.add(compoundTag3)) {
            StructureEntityInfo structureEntityInfo = (StructureEntityInfo)var13.next();
            compoundTag3 = new CompoundTag();
            compoundTag3.put("pos", this.newDoubleList(structureEntityInfo.pos.x, structureEntityInfo.pos.y, structureEntityInfo.pos.z));
            compoundTag3.put("blockPos", this.newIntegerList(structureEntityInfo.blockPos.getX(), structureEntityInfo.blockPos.getY(), structureEntityInfo.blockPos.getZ()));
            if (structureEntityInfo.nbt != null) {
                compoundTag3.put("nbt", structureEntityInfo.nbt);
            }
        }

        compoundTag.put("entities", listTag5);
        compoundTag.put("size", this.newIntegerList(this.size.getX(), this.size.getY(), this.size.getZ()));
        compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        return compoundTag;
    }

    public void load(CompoundTag compoundTag) {
        this.palettes.clear();
        this.entityInfoList.clear();
        ListTag listTag = compoundTag.getList("size", 3);
        this.size = new BlockPos(listTag.getInt(0), listTag.getInt(1), listTag.getInt(2));
        ListTag listTag2 = compoundTag.getList("blocks", 10);
        ListTag listTag4;
        int j;
        if (compoundTag.contains("palettes", 9)) {
            listTag4 = compoundTag.getList("palettes", 9);

            for(j = 0; j < listTag4.size(); ++j) {
                this.loadPalette(listTag4.getList(j), listTag2);
            }
        } else {
            this.loadPalette(compoundTag.getList("palette", 10), listTag2);
        }

        listTag4 = compoundTag.getList("entities", 10);

        for(j = 0; j < listTag4.size(); ++j) {
            CompoundTag compoundTag2 = listTag4.getCompound(j);
            ListTag listTag5 = compoundTag2.getList("pos", 6);
            Vec3 vec3 = new Vec3(listTag5.getDouble(0), listTag5.getDouble(1), listTag5.getDouble(2));
            ListTag listTag6 = compoundTag2.getList("blockPos", 3);
            BlockPos blockPos = new BlockPos(listTag6.getInt(0), listTag6.getInt(1), listTag6.getInt(2));
            if (compoundTag2.contains("nbt")) {
                CompoundTag compoundTag3 = compoundTag2.getCompound("nbt");
                this.entityInfoList.add(new StructureEntityInfo(vec3, blockPos, compoundTag3));
            }
        }

    }

    private void loadPalette(ListTag listTag, ListTag listTag2) {
        SimplePalette simplePalette = new SimplePalette();

        for(int i = 0; i < listTag.size(); ++i) {
            simplePalette.addMapping(NbtUtils.readBlockState(listTag.getCompound(i)), i);
        }

        List<StructureBlockInfo> list = Lists.newArrayList();
        List<StructureBlockInfo> list2 = Lists.newArrayList();
        List<StructureBlockInfo> list3 = Lists.newArrayList();

        for(int j = 0; j < listTag2.size(); ++j) {
            CompoundTag compoundTag = listTag2.getCompound(j);
            ListTag listTag3 = compoundTag.getList("pos", 3);
            BlockPos blockPos = new BlockPos(listTag3.getInt(0), listTag3.getInt(1), listTag3.getInt(2));
            BlockState blockState = simplePalette.stateFor(compoundTag.getInt("state"));
            CompoundTag compoundTag3;
            if (compoundTag.contains("nbt")) {
                compoundTag3 = compoundTag.getCompound("nbt");
            } else {
                compoundTag3 = null;
            }

            StructureBlockInfo structureBlockInfo = new StructureBlockInfo(blockPos, blockState, compoundTag3);
            addToLists(structureBlockInfo, list, list2, list3);
        }

        List<StructureBlockInfo> list4 = buildInfoList(list, list2, list3);
        this.palettes.add(new Palette(list4));
    }

    private ListTag newIntegerList(int... is) {
        ListTag listTag = new ListTag();
        int[] var3 = is;
        int var4 = is.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            int i = var3[var5];
            listTag.add(IntTag.valueOf(i));
        }

        return listTag;
    }

    private ListTag newDoubleList(double... ds) {
        ListTag listTag = new ListTag();
        double[] var3 = ds;
        int var4 = ds.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            double d = var3[var5];
            listTag.add(DoubleTag.valueOf(d));
        }

        return listTag;
    }

    public static final class Palette {
        private final List<StructureBlockInfo> blocks;
        private final Map<Block, List<StructureBlockInfo>> cache;

        private Palette(List<StructureBlockInfo> list) {
            this.cache = Maps.newHashMap();
            this.blocks = list;
        }

        public List<StructureBlockInfo> blocks() {
            return this.blocks;
        }

        public List<StructureBlockInfo> blocks(Block block) {
            return (List)this.cache.computeIfAbsent(block, (blockx) -> {
                return (List)this.blocks.stream().filter((structureBlockInfo) -> {
                    return structureBlockInfo.state.is(blockx);
                }).collect(Collectors.toList());
            });
        }
    }

    public static class StructureEntityInfo {
        public final Vec3 pos;
        public final BlockPos blockPos;
        public final CompoundTag nbt;

        public StructureEntityInfo(Vec3 vec3, BlockPos blockPos, CompoundTag compoundTag) {
            this.pos = vec3;
            this.blockPos = blockPos;
            this.nbt = compoundTag;
        }
    }

    public static class StructureBlockInfo {
        public final BlockPos pos;
        public final BlockState state;
        public final CompoundTag nbt;

        public StructureBlockInfo(BlockPos blockPos, BlockState blockState, @Nullable CompoundTag compoundTag) {
            this.pos = blockPos;
            this.state = blockState;
            this.nbt = compoundTag;
        }

        public String toString() {
            return String.format("<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
        }
    }

    static class SimplePalette implements Iterable<BlockState> {
        public static final BlockState DEFAULT_BLOCK_STATE;
        private final IdMapper<BlockState> ids;
        private int lastId;

        private SimplePalette() {
            this.ids = new IdMapper(16);
        }

        public int idFor(BlockState blockState) {
            int i = this.ids.getId(blockState);
            if (i == -1) {
                i = this.lastId++;
                this.ids.addMapping(blockState, i);
            }

            return i;
        }

        @Nullable
        public BlockState stateFor(int i) {
            BlockState blockState = (BlockState)this.ids.byId(i);
            return blockState == null ? DEFAULT_BLOCK_STATE : blockState;
        }

        public Iterator<BlockState> iterator() {
            return this.ids.iterator();
        }

        public void addMapping(BlockState blockState, int i) {
            this.ids.addMapping(blockState, i);
        }

        static {
            DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        }
    }
}

