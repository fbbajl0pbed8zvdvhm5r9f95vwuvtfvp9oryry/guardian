package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EmitterParticle extends Particle {
    private Entity target;
    private int age;
    private int lifetime;
    private String type;

    public EmitterParticle(World var1, Entity var2) {
        this(var1, var2, "crit");
    }

    public EmitterParticle(World var1, Entity var2, String var3) {
        super(var1, var2.x, var2.getShape().minY + var2.height / 2.0F, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.target = var2;
        this.lifetime = 3;
        this.type = var3;
        this.tick();
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 16; var1++) {
            double var2 = this.random.nextFloat() * 2.0F - 1.0F;
            double var4 = this.random.nextFloat() * 2.0F - 1.0F;
            double var6 = this.random.nextFloat() * 2.0F - 1.0F;
            if (!(var2 * var2 + var4 * var4 + var6 * var6 > 1.0)) {
                double var8 = this.target.x + var2 * this.target.width / 4.0;
                double var10 = this.target.getShape().minY + this.target.height / 2.0F + var4 * this.target.height / 4.0;
                double var12 = this.target.z + var6 * this.target.width / 4.0;
                this.world.addParticle(this.type, var8, var10, var12, var2, var4 + 0.2, var6);
            }
        }

        this.age++;
        if (this.age >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public int getAtlasType() {
        return 3;
    }
}

