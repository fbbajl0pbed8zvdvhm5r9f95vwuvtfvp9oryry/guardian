package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PlayerControlGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class PigEntity extends AnimalEntity {
    private static final DataAttribute<Boolean> SADDLED = SyncedData.registerSerializer(PigEntity.class, DataSerializers.BOOLEAN);
    private static final Set<Item> BREEDING_INGREDIENT = Sets.newHashSet(Items.CARROT, Items.POTATO, Items.BEETROOT);
    private PlayerControlGoal playerControlGoal;

    public PigEntity(World world) {
        super(world);
        this.setSize(0.9F, 0.9F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(2, this.playerControlGoal = new PlayerControlGoal(this, 0.3F));
        this.goalSelector.addGoal(3, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, Items.CARROT_ON_A_STICK, false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, false, BREEDING_INGREDIENT));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public boolean canBeControlledByRider() {
        PlayerEntity playerEntity = (PlayerEntity)this.getControllingPassenger();
        if (playerEntity == null) {
            return false;
        }

        ItemStack itemStack = playerEntity.getItemInMainHand();
        if (itemStack != null && itemStack.getItem() == Items.CARROT_ON_A_STICK) {
            return true;
        }

        itemStack = playerEntity.getItemInOffHand();
        return itemStack != null && itemStack.getItem() == Items.CARROT_ON_A_STICK;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SADDLED, false);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Saddle", this.isSaddled());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setSaddled(nbtCompound.getBoolean("Saddle"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PIG_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_PIG_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand, ItemStack itemStack) {
        if (!super.interactMob(playerEntity, interactionHand, itemStack)) {
            if (this.isSaddled() && !this.world.isClient && !this.hasPassengers()) {
                playerEntity.startRiding(this);
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    protected Item getDropItem() {
        return this.isOnFire() ? Items.COOKED_PORKCHOP : Items.PORKCHOP;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        int j = this.random.nextInt(3) + 1 + this.random.nextInt(1 + i);

        for (int k = 0; k < j; k++) {
            if (this.isOnFire()) {
                this.dropItem(Items.COOKED_PORKCHOP, 1);
            } else {
                this.dropItem(Items.PORKCHOP, 1);
            }
        }

        if (this.isSaddled()) {
            this.dropItem(Items.SADDLE, 1);
        }
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.PIG;
    }

    public boolean isSaddled() {
        return this.syncedData.get(SADDLED);
    }

    public void setSaddled(boolean bl) {
        if (bl) {
            this.syncedData.set(SADDLED, true);
        } else {
            this.syncedData.set(SADDLED, false);
        }
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        if (!this.world.isClient && !this.removed) {
            ZombiePigmanEntity zombiePigmanEntity = new ZombiePigmanEntity(this.world);
            zombiePigmanEntity.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.GOLDEN_SWORD));
            zombiePigmanEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            zombiePigmanEntity.setNoAi(this.isNoAi());
            if (this.hasCustomName()) {
                zombiePigmanEntity.setCustomName(this.getCustomName());
                zombiePigmanEntity.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(zombiePigmanEntity);
            this.remove();
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        super.takeFallDamage(f, g);
        if (f > 5.0F) {
            for (PlayerEntity playerEntity : this.getAllUniquePassengersOfType(PlayerEntity.class)) {
                playerEntity.incrementStat(Achievements.RIDE_PIG_OFF_CLIFF);
            }
        }
    }

    public PigEntity makeChild(PassiveEntity passiveEntity) {
        return new PigEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack != null && BREEDING_INGREDIENT.contains(itemStack.getItem());
    }

    public PlayerControlGoal getPlayerControlGoal() {
        return this.playerControlGoal;
    }
}

