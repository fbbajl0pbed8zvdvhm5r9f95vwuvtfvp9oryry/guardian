package net.minecraft.entity.mob;

import com.mojang.serialization.Dynamic;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.AbstractNautilusEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profilers;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;

public class ZombieNautilusEntity extends AbstractNautilusEntity {
    public ZombieNautilusEntity(EntityType<? extends ZombieNautilusEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createZombieNautilusAttributes() {
        return AbstractNautilusEntity.createNautilusAttributes().add(EntityAttributes.MOVEMENT_SPEED, 1.1F);
    }

    public @Nullable ZombieNautilusEntity createChild(ServerWorld serverWorld, PassiveEntity passiveEntity) {
        return null;
    }

    @Override
    protected EquipmentSlot getDaylightProtectionSlot() {
        return EquipmentSlot.BODY;
    }

    @Override
    protected Brain.Profile<ZombieNautilusEntity> createBrainProfile() {
        return ZombieNautilusBrain.createProfile();
    }

    @Override
    protected Brain<?> deserializeBrain(Dynamic<?> dynamic) {
        return ZombieNautilusBrain.create(this.createBrainProfile().deserialize(dynamic));
    }

    @Override
    public Brain<ZombieNautilusEntity> getBrain() {
        return (Brain<ZombieNautilusEntity>)super.getBrain();
    }

    @Override
    protected void mobTick(ServerWorld world) {
        Profiler profiler = Profilers.get();
        profiler.push("zombieNautilusBrain");
        this.getBrain().tick(world, this);
        profiler.pop();
        profiler.push("zombieNautilusActivityUpdate");
        ZombieNautilusBrain.updateActivities(this);
        profiler.pop();
        super.mobTick(world);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ZOMBIE_NAUTILUS_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_ZOMBIE_NAUTILUS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ZOMBIE_NAUTILUS_DEATH;
    }

    @Override
    protected SoundEvent getDashSound() {
        return SoundEvents.ENTITY_ZOMBIE_NAUTILUS_DASH;
    }

    @Override
    protected SoundEvent getDashReadySound() {
        return SoundEvents.ENTITY_ZOMBIE_NAUTILUS_DASH_READY;
    }

    @Override
    protected void playEatSound() {
        this.playSound(SoundEvents.ENTITY_ZOMBIE_NAUTILUS_EAT);
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_ZOMBIE_NAUTILUS_SWIM;
    }
}

