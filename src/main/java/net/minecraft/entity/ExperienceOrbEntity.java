package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ExperienceOrbEntity extends Entity {
    public int renderTicks;
    public int age;
    public int pickupDelay;
    private int health = 5;
    private int xp;
    private PlayerEntity igniter;
    private int lastTargetUpdateTick;

    public ExperienceOrbEntity(World world, double d, double e, double f, int i) {
        super(world);
        this.setSize(0.5F, 0.5F);
        this.setPosition(d, e, f);
        this.yaw = (float)(Math.random() * 360.0);
        this.velocityX = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.velocityY = (float)(Math.random() * 0.2) * 2.0F;
        this.velocityZ = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.xp = i;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    public ExperienceOrbEntity(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float f) {
        float g = 0.5F;
        g = MathHelper.clamp(g, 0.0F, 1.0F);
        int i = super.getLightLevel(f);
        int j = i & 0xFF;
        int k = i >> 16 & 0xFF;
        j += (int)(g * 15.0F * 16.0F);
        if (j > 240) {
            j = 240;
        }

        return j | k << 16;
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
        if (!this.isNoGravity()) {
            this.velocityY -= 0.03F;
        }

        if (this.world.getBlockState(new BlockPos(this)).getMaterial() == Material.LAVA) {
            this.velocityY = 0.2F;
            this.velocityX = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.velocityZ = (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.playSound(SoundEvents.ENTITY_GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
        }

        this.pushAwayFrom(this.x, (this.getShape().minY + this.getShape().maxY) / 2.0, this.z);
        double d = 8.0;
        if (this.lastTargetUpdateTick < this.renderTicks - 20 + this.getNetworkId() % 100) {
            if (this.igniter == null || this.igniter.squaredDistanceTo(this) > 64.0) {
                this.igniter = this.world.getNearestPlayer(this, 8.0);
            }

            this.lastTargetUpdateTick = this.renderTicks;
        }

        if (this.igniter != null && this.igniter.isSpectator()) {
            this.igniter = null;
        }

        if (this.igniter != null) {
            double e = (this.igniter.x - this.x) / 8.0;
            double f = (this.igniter.y + this.igniter.getEyeHeight() / 2.0 - this.y) / 8.0;
            double g = (this.igniter.z - this.z) / 8.0;
            double h = Math.sqrt(e * e + f * f + g * g);
            double i = 1.0 - h;
            if (i > 0.0) {
                i *= i;
                this.velocityX += e / h * i * 0.1;
                this.velocityY += f / h * i * 0.1;
                this.velocityZ += g / h * i * 0.1;
            }
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float j = 0.98F;
        if (this.onGround) {
            j = this.world
                    .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                    .getBlock()
                    .slipperiness
                * 0.98F;
        }

        this.velocityX *= j;
        this.velocityY *= 0.98F;
        this.velocityZ *= j;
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
        return this.world.applyLiquidDrag(this.getShape(), Material.WATER, this);
    }

    @Override
    protected void takeFireDamage(int i) {
        this.takeDamage(DamageSource.FIRE, i);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        this.markDamaged();
        this.health = (int)(this.health - f);
        if (this.health <= 0) {
            this.remove();
        }

        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putShort("Health", (short)this.health);
        nbtCompound.putShort("Age", (short)this.age);
        nbtCompound.putShort("Value", (short)this.xp);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.health = nbtCompound.getShort("Health");
        this.age = nbtCompound.getShort("Age");
        this.xp = nbtCompound.getShort("Value");
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (!this.world.isClient) {
            if (this.pickupDelay == 0 && playerEntity.xpCooldown == 0) {
                playerEntity.xpCooldown = 2;
                this.world
                    .playSound(
                        null,
                        playerEntity.x,
                        playerEntity.y,
                        playerEntity.z,
                        SoundEvents.ENTITY_EXPERIENCE_ORB_TOUCH,
                        SoundCategory.PLAYERS,
                        0.1F,
                        0.5F * ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.8F)
                    );
                playerEntity.sendPickup(this, 1);
                ItemStack itemStack = EnchantmentHelper.getEquipmentWithEnchantment(Enchantments.MENDING, playerEntity);
                if (!itemStack.isEmpty() && itemStack.isDamaged()) {
                    int i = Math.min(this.xpToDamage(this.xp), itemStack.getDamage());
                    this.xp = this.xp - this.damageToXp(i);
                    itemStack.setDamage(itemStack.getDamage() - i);
                }

                if (this.xp > 0) {
                    playerEntity.increaseXp(this.xp);
                }

                this.remove();
            }
        }
    }

    private int damageToXp(int i) {
        return i / 2;
    }

    private int xpToDamage(int i) {
        return i * 2;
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

    public static int roundSize(int i) {
        if (i >= 2477) {
            return 2477;
        } else if (i >= 1237) {
            return 1237;
        } else if (i >= 617) {
            return 617;
        } else if (i >= 307) {
            return 307;
        } else if (i >= 149) {
            return 149;
        } else if (i >= 73) {
            return 73;
        } else if (i >= 37) {
            return 37;
        } else if (i >= 17) {
            return 17;
        } else if (i >= 7) {
            return 7;
        } else {
            return i >= 3 ? 3 : 1;
        }
    }

    @Override
    public boolean canBePunched() {
        return false;
    }
}

