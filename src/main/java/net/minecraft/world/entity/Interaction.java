package net.minecraft.world.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public class Interaction extends Entity implements Attackable, Targeting {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<Float> DATA_WIDTH_ID;
    private static final EntityDataAccessor<Float> DATA_HEIGHT_ID;
    private static final EntityDataAccessor<Boolean> DATA_RESPONSE_ID;
    private static final String TAG_WIDTH = "width";
    private static final String TAG_HEIGHT = "height";
    private static final String TAG_ATTACK = "attack";
    private static final String TAG_INTERACTION = "interaction";
    private static final String TAG_RESPONSE = "response";
    @Nullable
    private PlayerAction attack;
    @Nullable
    private PlayerAction interaction;

    public Interaction(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_WIDTH_ID, 1.0F);
        this.entityData.define(DATA_HEIGHT_ID, 1.0F);
        this.entityData.define(DATA_RESPONSE_ID, false);
    }

    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        if (compoundTag.contains("width", 99)) {
            this.setWidth(compoundTag.getFloat("width"));
        }

        if (compoundTag.contains("height", 99)) {
            this.setHeight(compoundTag.getFloat("height"));
        }

        DataResult var10000;
        Logger var10002;
        if (compoundTag.contains("attack")) {
            var10000 = Interaction.PlayerAction.CODEC.decode(NbtOps.INSTANCE, compoundTag.get("attack"));
            var10002 = LOGGER;
            Objects.requireNonNull(var10002);
            var10000.resultOrPartial(Util.prefix("Interaction entity", var10002::error)).ifPresent((pair) -> {
                this.attack = (PlayerAction)pair.getFirst();
            });
        } else {
            this.attack = null;
        }

        if (compoundTag.contains("interaction")) {
            var10000 = Interaction.PlayerAction.CODEC.decode(NbtOps.INSTANCE, compoundTag.get("interaction"));
            var10002 = LOGGER;
            Objects.requireNonNull(var10002);
            var10000.resultOrPartial(Util.prefix("Interaction entity", var10002::error)).ifPresent((pair) -> {
                this.interaction = (PlayerAction)pair.getFirst();
            });
        } else {
            this.interaction = null;
        }

        this.setResponse(compoundTag.getBoolean("response"));
        this.setBoundingBox(this.makeBoundingBox());
    }

    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putFloat("width", this.getWidth());
        compoundTag.putFloat("height", this.getHeight());
        if (this.attack != null) {
            Interaction.PlayerAction.CODEC.encodeStart(NbtOps.INSTANCE, this.attack).result().ifPresent((tag) -> {
                compoundTag.put("attack", tag);
            });
        }

        if (this.interaction != null) {
            Interaction.PlayerAction.CODEC.encodeStart(NbtOps.INSTANCE, this.interaction).result().ifPresent((tag) -> {
                compoundTag.put("interaction", tag);
            });
        }

        compoundTag.putBoolean("response", this.getResponse());
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        super.onSyncedDataUpdated(entityDataAccessor);
        if (DATA_HEIGHT_ID.equals(entityDataAccessor) || DATA_WIDTH_ID.equals(entityDataAccessor)) {
            this.setBoundingBox(this.makeBoundingBox());
        }

    }

    public boolean canBeHitByProjectile() {
        return false;
    }

    public boolean isPickable() {
        return true;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    public boolean skipAttackInteraction(Entity entity) {
        if (entity instanceof Player player) {
            this.attack = new PlayerAction(player.getUUID(), this.level().getGameTime());
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(serverPlayer, this, player.damageSources().generic(), 1.0F, 1.0F, false);
            }

            return !this.getResponse();
        } else {
            return false;
        }
    }

    public InteractionResult interact(Player player, InteractionHand interactionHand) {
        if (this.level().isClientSide) {
            return this.getResponse() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        } else {
            this.interaction = new PlayerAction(player.getUUID(), this.level().getGameTime());
            return InteractionResult.CONSUME;
        }
    }

    public void tick() {
    }

    @Nullable
    public LivingEntity getLastAttacker() {
        return this.attack != null ? this.level().getPlayerByUUID(this.attack.player()) : null;
    }

    @Nullable
    public LivingEntity getTarget() {
        return this.interaction != null ? this.level().getPlayerByUUID(this.interaction.player()) : null;
    }

    private void setWidth(float f) {
        this.entityData.set(DATA_WIDTH_ID, f);
    }

    private float getWidth() {
        return (Float)this.entityData.get(DATA_WIDTH_ID);
    }

    private void setHeight(float f) {
        this.entityData.set(DATA_HEIGHT_ID, f);
    }

    private float getHeight() {
        return (Float)this.entityData.get(DATA_HEIGHT_ID);
    }

    private void setResponse(boolean bl) {
        this.entityData.set(DATA_RESPONSE_ID, bl);
    }

    private boolean getResponse() {
        return (Boolean)this.entityData.get(DATA_RESPONSE_ID);
    }

    private EntityDimensions getDimensions() {
        return EntityDimensions.scalable(this.getWidth(), this.getHeight());
    }

    public EntityDimensions getDimensions(Pose pose) {
        return this.getDimensions();
    }

    protected AABB makeBoundingBox() {
        return this.getDimensions().makeBoundingBox(this.position());
    }

    static {
        DATA_WIDTH_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.FLOAT);
        DATA_HEIGHT_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.FLOAT);
        DATA_RESPONSE_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.BOOLEAN);
    }

    private static record PlayerAction(UUID player, long timestamp) {
        public static final Codec<PlayerAction> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(UUIDUtil.CODEC.fieldOf("player").forGetter(PlayerAction::player), Codec.LONG.fieldOf("timestamp").forGetter(PlayerAction::timestamp)).apply(instance, (BiFunction)(PlayerAction::new));
        });

        PlayerAction(UUID uUID, long l) {
            this.player = uUID;
            this.timestamp = l;
        }

        public UUID player() {
            return this.player;
        }

        public long timestamp() {
            return this.timestamp;
        }
    }
}

