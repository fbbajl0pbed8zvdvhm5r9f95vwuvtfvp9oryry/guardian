package net.minecraft.entity.living.mob;

import com.google.common.collect.Maps;
import java.util.HashMap;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;

public class SpawnPlacement {
    private static final HashMap ENVIRONMENTS = Maps.newHashMap();

    public static MobEntity__SpawnEnvironment getEnvironment(Class var0) {
        return (MobEntity__SpawnEnvironment)ENVIRONMENTS.get(var0);
    }

    static {
        ENVIRONMENTS.put(BatEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(ChickenEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(CowEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(HorseBaseEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(MooshroomEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(OcelotEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(PigEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(RabbitEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SheepEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SnowGolemEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SquidEntity.class, MobEntity__SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(IronGolemEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(WolfEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(VillagerEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EnderDragonEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(WitherEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(BlazeEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(CaveSpiderEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(CreeperEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EndermanEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EndermiteEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(GhastEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(GiantEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(GuardianEntity.class, MobEntity__SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(MagmaCubeEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(ZombiePigmanEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SilverfishEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SkeletonEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SlimeEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(SpiderEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(WitchEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(ZombieEntity.class, MobEntity__SpawnEnvironment.ON_GROUND);
    }
}

