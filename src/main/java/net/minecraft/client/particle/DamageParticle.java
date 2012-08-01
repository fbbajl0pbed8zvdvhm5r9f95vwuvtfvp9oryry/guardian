package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class DamageParticle extends Particle {
    private Entity field_1696;
    private int field_1697 = 0;
    private int field_1698 = 0;
    private String field_1699;

    public DamageParticle(World var1, Entity var2) {
        this(var1, var2, "crit");
    }

    public DamageParticle(World var1, Entity var2, String var3) {
        super(var1, var2.x, var2.boundingBox.minY + var2.height / 2.0F, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.field_1696 = var2;
        this.field_1698 = 3;
        this.field_1699 = var3;
        this.tick();
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 16; var1++) {
            double var2 = this.random.nextFloat() * 2.0F - 1.0F;
            double var4 = this.random.nextFloat() * 2.0F - 1.0F;
            double var6 = this.random.nextFloat() * 2.0F - 1.0F;
            if (!(var2 * var2 + var4 * var4 + var6 * var6 > 1.0)) {
                double var8 = this.field_1696.x + var2 * this.field_1696.width / 4.0;
                double var10 = this.field_1696.boundingBox.minY + this.field_1696.height / 2.0F + var4 * this.field_1696.height / 4.0;
                double var12 = this.field_1696.z + var6 * this.field_1696.width / 4.0;
                this.world.spawnParticle(this.field_1699, var8, var10, var12, var2, var4 + 0.2, var6);
            }
        }

        this.field_1697++;
        if (this.field_1697 >= this.field_1698) {
            this.remove();
        }
    }

    @Override
    public int getLayer() {
        return 3;
    }
}

