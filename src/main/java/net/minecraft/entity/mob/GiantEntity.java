package net.minecraft.entity.mob;

import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.world.World;

public class GiantEntity extends HostileEntity {
    public GiantEntity(World var1) {
        super(var1);
        this.heightOffset *= 6.0F;
        this.setBounds(this.width * 6.0F, this.height * 6.0F);
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.5);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(50.0);
    }

    @Override
    public float method_2683(int var1, int var2, int var3) {
        return this.world.getBrightness(var1, var2, var3) - 0.5F;
    }
}

