package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.world.World;

public class GiantEntity extends MonsterEntity {
    public GiantEntity(World var1) {
        super(var1);
        this.texture = "mob/zombie.png";
        this.eyeHeight *= 6.0F;
        this.setSize(this.width * 6.0F, this.height * 6.0F);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(100.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(50.0);
    }

    @Override
    public float getPathfindingFavor(int var1, int var2, int var3) {
        return this.world.getBrightness(var1, var2, var3) - 0.5F;
    }
}

