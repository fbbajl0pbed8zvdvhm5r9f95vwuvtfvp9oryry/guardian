package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class MooshroomEntity extends CowEntity {
    public MooshroomEntity(World var1) {
        super(var1);
        this.texture = "/mob/redcow.png";
        this.setBounds(0.9F, 1.3F);
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.id == Item.BOWL.id && this.age() >= 0) {
            if (var2.count == 1) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, new ItemStack(Item.MUSHROOM_STEW));
                return true;
            }

            if (var1.inventory.insertStack(new ItemStack(Item.MUSHROOM_STEW)) && !var1.abilities.creativeMode) {
                var1.inventory.takeInvStack(var1.inventory.selectedSlot, 1);
                return true;
            }
        }

        if (var2 != null && var2.id == Item.SHEARS.id && this.age() >= 0) {
            this.remove();
            this.world.spawnParticle("largeexplode", this.x, this.y + this.height / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isClient) {
                CowEntity var3 = new CowEntity(this.world);
                var3.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                var3.method_2668(this.method_2600());
                var3.field_3313 = this.field_3313;
                this.world.spawnEntity(var3);

                for (int var4 = 0; var4 < 5; var4++) {
                    this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y + this.height, this.z, new ItemStack(Block.RED_MUSHROOM)));
                }
            }

            return true;
        } else {
            return super.method_2537(var1);
        }
    }

    @Override
    public AnimalEntity method_22516(AnimalEntity var1) {
        return new MooshroomEntity(this.world);
    }
}

