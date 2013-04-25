package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.block.Block;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class MooshroomEntity extends CowEntity {
    public MooshroomEntity(World var1) {
        super(var1);
        this.texture = "/mob/redcow.png";
        this.setSize(0.9F, 1.3F);
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.id == Item.BOWL.id && this.getBreedingAge() >= 0) {
            if (var2.size == 1) {
                var1.inventory.setItem(var1.inventory.selectedSlot, new ItemStack(Item.MUSHROOM_STEW));
                return true;
            }

            if (var1.inventory.addItem(new ItemStack(Item.MUSHROOM_STEW)) && !var1.abilities.creativeMode) {
                var1.inventory.removeItem(var1.inventory.selectedSlot, 1);
                return true;
            }
        }

        if (var2 != null && var2.id == Item.SHEARS.id && this.getBreedingAge() >= 0) {
            this.remove();
            this.world.addParticle("largeexplode", this.x, this.y + this.height / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isMultiplayer) {
                CowEntity var3 = new CowEntity(this.world);
                var3.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                var3.setHealth(this.getHealth());
                var3.bodyYaw = this.bodyYaw;
                this.world.addEntity(var3);

                for (int var4 = 0; var4 < 5; var4++) {
                    this.world.addEntity(new ItemEntity(this.world, this.x, this.y + this.height, this.z, new ItemStack(Block.RED_MUSHROOM)));
                }
            }

            return true;
        } else {
            return super.interactMob(var1);
        }
    }

    public MooshroomEntity makeChild(PassiveEntity var1) {
        return new MooshroomEntity(this.world);
    }
}

