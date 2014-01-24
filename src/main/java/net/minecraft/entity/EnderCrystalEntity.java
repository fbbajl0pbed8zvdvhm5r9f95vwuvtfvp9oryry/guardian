package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;

public class EnderCrystalEntity extends Entity {
    public int renderTicks;
    public int explosionCountdown;

    public EnderCrystalEntity(World var1) {
        super(var1);
        this.blocksBuilding = true;
        this.setSize(2.0F, 2.0F);
        this.eyeHeight = this.height / 2.0F;
        this.explosionCountdown = 5;
        this.renderTicks = this.random.nextInt(100000);
    }

    @Environment(EnvType.CLIENT)
    public EnderCrystalEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.setPosition(var2, var4, var6);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(8, this.explosionCountdown);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.renderTicks++;
        this.syncedData.update(8, this.explosionCountdown);
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.y);
        int var3 = MathHelper.floor(this.z);
        if (this.world.dimension instanceof TheEndDimension && this.world.getBlock(new BlockPos(var1, var2, var3)) != Blocks.FIRE) {
            this.world.setBlock(new BlockPos(var1, var2, var3), Blocks.FIRE);
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.explosionCountdown = 0;
            if (this.explosionCountdown <= 0) {
                this.remove();
                if (!this.world.isClient) {
                    this.world.explode(null, this.x, this.y, this.z, 6.0F, true);
                }
            }
        }

        return true;
    }
}

