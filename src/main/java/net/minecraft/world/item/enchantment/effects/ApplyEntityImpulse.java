package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

public record ApplyEntityImpulse(Vec3 direction, Vec3 coordinateScale, LevelBasedValue magnitude) implements EnchantmentEntityEffect {
    public static final MapCodec<ApplyEntityImpulse> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Vec3.CODEC.fieldOf("direction").forGetter(ApplyEntityImpulse::direction),
                Vec3.CODEC.fieldOf("coordinate_scale").forGetter(ApplyEntityImpulse::coordinateScale),
                LevelBasedValue.CODEC.fieldOf("magnitude").forGetter(ApplyEntityImpulse::magnitude)
            )
            .apply(instance, ApplyEntityImpulse::new)
    );

    @Override
    public void apply(ServerLevel serverLevel, int i, EnchantedItemInUse enchantedItemInUse, Entity entity, Vec3 vec3) {
        Vec3 vec32 = entity.getLookAngle();
        Vec3 vec33 = vec32.addLocalCoordinates(this.direction).multiply(this.coordinateScale).scale(this.magnitude.calculate(i));
        entity.addDeltaMovement(vec33);
        entity.hurtMarked = true;
        entity.hasImpulse = true;
    }

    @Override
    public MapCodec<ApplyEntityImpulse> codec() {
        return CODEC;
    }
}

