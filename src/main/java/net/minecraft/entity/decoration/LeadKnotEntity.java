package net.minecraft.entity.decoration;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.FenceBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class LeadKnotEntity extends DecorationEntity {
    public LeadKnotEntity(World var1) {
        super(var1);
    }

    public LeadKnotEntity(World var1, BlockPos var2) {
        super(var1, var2);
        this.setPosition(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5);
        float var3 = 0.125F;
        float var4 = 0.1875F;
        float var5 = 0.25F;
        this.setShape(new Box(this.x - 0.1875, this.y - 0.25 + 0.125, this.z - 0.1875, this.x + 0.1875, this.y + 0.25 + 0.125, this.z + 0.1875));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
    }

    @Override
    public void setDirection(Direction var1) {
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public int getHeight() {
        return 9;
    }

    @Override
    public float getEyeHeight() {
        return -0.0625F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        return var1 < 1024.0;
    }

    @Override
    public void onAttack(Entity var1) {
    }

    @Override
    public boolean writeNbtIfNotMount(NbtCompound var1) {
        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        ItemStack var2 = var1.getDisplayItemInHand();
        boolean var3 = false;
        if (var2 != null && var2.getItem() == Items.LEAD && !this.world.isClient) {
            double var4 = 7.0;

            for (MobEntity var8 : this.world
                .getEntitiesOfType(MobEntity.class, new Box(this.x - var4, this.y - var4, this.z - var4, this.x + var4, this.y + var4, this.z + var4))) {
                if (var8.isLeashed() && var8.getLeashHolder() == var1) {
                    var8.attachLeash(this, true);
                    var3 = true;
                }
            }
        }

        if (!this.world.isClient && !var3) {
            this.remove();
            if (var1.abilities.creativeMode) {
                double var9 = 7.0;

                for (MobEntity var12 : this.world
                    .getEntitiesOfType(MobEntity.class, new Box(this.x - var9, this.y - var9, this.z - var9, this.x + var9, this.y + var9, this.z + var9))) {
                    if (var12.isLeashed() && var12.getLeashHolder() == this) {
                        var12.detachLeash(true, false);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public boolean canSurvive() {
        return this.world.getBlockState(this.pos).getBlock() instanceof FenceBlock;
    }

    public static LeadKnotEntity attatch(World var0, BlockPos var1) {
        LeadKnotEntity var2 = new LeadKnotEntity(var0, var1);
        var2.teleporting = true;
        var0.addEntity(var2);
        return var2;
    }

    public static LeadKnotEntity getOrCreate(World var0, BlockPos var1) {
        int var2 = var1.getX();
        int var3 = var1.getY();
        int var4 = var1.getZ();

        for (LeadKnotEntity var7 : var0.getEntitiesOfType(LeadKnotEntity.class, new Box(var2 - 1.0, var3 - 1.0, var4 - 1.0, var2 + 1.0, var3 + 1.0, var4 + 1.0))) {
            if (var7.getBlockPos().equals(var1)) {
                return var7;
            }
        }

        return null;
    }
}

