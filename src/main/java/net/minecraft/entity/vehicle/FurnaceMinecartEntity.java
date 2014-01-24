package net.minecraft.entity.vehicle;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FurnaceMinecartEntity extends MinecartEntity {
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
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.FURNACE;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Byte((byte)0));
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
            this.world.addParticle("largesmoke", this.x, this.y + 0.8, this.z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        if (!var1.isExplosive()) {
            this.dropItem(new ItemStack(Blocks.FURNACE, 1), 0.0F);
        }
    }

    @Override
    protected void moveOnRail(int var1, int var2, int var3, double var4, double var6, Block var8, int var9) {
        super.moveOnRail(var1, var2, var3, var4, var6, var8, var9);
        double var10 = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (var10 > 1.0E-4 && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.001) {
            var10 = MathHelper.sqrt(var10);
            this.pushX /= var10;
            this.pushZ /= var10;
            if (this.pushX * this.velocityX + this.pushZ * this.velocityZ < 0.0) {
                this.pushX = 0.0;
                this.pushZ = 0.0;
            } else {
                this.pushX = this.velocityX;
                this.pushZ = this.velocityZ;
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
            double var3 = 0.05;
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
    public boolean interact(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.COAL) {
            if (!var1.abilities.creativeMode && --var2.size == 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, null);
            }

            this.fuel += 3600;
        }

        this.pushX = this.x - var1.x;
        this.pushZ = this.z - var1.z;
        return true;
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putDouble("PushX", this.pushX);
        var1.putDouble("PushZ", this.pushZ);
        var1.putShort("Fuel", (short)this.fuel);
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.pushX = var1.getDouble("PushX");
        this.pushZ = var1.getDouble("PushZ");
        this.fuel = var1.getShort("Fuel");
    }

    protected boolean isLit() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    protected void setLit(boolean var1) {
        if (var1) {
            this.syncedData.update(16, (byte)(this.syncedData.getByte(16) | 1));
        } else {
            this.syncedData.update(16, (byte)(this.syncedData.getByte(16) & -2));
        }
    }

    @Override
    public Block getDefaultDisplayBlock() {
        return Blocks.LIT_FURNACE;
    }

    @Override
    public int getDefaultDisplayBlockMetadata() {
        return 2;
    }
}

