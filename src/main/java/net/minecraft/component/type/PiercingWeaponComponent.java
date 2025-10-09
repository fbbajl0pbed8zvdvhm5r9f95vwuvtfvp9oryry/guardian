package net.minecraft.component.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.hit.EntityHitResult;

public record PiercingWeaponComponent(
    float minReach,
    float maxReach,
    float hitboxMargin,
    boolean dealsKnockback,
    boolean dismounts,
    Optional<RegistryEntry<SoundEvent>> sound,
    Optional<RegistryEntry<SoundEvent>> hitSound
) {
    public static final Codec<PiercingWeaponComponent> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("min_reach", 0.0F).forGetter(PiercingWeaponComponent::minReach),
                Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("max_reach", 3.0F).forGetter(PiercingWeaponComponent::maxReach),
                Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("hitbox_margin", 0.3F).forGetter(PiercingWeaponComponent::hitboxMargin),
                Codec.BOOL.optionalFieldOf("deals_knockback", true).forGetter(PiercingWeaponComponent::dealsKnockback),
                Codec.BOOL.optionalFieldOf("dismounts", false).forGetter(PiercingWeaponComponent::dismounts),
                SoundEvent.ENTRY_CODEC.optionalFieldOf("sound").forGetter(PiercingWeaponComponent::sound),
                SoundEvent.ENTRY_CODEC.optionalFieldOf("hit_sound").forGetter(PiercingWeaponComponent::hitSound)
            )
            .apply(instance, PiercingWeaponComponent::new)
    );
    public static final PacketCodec<RegistryByteBuf, PiercingWeaponComponent> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.FLOAT,
        PiercingWeaponComponent::minReach,
        PacketCodecs.FLOAT,
        PiercingWeaponComponent::maxReach,
        PacketCodecs.FLOAT,
        PiercingWeaponComponent::hitboxMargin,
        PacketCodecs.BOOLEAN,
        PiercingWeaponComponent::dealsKnockback,
        PacketCodecs.BOOLEAN,
        PiercingWeaponComponent::dismounts,
        SoundEvent.ENTRY_PACKET_CODEC.collect(PacketCodecs::optional),
        PiercingWeaponComponent::sound,
        SoundEvent.ENTRY_PACKET_CODEC.collect(PacketCodecs::optional),
        PiercingWeaponComponent::hitSound,
        PiercingWeaponComponent::new
    );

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

    public static boolean canHit(Entity attacker, Entity target) {
        if (!target.canBeHitByProjectile()) {
            return false;
        } else if (target instanceof PlayerEntity playerEntity
            && attacker instanceof PlayerEntity playerEntity2
            && !playerEntity2.shouldDamagePlayer(playerEntity)) {
            return false;
        } else {
            return attacker instanceof LivingEntity livingEntity && livingEntity.isInPiercingCooldown(target)
                ? false
                : !attacker.isConnectedThroughVehicle(target);
        }
    }

    public void stab(ServerPlayerEntity attacker, EquipmentSlot slot) {
        float f = (float)attacker.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        boolean bl = false;

        for (EntityHitResult entityHitResult : ProjectileUtil.collectPiercingCollisions(
            attacker, this.minReach, this.maxReach, this.hitboxMargin, entity -> canHit(attacker, entity)
        )) {
            bl |= attacker.pierce(slot, entityHitResult.getEntity(), f, true, this.dealsKnockback, this.dismounts);
        }

        attacker.beforePlayerAttack();
        attacker.onAttack();
        if (bl) {
            this.playHitSound(attacker);
        }

        this.playSound(attacker);
        attacker.swingHand(Hand.MAIN_HAND, false);
    }
}

