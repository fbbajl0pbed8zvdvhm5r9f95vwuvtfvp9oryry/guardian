package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.unmapped.C_17999321;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class ExperienceBottleEntity extends C_17999321 {
    public ExperienceBottleEntity(EntityType<? extends ExperienceBottleEntity> entityType, World world) {
        super(entityType, world);
    }

    public ExperienceBottleEntity(World world, LivingEntity livingEntity) {
        super(EntityType.XP_BOTTLE, livingEntity, world);
    }

    public ExperienceBottleEntity(World world, double d, double e, double f) {
        super(EntityType.XP_BOTTLE, d, e, f, world);
    }

    @Override
    protected Item m_05314140() {
        return Items.EXPERIENCE_BOTTLE;
    }

    @Override
    protected float getGravity() {
        return 0.07F;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.world.isClient) {
            this.world.m_19194712(2002, new BlockPos(this), PotionUtils.getColor(Potions.WATER));
            int i = 3 + this.world.random.nextInt(5) + this.world.random.nextInt(5);

            while (i > 0) {
                int j = ExperienceOrbEntity.roundSize(i);
                i -= j;
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, j));
            }

            this.remove();
        }
    }
}

