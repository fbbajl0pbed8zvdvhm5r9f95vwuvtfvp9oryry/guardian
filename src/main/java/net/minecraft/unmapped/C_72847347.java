package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

public class C_72847347<U> {
    public static final C_72847347<Void> DUMMY = m_76973545("dummy", Optional.empty());
    public static final C_72847347<C_64984079> HOME = m_76973545("home", Optional.of(C_64984079::m_29181864));
    public static final C_72847347<C_64984079> JOB_SITE = m_76973545("job_site", Optional.of(C_64984079::m_29181864));
    public static final C_72847347<C_64984079> MEETING_POINT = m_76973545("meeting_point", Optional.of(C_64984079::m_29181864));
    public static final C_72847347<List<C_64984079>> SECONDARY_JOB_SITE = m_76973545("secondary_job_site", Optional.empty());
    public static final C_72847347<List<LivingEntity>> MOBS = m_76973545("mobs", Optional.empty());
    public static final C_72847347<List<LivingEntity>> VISIBLE_MOBS = m_76973545("visible_mobs", Optional.empty());
    public static final C_72847347<List<LivingEntity>> VISIBLE_VILLAGER_BABIES = m_76973545("visible_villager_babies", Optional.empty());
    public static final C_72847347<List<PlayerEntity>> NEAREST_PLAYERS = m_76973545("nearest_players", Optional.empty());
    public static final C_72847347<PlayerEntity> NEAREST_VISIBLE_PLAYER = m_76973545("nearest_visible_player", Optional.empty());
    public static final C_72847347<C_13556111> WALK_TARGET = m_76973545("walk_target", Optional.empty());
    public static final C_72847347<C_85554347> LOOK_TARGET = m_76973545("look_target", Optional.empty());
    public static final C_72847347<LivingEntity> INTERACTION_TARGET = m_76973545("interaction_target", Optional.empty());
    public static final C_72847347<VillagerEntity> BREED_TARGET = m_76973545("breed_target", Optional.empty());
    public static final C_72847347<Path> PATH = m_76973545("path", Optional.empty());
    public static final C_72847347<List<C_64984079>> INTERACTABLE_DOORS = m_76973545("interactable_doors", Optional.empty());
    public static final C_72847347<BlockPos> NEAREST_BED = m_76973545("nearest_bed", Optional.empty());
    public static final C_72847347<DamageSource> HURT_BY = m_76973545("hurt_by", Optional.empty());
    public static final C_72847347<LivingEntity> HURT_BY_ENTITY = m_76973545("hurt_by_entity", Optional.empty());
    public static final C_72847347<LivingEntity> NEAREST_HOSTILE = m_76973545("nearest_hostile", Optional.empty());
    public static final C_72847347<VillagerEntity.C_38894168> GOLEM_SPAWN_CONDITIONS = m_76973545("golem_spawn_conditions", Optional.empty());
    public static final C_72847347<C_64984079> HIDING_PLACE = m_76973545("hiding_place", Optional.empty());
    public static final C_72847347<Long> HEARD_BELL_TIME = m_76973545("heard_bell_time", Optional.empty());
    public static final C_72847347<Long> CANT_REACH_WALK_TARGET_SINCE = m_76973545("cant_reach_walk_target_since", Optional.empty());
    public static final C_72847347<Long> GOLEM_LAST_SEEN_TIME = m_76973545("golem_last_seen_time", Optional.empty());
    private final Optional<Function<Dynamic<?>, U>> f_20172702;

    private C_72847347(Optional<Function<Dynamic<?>, U>> optional) {
        this.f_20172702 = optional;
    }

    @Override
    public String toString() {
        return Registry.MEMORY_MODULE_TYPE.getKey(this).toString();
    }

    public Optional<Function<Dynamic<?>, U>> m_43025915() {
        return this.f_20172702;
    }

    private static <U> C_72847347<U> m_76973545(String string, Optional<Function<Dynamic<?>, U>> optional) {
        return Registry.register(Registry.MEMORY_MODULE_TYPE, new Identifier(string), new C_72847347<>(optional));
    }
}

