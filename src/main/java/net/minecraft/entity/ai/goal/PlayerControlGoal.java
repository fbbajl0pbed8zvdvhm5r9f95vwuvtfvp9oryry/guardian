package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.ai.pathing.PathNodeNavigator;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public class PlayerControlGoal extends Goal {
    private final MobEntity mob;
    private final float speed;
    private float field_5351 = 0.0F;
    private boolean field_5352 = false;
    private int field_5353 = 0;
    private int field_5354 = 0;

    public PlayerControlGoal(MobEntity var1, float var2) {
        this.mob = var1;
        this.speed = var2;
        this.setCategoryBits(7);
    }

    @Override
    public void start() {
        this.field_5351 = 0.0F;
    }

    @Override
    public void stop() {
        this.field_5352 = false;
        this.field_5351 = 0.0F;
    }

    @Override
    public boolean canStart() {
        return this.mob.isAlive() && this.mob.rider != null && this.mob.rider instanceof PlayerEntity && (this.field_5352 || this.mob.canBeControlledByRider());
    }

    @Override
    public void tick() {
        PlayerEntity var1 = (PlayerEntity)this.mob.rider;
        PathAwareEntity var2 = (PathAwareEntity)this.mob;
        float var3 = MathHelper.wrapDegrees(var1.yaw - this.mob.yaw) * 0.5F;
        if (var3 > 5.0F) {
            var3 = 5.0F;
        }

        if (var3 < -5.0F) {
            var3 = -5.0F;
        }

        this.mob.yaw = MathHelper.wrapDegrees(this.mob.yaw + var3);
        if (this.field_5351 < this.speed) {
            this.field_5351 = this.field_5351 + (this.speed - this.field_5351) * 0.01F;
        }

        if (this.field_5351 > this.speed) {
            this.field_5351 = this.speed;
        }

        int var4 = MathHelper.floor(this.mob.x);
        int var5 = MathHelper.floor(this.mob.y);
        int var6 = MathHelper.floor(this.mob.z);
        float var7 = this.field_5351;
        if (this.field_5352) {
            if (this.field_5353++ > this.field_5354) {
                this.field_5352 = false;
            }

            var7 += var7 * 1.15F * MathHelper.sin((float)this.field_5353 / this.field_5354 * (float) Math.PI);
        }

        float var8 = 0.91F;
        if (this.mob.onGround) {
            var8 = 0.54600006F;
            int var9 = this.mob.world.getBlock(MathHelper.floor(var4), MathHelper.floor(var5) - 1, MathHelper.floor(var6));
            if (var9 > 0) {
                var8 = Block.BLOCKS[var9].slipperiness * 0.91F;
            }
        }

        float var22 = 0.16277136F / (var8 * var8 * var8);
        float var10 = MathHelper.sin(var2.yaw * (float) Math.PI / 180.0F);
        float var11 = MathHelper.cos(var2.yaw * (float) Math.PI / 180.0F);
        float var12 = var2.method_2622() * var22;
        float var13 = Math.max(var7, 1.0F);
        var13 = var12 / var13;
        float var14 = var7 * var13;
        float var15 = -(var14 * var10);
        float var16 = var14 * var11;
        if (MathHelper.abs(var15) > MathHelper.abs(var16)) {
            if (var15 < 0.0F) {
                var15 -= this.mob.width / 2.0F;
            }

            if (var15 > 0.0F) {
                var15 += this.mob.width / 2.0F;
            }

            var16 = 0.0F;
        } else {
            var15 = 0.0F;
            if (var16 < 0.0F) {
                var16 -= this.mob.width / 2.0F;
            }

            if (var16 > 0.0F) {
                var16 += this.mob.width / 2.0F;
            }
        }

        int var17 = MathHelper.floor(this.mob.x + var15);
        int var18 = MathHelper.floor(this.mob.z + var16);
        PathNode var19 = new PathNode(
            MathHelper.floor(this.mob.width + 1.0F), MathHelper.floor(this.mob.height + var1.height + 1.0F), MathHelper.floor(this.mob.width + 1.0F)
        );
        if ((var4 != var17 || var6 != var18)
            && PathNodeNavigator.method_4125(this.mob, var17, var5, var18, var19, false, false, true) == 0
            && PathNodeNavigator.method_4125(this.mob, var4, var5 + 1, var6, var19, false, false, true) == 1
            && PathNodeNavigator.method_4125(this.mob, var17, var5 + 1, var18, var19, false, false, true) == 1) {
            var2.getJumpControl().setActive();
        }

        if (!var1.abilities.creativeMode && this.field_5351 >= this.speed * 0.5F && this.mob.method_2618().nextFloat() < 0.006F && !this.field_5352) {
            ItemStack var20 = var1.method_2640();
            if (var20 != null && var20.id == Item.CARROT_ON_A_STICK.id) {
                var20.method_3406(1, var1);
                if (var20.count == 0) {
                    ItemStack var21 = new ItemStack(Item.field_4253);
                    var21.setNbt(var20.nbt);
                    var1.inventory.main[var1.inventory.selectedSlot] = var21;
                }
            }
        }

        this.mob.method_2657(0.0F, var7);
    }

    public boolean method_4493() {
        return this.field_5352;
    }

    public void method_4494() {
        this.field_5352 = true;
        this.field_5353 = 0;
        this.field_5354 = this.mob.method_2618().nextInt(841) + 140;
    }

    public boolean method_4495() {
        return !this.method_4493() && this.field_5351 > this.speed * 0.3F;
    }
}

