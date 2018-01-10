package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.World;

public class SpectralArrowEntity extends AbstractArrowEntity {
    private int duration = 200;

    public SpectralArrowEntity(World world) {
        super(EntityType.SPECTRAL_ARROW, world);
    }

    public SpectralArrowEntity(World world, LivingEntity livingEntity) {
        super(EntityType.SPECTRAL_ARROW, livingEntity, world);
    }

    public SpectralArrowEntity(World world, double d, double e, double f) {
        super(EntityType.SPECTRAL_ARROW, d, e, f, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient && !this.inGround) {
            this.world.addParticle(ParticleTypes.INSTANT_EFFECT, this.x, this.y, this.z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected ItemStack asItemStack() {
        return new ItemStack(Items.SPECTRAL_ARROW);
    }

    @Override
    protected void onHit(LivingEntity livingEntity) {
        super.onHit(livingEntity);
        StatusEffectInstance statusEffectInstance = new StatusEffectInstance(StatusEffects.GLOWING, this.duration, 0);
        livingEntity.addStatusEffect(statusEffectInstance);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        AbstractArrowEntity.registerSchema(dataFixerUpper, "spectral_arrow");
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Duration")) {
            this.duration = nbtCompound.getInt("Duration");
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Duration", this.duration);
    }
}

