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
    private final VillagerEntity target;

    public TradeWithVillagerGoal(VillagerEntity villagerEntity) {
        super(villagerEntity, VillagerEntity.class, 3.0F, 0.02F);
        this.target = villagerEntity;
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
                SimpleInventory simpleInventory = this.target.getVillagerInventory();

                for (int i = 0; i < simpleInventory.getSize(); i++) {
                    ItemStack itemStack = simpleInventory.getItem(i);
                    ItemStack itemStack2 = ItemStack.EMPTY;
                    if (!itemStack.isEmpty()) {
                        Item item = itemStack.getItem();
                        if ((item == Items.BREAD || item == Items.POTATO || item == Items.CARROT || item == Items.BEETROOT) && itemStack.getSize() > 3) {
                            int j = itemStack.getSize() / 2;
                            itemStack.decrease(j);
                            itemStack2 = new ItemStack(item, j, itemStack.getMetadata());
                        } else if (item == Items.WHEAT && itemStack.getSize() > 5) {
                            int k = itemStack.getSize() / 2 / 3 * 3;
                            int l = k / 3;
                            itemStack.decrease(k);
                            itemStack2 = new ItemStack(Items.BREAD, l, 0);
                        }

                        if (itemStack.isEmpty()) {
                            simpleInventory.setItem(i, ItemStack.EMPTY);
                        }
                    }

                    if (!itemStack2.isEmpty()) {
                        double d = this.target.y - 0.3F + this.target.getEyeHeight();
                        ItemEntity itemEntity = new ItemEntity(this.target.world, this.target.x, d, this.target.z, itemStack2);
                        float f = 0.3F;
                        float g = this.target.headYaw;
                        float h = this.target.pitch;
                        itemEntity.velocityX = -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(h * (float) (Math.PI / 180.0)) * 0.3F;
                        itemEntity.velocityZ = MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(h * (float) (Math.PI / 180.0)) * 0.3F;
                        itemEntity.velocityY = -MathHelper.sin(h * (float) (Math.PI / 180.0)) * 0.3F + 0.1F;
                        itemEntity.setDefaultPickUpDelay();
                        this.target.world.addEntity(itemEntity);
                        break;
                    }
                }
            }
        }
    }
}

