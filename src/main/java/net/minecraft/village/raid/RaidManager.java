package net.minecraft.village.raid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.PointOfInterestTypeTags;
import net.minecraft.server.network.DebugInfoSender;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;
import net.minecraft.world.poi.PointOfInterest;
import net.minecraft.world.poi.PointOfInterestStorage;

public class RaidManager extends PersistentState {
    private static final String RAIDS = "raids";
    public static final Codec<RaidManager> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                RaidManager.RaidWithid.CODEC
                    .listOf()
                    .optionalFieldOf("raids", List.of())
                    .forGetter(raidManager -> raidManager.raids.int2ObjectEntrySet().stream().map(RaidManager.RaidWithid::fromMapEntry).toList()),
                Codec.INT.fieldOf("next_id").forGetter(raidManager -> raidManager.nextAvailableId),
                Codec.INT.fieldOf("tick").forGetter(raidManager -> raidManager.currentTime)
            )
            .apply(instance, RaidManager::new)
    );
    public static final PersistentStateType<RaidManager> STATE_TYPE = new PersistentStateType<>("raids", RaidManager::new, CODEC, DataFixTypes.SAVED_DATA_RAIDS);
    public static final PersistentStateType<RaidManager> END_STATE_TYPE = new PersistentStateType<>(
        "raids_end", RaidManager::new, CODEC, DataFixTypes.SAVED_DATA_RAIDS
    );
    private final Int2ObjectMap<Raid> raids = new Int2ObjectOpenHashMap<>();
    private int nextAvailableId = 1;
    private int currentTime;

    public static PersistentStateType<RaidManager> getPersistentStateType(RegistryEntry<DimensionType> dimensionType) {
        return dimensionType.matchesKey(DimensionTypes.THE_END) ? END_STATE_TYPE : STATE_TYPE;
    }

    public RaidManager() {
        this.markDirty();
    }

    private RaidManager(List<RaidManager.RaidWithid> raids, int nextAvailableId, int currentTime) {
        for (RaidManager.RaidWithid raidWithid : raids) {
            this.raids.put(raidWithid.id, raidWithid.raid);
        }

        this.nextAvailableId = nextAvailableId;
        this.currentTime = currentTime;
    }

    @Nullable
    public Raid getRaid(int id) {
        return this.raids.get(id);
    }

    public OptionalInt getRaidId(Raid raid) {
        for (Entry<Raid> entry : this.raids.int2ObjectEntrySet()) {
            if (entry.getValue() == raid) {
                return OptionalInt.of(entry.getIntKey());
            }
        }

        return OptionalInt.empty();
    }

    public void tick(ServerWorld world) {
        this.currentTime++;
        Iterator<Raid> iterator = this.raids.values().iterator();

        while (iterator.hasNext()) {
            Raid raid = iterator.next();
            if (world.getGameRules().getBoolean(GameRules.DISABLE_RAIDS)) {
                raid.invalidate();
            }

            if (raid.hasStopped()) {
                iterator.remove();
                this.markDirty();
            } else {
                raid.tick(world);
            }
        }

        if (this.currentTime % 200 == 0) {
            this.markDirty();
        }

        DebugInfoSender.sendRaids(world, this.raids.values());
    }

    public static boolean isValidRaiderFor(RaiderEntity raider) {
        return raider.isAlive() && raider.canJoinRaid() && raider.getDespawnCounter() <= 2400;
    }

    @Nullable
    public Raid startRaid(ServerPlayerEntity player, BlockPos pos) {
        if (player.isSpectator()) {
            return null;
        }

        ServerWorld serverWorld = player.getServerWorld();
        if (serverWorld.getGameRules().getBoolean(GameRules.DISABLE_RAIDS)) {
            return null;
        }

        DimensionType dimensionType = serverWorld.getDimension();
        if (!dimensionType.hasRaids()) {
            return null;
        }

        List<PointOfInterest> list = serverWorld.getPointOfInterestStorage()
            .getInCircle(poiType -> poiType.isIn(PointOfInterestTypeTags.VILLAGE), pos, 64, PointOfInterestStorage.OccupationStatus.IS_OCCUPIED)
            .toList();
        int i = 0;
        Vec3d vec3d = Vec3d.ZERO;

        for (PointOfInterest pointOfInterest : list) {
            BlockPos blockPos = pointOfInterest.getPos();
            vec3d = vec3d.add(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            i++;
        }

        BlockPos blockPos2;
        if (i > 0) {
            vec3d = vec3d.multiply(1.0 / i);
            blockPos2 = BlockPos.ofFloored(vec3d);
        } else {
            blockPos2 = pos;
        }

        Raid raid = this.getOrCreateRaid(serverWorld, blockPos2);
        if (!raid.hasStarted() && !this.raids.containsValue(raid)) {
            this.raids.put(this.nextId(), raid);
        }

        if (!raid.hasStarted() || raid.getBadOmenLevel() < raid.getMaxAcceptableBadOmenLevel()) {
            raid.start(player);
        }

        this.markDirty();
        return raid;
    }

    private Raid getOrCreateRaid(ServerWorld world, BlockPos pos) {
        Raid raid = world.getRaidAt(pos);
        return raid != null ? raid : new Raid(pos, world.getDifficulty());
    }

    public static RaidManager fromNbt(NbtCompound nbt) {
        return CODEC.parse(NbtOps.INSTANCE, nbt).resultOrPartial().orElseGet(RaidManager::new);
    }

    private int nextId() {
        return ++this.nextAvailableId;
    }

    @Nullable
    public Raid getRaidAt(BlockPos pos, int searchDistance) {
        Raid raid = null;
        double d = searchDistance;

        for (Raid raid2 : this.raids.values()) {
            double e = raid2.getCenter().getSquaredDistance(pos);
            if (raid2.isActive() && e < d) {
                raid = raid2;
                d = e;
            }
        }

        return raid;
    }

    record RaidWithid(int id, Raid raid) {
        public static final Codec<RaidManager.RaidWithid> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(Codec.INT.fieldOf("id").forGetter(RaidManager.RaidWithid::id), Raid.CODEC.forGetter(RaidManager.RaidWithid::raid))
                .apply(instance, RaidManager.RaidWithid::new)
        );

        public static RaidManager.RaidWithid fromMapEntry(Entry<Raid> entry) {
            return new RaidManager.RaidWithid(entry.getIntKey(), entry.getValue());
        }
    }
}

