package net.minecraft.entity.mob;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.ThornsEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public abstract class HostileEntity extends PathAwareEntity implements Monster {
    public HostileEntity(World var1) {
        super(var1);
        this.experiencePoints = 5;
    }

    @Override
    public void method_2651() {
        this.method_4479();
        float var1 = this.getBrightnessAtEyes(1.0F);
        if (var1 > 0.5F) {
            this.mobTicks += 2;
        }

        super.method_2651();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.difficulty == 0) {
            this.remove();
        }
    }

    @Override
    protected Entity method_2689() {
        PlayerEntity var1 = this.world.getClosestVisiblePlayer(this, 16.0);
        return var1 != null && this.method_2673(var1) ? var1 : null;
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        if (super.damage(var1, var2)) {
            Entity var3 = var1.getAttacker();
            if (this.rider != var3 && this.vehicle != var3) {
                if (var3 != this) {
                    this.field_3415 = var3;
                }

                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean method_2671(Entity var1) {
        int var2 = this.method_4551(var1);
        if (this.hasStatusEffect(StatusEffect.STRENGTH)) {
            var2 += 3 << this.getStatusEffect(StatusEffect.STRENGTH).getAmplifier();
        }

        if (this.hasStatusEffect(StatusEffect.WEAKNESS)) {
            var2 -= 2 << this.getStatusEffect(StatusEffect.WEAKNESS).getAmplifier();
        }

        int var3 = 0;
        if (var1 instanceof MobEntity) {
            var2 += EnchantmentHelper.method_4647(this, (MobEntity)var1);
            var3 += EnchantmentHelper.method_4651(this, (MobEntity)var1);
        }

        boolean var4 = var1.damage(DamageSource.mob(this), var2);
        if (var4) {
            if (var3 > 0) {
                var1.addVelocity(
                    -MathHelper.sin(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F, 0.1, MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F
                );
                this.velocityX *= 0.6;
                this.velocityZ *= 0.6;
            }

            int var5 = EnchantmentHelper.method_4646(this);
            if (var5 > 0) {
                var1.setOnFireFor(var5 * 4);
            }

            if (var1 instanceof MobEntity) {
                ThornsEnchantment.method_4661(this, (MobEntity)var1, this.random);
            }
        }

        return var4;
    }

    @Override
    protected void method_2685(Entity var1, float var2) {
        if (this.attackTime <= 0 && var2 < 2.0F && var1.boundingBox.maxY > this.boundingBox.minY && var1.boundingBox.minY < this.boundingBox.maxY) {
            this.attackTime = 20;
            this.method_2671(var1);
        }
    }

    @Override
    public float method_2683(int var1, int var2, int var3) {
        return 0.5F - this.world.getBrightness(var1, var2, var3);
    }

    protected boolean method_3087() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.boundingBox.minY);
        int var3 = MathHelper.floor(this.z);
        if (this.world.method_3667(LightType.SKY, var1, var2, var3) > this.random.nextInt(32)) {
            return false;
        }

        int var4 = this.world.method_3720(var1, var2, var3);
        if (this.world.isThundering()) {
            int var5 = this.world.ambientDarkness;
            this.world.ambientDarkness = 10;
            var4 = this.world.method_3720(var1, var2, var3);
            this.world.ambientDarkness = var5;
        }

        return var4 <= this.random.nextInt(8);
    }

    @Override
    public boolean canSpawn() {
        return this.method_3087() && super.canSpawn();
    }

    public int method_4551(Entity var1) {
        return 2;
    }
}

