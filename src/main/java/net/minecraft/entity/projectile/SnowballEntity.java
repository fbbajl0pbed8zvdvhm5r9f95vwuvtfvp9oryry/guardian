package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_17999321;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class SnowballEntity extends C_17999321 {
    public SnowballEntity(EntityType<? extends SnowballEntity> entityType, World world) {
        super(entityType, world);
    }

    public SnowballEntity(World world, LivingEntity livingEntity) {
        super(EntityType.SNOWBALL, livingEntity, world);
    }

    public SnowballEntity(World world, double d, double e, double f) {
        super(EntityType.SNOWBALL, d, e, f, world);
    }

    @Override
    protected Item m_05314140() {
        return Items.SNOWBALL;
    }

    @Environment(EnvType.CLIENT)
    private ParticleOptions m_81521662() {
        ItemStack itemStack = this.m_84276974();
        return itemStack.isEmpty() ? ParticleTypes.ITEM_SNOWBALL : new ItemParticleOptions(ParticleTypes.ITEM, itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 3) {
            ParticleOptions particleOptions = this.m_81521662();

            for (int i = 0; i < 8; i++) {
                this.world.addParticle(particleOptions, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            Entity entity = ((EntityHitResult)hitResult).getEntity();
            int i = entity instanceof BlazeEntity ? 3 : 0;
            entity.takeDamage(DamageSource.thrown(this, this.getThrower()), i);
        }

        if (!this.world.isClient) {
            this.world.doEntityEvent(this, (byte)3);
            this.remove();
        }
    }
}

