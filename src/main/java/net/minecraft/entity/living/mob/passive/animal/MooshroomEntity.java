package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class MooshroomEntity extends CowEntity {
    public MooshroomEntity(World world) {
        super(EntityType.MOOSHROOM, world);
        this.setSize(0.9F, 1.4F);
        this.spawnableBlock = Blocks.MYCELIUM;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "mooshroom");
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.BOWL && this.getBreedingAge() >= 0 && !playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
            if (itemStack.isEmpty()) {
                playerEntity.setItemInHand(interactionHand, new ItemStack(Items.MUSHROOM_STEW));
            } else if (!playerEntity.inventory.addItem(new ItemStack(Items.MUSHROOM_STEW))) {
                playerEntity.dropItem(new ItemStack(Items.MUSHROOM_STEW), false);
            }

            return true;
        } else if (itemStack.getItem() == Items.SHEARS && this.getBreedingAge() >= 0) {
            this.remove();
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y + this.height / 2.0F, this.z, 0.0, 0.0, 0.0);
            if (!this.world.isClient) {
                CowEntity cowEntity = new CowEntity(this.world);
                cowEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
                cowEntity.setHealth(this.getHealth());
                cowEntity.bodyYaw = this.bodyYaw;
                if (this.hasCustomName()) {
                    cowEntity.setCustomName(this.getCustomName());
                }

                this.world.addEntity(cowEntity);

                for (int i = 0; i < 5; i++) {
                    this.world.addEntity(new ItemEntity(this.world, this.x, this.y + this.height, this.z, new ItemStack(Blocks.RED_MUSHROOM)));
                }

                itemStack.takeDamageAndBreak(1, playerEntity);
                this.playSound(SoundEvents.ENTITY_MOOSHROOM_SHEAR, 1.0F, 1.0F);
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    public MooshroomEntity makeChild(PassiveEntity passiveEntity) {
        return new MooshroomEntity(this.world);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.MUSHROOM_COW;
    }
}

