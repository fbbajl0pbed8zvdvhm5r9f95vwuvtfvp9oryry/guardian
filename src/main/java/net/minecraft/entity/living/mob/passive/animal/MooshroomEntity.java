package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class MooshroomEntity extends CowEntity {
    public MooshroomEntity(World var1) {
        super(var1);
        this.setSize(0.9F, 1.3F);
        this.spawnableBlock = Blocks.MYCELIUM;
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.BOWL && this.getBreedingAge() >= 0) {
            if (var2.size == 1) {
                var1.inventory.setItem(var1.inventory.selectedSlot, new ItemStack(Items.MUSHROOM_STEW));
                return true;
            }

            if (var1.inventory.addItem(new ItemStack(Items.MUSHROOM_STEW)) && !var1.abilities.creativeMode) {
                var1.inventory.removeItem(var1.inventory.selectedSlot, 1);
                return true;
            }
        }

        if (var2 != null && var2.getItem() == Items.SHEARS && this.getBreedingAge() >= 0) {
            this.remove();
            this.world.addParticle(ParticleType.EXPLOSION_LARGE, this.x, this.y + this.height / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isClient) {
                CowEntity var3 = new CowEntity(this.world);
                var3.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                var3.setHealth(this.getHealth());
                var3.bodyYaw = this.bodyYaw;
                if (this.hasCustomName()) {
                    var3.setCustomName(this.getCustomName());
                }

                this.world.addEntity(var3);

                for (int var4 = 0; var4 < 5; var4++) {
                    this.world.addEntity(new ItemEntity(this.world, this.x, this.y + this.height, this.z, new ItemStack(Blocks.RED_MUSHROOM)));
                }

                var2.takeDamageAndBreak(1, var1);
                this.playSound("mob.sheep.shear", 1.0F, 1.0F);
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

