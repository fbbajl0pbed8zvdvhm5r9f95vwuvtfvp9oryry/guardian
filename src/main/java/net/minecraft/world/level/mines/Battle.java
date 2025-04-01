package net.minecraft.world.level.mines;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;

public class Battle implements MineEvent {
    private static final int MAX_SPAWN_ATTEMPTS = 500;
    private final ResourceLocation id;
    private final List<Battle.Wave> waves;
    private final List<UUID> spawnedMobs;
    private int currentWave;
    private long waveCompletedTick;
    private BlockPos position;
    private MineEvent.Status status;
    public static final MapCodec<Battle> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("id").forGetter(battle -> battle.id),
                Battle.Wave.CODEC.listOf().fieldOf("waves").forGetter(battle -> battle.waves),
                UUIDUtil.CODEC.listOf().fieldOf("spawned_mobs").forGetter(battle -> battle.spawnedMobs),
                Codec.INT.fieldOf("current_wave").forGetter(battle -> battle.currentWave),
                Codec.LONG.fieldOf("wave_completed_tick").forGetter(battle -> battle.waveCompletedTick),
                BlockPos.CODEC.fieldOf("position").forGetter(battle -> battle.position),
                MineEvent.Status.CODEC.fieldOf("status").forGetter(battle -> battle.status)
            )
            .apply(instance, Battle::new)
    );

    public Battle(ResourceLocation resourceLocation, List<Battle.Wave> list, List<UUID> list2, int i, long l, BlockPos blockPos, MineEvent.Status status) {
        this.id = resourceLocation;
        this.waves = list;
        this.spawnedMobs = new ArrayList<>(list2);
        this.currentWave = i;
        this.waveCompletedTick = l;
        this.position = blockPos;
        this.status = status;
    }

    public Battle(ResourceLocation resourceLocation, List<Battle.Wave> list) {
        this(resourceLocation, list, List.of(), -1, 0L, BlockPos.ZERO, MineEvent.Status.ACTIVE);
    }

    @Override
    public void tick(ServerLevel serverLevel) {
        if (this.getStatus() != MineEvent.Status.ACTIVE) {
            CustomBossEvents customBossEvents = serverLevel.theGame().getCustomBossEvents();
            CustomBossEvent customBossEvent = customBossEvents.get(this.id);
            if (customBossEvent != null) {
                customBossEvents.remove(customBossEvent);
            }
        } else {
            long l = serverLevel.getGameTime();
            if (this.currentWave == -1) {
                this.currentWave = 0;
                this.waveCompletedTick = l;
            }

            if (this.waveCompletedTick >= 0L) {
                if (this.currentWave < this.waves.size()) {
                    Battle.Wave wave = this.waves.get(this.currentWave);
                    CustomBossEvents customBossEvents2 = serverLevel.theGame().getCustomBossEvents();
                    long m = this.waveCompletedTick + wave.ticksDelay();
                    if (m < l) {
                        this.spawnWave(wave, serverLevel);
                        this.waveCompletedTick = -1L;
                        CustomBossEvent customBossEvent2 = customBossEvents2.get(this.id);
                        if (customBossEvent2 != null) {
                            customBossEvents2.remove(customBossEvent2);
                        }
                    } else {
                        CustomBossEvent customBossEvent3 = customBossEvents2.get(this.id);
                        if (customBossEvent3 == null) {
                            customBossEvent3 = customBossEvents2.create(this.id, wave.countdown);
                        }

                        customBossEvent3.setMax(wave.ticksDelay);
                        customBossEvent3.setName(wave.countdown);
                        customBossEvent3.setValue((int)(l - this.waveCompletedTick));
                        customBossEvent3.setPlayers(serverLevel.players());
                    }
                }
            } else {
                List<Entity> list = this.spawnedMobs
                    .stream()
                    .flatMap(uUID -> Optional.ofNullable(serverLevel.getEntity(uUID)).filter(Entity::isAlive).stream())
                    .toList();
                if (this.currentWave < this.waves.size()) {
                    Battle.Wave wave2 = this.waves.get(this.currentWave);
                    if (wave2.showBar) {
                        CustomBossEvents customBossEvents3 = serverLevel.theGame().getCustomBossEvents();
                        CustomBossEvent customBossEvent4 = customBossEvents3.get(this.id);
                        if (customBossEvent4 == null) {
                            customBossEvent4 = customBossEvents3.create(this.id, Component.translatable("world.event.remaining"));
                        }

                        customBossEvent4.setName(Component.translatable("world.event.remaining"));
                        customBossEvent4.setMax(this.spawnedMobs.size());
                        customBossEvent4.setValue(list.size());
                        customBossEvent4.setPlayers(serverLevel.players());
                    }
                }

                if (list.isEmpty()) {
                    this.currentWave++;
                    this.waveCompletedTick = l;
                } else {
                    this.position = list.getFirst().blockPosition();
                }
            }

            this.status = this.currentWave < this.waves.size() ? MineEvent.Status.ACTIVE : MineEvent.Status.WON;
        }
    }

    @Override
    public void end(ServerLevel serverLevel, boolean bl) {
        this.status = bl ? MineEvent.Status.WON : MineEvent.Status.FAILED;
        this.currentWave = this.waves.size();
        this.waveCompletedTick = -1L;
        CustomBossEvents customBossEvents = serverLevel.theGame().getCustomBossEvents();
        CustomBossEvent customBossEvent = customBossEvents.get(this.id);
        if (customBossEvent != null) {
            customBossEvents.remove(customBossEvent);
        }
    }

    @Override
    public BlockPos getPosition() {
        return this.position;
    }

    public void spawnWave(Battle.Wave wave, ServerLevel serverLevel) {
        this.spawnedMobs.clear();

        for (Battle.SpawnGroup spawnGroup : wave.groups) {
            Optional<Holder<EntityType<?>>> optional = spawnGroup.types.getRandomElement(serverLevel.getRandom());
            if (!optional.isEmpty()) {
                Holder<EntityType<?>> holder = optional.get();
                int i = spawnGroup.count.sample(serverLevel.getRandom());

                for (int j = 0; j < i; j++) {
                    BlockPos blockPos = spawnGroup.spawnStrategy.getSpawnPos(serverLevel);
                    if (blockPos != null) {
                        Entity entity = holder.value().spawn(serverLevel, blockPos, EntitySpawnReason.EVENT);
                        if (entity instanceof Mob mob) {
                            if (spawnGroup.useBabyMobs) {
                                mob.setBaby(true);
                                if (mob instanceof Zombie zombie) {
                                    Item item = Items.CHAINMAIL_HELMET;
                                    mob.equipItemIfPossible(serverLevel, item.getDefaultInstance());
                                }
                            }

                            mob.setPersistenceRequired();
                            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, -1), mob);
                            this.spawnedMobs.add(entity.getUUID());
                        }
                    }
                }
            }
        }
    }

    @Override
    public MineEvent.Status getStatus() {
        return this.status;
    }

    @Override
    public MapCodec<Battle> codec() {
        return CODEC;
    }

    public static Battle.Builder builder(ServerLevel serverLevel, String string) {
        return new Battle.Builder(serverLevel.dimension().location().withSuffix("/" + string));
    }

    public static class Builder {
        private final ResourceLocation id;
        private final List<Battle.Wave> waves = new ArrayList<>();

        public Builder(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        public Battle.Builder withWave(Consumer<Battle.Wave.Builder> consumer) {
            Battle.Wave.Builder builder = new Battle.Wave.Builder();
            consumer.accept(builder);
            this.waves.add(builder.build());
            return this;
        }

        public Battle build() {
            return new Battle(this.id, this.waves);
        }
    }

    public record SpawnGroup(HolderSet<EntityType<?>> types, boolean useBabyMobs, IntProvider count, Battle.SpawnStrategy spawnStrategy) {
        public static final Codec<Battle.SpawnGroup> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("types").forGetter(Battle.SpawnGroup::types),
                    Codec.BOOL.fieldOf("useBabyMobs").forGetter(Battle.SpawnGroup::useBabyMobs),
                    IntProvider.CODEC.fieldOf("count").forGetter(Battle.SpawnGroup::count),
                    Battle.SpawnStrategy.CODEC.fieldOf("spawn_strategy").forGetter(Battle.SpawnGroup::spawnStrategy)
                )
                .apply(instance, Battle.SpawnGroup::new)
        );

        public static class Builder {
            private HolderSet<EntityType<?>> types = HolderSet.empty();
            private Boolean useBabyMobs = false;
            private IntProvider count = ConstantInt.of(1);
            private Battle.SpawnStrategy spawnStrategy = new Battle.SpawnStrategy(Battle.SpawnType.NEAR_PLAYER, BlockPos.ZERO, 40, false);

            public Battle.SpawnGroup.Builder types(HolderSet<EntityType<?>> holderSet) {
                this.types = holderSet;
                return this;
            }

            public Battle.SpawnGroup.Builder type(EntityType<?> entityType) {
                return this.types(HolderSet.direct(entityType.builtInRegistryHolder()));
            }

            public Battle.SpawnGroup.Builder useBabyMobs(boolean bl) {
                this.useBabyMobs = bl;
                return this;
            }

            public Battle.SpawnGroup.Builder count(IntProvider intProvider) {
                this.count = intProvider;
                return this;
            }

            public Battle.SpawnGroup.Builder count(int i) {
                return this.count(ConstantInt.of(i));
            }

            public Battle.SpawnGroup.Builder withSpawnStrategy(Consumer<Battle.SpawnStrategy.Builder> consumer) {
                Battle.SpawnStrategy.Builder builder = new Battle.SpawnStrategy.Builder();
                consumer.accept(builder);
                this.spawnStrategy = builder.build();
                return this;
            }

            public Battle.SpawnGroup build() {
                return new Battle.SpawnGroup(this.types, this.useBabyMobs, this.count, this.spawnStrategy);
            }
        }
    }

    public record SpawnStrategy(Battle.SpawnType type, BlockPos offset, int range, boolean allowInAir) {
        public static final Codec<Battle.SpawnStrategy> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Battle.SpawnType.CODEC.fieldOf("type").forGetter(Battle.SpawnStrategy::type),
                    BlockPos.CODEC.fieldOf("offset").forGetter(Battle.SpawnStrategy::offset),
                    ExtraCodecs.POSITIVE_INT.fieldOf("range").forGetter(Battle.SpawnStrategy::range),
                    Codec.BOOL.fieldOf("allow_in_air").forGetter(Battle.SpawnStrategy::allowInAir)
                )
                .apply(instance, Battle.SpawnStrategy::new)
        );

        @Nullable
        public BlockPos getSpawnPos(ServerLevel serverLevel) {
            return switch (this.type) {
                case FIXED_POSITION -> this.offset;
                case ON_HEIGHTMAP -> this.offset.atY(serverLevel.getHeight(Heightmap.Types.WORLD_SURFACE, this.offset) + 1);
                case NEAR_POSITION -> this.positionNear(serverLevel, this.offset);
                case NEAR_PLAYER -> this.positionNearPlayer(serverLevel);
                case WARDEN_ARENA -> serverLevel.WARDEN_ARENA_POS.offset(5, 2, -1);
            };
        }

        @Nullable
        private BlockPos positionNear(ServerLevel serverLevel, BlockPos blockPos) {
            RandomSource randomSource = serverLevel.getRandom();

            for (int i = 0; i < 500; i++) {
                BlockPos blockPos2 = blockPos.offset(
                    randomSource.nextIntBetweenInclusive(-this.range, this.range), 0, randomSource.nextIntBetweenInclusive(-this.range, this.range)
                );
                if (this.allowInAir) {
                    if (isOkSpawnSpace(serverLevel, blockPos2)) {
                        return blockPos2;
                    }
                } else {
                    BlockPos.MutableBlockPos mutableBlockPos = blockPos2.mutable();

                    while (isEmpty(serverLevel, mutableBlockPos) && Math.abs(mutableBlockPos.getY() - blockPos.getY()) < this.range) {
                        mutableBlockPos.move(Direction.DOWN);
                    }

                    mutableBlockPos.move(Direction.UP);

                    while (!isEmpty(serverLevel, mutableBlockPos) && Math.abs(mutableBlockPos.getY() - blockPos.getY()) < this.range) {
                        mutableBlockPos.move(Direction.UP);
                    }

                    if (!isEmpty(serverLevel, mutableBlockPos.below()) && isOkSpawnSpace(serverLevel, mutableBlockPos)) {
                        return mutableBlockPos.immutable();
                    }
                }
            }

            return null;
        }

        private static boolean isEmpty(ServerLevel serverLevel, BlockPos blockPos) {
            return serverLevel.getBlockState(blockPos).getCollisionShape(serverLevel, blockPos).isEmpty();
        }

        private static boolean isOkSpawnSpace(ServerLevel serverLevel, BlockPos blockPos) {
            for (BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-1, 0, -1), blockPos.offset(1, 1, 1))) {
                if (!isEmpty(serverLevel, blockPos2)) {
                    return false;
                }
            }

            return true;
        }

        @Nullable
        private BlockPos positionNearPlayer(ServerLevel serverLevel) {
            List<ServerPlayer> list = serverLevel.getPlayers(serverPlayer -> serverPlayer.isAlive() && !serverPlayer.isSpectator());
            return list.isEmpty()
                ? this.positionNear(serverLevel, this.offset)
                : this.positionNear(serverLevel, Util.getRandom(list, serverLevel.getRandom()).blockPosition().offset(this.offset));
        }

        public static class Builder {
            private Battle.SpawnType type = Battle.SpawnType.NEAR_PLAYER;
            private BlockPos offset = BlockPos.ZERO;
            private int range = 20;
            private boolean allowInAir = false;

            public Battle.SpawnStrategy.Builder type(Battle.SpawnType spawnType) {
                this.type = spawnType;
                return this;
            }

            public Battle.SpawnStrategy.Builder offset(BlockPos blockPos) {
                this.offset = blockPos;
                return this;
            }

            public Battle.SpawnStrategy.Builder range(int i) {
                this.range = i;
                return this;
            }

            public boolean allowedInAir() {
                this.allowInAir = true;
                return true;
            }

            public Battle.SpawnStrategy build() {
                return new Battle.SpawnStrategy(this.type, this.offset, this.range, this.allowInAir);
            }
        }
    }

    public enum SpawnType implements StringRepresentable {
        FIXED_POSITION("fixed_position"),
        ON_HEIGHTMAP("on_heightmap"),
        NEAR_POSITION("near_position"),
        NEAR_PLAYER("near_player"),
        WARDEN_ARENA("warden_arena");

        public static final Codec<Battle.SpawnType> CODEC = StringRepresentable.fromEnum(Battle.SpawnType::values);
        private final String id;

        SpawnType(final String string) {
            this.id = string;
        }

        @Override
        public String getSerializedName() {
            return this.id;
        }
    }

    public record Wave(List<Battle.SpawnGroup> groups, boolean showBar, Component countdown, int ticksDelay) {
        public static final Codec<Battle.Wave> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Battle.SpawnGroup.CODEC.listOf().fieldOf("groups").forGetter(Battle.Wave::groups),
                    Codec.BOOL.fieldOf("show_bar").forGetter(Battle.Wave::showBar),
                    ComponentSerialization.CODEC.fieldOf("countdown").forGetter(Battle.Wave::countdown),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks_delay").forGetter(Battle.Wave::ticksDelay)
                )
                .apply(instance, Battle.Wave::new)
        );

        public static class Builder {
            private final List<Battle.SpawnGroup> groups = new ArrayList<>();
            private boolean showBar = true;
            private Component countdown = Component.translatable("world.event.next_wave");
            private int ticksDelay = 0;

            public Battle.Wave.Builder spawns(Consumer<Battle.SpawnGroup.Builder> consumer) {
                Battle.SpawnGroup.Builder builder = new Battle.SpawnGroup.Builder();
                consumer.accept(builder);
                this.groups.add(builder.build());
                return this;
            }

            public Battle.Wave.Builder noBossBar() {
                this.showBar = false;
                return this;
            }

            public Battle.Wave.Builder countdownLabel(Component component) {
                this.countdown = component;
                return this;
            }

            public Battle.Wave.Builder ticksDelay(int i) {
                this.ticksDelay = i;
                return this;
            }

            public Battle.Wave build() {
                return new Battle.Wave(this.groups, this.showBar, this.countdown, this.ticksDelay);
            }
        }
    }
}

