package net.minecraft.component.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public record KineticWeaponComponent(
    float minReach,
    float maxReach,
    float hitboxMargin,
    int contactCooldownTicks,
    int delayTicks,
    Optional<KineticWeaponComponent.Condition> dismountConditions,
    Optional<KineticWeaponComponent.Condition> knockbackConditions,
    Optional<KineticWeaponComponent.Condition> damageConditions,
    float forwardMovement,
    float damageMultiplier,
    Optional<RegistryEntry<SoundEvent>> sound,
    Optional<RegistryEntry<SoundEvent>> hitSound
) {
    public static final Codec<KineticWeaponComponent> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codecs.rangedInclusiveFloat(0.0F, 128.0F).optionalFieldOf("min_reach", 0.0F).forGetter(KineticWeaponComponent::minReach),
                Codecs.rangedInclusiveFloat(0.0F, 128.0F).optionalFieldOf("max_reach", 3.0F).forGetter(KineticWeaponComponent::maxReach),
                Codecs.rangedInclusiveFloat(0.0F, 1.0F).optionalFieldOf("hitbox_margin", 0.3F).forGetter(KineticWeaponComponent::hitboxMargin),
                Codecs.NON_NEGATIVE_INT.optionalFieldOf("contact_cooldown_ticks", 10).forGetter(KineticWeaponComponent::contactCooldownTicks),
                Codecs.NON_NEGATIVE_INT.optionalFieldOf("delay_ticks", 0).forGetter(KineticWeaponComponent::delayTicks),
                KineticWeaponComponent.Condition.CODEC.optionalFieldOf("dismount_conditions").forGetter(KineticWeaponComponent::dismountConditions),
                KineticWeaponComponent.Condition.CODEC.optionalFieldOf("knockback_conditions").forGetter(KineticWeaponComponent::knockbackConditions),
                KineticWeaponComponent.Condition.CODEC.optionalFieldOf("damage_conditions").forGetter(KineticWeaponComponent::damageConditions),
                Codec.FLOAT.optionalFieldOf("forward_movement", 0.0F).forGetter(KineticWeaponComponent::forwardMovement),
                Codec.FLOAT.optionalFieldOf("damage_multiplier", 1.0F).forGetter(KineticWeaponComponent::damageMultiplier),
                SoundEvent.ENTRY_CODEC.optionalFieldOf("sound").forGetter(KineticWeaponComponent::sound),
                SoundEvent.ENTRY_CODEC.optionalFieldOf("hit_sound").forGetter(KineticWeaponComponent::hitSound)
            )
            .apply(instance, KineticWeaponComponent::new)
    );
    public static final PacketCodec<RegistryByteBuf, KineticWeaponComponent> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.FLOAT,
        KineticWeaponComponent::minReach,
        PacketCodecs.FLOAT,
        KineticWeaponComponent::maxReach,
        PacketCodecs.FLOAT,
        KineticWeaponComponent::hitboxMargin,
        PacketCodecs.VAR_INT,
        KineticWeaponComponent::contactCooldownTicks,
        PacketCodecs.VAR_INT,
        KineticWeaponComponent::delayTicks,
        KineticWeaponComponent.Condition.PACKET_CODEC.collect(PacketCodecs::optional),
        KineticWeaponComponent::dismountConditions,
        KineticWeaponComponent.Condition.PACKET_CODEC.collect(PacketCodecs::optional),
        KineticWeaponComponent::knockbackConditions,
        KineticWeaponComponent.Condition.PACKET_CODEC.collect(PacketCodecs::optional),
        KineticWeaponComponent::damageConditions,
        PacketCodecs.FLOAT,
        KineticWeaponComponent::forwardMovement,
        PacketCodecs.FLOAT,
        KineticWeaponComponent::damageMultiplier,
        SoundEvent.ENTRY_PACKET_CODEC.collect(PacketCodecs::optional),
        KineticWeaponComponent::sound,
        SoundEvent.ENTRY_PACKET_CODEC.collect(PacketCodecs::optional),
        KineticWeaponComponent::hitSound,
        KineticWeaponComponent::new
    );

    public static Vec3d getAmplifiedMovement(Entity entity) {
        if (!(entity instanceof PlayerEntity) && entity.hasVehicle()) {
            entity = entity.getRootVehicle();
        }

        return entity.getKineticAttackMovement().multiply(20.0);
    }

    public void playSound(Entity entity) {
        this.sound
            .ifPresent(
                sound -> entity.getEntityWorld()
                    .playSound(entity, entity.getX(), entity.getY(), entity.getZ(), (RegistryEntry<SoundEvent>)sound, entity.getSoundCategory(), 1.0F, 1.0F)
            );
    }

    public void playHitSound(Entity entity) {
        this.hitSound
            .ifPresent(
                sound -> entity.getEntityWorld()
                    .playSound(null, entity.getX(), entity.getY(), entity.getZ(), (RegistryEntry<SoundEvent>)sound, entity.getSoundCategory(), 1.0F, 1.0F)
            );
    }

    public int getUseTicks() {
        return this.delayTicks + this.damageConditions.map(KineticWeaponComponent.Condition::maxDurationTicks).orElse(0);
    }

    public void usageTick(ItemStack stack, int remainingUseTicks, LivingEntity user, EquipmentSlot slot) {
        int i = stack.getMaxUseTime(user) - remainingUseTicks;
        if (i >= this.delayTicks) {
            i -= this.delayTicks;
            Vec3d vec3d = user.getRotationVector();
            double d = vec3d.dotProduct(getAmplifiedMovement(user));
            float f = user instanceof PlayerEntity ? 1.0F : 0.2F;
            float g = user instanceof PlayerEntity ? 1.0F : 0.5F;
            double e = user.getAttributeBaseValue(EntityAttributes.ATTACK_DAMAGE);
            boolean bl = false;

            for (EntityHitResult entityHitResult : ProjectileUtil.collectPiercingCollisions(
                user, g * this.minReach, g * this.maxReach, this.hitboxMargin, target -> PiercingWeaponComponent.canHit(user, target)
            )) {
                Entity entity = entityHitResult.getEntity();
                boolean bl2 = user.isInPiercingCooldown(entity, this.contactCooldownTicks);
                user.startPiercingCooldown(entity);
                if (!bl2) {
                    double h = vec3d.dotProduct(getAmplifiedMovement(entity));
                    double j = Math.max(0.0, d - h);
                    boolean bl3 = this.dismountConditions.isPresent() && this.dismountConditions.get().isSatisfied(i, d, j, f);
                    boolean bl4 = this.knockbackConditions.isPresent() && this.knockbackConditions.get().isSatisfied(i, d, j, f);
                    boolean bl5 = this.damageConditions.isPresent() && this.damageConditions.get().isSatisfied(i, d, j, f);
                    if (bl3 || bl4 || bl5) {
                        float k = (float)e + MathHelper.floor(j * this.damageMultiplier);
                        bl |= user.pierce(slot, entity, k, bl5, bl4, bl3);
                    }
                }
            }

            if (bl) {
                this.playHitSound(user);
                user.getEntityWorld().sendEntityStatus(user, EntityStatuses.KINETIC_ATTACK);
                if (user instanceof ServerPlayerEntity serverPlayerEntity) {
                    Criteria.SPEAR_MOBS.trigger(serverPlayerEntity, user.getPiercedEntityCount());
                }
            }
        }
    }

    public record Condition(int maxDurationTicks, float minSpeed, float minRelativeSpeed) {
        public static final Codec<KineticWeaponComponent.Condition> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codecs.NON_NEGATIVE_INT.fieldOf("max_duration_ticks").forGetter(KineticWeaponComponent.Condition::maxDurationTicks),
                    Codec.FLOAT.optionalFieldOf("min_speed", 0.0F).forGetter(KineticWeaponComponent.Condition::minSpeed),
                    Codec.FLOAT.optionalFieldOf("min_relative_speed", 0.0F).forGetter(KineticWeaponComponent.Condition::minRelativeSpeed)
                )
                .apply(instance, KineticWeaponComponent.Condition::new)
        );
        public static final PacketCodec<ByteBuf, KineticWeaponComponent.Condition> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT,
            KineticWeaponComponent.Condition::maxDurationTicks,
            PacketCodecs.FLOAT,
            KineticWeaponComponent.Condition::minSpeed,
            PacketCodecs.FLOAT,
            KineticWeaponComponent.Condition::minRelativeSpeed,
            KineticWeaponComponent.Condition::new
        );

        public boolean isSatisfied(int durationTicks, double speed, double relativeSpeed, double minSpeedMultiplier) {
            return durationTicks <= this.maxDurationTicks
                && speed >= this.minSpeed * minSpeedMultiplier
                && relativeSpeed >= this.minRelativeSpeed * minSpeedMultiplier;
        }

        public static Optional<KineticWeaponComponent.Condition> ofMinSpeed(int maxDurationTicks, float minSpeed) {
            return Optional.of(new KineticWeaponComponent.Condition(maxDurationTicks, minSpeed, 0.0F));
        }

        public static Optional<KineticWeaponComponent.Condition> ofMinRelativeSpeed(int maxDurationTicks, float minRelativeSpeed) {
            return Optional.of(new KineticWeaponComponent.Condition(maxDurationTicks, 0.0F, minRelativeSpeed));
        }
    }
}

