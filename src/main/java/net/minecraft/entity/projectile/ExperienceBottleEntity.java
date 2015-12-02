package net.minecraft.entity.projectile;

import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class ExperienceBottleEntity extends ThrownEntity {
    public ExperienceBottleEntity(World world) {
        super(world);
    }

    public ExperienceBottleEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public ExperienceBottleEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    protected float getGravity() {
        return 0.07F;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.world.isClient) {
            if (hitResult.type == HitResult.Type.BLOCK) {
                BlockPos blockPos = hitResult.getPos();
                BlockState blockState = this.world.getBlockState(blockPos);
                if (blockState.getBlock() == Blocks.WEB) {
                    ItemStack itemStack = new ItemStack(Items.EXPERIENCE_BOTTLE);
                    this.world.addEntity(new ItemEntity(this.world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, itemStack));
                    this.remove();
                    return;
                }

                if (!blockState.isOpaque()) {
                    return;
                }
            }

            this.world.doEvent(2002, new BlockPos(this), 0);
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

