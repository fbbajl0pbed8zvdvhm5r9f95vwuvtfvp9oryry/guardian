package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Function5;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class SculkSpreader {
    public static final int MAX_GROWTH_RATE_RADIUS = 24;
    public static final int MAX_CHARGE = 1000;
    public static final float MAX_DECAY_FACTOR = 0.5F;
    private static final int MAX_CURSORS = 32;
    public static final int SHRIEKER_PLACEMENT_RATE = 11;
    final boolean isWorldGeneration;
    private final TagKey<Block> replaceableBlocks;
    private final int growthSpawnCost;
    private final int noGrowthRadius;
    private final int chargeDecayRate;
    private final int additionalDecayRate;
    private List<ChargeCursor> cursors = new ArrayList();
    private static final Logger LOGGER = LogUtils.getLogger();

    public SculkSpreader(boolean bl, TagKey<Block> tagKey, int i, int j, int k, int l) {
        this.isWorldGeneration = bl;
        this.replaceableBlocks = tagKey;
        this.growthSpawnCost = i;
        this.noGrowthRadius = j;
        this.chargeDecayRate = k;
        this.additionalDecayRate = l;
    }

    public static SculkSpreader createLevelSpreader() {
        return new SculkSpreader(false, BlockTags.SCULK_REPLACEABLE, 10, 4, 10, 5);
    }

    public static SculkSpreader createWorldGenSpreader() {
        return new SculkSpreader(true, BlockTags.SCULK_REPLACEABLE_WORLD_GEN, 50, 1, 5, 10);
    }

    public TagKey<Block> replaceableBlocks() {
        return this.replaceableBlocks;
    }

    public int growthSpawnCost() {
        return this.growthSpawnCost;
    }

    public int noGrowthRadius() {
        return this.noGrowthRadius;
    }

    public int chargeDecayRate() {
        return this.chargeDecayRate;
    }

    public int additionalDecayRate() {
        return this.additionalDecayRate;
    }

    public boolean isWorldGeneration() {
        return this.isWorldGeneration;
    }

    @VisibleForTesting
    public List<ChargeCursor> getCursors() {
        return this.cursors;
    }

    public void clear() {
        this.cursors.clear();
    }

    public void load(CompoundTag compoundTag) {
        if (compoundTag.contains("cursors", 9)) {
            this.cursors.clear();
            DataResult var10000 = SculkSpreader.ChargeCursor.CODEC.listOf().parse(new Dynamic(NbtOps.INSTANCE, compoundTag.getList("cursors", 10)));
            Logger var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            List<ChargeCursor> list = (List)var10000.resultOrPartial(var10001::error).orElseGet(ArrayList::new);
            int i = Math.min(list.size(), 32);

            for(int j = 0; j < i; ++j) {
                this.addCursor((ChargeCursor)list.get(j));
            }
        }

    }

    public void save(CompoundTag compoundTag) {
        DataResult var10000 = SculkSpreader.ChargeCursor.CODEC.listOf().encodeStart(NbtOps.INSTANCE, this.cursors);
        Logger var10001 = LOGGER;
        Objects.requireNonNull(var10001);
        var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
            compoundTag.put("cursors", tag);
        });
    }

    public void addCursors(BlockPos blockPos, int i) {
        while(i > 0) {
            int j = Math.min(i, 1000);
            this.addCursor(new ChargeCursor(blockPos, j));
            i -= j;
        }

    }

    private void addCursor(ChargeCursor chargeCursor) {
        if (this.cursors.size() < 32) {
            this.cursors.add(chargeCursor);
        }
    }

    public void updateCursors(LevelAccessor levelAccessor, BlockPos blockPos, RandomSource randomSource, boolean bl) {
        if (!this.cursors.isEmpty()) {
            List<ChargeCursor> list = new ArrayList();
            Map<BlockPos, ChargeCursor> map = new HashMap();
            Object2IntMap<BlockPos> object2IntMap = new Object2IntOpenHashMap();
            Iterator var8 = this.cursors.iterator();

            while(true) {
                BlockPos blockPos2;
                while(var8.hasNext()) {
                    ChargeCursor chargeCursor = (ChargeCursor)var8.next();
                    chargeCursor.update(levelAccessor, blockPos, randomSource, this, bl);
                    if (chargeCursor.charge <= 0) {
                        levelAccessor.levelEvent(3006, chargeCursor.getPos(), 0);
                    } else {
                        blockPos2 = chargeCursor.getPos();
                        object2IntMap.computeInt(blockPos2, (blockPosx, integer) -> {
                            return (integer == null ? 0 : integer) + chargeCursor.charge;
                        });
                        ChargeCursor chargeCursor2 = (ChargeCursor)map.get(blockPos2);
                        if (chargeCursor2 == null) {
                            map.put(blockPos2, chargeCursor);
                            list.add(chargeCursor);
                        } else if (!this.isWorldGeneration() && chargeCursor.charge + chargeCursor2.charge <= 1000) {
                            chargeCursor2.mergeWith(chargeCursor);
                        } else {
                            list.add(chargeCursor);
                            if (chargeCursor.charge < chargeCursor2.charge) {
                                map.put(blockPos2, chargeCursor);
                            }
                        }
                    }
                }

                ObjectIterator var16 = object2IntMap.object2IntEntrySet().iterator();

                while(var16.hasNext()) {
                    Object2IntMap.Entry<BlockPos> entry = (Object2IntMap.Entry)var16.next();
                    blockPos2 = (BlockPos)entry.getKey();
                    int i = entry.getIntValue();
                    ChargeCursor chargeCursor3 = (ChargeCursor)map.get(blockPos2);
                    Collection<Direction> collection = chargeCursor3 == null ? null : chargeCursor3.getFacingData();
                    if (i > 0 && collection != null) {
                        int j = (int)(Math.log1p((double)i) / 2.299999952316284) + 1;
                        int k = (j << 6) + MultifaceBlock.pack(collection);
                        levelAccessor.levelEvent(3006, blockPos2, k);
                    }
                }

                this.cursors = list;
                return;
            }
        }
    }

    public static class ChargeCursor {
        private static final ObjectArrayList<Vec3i> NON_CORNER_NEIGHBOURS = (ObjectArrayList)Util.make(new ObjectArrayList(18), (objectArrayList) -> {
            Stream var10000 = BlockPos.betweenClosedStream(new BlockPos(-1, -1, -1), new BlockPos(1, 1, 1)).filter((blockPos) -> {
                return (blockPos.getX() == 0 || blockPos.getY() == 0 || blockPos.getZ() == 0) && !blockPos.equals(BlockPos.ZERO);
            }).map(BlockPos::immutable);
            Objects.requireNonNull(objectArrayList);
            var10000.forEach(objectArrayList::add);
        });
        public static final int MAX_CURSOR_DECAY_DELAY = 1;
        private BlockPos pos;
        int charge;
        private int updateDelay;
        private int decayDelay;
        @Nullable
        private Set<Direction> facings;
        private static final Codec<Set<Direction>> DIRECTION_SET;
        public static final Codec<ChargeCursor> CODEC;

        private ChargeCursor(BlockPos blockPos, int i, int j, int k, Optional<Set<Direction>> optional) {
            this.pos = blockPos;
            this.charge = i;
            this.decayDelay = j;
            this.updateDelay = k;
            this.facings = (Set)optional.orElse((Object)null);
        }

        public ChargeCursor(BlockPos blockPos, int i) {
            this(blockPos, i, 1, 0, Optional.empty());
        }

        public BlockPos getPos() {
            return this.pos;
        }

        public int getCharge() {
            return this.charge;
        }

        public int getDecayDelay() {
            return this.decayDelay;
        }

        @Nullable
        public Set<Direction> getFacingData() {
            return this.facings;
        }

        private boolean shouldUpdate(LevelAccessor levelAccessor, BlockPos blockPos, boolean bl) {
            if (this.charge <= 0) {
                return false;
            } else if (bl) {
                return true;
            } else if (levelAccessor instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)levelAccessor;
                return serverLevel.shouldTickBlocksAt(blockPos);
            } else {
                return false;
            }
        }

        public void update(LevelAccessor levelAccessor, BlockPos blockPos, RandomSource randomSource, SculkSpreader sculkSpreader, boolean bl) {
            if (this.shouldUpdate(levelAccessor, blockPos, sculkSpreader.isWorldGeneration)) {
                if (this.updateDelay > 0) {
                    --this.updateDelay;
                } else {
                    BlockState blockState = levelAccessor.getBlockState(this.pos);
                    SculkBehaviour sculkBehaviour = getBlockBehaviour(blockState);
                    if (bl && sculkBehaviour.attemptSpreadVein(levelAccessor, this.pos, blockState, this.facings, sculkSpreader.isWorldGeneration())) {
                        if (sculkBehaviour.canChangeBlockStateOnSpread()) {
                            blockState = levelAccessor.getBlockState(this.pos);
                            sculkBehaviour = getBlockBehaviour(blockState);
                        }

                        levelAccessor.playSound((Player)null, this.pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0F, 1.0F);
                    }

                    this.charge = sculkBehaviour.attemptUseCharge(this, levelAccessor, blockPos, randomSource, sculkSpreader, bl);
                    if (this.charge <= 0) {
                        sculkBehaviour.onDischarged(levelAccessor, blockState, this.pos, randomSource);
                    } else {
                        BlockPos blockPos2 = getValidMovementPos(levelAccessor, this.pos, randomSource);
                        if (blockPos2 != null) {
                            sculkBehaviour.onDischarged(levelAccessor, blockState, this.pos, randomSource);
                            this.pos = blockPos2.immutable();
                            if (sculkSpreader.isWorldGeneration() && !this.pos.closerThan(new Vec3i(blockPos.getX(), this.pos.getY(), blockPos.getZ()), 15.0)) {
                                this.charge = 0;
                                return;
                            }

                            blockState = levelAccessor.getBlockState(blockPos2);
                        }

                        if (blockState.getBlock() instanceof SculkBehaviour) {
                            this.facings = MultifaceBlock.availableFaces(blockState);
                        }

                        this.decayDelay = sculkBehaviour.updateDecayDelay(this.decayDelay);
                        this.updateDelay = sculkBehaviour.getSculkSpreadDelay();
                    }
                }
            }
        }

        void mergeWith(ChargeCursor chargeCursor) {
            this.charge += chargeCursor.charge;
            chargeCursor.charge = 0;
            this.updateDelay = Math.min(this.updateDelay, chargeCursor.updateDelay);
        }

        private static SculkBehaviour getBlockBehaviour(BlockState blockState) {
            Block var2 = blockState.getBlock();
            SculkBehaviour var10000;
            if (var2 instanceof SculkBehaviour sculkBehaviour) {
                var10000 = sculkBehaviour;
            } else {
                var10000 = SculkBehaviour.DEFAULT;
            }

            return var10000;
        }

        private static List<Vec3i> getRandomizedNonCornerNeighbourOffsets(RandomSource randomSource) {
            return Util.shuffledCopy(NON_CORNER_NEIGHBOURS, randomSource);
        }

        @Nullable
        private static BlockPos getValidMovementPos(LevelAccessor levelAccessor, BlockPos blockPos, RandomSource randomSource) {
            BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
            BlockPos.MutableBlockPos mutableBlockPos2 = blockPos.mutable();
            Iterator var5 = getRandomizedNonCornerNeighbourOffsets(randomSource).iterator();

            while(var5.hasNext()) {
                Vec3i vec3i = (Vec3i)var5.next();
                mutableBlockPos2.setWithOffset(blockPos, (Vec3i)vec3i);
                BlockState blockState = levelAccessor.getBlockState(mutableBlockPos2);
                if (blockState.getBlock() instanceof SculkBehaviour && isMovementUnobstructed(levelAccessor, blockPos, mutableBlockPos2)) {
                    mutableBlockPos.set(mutableBlockPos2);
                    if (SculkVeinBlock.hasSubstrateAccess(levelAccessor, blockState, mutableBlockPos2)) {
                        break;
                    }
                }
            }

            return mutableBlockPos.equals(blockPos) ? null : mutableBlockPos;
        }

        private static boolean isMovementUnobstructed(LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
            if (blockPos.distManhattan(blockPos2) == 1) {
                return true;
            } else {
                BlockPos blockPos3 = blockPos2.subtract(blockPos);
                Direction direction = Direction.fromAxisAndDirection(Direction.Axis.X, blockPos3.getX() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
                Direction direction2 = Direction.fromAxisAndDirection(Direction.Axis.Y, blockPos3.getY() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
                Direction direction3 = Direction.fromAxisAndDirection(Direction.Axis.Z, blockPos3.getZ() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
                if (blockPos3.getX() == 0) {
                    return isUnobstructed(levelAccessor, blockPos, direction2) || isUnobstructed(levelAccessor, blockPos, direction3);
                } else if (blockPos3.getY() == 0) {
                    return isUnobstructed(levelAccessor, blockPos, direction) || isUnobstructed(levelAccessor, blockPos, direction3);
                } else {
                    return isUnobstructed(levelAccessor, blockPos, direction) || isUnobstructed(levelAccessor, blockPos, direction2);
                }
            }
        }

        private static boolean isUnobstructed(LevelAccessor levelAccessor, BlockPos blockPos, Direction direction) {
            BlockPos blockPos2 = blockPos.relative(direction);
            return !levelAccessor.getBlockState(blockPos2).isFaceSturdy(levelAccessor, blockPos2, direction.getOpposite());
        }

        static {
            DIRECTION_SET = Direction.CODEC.listOf().xmap((list) -> {
                return Sets.newEnumSet(list, Direction.class);
            }, Lists::newArrayList);
            CODEC = RecordCodecBuilder.create((instance) -> {
                return instance.group(BlockPos.CODEC.fieldOf("pos").forGetter(ChargeCursor::getPos), Codec.intRange(0, 1000).fieldOf("charge").orElse(0).forGetter(ChargeCursor::getCharge), Codec.intRange(0, 1).fieldOf("decay_delay").orElse(1).forGetter(ChargeCursor::getDecayDelay), Codec.intRange(0, Integer.MAX_VALUE).fieldOf("update_delay").orElse(0).forGetter((chargeCursor) -> {
                    return chargeCursor.updateDelay;
                }), DIRECTION_SET.optionalFieldOf("facings").forGetter((chargeCursor) -> {
                    return Optional.ofNullable(chargeCursor.getFacingData());
                })).apply(instance, (Function5)(ChargeCursor::new));
            });
        }
    }
}

