package net.minecraft.entity.mob;

import net.minecraft.world.World;

public class GiantEntity extends HostileEntity {
    public GiantEntity(World var1) {
        super(var1);
        this.texture = "/mob/zombie.png";
        this.field_3352 = 0.5F;
        this.field_3930 = 50;
        this.heightOffset *= 6.0F;
        this.setBounds(this.width * 6.0F, this.height * 6.0F);
    }

    @Override
    public int method_2599() {
        return 100;
    }

    @Override
    public float method_2683(int var1, int var2, int var3) {
        return this.world.getBrightness(var1, var2, var3) - 0.5F;
    }
}

