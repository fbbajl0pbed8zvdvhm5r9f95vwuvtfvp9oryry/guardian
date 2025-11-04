package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public record KineticWeapon(
    float minReach,
    float maxReach,
    float hitboxMargin,
    int contactCooldownTicks,
    int delayTicks,
    Optional<KineticWeapon.Condition> dismountConditions,
    Optional<KineticWeapon.Condition> knockbackConditions,
    Optional<KineticWeapon.Condition> damageConditions,
    float forwardMovement,
    float damageMultiplier,
    Optional<Holder<SoundEvent>> sound,
    Optional<Holder<SoundEvent>> hitSound
) {
    public static final Codec<KineticWeapon> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ExtraCodecs.floatRange(0.0F, 128.0F).optionalFieldOf("min_reach", 0.0F).forGetter(KineticWeapon::minReach),
                ExtraCodecs.floatRange(0.0F, 128.0F).optionalFieldOf("max_reach", 3.0F).forGetter(KineticWeapon::maxReach),
                ExtraCodecs.floatRange(0.0F, 1.0F).optionalFieldOf("hitbox_margin", 0.3F).forGetter(KineticWeapon::hitboxMargin),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("contact_cooldown_ticks", 10).forGetter(KineticWeapon::contactCooldownTicks),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("delay_ticks", 0).forGetter(KineticWeapon::delayTicks),
                KineticWeapon.Condition.CODEC.optionalFieldOf("dismount_conditions").forGetter(KineticWeapon::dismountConditions),
                KineticWeapon.Condition.CODEC.optionalFieldOf("knockback_conditions").forGetter(KineticWeapon::knockbackConditions),
                KineticWeapon.Condition.CODEC.optionalFieldOf("damage_conditions").forGetter(KineticWeapon::damageConditions),
                Codec.FLOAT.optionalFieldOf("forward_movement", 0.0F).forGetter(KineticWeapon::forwardMovement),
                Codec.FLOAT.optionalFieldOf("damage_multiplier", 1.0F).forGetter(KineticWeapon::damageMultiplier),
                SoundEvent.CODEC.optionalFieldOf("sound").forGetter(KineticWeapon::sound),
                SoundEvent.CODEC.optionalFieldOf("hit_sound").forGetter(KineticWeapon::hitSound)
            )
            .apply(instance, KineticWeapon::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, KineticWeapon> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT,
        KineticWeapon::minReach,
        ByteBufCodecs.FLOAT,
        KineticWeapon::maxReach,
        ByteBufCodecs.FLOAT,
        KineticWeapon::hitboxMargin,
        ByteBufCodecs.VAR_INT,
        KineticWeapon::contactCooldownTicks,
        ByteBufCodecs.VAR_INT,
        KineticWeapon::delayTicks,
        KineticWeapon.Condition.STREAM_CODEC.apply(ByteBufCodecs::optional),
        KineticWeapon::dismountConditions,
        KineticWeapon.Condition.STREAM_CODEC.apply(ByteBufCodecs::optional),
        KineticWeapon::knockbackConditions,
        KineticWeapon.Condition.STREAM_CODEC.apply(ByteBufCodecs::optional),
        KineticWeapon::damageConditions,
        ByteBufCodecs.FLOAT,
        KineticWeapon::forwardMovement,
        ByteBufCodecs.FLOAT,
        KineticWeapon::damageMultiplier,
        SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional),
        KineticWeapon::sound,
        SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional),
        KineticWeapon::hitSound,
        KineticWeapon::new
    );

    public static Vec3 getMotion(Entity entity) {
        if (!(entity instanceof Player) && entity.isPassenger()) {
            entity = entity.getRootVehicle();
        }

        return entity.getKnownSpeed().scale(20.0);
    }

    public void makeSound(Entity entity) {
        this.sound
            .ifPresent(
                holder -> entity.level()
                    .playSound(entity, entity.getX(), entity.getY(), entity.getZ(), (Holder<SoundEvent>)holder, entity.getSoundSource(), 1.0F, 1.0F)
            );
    }

    public void makeHitSound(Entity entity) {
        this.hitSound
            .ifPresent(
                holder -> entity.level()
                    .playSound(null, entity.getX(), entity.getY(), entity.getZ(), (Holder<SoundEvent>)holder, entity.getSoundSource(), 1.0F, 1.0F)
            );
    }

    public int computeDamageUseDuration() {
        return this.delayTicks + this.damageConditions.map(KineticWeapon.Condition::maxDurationTicks).orElse(0);
    }

    public void damageEntities(ItemStack itemStack, int i, LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        int j = itemStack.getUseDuration(livingEntity) - i;
        if (j >= this.delayTicks) {
            j -= this.delayTicks;
            Vec3 vec3 = livingEntity.getLookAngle();
            double d = vec3.dot(getMotion(livingEntity));
            float f = livingEntity instanceof Player ? 1.0F : 0.2F;
            float g = livingEntity instanceof Player ? 1.0F : 0.5F;
            double e = livingEntity.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
            boolean bl = false;

            for (EntityHitResult entityHitResult : ProjectileUtil.getHitEntitiesAlong(
                livingEntity, g * this.minReach, g * this.maxReach, this.hitboxMargin, entityx -> PiercingWeapon.canHitEntity(livingEntity, entityx)
            )) {
                Entity entity = entityHitResult.getEntity();
                boolean bl2 = livingEntity.wasRecentlyStabbed(entity, this.contactCooldownTicks);
                livingEntity.rememberStabbedEntity(entity);
                if (!bl2) {
                    double h = vec3.dot(getMotion(entity));
                    double k = Math.max(0.0, d - h);
                    boolean bl3 = this.dismountConditions.isPresent() && this.dismountConditions.get().test(j, d, k, f);
                    boolean bl4 = this.knockbackConditions.isPresent() && this.knockbackConditions.get().test(j, d, k, f);
                    boolean bl5 = this.damageConditions.isPresent() && this.damageConditions.get().test(j, d, k, f);
                    if (bl3 || bl4 || bl5) {
                        float l = (float)e + Mth.floor(k * this.damageMultiplier);
                        bl |= livingEntity.stabAttack(equipmentSlot, entity, l, bl5, bl4, bl3);
                    }
                }
            }

            if (bl) {
                this.makeHitSound(livingEntity);
                livingEntity.level().broadcastEntityEvent(livingEntity, (byte)2);
                if (livingEntity instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.SPEAR_MOBS_TRIGGER.trigger(serverPlayer, livingEntity.stabbedEntities());
                }
            }
        }
    }

    public record Condition(int maxDurationTicks, float minSpeed, float minRelativeSpeed) {
        public static final Codec<KineticWeapon.Condition> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_duration_ticks").forGetter(KineticWeapon.Condition::maxDurationTicks),
                    Codec.FLOAT.optionalFieldOf("min_speed", 0.0F).forGetter(KineticWeapon.Condition::minSpeed),
                    Codec.FLOAT.optionalFieldOf("min_relative_speed", 0.0F).forGetter(KineticWeapon.Condition::minRelativeSpeed)
                )
                .apply(instance, KineticWeapon.Condition::new)
        );
        public static final StreamCodec<ByteBuf, KineticWeapon.Condition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            KineticWeapon.Condition::maxDurationTicks,
            ByteBufCodecs.FLOAT,
            KineticWeapon.Condition::minSpeed,
            ByteBufCodecs.FLOAT,
            KineticWeapon.Condition::minRelativeSpeed,
            KineticWeapon.Condition::new
        );

        public boolean test(int i, double d, double e, double f) {
            return i <= this.maxDurationTicks && d >= this.minSpeed * f && e >= this.minRelativeSpeed * f;
        }

        public static Optional<KineticWeapon.Condition> ofAttackerSpeed(int i, float f) {
            return Optional.of(new KineticWeapon.Condition(i, f, 0.0F));
        }

        public static Optional<KineticWeapon.Condition> ofRelativeSpeed(int i, float f) {
            return Optional.of(new KineticWeapon.Condition(i, 0.0F, f));
        }
    }
}

