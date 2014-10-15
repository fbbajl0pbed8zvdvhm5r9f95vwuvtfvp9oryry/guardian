package net.minecraft.entity.vehicle;

import net.minecraft.class_2638;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FurnaceMinecartEntity extends AbstractMinecartEntity {
    private int fuel;
    public double pushX;
    public double pushZ;

    public FurnaceMinecartEntity(World var1) {
        super(var1);
    }

    public FurnaceMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public class_2638 method_11169() {
        return class_2638.FURNACE;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuel > 0) {
            this.fuel--;
        }

        if (this.fuel <= 0) {
            this.pushX = this.pushZ = 0.0;
        }

        this.setLit(this.fuel > 0);
        if (this.isLit() && this.random.nextInt(4) == 0) {
            this.world.addParticle(ParticleType.SMOKE_LARGE, this.x, this.y + 0.8, this.z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected double getMaxOffRailSpeed() {
        return 0.2;
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        if (!var1.isExplosive() && this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(new ItemStack(Blocks.FURNACE, 1), 0.0F);
        }
    }

    @Override
    protected void moveOnRail(BlockPos var1, BlockState var2) {
        super.moveOnRail(var1, var2);
        double var3 = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (var3 > 1.0E-4 && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.001) {
            var3 = MathHelper.sqrt(var3);
            this.pushX /= var3;
            this.pushZ /= var3;
            if (this.pushX * this.velocityX + this.pushZ * this.velocityZ < 0.0) {
                this.pushX = 0.0;
                this.pushZ = 0.0;
            } else {
                double var5 = var3 / this.getMaxOffRailSpeed();
                this.pushX *= var5;
                this.pushZ *= var5;
            }
        }
    }

    @Override
    protected void applySlowdown() {
        double var1 = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (var1 > 1.0E-4) {
            var1 = MathHelper.sqrt(var1);
            this.pushX /= var1;
            this.pushZ /= var1;
            double var3 = 1.0;
            this.velocityX *= 0.8F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.8F;
            this.velocityX = this.velocityX + this.pushX * var3;
            this.velocityZ = this.velocityZ + this.pushZ * var3;
        } else {
            this.velocityX *= 0.98F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.98F;
        }

        super.applySlowdown();
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.COAL) {
            if (!var1.abilities.creativeMode && --var2.count == 0) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
            }

            this.fuel += 3600;
        }

        this.pushX = this.x - var1.x;
        this.pushZ = this.z - var1.z;
        return true;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putDouble("PushX", this.pushX);
        var1.putDouble("PushZ", this.pushZ);
        var1.putShort("Fuel", (short)this.fuel);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.pushX = var1.getDouble("PushX");
        this.pushZ = var1.getDouble("PushZ");
        this.fuel = var1.getShort("Fuel");
    }

    protected boolean isLit() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    protected void setLit(boolean var1) {
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(this.dataTracker.getByte(16) | 1));
        } else {
            this.dataTracker.setProperty(16, (byte)(this.dataTracker.getByte(16) & -2));
        }
    }

    @Override
    public BlockState getDefaultContainedBlock() {
        return (this.isLit() ? Blocks.LIT_FURNACE : Blocks.FURNACE).getDefaultState().with(FurnaceBlock.FACING, Direction.NORTH);
    }
}

