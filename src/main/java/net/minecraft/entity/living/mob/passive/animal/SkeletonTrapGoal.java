package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;

public class SkeletonTrapGoal extends Goal {
    private final HorseBaseEntity horse;

    public SkeletonTrapGoal(HorseBaseEntity horseBaseEntity) {
        this.horse = horseBaseEntity;
    }

    @Override
    public boolean canStart() {
        return this.horse.world.isPlayerWithinRange(this.horse.x, this.horse.y, this.horse.z, 10.0);
    }

    @Override
    public void tick() {
        LocalDifficulty localDifficulty = this.horse.world.getLocalDifficulty(new BlockPos(this.horse));
        this.horse.setSkeletonTrap(false);
        this.horse.setType(HorseType.SKELETON);
        this.horse.setTame(true);
        this.horse.setBreedingAge(0);
        this.horse.world.addGlobalEntity(new LightningBoltEntity(this.horse.world, this.horse.x, this.horse.y, this.horse.z, true));
        SkeletonEntity skeletonEntity = this.createSkeleton(localDifficulty, this.horse);
        skeletonEntity.startRiding(this.horse);

        for (int i = 0; i < 3; i++) {
            HorseBaseEntity horseBaseEntity = this.createHorse(localDifficulty);
            SkeletonEntity skeletonEntity2 = this.createSkeleton(localDifficulty, horseBaseEntity);
            skeletonEntity2.startRiding(horseBaseEntity);
            horseBaseEntity.addVelocity(this.horse.getRandom().nextGaussian() * 0.5, 0.0, this.horse.getRandom().nextGaussian() * 0.5);
        }
    }

    private HorseBaseEntity createHorse(LocalDifficulty localDifficulty) {
        HorseBaseEntity horseBaseEntity = new HorseBaseEntity(this.horse.world);
        horseBaseEntity.initialize(localDifficulty, null);
        horseBaseEntity.setPosition(this.horse.x, this.horse.y, this.horse.z);
        horseBaseEntity.invulnerableTimer = 60;
        horseBaseEntity.setPersistent();
        horseBaseEntity.setType(HorseType.SKELETON);
        horseBaseEntity.setTame(true);
        horseBaseEntity.setBreedingAge(0);
        horseBaseEntity.world.addEntity(horseBaseEntity);
        return horseBaseEntity;
    }

    private SkeletonEntity createSkeleton(LocalDifficulty localDifficulty, HorseBaseEntity horseBaseEntity) {
        SkeletonEntity skeletonEntity = new SkeletonEntity(horseBaseEntity.world);
        skeletonEntity.initialize(localDifficulty, null);
        skeletonEntity.setPosition(horseBaseEntity.x, horseBaseEntity.y, horseBaseEntity.z);
        skeletonEntity.invulnerableTimer = 60;
        skeletonEntity.setPersistent();
        if (skeletonEntity.getEquipment(EquipmentSlot.HEAD) == null) {
            skeletonEntity.setEquipment(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        }

        EnchantmentHelper.addRandomEnchantment(
            skeletonEntity.getRandom(),
            skeletonEntity.getItemInMainHand(),
            (int)(5.0F + localDifficulty.getMultiplier() * skeletonEntity.getRandom().nextInt(18)),
            false
        );
        EnchantmentHelper.addRandomEnchantment(
            skeletonEntity.getRandom(),
            skeletonEntity.getEquipment(EquipmentSlot.HEAD),
            (int)(5.0F + localDifficulty.getMultiplier() * skeletonEntity.getRandom().nextInt(18)),
            false
        );
        skeletonEntity.world.addEntity(skeletonEntity);
        return skeletonEntity;
    }
}

