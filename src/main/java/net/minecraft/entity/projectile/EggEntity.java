package net.minecraft.entity.projectile;

import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EggEntity extends ThrownEntity {
    public EggEntity(World world) {
        super(world);
    }

    public EggEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public EggEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (hitResult.entity != null) {
            hitResult.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), 0.0F);
        } else {
            BlockPos blockPos = hitResult.getPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.isOpaque()) {
                if (!this.world.isClient && this.random.nextInt(8) == 0) {
                    int i = 1;
                    if (this.random.nextInt(32) == 0) {
                        i = 4;
                    }

                    for (int j = 0; j < i; j++) {
                        ChickenEntity chickenEntity = new ChickenEntity(this.world);
                        chickenEntity.setBreedingAge(-24000);
                        chickenEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                        this.world.addEntity(chickenEntity);
                    }
                }

                double d = 0.08;

                for (int k = 0; k < 8; k++) {
                    this.world
                        .addParticle(
                            ParticleType.ITEM_CRACK,
                            this.x,
                            this.y,
                            this.z,
                            (this.random.nextFloat() - 0.5) * 0.08,
                            (this.random.nextFloat() - 0.5) * 0.08,
                            (this.random.nextFloat() - 0.5) * 0.08,
                            Item.getId(Items.EGG)
                        );
                }

                if (!this.world.isClient) {
                    this.remove();
                }
            } else if (blockState.getBlock() == Blocks.WEB && !this.world.isClient) {
                ItemStack itemStack = new ItemStack(Items.EGG);
                this.world.addEntity(new ItemEntity(this.world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, itemStack));
                this.remove();
            }
        }
    }
}

