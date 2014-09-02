package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class VillagerInteractGoal extends StopAndLookAtEntityGoal {
    private int field_11947;
    private VillagerEntity villager;

    public VillagerInteractGoal(VillagerEntity var1) {
        super(var1, VillagerEntity.class, 3.0F, 0.02F);
        this.villager = var1;
    }

    @Override
    public void start() {
        super.start();
        if (this.villager.method_11222() && this.target instanceof VillagerEntity && ((VillagerEntity)this.target).method_11223()) {
            this.field_11947 = 10;
        } else {
            this.field_11947 = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.field_11947 > 0) {
            this.field_11947--;
            if (this.field_11947 == 0) {
                SimpleInventory var1 = this.villager.method_11220();

                for (int var2 = 0; var2 < var1.getInvSize(); var2++) {
                    ItemStack var3 = var1.getInvStack(var2);
                    ItemStack var4 = null;
                    if (var3 != null) {
                        Item var5 = var3.getItem();
                        if ((var5 == Items.BREAD || var5 == Items.POTATO || var5 == Items.CARROT) && var3.count > 3) {
                            int var12 = var3.count / 2;
                            var3.count -= var12;
                            var4 = new ItemStack(var5, var12, var3.getData());
                        } else if (var5 == Items.WHEAT && var3.count > 5) {
                            int var6 = var3.count / 2 / 3 * 3;
                            int var7 = var6 / 3;
                            var3.count -= var6;
                            var4 = new ItemStack(Items.BREAD, var7, 0);
                        }

                        if (var3.count <= 0) {
                            var1.setInvStack(var2, null);
                        }
                    }

                    if (var4 != null) {
                        double var11 = this.villager.y - 0.3F + this.villager.getEyeHeight();
                        ItemEntity var13 = new ItemEntity(this.villager.world, this.villager.x, var11, this.villager.z, var4);
                        float var8 = 0.3F;
                        float var9 = this.villager.headYaw;
                        float var10 = this.villager.pitch;
                        var13.velocityX = -MathHelper.sin(var9 / 180.0F * (float) Math.PI) * MathHelper.cos(var10 / 180.0F * (float) Math.PI) * var8;
                        var13.velocityZ = MathHelper.cos(var9 / 180.0F * (float) Math.PI) * MathHelper.cos(var10 / 180.0F * (float) Math.PI) * var8;
                        var13.velocityY = -MathHelper.sin(var10 / 180.0F * (float) Math.PI) * var8 + 0.1F;
                        var13.setToDefaultPickupDelay();
                        this.villager.world.spawnEntity(var13);
                        break;
                    }
                }
            }
        }
    }
}

