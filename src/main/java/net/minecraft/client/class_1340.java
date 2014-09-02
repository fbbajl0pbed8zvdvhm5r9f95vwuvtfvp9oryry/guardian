package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_1340 extends Particle {
    private int field_5155 = 160;
    private boolean field_5156;
    private boolean field_5157;
    private final ParticleManager field_5158;
    private float field_5151;
    private float field_5152;
    private float field_5153;
    private boolean field_5154;

    public class_1340(World var1, double var2, double var4, double var6, double var8, double var10, double var12, ParticleManager var14) {
        super(var1, var2, var4, var6);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.field_5158 = var14;
        this.scale *= 0.75F;
        this.maxAge = 48 + this.random.nextInt(12);
        this.noClip = false;
    }

    public void method_4288(boolean var1) {
        this.field_5156 = var1;
    }

    public void method_4289(boolean var1) {
        this.field_5157 = var1;
    }

    public void method_4287(int var1) {
        float var2 = ((var1 & 0xFF0000) >> 16) / 255.0F;
        float var3 = ((var1 & 0xFF00) >> 8) / 255.0F;
        float var4 = ((var1 & 0xFF) >> 0) / 255.0F;
        float var5 = 1.0F;
        this.setColor(var2 * var5, var3 * var5, var4 * var5);
    }

    public void method_4290(int var1) {
        this.field_5151 = ((var1 & 0xFF0000) >> 16) / 255.0F;
        this.field_5152 = ((var1 & 0xFF00) >> 8) / 255.0F;
        this.field_5153 = ((var1 & 0xFF) >> 0) / 255.0F;
        this.field_5154 = true;
    }

    @Override
    public Box getBox() {
        return null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!this.field_5157 || this.age < this.maxAge / 3 || (this.age + this.maxAge) / 3 % 2 == 0) {
            super.draw(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }

        if (this.age > this.maxAge / 2) {
            this.setColorAlpha(1.0F - ((float)this.age - this.maxAge / 2) / this.maxAge);
            if (this.field_5154) {
                this.red = this.red + (this.field_5151 - this.red) * 0.2F;
                this.green = this.green + (this.field_5152 - this.green) * 0.2F;
                this.blue = this.blue + (this.field_5153 - this.blue) * 0.2F;
            }
        }

        this.setMiscTexture(this.field_5155 + (7 - this.age * 8 / this.maxAge));
        this.velocityY -= 0.004;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.91F;
        this.velocityY *= 0.91F;
        this.velocityZ *= 0.91F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        if (this.field_5156 && this.age < this.maxAge / 2 && (this.age + this.maxAge) % 2 == 0) {
            class_1340 var1 = new class_1340(this.world, this.x, this.y, this.z, 0.0, 0.0, 0.0, this.field_5158);
            var1.setColorAlpha(0.99F);
            var1.setColor(this.red, this.green, this.blue);
            var1.age = var1.maxAge / 2;
            if (this.field_5154) {
                var1.field_5154 = true;
                var1.field_5151 = this.field_5151;
                var1.field_5152 = this.field_5152;
                var1.field_5153 = this.field_5153;
            }

            var1.field_5157 = this.field_5157;
            this.field_5158.addParticle(var1);
        }
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }
}

