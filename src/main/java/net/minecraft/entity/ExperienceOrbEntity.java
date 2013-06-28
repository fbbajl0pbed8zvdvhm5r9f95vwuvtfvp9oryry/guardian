package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ExperienceOrbEntity extends Entity {
    public int renderTicks;
    public int orbAge;
    public int pickupDelay;
    private int health = 5;
    private int amount;
    private PlayerEntity target;
    private int lastTargetUpdateTick;

    public ExperienceOrbEntity(World var1, double var2, double var4, double var6, int var8) {
        super(var1);
        this.setBounds(0.5F, 0.5F);
        this.heightOffset = this.height / 2.0F;
        this.updatePosition(var2, var4, var6);
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.velocityY = (float)(Math.random() * 0.2) * 2.0F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.amount = var8;
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    public ExperienceOrbEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
        this.heightOffset = this.height / 2.0F;
    }

    @Override
    protected void initDataTracker() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        float var2 = 0.5F;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        int var3 = super.getLightmapCoordinates(var1);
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

        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.velocityY -= 0.03F;
        if (this.world.getMaterial(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) == Material.LAVA) {
            this.velocityY = 0.2F;
            this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.playSound("random.fizz", 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
        }

        this.pushOutOfBlocks(this.x, (this.boundingBox.minY + this.boundingBox.maxY) / 2.0, this.z);
        double var1 = 8.0;
        if (this.lastTargetUpdateTick < this.renderTicks - 20 + this.id % 100) {
            if (this.target == null || this.target.squaredDistanceTo(this) > var1 * var1) {
                this.target = this.world.getClosestPlayer(this, var1);
            }

            this.lastTargetUpdateTick = this.renderTicks;
        }

        if (this.target != null) {
            double var3 = (this.target.x - this.x) / var1;
            double var5 = (this.target.y + this.target.getEyeHeight() - this.y) / var1;
            double var7 = (this.target.z - this.z) / var1;
            double var9 = Math.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 1.0 - var9;
            if (var11 > 0.0) {
                var11 *= var11;
                this.velocityX += var3 / var9 * var11 * 0.1;
                this.velocityY += var5 / var9 * var11 * 0.1;
                this.velocityZ += var7 / var9 * var11 * 0.1;
            }
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float var13 = 0.98F;
        if (this.onGround) {
            var13 = 0.58800006F;
            int var4 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.boundingBox.minY) - 1, MathHelper.floor(this.z));
            if (var4 > 0) {
                var13 = Block.BLOCKS[var4].slipperiness * 0.98F;
            }
        }

        this.velocityX *= var13;
        this.velocityY *= 0.98F;
        this.velocityZ *= var13;
        if (this.onGround) {
            this.velocityY *= -0.9F;
        }

        this.renderTicks++;
        this.orbAge++;
        if (this.orbAge >= 6000) {
            this.remove();
        }
    }

    @Override
    public boolean updateWaterState() {
        return this.world.method_3610(this.boundingBox, Material.WATER, this);
    }

    @Override
    protected void burn(int var1) {
        this.damage(DamageSource.FIRE, var1);
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        this.scheduleVelocityUpdate();
        this.health = (int)(this.health - var2);
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("Health", (byte)this.health);
        var1.putShort("Age", (short)this.orbAge);
        var1.putShort("Value", (short)this.amount);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.health = var1.getShort("Health") & 255;
        this.orbAge = var1.getShort("Age");
        this.amount = var1.getShort("Value");
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isClient) {
            if (this.pickupDelay == 0 && var1.experiencePickUpDelay == 0) {
                var1.experiencePickUpDelay = 2;
                this.playSound("random.orb", 0.1F, 0.5F * ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.8F));
                var1.sendPickup(this, 1);
                var1.addExperience(this.amount);
                this.remove();
            }
        }
    }

    public int getExperienceAmount() {
        return this.amount;
    }

    @Environment(EnvType.CLIENT)
    public int getOrbSize() {
        if (this.amount >= 2477) {
            return 10;
        } else if (this.amount >= 1237) {
            return 9;
        } else if (this.amount >= 617) {
            return 8;
        } else if (this.amount >= 307) {
            return 7;
        } else if (this.amount >= 149) {
            return 6;
        } else if (this.amount >= 73) {
            return 5;
        } else if (this.amount >= 37) {
            return 4;
        } else if (this.amount >= 17) {
            return 3;
        } else if (this.amount >= 7) {
            return 2;
        } else {
            return this.amount >= 3 ? 1 : 0;
        }
    }

    public static int roundToOrbSize(int var0) {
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
    public boolean isAttackable() {
        return false;
    }
}

