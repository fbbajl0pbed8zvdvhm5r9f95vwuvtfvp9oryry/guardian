package net.minecraft.entity.projectile;

import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class SnowballEntity extends ThrownEntity {
    public SnowballEntity(World world) {
        super(world);
    }

    public SnowballEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public SnowballEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (hitResult.entity != null) {
            int i = 0;
            if (hitResult.entity instanceof BlazeEntity) {
                i = 3;
            }

            hitResult.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), i);
        } else {
            BlockPos blockPos = hitResult.getPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.isOpaque()) {
                for (int j = 0; j < 8; j++) {
                    this.world.addParticle(ParticleType.SNOWBALL, this.x, this.y, this.z, 0.0, 0.0, 0.0);
                }

                if (!this.world.isClient) {
                    this.remove();
                }
            } else if (blockState.getBlock() == Blocks.WEB && !this.world.isClient) {
                ItemStack itemStack = new ItemStack(Items.SNOWBALL);
                this.world.addEntity(new ItemEntity(this.world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, itemStack));
                this.remove();
            }
        }
    }
}

