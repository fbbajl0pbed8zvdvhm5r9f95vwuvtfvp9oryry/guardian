package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class BeehiveBlockEntity extends BlockEntity {
    public static final String TAG_FLOWER_POS = "FlowerPos";
    public static final String MIN_OCCUPATION_TICKS = "MinOccupationTicks";
    public static final String ENTITY_DATA = "EntityData";
    public static final String TICKS_IN_HIVE = "TicksInHive";
    public static final String HAS_NECTAR = "HasNectar";
    public static final String BEES = "Bees";
    private static final List<String> IGNORED_BEE_TAGS = Arrays.asList(
        "Air",
        "ArmorDropChances",
        "ArmorItems",
        "Brain",
        "CanPickUpLoot",
        "DeathTime",
        "FallDistance",
        "FallFlying",
        "Fire",
        "HandDropChances",
        "HandItems",
        "HurtByTimestamp",
        "HurtTime",
        "LeftHanded",
        "Motion",
        "NoGravity",
        "OnGround",
        "PortalCooldown",
        "Pos",
        "Rotation",
        "CannotEnterHiveTicks",
        "TicksSincePollination",
        "CropsGrownSincePollination",
        "HivePos",
        "Passengers",
        "Leash",
        "UUID"
    );
    public static final int MAX_OCCUPANTS = 3;
    private static final int MIN_TICKS_BEFORE_REENTERING_HIVE = 400;
    private static final int MIN_OCCUPATION_TICKS_NECTAR = 2400;
    public static final int MIN_OCCUPATION_TICKS_NECTARLESS = 600;
    private final List<BeehiveBlockEntity.BeeData> stored = Lists.newArrayList();
    @Nullable
    private BlockPos savedFlowerPos;

    public BeehiveBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.BEEHIVE, pos, blockState);
    }

    @Override
    public void setChanged() {
        if (this.isFireNearby()) {
            this.emptyAllLivingFromHive(null, this.level.getBlockState(this.getBlockPos()), BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
        }

        super.setChanged();
    }

    public boolean isFireNearby() {
        if (this.level == null) {
            return false;
        }

        for (BlockPos blockPos : BlockPos.betweenClosed(this.worldPosition.offset(-1, -1, -1), this.worldPosition.offset(1, 1, 1))) {
            if (this.level.getBlockState(blockPos).getBlock() instanceof FireBlock) {
                return true;
            }
        }

        return false;
    }

    public boolean isEmpty() {
        return this.stored.isEmpty();
    }

    public boolean isFull() {
        return this.stored.size() == 3;
    }

    public void emptyAllLivingFromHive(@Nullable Player player, BlockState state, BeehiveBlockEntity.BeeReleaseStatus releaseStatus) {
        List<Entity> list = this.releaseAllOccupants(state, releaseStatus);
        if (player != null) {
            for (Entity entity : list) {
                if (entity instanceof Bee bee && player.position().distanceToSqr(entity.position()) <= 16.0) {
                    if (!this.isSedated()) {
                        bee.setTarget(player);
                    } else {
                        bee.setStayOutOfHiveCountdown(400);
                    }
                }
            }
        }
    }

    private List<Entity> releaseAllOccupants(BlockState state, BeehiveBlockEntity.BeeReleaseStatus releaseStatus) {
        List<Entity> list = Lists.newArrayList();
        this.stored.removeIf(data -> releaseOccupant(this.level, this.worldPosition, state, data, list, releaseStatus, this.savedFlowerPos));
        if (!list.isEmpty()) {
            super.setChanged();
        }

        return list;
    }

    public void addOccupant(Entity occupant, boolean hasNectar) {
        this.addOccupantWithPresetTicks(occupant, hasNectar, 0);
    }

    @VisibleForDebug
    public int getOccupantCount() {
        return this.stored.size();
    }

    public static int getHoneyLevel(BlockState state) {
        return state.getValue(BeehiveBlock.HONEY_LEVEL);
    }

    @VisibleForDebug
    public boolean isSedated() {
        return CampfireBlock.isSmokeyPos(this.level, this.getBlockPos());
    }

    public void addOccupantWithPresetTicks(Entity occupant, boolean hasNectar, int ticksInHive) {
        if (this.stored.size() < 3) {
            occupant.stopRiding();
            occupant.ejectPassengers();
            CompoundTag compoundTag = new CompoundTag();
            occupant.save(compoundTag);
            this.storeBee(compoundTag, ticksInHive, hasNectar);
            if (this.level != null) {
                if (occupant instanceof Bee bee && bee.hasSavedFlowerPos() && (!this.hasSavedFlowerPos() || this.level.random.nextBoolean())) {
                    this.savedFlowerPos = bee.getSavedFlowerPos();
                }

                BlockPos blockPos = this.getBlockPos();
                this.level.playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(), SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(occupant, this.getBlockState()));
            }

            occupant.discard();
            super.setChanged();
        }
    }

    public void storeBee(CompoundTag entityData, int ticksInHive, boolean hasNectar) {
        this.stored.add(new BeehiveBlockEntity.BeeData(entityData, ticksInHive, hasNectar ? 2400 : 600));
    }

    private static boolean releaseOccupant(
        Level level,
        BlockPos pos,
        BlockState state,
        BeehiveBlockEntity.BeeData data,
        @Nullable List<Entity> storedInHives,
        BeehiveBlockEntity.BeeReleaseStatus releaseStatus,
        @Nullable BlockPos savedFlowerPos
    ) {
        if ((level.isNight() || level.isRaining()) && releaseStatus != BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY) {
            return false;
        }

        CompoundTag compoundTag = data.entityData.copy();
        removeIgnoredBeeTags(compoundTag);
        compoundTag.put("HivePos", NbtUtils.writeBlockPos(pos));
        compoundTag.putBoolean("NoGravity", true);
        Direction direction = state.getValue(BeehiveBlock.FACING);
        BlockPos blockPos = pos.relative(direction);
        boolean bl = !level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty();
        if (bl && releaseStatus != BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY) {
            return false;
        }

        Entity entity = EntityType.loadEntityRecursive(compoundTag, level, entityx -> entityx);
        if (entity != null) {
            if (!entity.getType().is(EntityTypeTags.BEEHIVE_INHABITORS)) {
                return false;
            }

            if (entity instanceof Bee bee) {
                if (savedFlowerPos != null && !bee.hasSavedFlowerPos() && level.random.nextFloat() < 0.9F) {
                    bee.setSavedFlowerPos(savedFlowerPos);
                }

                if (releaseStatus == BeehiveBlockEntity.BeeReleaseStatus.HONEY_DELIVERED) {
                    bee.dropOffNectar();
                    if (state.is(BlockTags.BEEHIVES, hiveState -> hiveState.hasProperty(BeehiveBlock.HONEY_LEVEL))) {
                        int i = getHoneyLevel(state);
                        if (i < 5) {
                            int j = level.random.nextInt(100) == 0 ? 2 : 1;
                            if (i + j > 5) {
                                j--;
                            }

                            level.setBlockAndUpdate(pos, state.setValue(BeehiveBlock.HONEY_LEVEL, i + j));
                        }
                    }
                }

                setBeeReleaseData(data.ticksInHive, bee);
                if (storedInHives != null) {
                    storedInHives.add(bee);
                }

                float f = entity.getBbWidth();
                double d = bl ? 0.0 : 0.55 + f / 2.0F;
                double e = pos.getX() + 0.5 + d * direction.getStepX();
                double g = pos.getY() + 0.5 - entity.getBbHeight() / 2.0F;
                double h = pos.getZ() + 0.5 + d * direction.getStepZ();
                entity.moveTo(e, g, h, entity.getYRot(), entity.getXRot());
            }

            level.playSound((Player)null, pos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, level.getBlockState(pos)));
            return level.addFreshEntity(entity);
        } else {
            return false;
        }
    }

    static void removeIgnoredBeeTags(CompoundTag tag) {
        for (String string : IGNORED_BEE_TAGS) {
            tag.remove(string);
        }
    }

    private static void setBeeReleaseData(int timeInHive, Bee bee) {
        int i = bee.getAge();
        if (i < 0) {
            bee.setAge(Math.min(0, i + timeInHive));
        } else if (i > 0) {
            bee.setAge(Math.max(0, i - timeInHive));
        }

        bee.setInLoveTime(Math.max(0, bee.getInLoveTime() - timeInHive));
    }

    private boolean hasSavedFlowerPos() {
        return this.savedFlowerPos != null;
    }

    private static void tickOccupants(Level level, BlockPos pos, BlockState state, List<BeehiveBlockEntity.BeeData> data, @Nullable BlockPos savedFlowerPos) {
        boolean bl = false;
        Iterator<BeehiveBlockEntity.BeeData> iterator = data.iterator();

        while (iterator.hasNext()) {
            BeehiveBlockEntity.BeeData beeData = iterator.next();
            if (beeData.ticksInHive > beeData.minOccupationTicks) {
                BeehiveBlockEntity.BeeReleaseStatus beeReleaseStatus = beeData.entityData.getBoolean("HasNectar")
                    ? BeehiveBlockEntity.BeeReleaseStatus.HONEY_DELIVERED
                    : BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED;
                if (releaseOccupant(level, pos, state, beeData, null, beeReleaseStatus, savedFlowerPos)) {
                    bl = true;
                    iterator.remove();
                }
            }

            beeData.ticksInHive++;
        }

        if (bl) {
            setChanged(level, pos, state);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BeehiveBlockEntity beehive) {
        tickOccupants(level, pos, state, beehive.stored, beehive.savedFlowerPos);
        if (!beehive.stored.isEmpty() && level.getRandom().nextDouble() < 0.005) {
            double d = pos.getX() + 0.5;
            double e = pos.getY();
            double f = pos.getZ() + 0.5;
            level.playSound(null, d, e, f, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        DebugPackets.sendHiveInfo(level, pos, state, beehive);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.stored.clear();
        ListTag listTag = tag.getList("Bees", 10);

        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag = listTag.getCompound(i);
            BeehiveBlockEntity.BeeData beeData = new BeehiveBlockEntity.BeeData(
                compoundTag.getCompound("EntityData").copy(), compoundTag.getInt("TicksInHive"), compoundTag.getInt("MinOccupationTicks")
            );
            this.stored.add(beeData);
        }

        this.savedFlowerPos = null;
        if (tag.contains("FlowerPos")) {
            this.savedFlowerPos = NbtUtils.readBlockPos(tag.getCompound("FlowerPos"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Bees", this.writeBees());
        if (this.hasSavedFlowerPos()) {
            tag.put("FlowerPos", NbtUtils.writeBlockPos(this.savedFlowerPos));
        }
    }

    public ListTag writeBees() {
        ListTag listTag = new ListTag();

        for (BeehiveBlockEntity.BeeData beeData : this.stored) {
            CompoundTag compoundTag = beeData.entityData.copy();
            compoundTag.remove("UUID");
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.put("EntityData", compoundTag);
            compoundTag2.putInt("TicksInHive", beeData.ticksInHive);
            compoundTag2.putInt("MinOccupationTicks", beeData.minOccupationTicks);
            listTag.add(compoundTag2);
        }

        return listTag;
    }

    static class BeeData {
        final CompoundTag entityData;
        int ticksInHive;
        final int minOccupationTicks;

        BeeData(CompoundTag entityData, int ticksInHive, int minOccupationTicks) {
            BeehiveBlockEntity.removeIgnoredBeeTags(entityData);
            this.entityData = entityData;
            this.ticksInHive = ticksInHive;
            this.minOccupationTicks = minOccupationTicks;
        }
    }

    public enum BeeReleaseStatus {
        HONEY_DELIVERED,
        BEE_RELEASED,
        EMERGENCY;
    }
}

