package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;

public record PiercingWeapon(
    float minReach,
    float maxReach,
    float hitboxMargin,
    boolean dealsKnockback,
    boolean dismounts,
    Optional<Holder<SoundEvent>> sound,
    Optional<Holder<SoundEvent>> hitSound
) {
    public static final Codec<PiercingWeapon> CODEC = RecordCodecBuilder.create(
        i -> i.group(
                ExtraCodecs.floatRange(0.0F, 128.0F).optionalFieldOf("min_reach", 0.0F).forGetter(PiercingWeapon::minReach),
                ExtraCodecs.floatRange(0.0F, 128.0F).optionalFieldOf("max_reach", 3.0F).forGetter(PiercingWeapon::maxReach),
                ExtraCodecs.floatRange(0.0F, 1.0F).optionalFieldOf("hitbox_margin", 0.3F).forGetter(PiercingWeapon::hitboxMargin),
                Codec.BOOL.optionalFieldOf("deals_knockback", true).forGetter(PiercingWeapon::dealsKnockback),
                Codec.BOOL.optionalFieldOf("dismounts", false).forGetter(PiercingWeapon::dismounts),
                SoundEvent.CODEC.optionalFieldOf("sound").forGetter(PiercingWeapon::sound),
                SoundEvent.CODEC.optionalFieldOf("hit_sound").forGetter(PiercingWeapon::hitSound)
            )
            .apply(i, PiercingWeapon::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, PiercingWeapon> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT,
        PiercingWeapon::minReach,
        ByteBufCodecs.FLOAT,
        PiercingWeapon::maxReach,
        ByteBufCodecs.FLOAT,
        PiercingWeapon::hitboxMargin,
        ByteBufCodecs.BOOL,
        PiercingWeapon::dealsKnockback,
        ByteBufCodecs.BOOL,
        PiercingWeapon::dismounts,
        SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional),
        PiercingWeapon::sound,
        SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional),
        PiercingWeapon::hitSound,
        PiercingWeapon::new
    );

    public void makeSound(final Entity causer) {
        this.sound
            .ifPresent(
                s -> causer.level().playSound(causer, causer.getX(), causer.getY(), causer.getZ(), (Holder<SoundEvent>)s, causer.getSoundSource(), 1.0F, 1.0F)
            );
    }

    public void makeHitSound(final Entity causer) {
        this.hitSound
            .ifPresent(
                s -> causer.level().playSound(null, causer.getX(), causer.getY(), causer.getZ(), (Holder<SoundEvent>)s, causer.getSoundSource(), 1.0F, 1.0F)
            );
    }

    public static boolean canHitEntity(final Entity jabber, final Entity target) {
        if (target.canBeHitByProjectile() && !target.isInvulnerable() && target.isAlive()) {
            return target instanceof Player targetPlayer && jabber instanceof Player jabbingPlayer && !jabbingPlayer.canHarmPlayer(targetPlayer)
                ? false
                : !jabber.isPassengerOfSameVehicle(target);
        } else {
            return false;
        }
    }

    public void attack(final LivingEntity attacker, final EquipmentSlot hand) {
        float damage = (float)attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hitSomething = false;

        for (EntityHitResult hitResult : ProjectileUtil.getHitEntitiesAlong(
            attacker, this.minReach, this.maxReach, this.hitboxMargin, e -> canHitEntity(attacker, e)
        )) {
            hitSomething |= attacker.stabAttack(hand, hitResult.getEntity(), damage, true, this.dealsKnockback, this.dismounts);
        }

        attacker.onAttack();
        attacker.lungeForwardMaybe();
        if (hitSomething) {
            this.makeHitSound(attacker);
        }

        this.makeSound(attacker);
        attacker.swing(InteractionHand.MAIN_HAND, false);
    }
}

