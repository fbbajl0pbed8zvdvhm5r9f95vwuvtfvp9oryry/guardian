package net.minecraft.entity;

import com.google.common.collect.Maps;
import java.util.HashMap;
import net.minecraft.class_2612;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;

public class EntityLocations {
    private static final HashMap LOCATION_MAP = Maps.newHashMap();

    public static class_2612 method_10988(Class var0) {
        return (class_2612)LOCATION_MAP.get(var0);
    }

    static {
        LOCATION_MAP.put(BatEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(ChickenEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(CowEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(HorseBaseEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(MooshroomEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(OcelotEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(PigEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(RabbitEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SheepEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SnowGolemEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SquidEntity.class, class_2612.IN_WATER);
        LOCATION_MAP.put(IronGolemEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(WolfEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(VillagerEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(EnderDragonEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(WitherEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(BlazeEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(CaveSpiderEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(CreeperEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(EndermanEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(EndermiteEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(GhastEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(GiantEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(GuardianEntity.class, class_2612.IN_WATER);
        LOCATION_MAP.put(MagmaCubeEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(ZombiePigmanEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SilverfishEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SkeletonEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SlimeEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(SpiderEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(WitchEntity.class, class_2612.ON_GROUND);
        LOCATION_MAP.put(ZombieEntity.class, class_2612.ON_GROUND);
    }
}

