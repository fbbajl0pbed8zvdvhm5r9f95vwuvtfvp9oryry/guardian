package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;

public class SkeletonTrapGoal extends Goal {
    private final SkeletonHorseEntity horse;

    public SkeletonTrapGoal(SkeletonHorseEntity skeletonHorseEntity) {
        this.horse = skeletonHorseEntity;
    }

    @Override
    public boolean canStart() {
        return this.horse.world.m_33281895(this.horse.x, this.horse.y, this.horse.z, 10.0);
    }

    @Override
    public void tick() {
        LocalDifficulty localDifficulty = this.horse.world.getLocalDifficulty(new BlockPos(this.horse));
        this.horse.setIsTrap(false);
        this.horse.setTame(true);
        this.horse.setBreedingAge(0);
        ((ServerWorld)this.horse.world).m_06673757(new LightningBoltEntity(this.horse.world, this.horse.x, this.horse.y, this.horse.z, true));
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
        SkeletonHorseEntity skeletonHorseEntity = EntityType.SKELETON_HORSE.create(this.horse.world);
        skeletonHorseEntity.initialize(this.horse.world, localDifficulty, C_31453009.TRIGGERED, null, null);
        skeletonHorseEntity.setPosition(this.horse.x, this.horse.y, this.horse.z);
        skeletonHorseEntity.invulnerableTimer = 60;
        skeletonHorseEntity.setPersistent();
        skeletonHorseEntity.setTame(true);
        skeletonHorseEntity.setBreedingAge(0);
        skeletonHorseEntity.world.addEntity(skeletonHorseEntity);
        return skeletonHorseEntity;
    }

    private SkeletonEntity createSkeleton(LocalDifficulty localDifficulty, HorseBaseEntity horseBaseEntity) {
        SkeletonEntity skeletonEntity = EntityType.SKELETON.create(horseBaseEntity.world);
        skeletonEntity.initialize(horseBaseEntity.world, localDifficulty, C_31453009.TRIGGERED, null, null);
        skeletonEntity.setPosition(horseBaseEntity.x, horseBaseEntity.y, horseBaseEntity.z);
        skeletonEntity.invulnerableTimer = 60;
        skeletonEntity.setPersistent();
        if (skeletonEntity.getEquipment(EquipmentSlot.HEAD).isEmpty()) {
            skeletonEntity.setEquipment(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        }

        skeletonEntity.setEquipment(
            EquipmentSlot.MAIN_HAND,
            EnchantmentHelper.addRandomEnchantment(
                skeletonEntity.getRandom(),
                skeletonEntity.getItemInMainHand(),
                (int)(5.0F + localDifficulty.getMultiplier() * skeletonEntity.getRandom().nextInt(18)),
                false
            )
        );
        skeletonEntity.setEquipment(
            EquipmentSlot.HEAD,
            EnchantmentHelper.addRandomEnchantment(
                skeletonEntity.getRandom(),
                skeletonEntity.getEquipment(EquipmentSlot.HEAD),
                (int)(5.0F + localDifficulty.getMultiplier() * skeletonEntity.getRandom().nextInt(18)),
                false
            )
        );
        skeletonEntity.world.addEntity(skeletonEntity);
        return skeletonEntity;
    }
}

