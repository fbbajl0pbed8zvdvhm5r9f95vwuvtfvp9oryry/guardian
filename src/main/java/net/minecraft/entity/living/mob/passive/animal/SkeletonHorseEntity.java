package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SkeletonHorseEntity extends HorseBaseEntity {
    private final SkeletonTrapGoal trapGoal = new SkeletonTrapGoal(this);
    private boolean isTrap;
    private int trapTicks;

    public SkeletonHorseEntity(World world) {
        super(EntityType.SKELETON_HORSE, world);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(15.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
        this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(this.getChildJumpStrengthBonus());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        super.getAmbientSound();
        return SoundEvents.ENTITY_SKELETON_HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        super.getDeathSound();
        return SoundEvents.ENTITY_SKELETON_HORSE_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        super.getHurtSound(damageSource);
        return SoundEvents.ENTITY_SKELETON_HORSE_HURT;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public double getMountHeight() {
        return super.getMountHeight() - 0.1875;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SKELETON_HORSE;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.isTrap() && this.trapTicks++ >= 18000) {
            this.remove();
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        HorseBaseEntity.registerSchema(dataFixerUpper, "skeleton_horse");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("SkeletonTrap", this.isTrap());
        nbtCompound.putInt("SkeletonTrapTime", this.trapTicks);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setIsTrap(nbtCompound.getBoolean("SkeletonTrap"));
        this.trapTicks = nbtCompound.getInt("SkeletonTrapTime");
    }

    public boolean isTrap() {
        return this.isTrap;
    }

    public void setIsTrap(boolean bl) {
        if (bl != this.isTrap) {
            this.isTrap = bl;
            if (bl) {
                this.goalSelector.addGoal(1, this.trapGoal);
            } else {
                this.goalSelector.removeGoal(this.trapGoal);
            }
        }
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
            if (itemStack.getItem() == Items.SADDLE && !this.isSaddled()) {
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
}

