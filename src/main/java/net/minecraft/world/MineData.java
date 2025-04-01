package net.minecraft.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class MineData extends SavedData {
    private static final String LEVEL_MINE_FILE_ID = "mine_data";
    public static final Codec<MineData> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.BOOL.fieldOf("is_mine").forGetter(mineData -> mineData.isMine),
                Codec.BOOL.fieldOf("has_placed_start_structures").forGetter(mineData -> mineData.hasPlacedStartStructures),
                StringRepresentable.fromEnum(MineData.MineState::values).fieldOf("mine_state").forGetter(mineData -> mineData.mineState),
                Codec.INT.fieldOf("leave_countdown").forGetter(mineData -> mineData.leaveCountdown),
                Codec.INT.fieldOf("experience_to_drop").forGetter(mineData -> mineData.experienceToDrop),
                Codec.INT.fieldOf("keys_to_roll").forGetter(mineData -> mineData.keysToRoll),
                BlockPos.CODEC.optionalFieldOf("travelling_block_activated").forGetter(mineData -> mineData.travellingBlockActivated),
                Codec.list(UUIDUtil.CODEC).fieldOf("dead_players").forGetter(mineData -> mineData.deadPlayers)
            )
            .apply(instance, MineData::new)
    );
    public static final SavedDataType<MineData> TYPE = new SavedDataType<>("mine_data", MineData::new, CODEC, DataFixTypes.SAVED_DATA_MINE_PROGRESS);
    public static final int LEAVE_COUNTDOWN = 200;
    private boolean isMine;
    private boolean hasPlacedStartStructures;
    private MineData.MineState mineState = MineData.MineState.ONGOING;
    private int leaveCountdown = 200;
    private int experienceToDrop = 0;
    private int keysToRoll = 0;
    private Optional<BlockPos> travellingBlockActivated = Optional.empty();
    private List<UUID> deadPlayers = new ArrayList<>();

    public MineData() {
        this.setDirty();
    }

    private MineData(boolean bl, boolean bl2, MineData.MineState mineState, int i, int j, int k, Optional<BlockPos> optional, List<UUID> list) {
        this.isMine = bl;
        this.hasPlacedStartStructures = bl2;
        this.mineState = mineState;
        this.leaveCountdown = i;
        this.keysToRoll = k;
        this.travellingBlockActivated = optional;
        this.experienceToDrop = j;
        this.deadPlayers.addAll(list);
    }

    public boolean isMine() {
        return this.isMine;
    }

    public void setMine(boolean bl) {
        this.isMine = bl;
        this.setDirty();
    }

    public boolean hasPlacedStartStructures() {
        return this.hasPlacedStartStructures;
    }

    public void setHasPlacedStartStructures(boolean bl) {
        this.hasPlacedStartStructures = bl;
        this.setDirty();
    }

    public MineData.MineState getMineState() {
        return this.mineState;
    }

    public void setMineState(MineData.MineState mineState) {
        this.mineState = mineState;
        this.setDirty();
    }

    public int getLeaveCountdown() {
        return this.leaveCountdown;
    }

    public void resetCountdown() {
        this.setDirty();
        this.leaveCountdown = 200;
    }

    public boolean countDown() {
        this.setDirty();
        return --this.leaveCountdown <= 0;
    }

    public boolean toggledMineTravellingBlock(BlockPos blockPos) {
        this.setDirty();
        if (this.travellingBlockActivated.isPresent()) {
            this.travellingBlockActivated = Optional.empty();
            this.resetCountdown();
            return false;
        } else {
            this.travellingBlockActivated = Optional.of(blockPos);
            return true;
        }
    }

    public void resetMineTravvelingBlock() {
        this.setDirty();
        this.travellingBlockActivated = Optional.empty();
        this.resetCountdown();
    }

    public int getExperienceToDrop() {
        return this.experienceToDrop;
    }

    public void addExperienceToDrop(int i) {
        this.experienceToDrop += i;
    }

    public int getKeysToRoll() {
        return this.keysToRoll;
    }

    public void addKeysToRoll(int i) {
        this.keysToRoll += i;
    }

    public void resetKeysToRoll() {
        this.keysToRoll = 0;
    }

    public void resetExperienceToDrop() {
        this.experienceToDrop = 0;
    }

    public Optional<BlockPos> getTravellingBlockActivated() {
        return this.travellingBlockActivated;
    }

    public void tick(ServerLevel serverLevel) {
    }

    public void addDeadPlayer(UUID uUID) {
        if (!this.deadPlayers.contains(uUID)) {
            this.deadPlayers.add(uUID);
        }
    }

    public boolean hasPlayerDied(UUID uUID) {
        return this.deadPlayers.contains(uUID);
    }

    public static MineData load(CompoundTag compoundTag) {
        return CODEC.parse(NbtOps.INSTANCE, compoundTag).resultOrPartial().orElseGet(MineData::new);
    }

    public enum MineState implements StringRepresentable {
        ONGOING,
        WON,
        FAILED;

        @Override
        public String getSerializedName() {
            return this.name();
        }
    }
}

