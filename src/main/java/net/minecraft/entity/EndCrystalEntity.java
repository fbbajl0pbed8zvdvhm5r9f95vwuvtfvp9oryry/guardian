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

public class EndCrystalEntity extends Entity {
    public int endCrystalAge;
    public int field_3738;

    public EndCrystalEntity(World var1) {
        super(var1);
        this.inanimate = true;
        this.setBounds(2.0F, 2.0F);
        this.field_3738 = 5;
        this.endCrystalAge = this.random.nextInt(100000);
    }

    @Environment(EnvType.CLIENT)
    public EndCrystalEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.updatePosition(var2, var4, var6);
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(8, this.field_3738);
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.endCrystalAge++;
        this.dataTracker.setProperty(8, this.field_3738);
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.y);
        int var3 = MathHelper.floor(this.z);
        if (this.world.dimension instanceof TheEndDimension && this.world.getBlockState(new BlockPos(var1, var2, var3)).getBlock() != Blocks.FIRE) {
            this.world.setBlockState(new BlockPos(var1, var2, var3), Blocks.FIRE.getDefaultState());
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
    }

    @Override
    public boolean collides() {
        return true;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.field_3738 = 0;
            if (this.field_3738 <= 0) {
                this.remove();
                if (!this.world.isClient) {
                    this.world.createExplosion(null, this.x, this.y, this.z, 6.0F, true);
                }
            }
        }

        return true;
    }
}

