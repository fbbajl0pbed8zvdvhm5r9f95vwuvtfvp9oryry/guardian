package net.minecraft.entity;

import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddExperienceOrbS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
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
        this(EntityType.XP_ORB, world);
        this.setPosition(d, e, f);
        this.yaw = (float)(this.random.nextDouble() * 360.0);
        this.m_32166403((this.random.nextDouble() * 0.2F - 0.1F) * 2.0, this.random.nextDouble() * 0.2 * 2.0, (this.random.nextDouble() * 0.2F - 0.1F) * 2.0);
        this.xp = i;
    }

    public ExperienceOrbEntity(EntityType<? extends ExperienceOrbEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        float f = 0.5F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        int i = super.getLightLevel();
        int j = i & 0xFF;
        int k = i >> 16 & 0xFF;
        j += (int)(f * 15.0F * 16.0F);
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
        if (this.isSubmergedIn(FluidTags.WATER)) {
            this.m_82857822();
        } else if (!this.isNoGravity()) {
            this.m_28162558(this.m_94091929().add(0.0, -0.03, 0.0));
        }

        if (this.world.getFluidState(new BlockPos(this)).is(FluidTags.LAVA)) {
            this.m_32166403((this.random.nextFloat() - this.random.nextFloat()) * 0.2F, 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
            this.playSound(SoundEvents.ENTITY_GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
        }

        if (!this.world.m_66858147(this.getShape())) {
            this.pushAwayFrom(this.x, (this.getShape().minY + this.getShape().maxY) / 2.0, this.z);
        }

        double d = 8.0;
        if (this.lastTargetUpdateTick < this.renderTicks - 20 + this.getNetworkId() % 100) {
            if (this.igniter == null || this.igniter.squaredDistanceTo(this) > 64.0) {
                this.igniter = this.world.m_82538550(this, 8.0);
            }

            this.lastTargetUpdateTick = this.renderTicks;
        }

        if (this.igniter != null && this.igniter.isSpectator()) {
            this.igniter = null;
        }

        if (this.igniter != null) {
            Vec3d vec3d = new Vec3d(this.igniter.x - this.x, this.igniter.y + this.igniter.getEyeHeight() / 2.0 - this.y, this.igniter.z - this.z);
            double e = vec3d.squaredDistanceToOrigin();
            if (e < 64.0) {
                double f = 1.0 - Math.sqrt(e) / 8.0;
                this.m_28162558(this.m_94091929().add(vec3d.normalize().scale(f * f * 0.1)));
            }
        }

        this.move(MoverType.SELF, this.m_94091929());
        float g = 0.98F;
        if (this.onGround) {
            g = this.world.getBlockState(new BlockPos(this.x, this.getShape().minY - 1.0, this.z)).getBlock().getSlipperiness() * 0.98F;
        }

        this.m_28162558(this.m_94091929().m_17023014(g, 0.98, g));
        if (this.onGround) {
            this.m_28162558(this.m_94091929().m_17023014(1.0, -0.9, 1.0));
        }

        this.renderTicks++;
        this.age++;
        if (this.age >= 6000) {
            this.remove();
        }
    }

    private void m_82857822() {
        Vec3d vec3d = this.m_94091929();
        this.m_32166403(vec3d.x * 0.99F, Math.min(vec3d.y + 5.0E-4F, 0.06F), vec3d.z * 0.99F);
    }

    @Override
    protected void doSplashEffect() {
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
                playerEntity.sendPickup(this, 1);
                Entry<EquipmentSlot, ItemStack> entry = EnchantmentHelper.getEquipmentWithEnchantment(Enchantments.MENDING, playerEntity);
                if (entry != null) {
                    ItemStack itemStack = entry.getValue();
                    if (!itemStack.isEmpty() && itemStack.isDamaged()) {
                        int i = Math.min(this.xpToDamage(this.xp), itemStack.getDamage());
                        this.xp = this.xp - this.damageToXp(i);
                        itemStack.setDamage(itemStack.getDamage() - i);
                    }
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

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddExperienceOrbS2CPacket(this);
    }
}

