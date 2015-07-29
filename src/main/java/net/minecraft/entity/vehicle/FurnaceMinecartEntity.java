package net.minecraft.entity.vehicle;

import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class FurnaceMinecartEntity extends MinecartEntity {
    private static final int LIT = SyncedData.registerEntity(FurnaceMinecartEntity.class);
    private int fuel;
    public double pushX;
    public double pushZ;

    public FurnaceMinecartEntity(World world) {
        super(world);
    }

    public FurnaceMinecartEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.FURNACE;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(LIT, new Byte((byte)0));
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
    protected double getMaxSpeed() {
        return 0.2;
    }

    @Override
    public void dropItems(DamageSource damageSource) {
        super.dropItems(damageSource);
        if (!damageSource.isExplosive() && this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(new ItemStack(Blocks.FURNACE, 1), 0.0F);
        }
    }

    @Override
    protected void moveOnRail(BlockPos blockPos, BlockState blockState) {
        super.moveOnRail(blockPos, blockState);
        double d = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (d > 1.0E-4 && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.001) {
            d = MathHelper.sqrt(d);
            this.pushX /= d;
            this.pushZ /= d;
            if (this.pushX * this.velocityX + this.pushZ * this.velocityZ < 0.0) {
                this.pushX = 0.0;
                this.pushZ = 0.0;
            } else {
                double e = d / this.getMaxSpeed();
                this.pushX *= e;
                this.pushZ *= e;
            }
        }
    }

    @Override
    protected void applySlowdown() {
        double d = this.pushX * this.pushX + this.pushZ * this.pushZ;
        if (d > 1.0E-4) {
            d = MathHelper.sqrt(d);
            this.pushX /= d;
            this.pushZ /= d;
            double e = 1.0;
            this.velocityX *= 0.8F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.8F;
            this.velocityX = this.velocityX + this.pushX * e;
            this.velocityZ = this.velocityZ + this.pushZ * e;
        } else {
            this.velocityX *= 0.98F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.98F;
        }

        super.applySlowdown();
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, ItemStack itemStack, InteractionHand interactionHand) {
        if (itemStack != null && itemStack.getItem() == Items.COAL) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            this.fuel += 3600;
        }

        this.pushX = this.x - playerEntity.x;
        this.pushZ = this.z - playerEntity.z;
        return true;
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putDouble("PushX", this.pushX);
        nbtCompound.putDouble("PushZ", this.pushZ);
        nbtCompound.putShort("Fuel", (short)this.fuel);
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.pushX = nbtCompound.getDouble("PushX");
        this.pushZ = nbtCompound.getDouble("PushZ");
        this.fuel = nbtCompound.getShort("Fuel");
    }

    protected boolean isLit() {
        return (this.syncedData.getByte(LIT) & 1) != 0;
    }

    protected void setLit(boolean bl) {
        if (bl) {
            this.syncedData.update(LIT, (byte)(this.syncedData.getByte(LIT) | 1));
        } else {
            this.syncedData.update(LIT, (byte)(this.syncedData.getByte(LIT) & -2));
        }
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return (this.isLit() ? Blocks.LIT_FURNACE : Blocks.FURNACE).defaultState().set(FurnaceBlock.FACING, Direction.NORTH);
    }
}

