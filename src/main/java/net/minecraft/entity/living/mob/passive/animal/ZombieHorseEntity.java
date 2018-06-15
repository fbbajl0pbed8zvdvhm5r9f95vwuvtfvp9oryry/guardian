package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class ZombieHorseEntity extends HorseBaseEntity {
    public ZombieHorseEntity(World world) {
        super(EntityType.ZOMBIE_HORSE, world);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(15.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
        this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(this.getChildJumpStrengthBonus());
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        super.getAmbientSound();
        return SoundEvents.ENTITY_ZOMBIE_HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        super.getDeathSound();
        return SoundEvents.ENTITY_ZOMBIE_HORSE_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        super.getHurtSound(damageSource);
        return SoundEvents.ENTITY_ZOMBIE_HORSE_HURT;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ZOMBIE_HORSE;
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        return new ZombieHorseEntity(this.world);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() instanceof SpawnEggItem) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (!this.isTame()) {
            return false;
        }

        if (this.isBaby()) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (playerEntity.isSneaking()) {
            this.openInventory(playerEntity);
            return true;
        }

        if (this.hasPassengers()) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (!itemStack.isEmpty()) {
            if (!this.isSaddled() && itemStack.getItem() == Items.SADDLE) {
                this.openInventory(playerEntity);
                return true;
            }

            if (itemStack.interact(playerEntity, this, interactionHand)) {
                return true;
            }
        }

        this.putPlayerOnBack(playerEntity);
        return true;
    }

    @Override
    protected void initCustomGoals() {
    }
}

