package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;

public class EnderCrystalEntity extends Entity {
    public int renderTicks;
    public int explosionCountdown;
    private static final int f_36443800 = SyncedData.registerEntity(EnderCrystalEntity.class);

    public EnderCrystalEntity(World world) {
        super(world);
        this.blocksBuilding = true;
        this.setSize(2.0F, 2.0F);
        this.explosionCountdown = 5;
        this.renderTicks = this.random.nextInt(100000);
    }

    @Environment(EnvType.CLIENT)
    public EnderCrystalEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(f_36443800, Integer.valueOf(this.explosionCountdown));
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.renderTicks++;
        this.syncedData.update(f_36443800, this.explosionCountdown);
        if (!this.world.isClient) {
            BlockPos blockPos = new BlockPos(this);
            if (this.world.dimension instanceof TheEndDimension && this.world.getBlockState(blockPos).getBlock() != Blocks.FIRE) {
                this.world.setBlockState(blockPos, Blocks.FIRE.defaultState());
            }
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (damageSource.getAttacker() instanceof EnderDragonEntity) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.explosionCountdown = 0;
            this.remove();
            if (!this.world.isClient) {
                this.world.explode(null, this.x, this.y, this.z, 6.0F, true);
                if (this.world.dimension instanceof TheEndDimension) {
                    TheEndDimension theEndDimension = (TheEndDimension)this.world.dimension;
                    DragonFight dragonFight = theEndDimension.getDragonFight();
                    if (dragonFight != null) {
                        dragonFight.onCrystalDestroyed(this, damageSource);
                    }
                }
            }
        }

        return true;
    }
}

