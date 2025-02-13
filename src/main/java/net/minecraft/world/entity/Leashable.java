package net.minecraft.world.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;

public interface Leashable {
    String LEASH_TAG = "leash";
    double LEASH_TOO_FAR_DIST = 10.0;
    double LEASH_ELASTIC_DIST = 6.0;

    @Nullable
    Leashable.LeashData getLeashData();

    void setLeashData(@Nullable Leashable.LeashData leashData);

    default boolean isLeashed() {
        return this.getLeashData() != null && this.getLeashData().leashHolder != null;
    }

    default boolean mayBeLeashed() {
        return this.getLeashData() != null;
    }

    default boolean canHaveALeashAttachedToIt() {
        return this.canBeLeashed() && !this.isLeashed();
    }

    default boolean canBeLeashed() {
        return true;
    }

    default void setDelayedLeashHolderId(int i) {
        this.setLeashData(new Leashable.LeashData(i));
        dropLeash((Entity & Leashable)this, false, false);
    }

    default void readLeashData(CompoundTag compoundTag) {
        Leashable.LeashData leashData = compoundTag.read("leash", Leashable.LeashData.CODEC).orElse(null);
        if (this.getLeashData() != null && leashData == null) {
            this.removeLeash();
        }

        this.setLeashData(leashData);
    }

    default void writeLeashData(CompoundTag compoundTag, @Nullable Leashable.LeashData leashData) {
        compoundTag.storeNullable("leash", Leashable.LeashData.CODEC, leashData);
    }

    private static <E extends Entity & Leashable> void restoreLeashFromSave(E entity, Leashable.LeashData leashData) {
        if (leashData.delayedLeashInfo != null && entity.level() instanceof ServerLevel serverLevel) {
            Optional<UUID> optional = leashData.delayedLeashInfo.left();
            Optional<BlockPos> optional2 = leashData.delayedLeashInfo.right();
            if (optional.isPresent()) {
                Entity entity2 = serverLevel.getEntity(optional.get());
                if (entity2 != null) {
                    setLeashedTo(entity, entity2, true);
                    return;
                }
            } else if (optional2.isPresent()) {
                setLeashedTo(entity, LeashFenceKnotEntity.getOrCreateKnot(serverLevel, optional2.get()), true);
                return;
            }

            if (entity.tickCount > 100) {
                entity.spawnAtLocation(serverLevel, Items.LEAD);
                entity.setLeashData(null);
            }
        }
    }

    default void dropLeash() {
        dropLeash((Entity & Leashable)this, true, true);
    }

    default void removeLeash() {
        dropLeash((Entity & Leashable)this, true, false);
    }

    default void onLeashRemoved() {
    }

    private static <E extends Entity & Leashable> void dropLeash(E entity, boolean bl, boolean bl2) {
        Leashable.LeashData leashData = entity.getLeashData();
        if (leashData != null && leashData.leashHolder != null) {
            entity.setLeashData(null);
            entity.onLeashRemoved();
            if (entity.level() instanceof ServerLevel serverLevel) {
                if (bl2) {
                    entity.spawnAtLocation(serverLevel, Items.LEAD);
                }

                if (bl) {
                    serverLevel.getChunkSource().broadcast(entity, new ClientboundSetEntityLinkPacket(entity, null));
                }
            }
        }
    }

    static <E extends Entity & Leashable> void tickLeash(ServerLevel serverLevel, E entity) {
        Leashable.LeashData leashData = entity.getLeashData();
        if (leashData != null && leashData.delayedLeashInfo != null) {
            restoreLeashFromSave(entity, leashData);
        }

        if (leashData != null && leashData.leashHolder != null) {
            if (!entity.isAlive() || !leashData.leashHolder.isAlive()) {
                if (serverLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                    entity.dropLeash();
                } else {
                    entity.removeLeash();
                }
            }

            Entity entity2 = entity.getLeashHolder();
            if (entity2 != null && entity2.level() == entity.level()) {
                float f = entity.distanceTo(entity2);
                if (!entity.handleLeashAtDistance(entity2, f)) {
                    return;
                }

                if (f > 10.0) {
                    entity.leashTooFarBehaviour();
                } else if (f > 6.0) {
                    entity.elasticRangeLeashBehaviour(entity2, f);
                    entity.checkSlowFallDistance();
                } else {
                    entity.closeRangeLeashBehaviour(entity2);
                }
            }
        }
    }

    default boolean handleLeashAtDistance(Entity entity, float f) {
        return true;
    }

    default void leashTooFarBehaviour() {
        this.dropLeash();
    }

    default void closeRangeLeashBehaviour(Entity entity) {
    }

    default void elasticRangeLeashBehaviour(Entity entity, float f) {
        legacyElasticRangeLeashBehaviour((Entity & Leashable)this, entity, f);
    }

    private static <E extends Entity & Leashable> void legacyElasticRangeLeashBehaviour(E entity, Entity entity2, float f) {
        double d = (entity2.getX() - entity.getX()) / f;
        double e = (entity2.getY() - entity.getY()) / f;
        double g = (entity2.getZ() - entity.getZ()) / f;
        entity.setDeltaMovement(entity.getDeltaMovement().add(Math.copySign(d * d * 0.4, d), Math.copySign(e * e * 0.4, e), Math.copySign(g * g * 0.4, g)));
    }

    default void setLeashedTo(Entity entity, boolean bl) {
        setLeashedTo((Entity & Leashable)this, entity, bl);
    }

    private static <E extends Entity & Leashable> void setLeashedTo(E entity, Entity entity2, boolean bl) {
        Leashable.LeashData leashData = entity.getLeashData();
        if (leashData == null) {
            leashData = new Leashable.LeashData(entity2);
            entity.setLeashData(leashData);
        } else {
            leashData.setLeashHolder(entity2);
        }

        if (bl && entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.getChunkSource().broadcast(entity, new ClientboundSetEntityLinkPacket(entity, entity2));
        }

        if (entity.isPassenger()) {
            entity.stopRiding();
        }
    }

    @Nullable
    default Entity getLeashHolder() {
        return getLeashHolder((Entity & Leashable)this);
    }

    @Nullable
    private static <E extends Entity & Leashable> Entity getLeashHolder(E entity) {
        Leashable.LeashData leashData = entity.getLeashData();
        if (leashData == null) {
            return null;
        }

        if (leashData.delayedLeashHolderId != 0
            && entity.level().isClientSide
            && entity.level().getEntity(leashData.delayedLeashHolderId) instanceof Entity entity2) {
            leashData.setLeashHolder(entity2);
        }

        return leashData.leashHolder;
    }

    final class LeashData {
        public static final Codec<Leashable.LeashData> CODEC = Codec.xor(UUIDUtil.CODEC.fieldOf("UUID").codec(), BlockPos.CODEC)
            .xmap(
                Leashable.LeashData::new,
                leashData -> {
                    if (leashData.leashHolder instanceof LeashFenceKnotEntity leashFenceKnotEntity) {
                        return Either.right(leashFenceKnotEntity.getPos());
                    } else {
                        return leashData.leashHolder != null
                            ? Either.left(leashData.leashHolder.getUUID())
                            : Objects.requireNonNull(leashData.delayedLeashInfo, "Invalid LeashData had no attachment");
                    }
                }
            );
        int delayedLeashHolderId;
        @Nullable
        public Entity leashHolder;
        @Nullable
        public Either<UUID, BlockPos> delayedLeashInfo;

        private LeashData(Either<UUID, BlockPos> either) {
            this.delayedLeashInfo = either;
        }

        LeashData(Entity entity) {
            this.leashHolder = entity;
        }

        LeashData(int i) {
            this.delayedLeashHolderId = i;
        }

        public void setLeashHolder(Entity entity) {
            this.leashHolder = entity;
            this.delayedLeashInfo = null;
            this.delayedLeashHolderId = 0;
        }
    }
}

