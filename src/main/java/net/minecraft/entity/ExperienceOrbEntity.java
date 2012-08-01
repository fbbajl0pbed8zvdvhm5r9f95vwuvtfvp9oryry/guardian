package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ExperienceOrbEntity extends Entity {
    public int renderTicks;
    public int age = 0;
    public int pickupDelay;
    private int health = 5;
    private int xp;

    public ExperienceOrbEntity(World var1, double var2, double var4, double var6, int var8) {
        super(var1);
        this.setSize(0.5F, 0.5F);
        this.eyeHeight = this.height / 2.0F;
        this.setPosition(var2, var4, var6);
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.velocityY = (float)(Math.random() * 0.2) * 2.0F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.xp = var8;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    public ExperienceOrbEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
        this.eyeHeight = this.height / 2.0F;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        float var2 = 0.5F;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        int var3 = super.getLightLevel(var1);
        int var4 = var3 & 0xFF;
        int var5 = var3 >> 16 & 0xFF;
        var4 += (int)(var2 * 15.0F * 16.0F);
        if (var4 > 240) {
            var4 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.pickupDelay > 0) {
            this.pickupDelay--;
        }

        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY -= 0.03F;
        if (this.world.getMaterial(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) == Material.LAVA) {
            this.velocityY = 0.2F;
            this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.world.playSound(this, "random.fizz", 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
        }

        this.pushAwayFrom(this.x, (this.shape.minY + this.shape.maxY) / 2.0, this.z);
        double var1 = 8.0;
        PlayerEntity var3 = this.world.getNearestPlayer(this, var1);
        if (var3 != null) {
            double var4 = (var3.x - this.x) / var1;
            double var6 = (var3.y + var3.getEyeHeight() - this.y) / var1;
            double var8 = (var3.z - this.z) / var1;
            double var10 = Math.sqrt(var4 * var4 + var6 * var6 + var8 * var8);
            double var12 = 1.0 - var10;
            if (var12 > 0.0) {
                var12 *= var12;
                this.velocityX += var4 / var10 * var12 * 0.1;
                this.velocityY += var6 / var10 * var12 * 0.1;
                this.velocityZ += var8 / var10 * var12 * 0.1;
            }
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float var14 = 0.98F;
        if (this.onGround) {
            var14 = 0.58800006F;
            int var5 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.shape.minY) - 1, MathHelper.floor(this.z));
            if (var5 > 0) {
                var14 = Block.BY_ID[var5].slipperiness * 0.98F;
            }
        }

        this.velocityX *= var14;
        this.velocityY *= 0.98F;
        this.velocityZ *= var14;
        if (this.onGround) {
            this.velocityY *= -0.9F;
        }

        this.renderTicks++;
        this.age++;
        if (this.age >= 6000) {
            this.remove();
        }
    }

    @Override
    public boolean checkWaterCollisions() {
        return this.world.applyLiquidDrag(this.shape, Material.WATER, this);
    }

    @Override
    protected void takeFireDamage(int var1) {
        this.takeDamage(DamageSource.FIRE, var1);
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        this.markDamaged();
        this.health -= var2;
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("Health", (byte)this.health);
        var1.putShort("Age", (short)this.age);
        var1.putShort("Value", (short)this.xp);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.health = var1.getShort("Health") & 255;
        this.age = var1.getShort("Age");
        this.xp = var1.getShort("Value");
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isMultiplayer) {
            if (this.pickupDelay == 0 && var1.xpCooldown == 0) {
                var1.xpCooldown = 2;
                this.world.playSound(this, "random.orb", 0.1F, 0.5F * ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.8F));
                var1.pickUp(this, 1);
                var1.increaseXp(this.xp);
                this.remove();
            }
        }
    }

    public int getXp() {
        return this.xp;
    }

    @Environment(EnvType.CLIENT)
    public int getSize() {
        if (this.xp >= 2477) {
            return 10;
        } else if (this.xp >= 1237) {
            return 9;
        } else if (this.xp >= 617) {
            return 8;
        } else if (this.xp >= 307) {
            return 7;
        } else if (this.xp >= 149) {
            return 6;
        } else if (this.xp >= 73) {
            return 5;
        } else if (this.xp >= 37) {
            return 4;
        } else if (this.xp >= 17) {
            return 3;
        } else if (this.xp >= 7) {
            return 2;
        } else {
            return this.xp >= 3 ? 1 : 0;
        }
    }

    public static int roundSize(int var0) {
        if (var0 >= 2477) {
            return 2477;
        } else if (var0 >= 1237) {
            return 1237;
        } else if (var0 >= 617) {
            return 617;
        } else if (var0 >= 307) {
            return 307;
        } else if (var0 >= 149) {
            return 149;
        } else if (var0 >= 73) {
            return 73;
        } else if (var0 >= 37) {
            return 37;
        } else if (var0 >= 17) {
            return 17;
        } else if (var0 >= 7) {
            return 7;
        } else {
            return var0 >= 3 ? 3 : 1;
        }
    }

    @Override
    public boolean canBePunched() {
        return false;
    }
}

