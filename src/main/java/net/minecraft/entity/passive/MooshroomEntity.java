package net.minecraft.entity.passive;

import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class MooshroomEntity extends CowEntity {
    public MooshroomEntity(World var1) {
        super(var1);
        this.setBounds(0.9F, 1.3F);
        this.field_11973 = Blocks.MYCELIUM;
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.BOWL && this.age() >= 0) {
            if (var2.count == 1) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, new ItemStack(Items.MUSHROOM_STEW));
                return true;
            }

            if (var1.inventory.insertStack(new ItemStack(Items.MUSHROOM_STEW)) && !var1.abilities.creativeMode) {
                var1.inventory.takeInvStack(var1.inventory.selectedSlot, 1);
                return true;
            }
        }

        if (var2 != null && var2.getItem() == Items.SHEARS && this.age() >= 0) {
            this.remove();
            this.world.addParticle(ParticleType.LARGE_EXPLOSION, this.x, this.y + this.height / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isClient) {
                CowEntity var3 = new CowEntity(this.world);
                var3.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                var3.setHealth(this.getHealth());
                var3.bodyYaw = this.bodyYaw;
                if (this.hasCustomName()) {
                    var3.setCustomName(this.getCustomName());
                }

                this.world.spawnEntity(var3);

                for (int var4 = 0; var4 < 5; var4++) {
                    this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y + this.height, this.z, new ItemStack(Blocks.RED_MUSHROOM)));
                }

                var2.damage(1, var1);
                this.playSound("mob.sheep.shear", 1.0F, 1.0F);
            }

            return true;
        } else {
            return super.method_2537(var1);
        }
    }

    public MooshroomEntity breed(PassiveEntity var1) {
        return new MooshroomEntity(this.world);
    }
}

