package net.minecraft.block;

import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class SlimeBlock extends TransparentBlock {
    public SlimeBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        if (entity.isSneaking()) {
            super.onFallenOn(world, blockPos, entity, f);
        } else {
            entity.takeFallDamage(f, 0.0F);
        }
    }

    @Override
    public void beforeCollision(BlockView blockView, Entity entity) {
        if (entity.isSneaking()) {
            super.beforeCollision(blockView, entity);
        } else {
            Vec3d vec3d = entity.m_94091929();
            if (vec3d.y < 0.0) {
                double d = entity instanceof LivingEntity ? 1.0 : 0.8;
                entity.m_32166403(vec3d.x, -vec3d.y * d, vec3d.z);
            }
        }
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        double d = Math.abs(entity.m_94091929().y);
        if (d < 0.1 && !entity.isSneaking()) {
            double e = 0.4 + d * 0.2;
            entity.m_28162558(entity.m_94091929().m_17023014(e, 1.0, e));
        }

        super.onSteppedOn(world, blockPos, entity);
    }
}

