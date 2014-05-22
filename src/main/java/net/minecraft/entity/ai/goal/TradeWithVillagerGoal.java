package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class TradeWithVillagerGoal extends GoToEntityGoal {
    private int cooldown;
    private VillagerEntity target;

    public TradeWithVillagerGoal(VillagerEntity var1) {
        super(var1, VillagerEntity.class, 3.0F, 0.02F);
        this.target = var1;
    }

    @Override
    public void start() {
        super.start();
        if (this.target.wantsMoreFood() && this.targetEntity instanceof VillagerEntity && ((VillagerEntity)this.targetEntity).hasRoomForHarvest()) {
            this.cooldown = 10;
        } else {
            this.cooldown = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.cooldown > 0) {
            this.cooldown--;
            if (this.cooldown == 0) {
                SimpleInventory var1 = this.target.getVillagerInventory();

                for (int var2 = 0; var2 < var1.getSize(); var2++) {
                    ItemStack var3 = var1.getItem(var2);
                    ItemStack var4 = null;
                    if (var3 != null) {
                        Item var5 = var3.getItem();
                        if (var5 != Items.BREAD && var5 != Items.POTATO && (var5 != Items.CARROT || var3.size <= 3)) {
                            if (var5 == Items.WHEAT && var3.size > 5) {
                                int var12 = var3.size / 2 / 3 * 3;
                                int var7 = var12 / 3;
                                var3.size -= var12;
                                var4 = new ItemStack(Items.BREAD, var7, 0);
                            }
                        } else {
                            int var6 = var3.size / 2;
                            var3.size -= var6;
                            var4 = new ItemStack(var5, var6, var3.getMetadata());
                        }

                        if (var3.size <= 0) {
                            var1.setItem(var2, null);
                        }
                    }

                    if (var4 != null) {
                        double var11 = this.target.y - 0.3F + this.target.getEyeHeight();
                        ItemEntity var13 = new ItemEntity(this.target.world, this.target.x, var11, this.target.z, var4);
                        float var8 = 0.3F;
                        float var9 = this.target.headYaw;
                        float var10 = this.target.pitch;
                        var13.velocityX = -MathHelper.sin(var9 / 180.0F * (float) Math.PI) * MathHelper.cos(var10 / 180.0F * (float) Math.PI) * var8;
                        var13.velocityZ = MathHelper.cos(var9 / 180.0F * (float) Math.PI) * MathHelper.cos(var10 / 180.0F * (float) Math.PI) * var8;
                        var13.velocityY = -MathHelper.sin(var10 / 180.0F * (float) Math.PI) * var8 + 0.1F;
                        var13.setDefaultPickUpDelay();
                        this.target.world.addEntity(var13);
                        break;
                    }
                }
            }
        }
    }
}

