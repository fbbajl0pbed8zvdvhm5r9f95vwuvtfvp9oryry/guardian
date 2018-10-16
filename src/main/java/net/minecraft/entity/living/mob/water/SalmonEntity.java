package net.minecraft.entity.living.mob.water;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SalmonEntity extends SchoolingFishEntity {
    public SalmonEntity(World world) {
        super(EntityType.SALMON, world);
        this.setSize(0.7F, 0.4F);
    }

    @Override
    public int getShoalMaxSize() {
        return 5;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SALMON;
    }

    @Override
    protected ItemStack getBucketItem() {
        return new ItemStack(Items.SALMON_BUCKET);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SALMON_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SALMON_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SALMON_HURT;
    }

    @Override
    protected SoundEvent getFlopSOund() {
        return SoundEvents.ENTITY_SALMON_FLOP;
    }
}

