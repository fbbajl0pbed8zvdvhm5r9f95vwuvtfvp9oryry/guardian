package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.unmapped.C_7147563;
import net.minecraft.unmapped.C_9864909;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GiantEntity extends MonsterEntity {
    public GiantEntity(EntityType<? extends GiantEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected float m_3397386(C_7147563 c_7147563, C_9864909 c_9864909) {
        return 10.440001F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(100.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(50.0);
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return worldView.getBrightness(blockPos) - 0.5F;
    }
}

