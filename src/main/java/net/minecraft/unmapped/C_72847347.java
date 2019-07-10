package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
    public static final C_72847347<Void> DUMMY = m_20077059("dummy");
    public static final C_72847347<C_64984079> HOME = m_76973545("home", Optional.of(C_64984079::m_29181864));
    public static final C_72847347<C_64984079> JOB_SITE = m_76973545("job_site", Optional.of(C_64984079::m_29181864));
    public static final C_72847347<C_64984079> MEETING_POINT = m_76973545("meeting_point", Optional.of(C_64984079::m_29181864));
    public static final C_72847347<List<C_64984079>> SECONDARY_JOB_SITE = m_20077059("secondary_job_site");
    public static final C_72847347<List<LivingEntity>> MOBS = m_20077059("mobs");
    public static final C_72847347<List<LivingEntity>> VISIBLE_MOBS = m_20077059("visible_mobs");
    public static final C_72847347<List<LivingEntity>> VISIBLE_VILLAGER_BABIES = m_20077059("visible_villager_babies");
    public static final C_72847347<List<PlayerEntity>> NEAREST_PLAYERS = m_20077059("nearest_players");
    public static final C_72847347<PlayerEntity> NEAREST_VISIBLE_PLAYER = m_20077059("nearest_visible_player");
    public static final C_72847347<C_13556111> WALK_TARGET = m_20077059("walk_target");
    public static final C_72847347<C_85554347> LOOK_TARGET = m_20077059("look_target");
    public static final C_72847347<LivingEntity> INTERACTION_TARGET = m_20077059("interaction_target");
    public static final C_72847347<VillagerEntity> BREED_TARGET = m_20077059("breed_target");
    public static final C_72847347<Path> PATH = m_20077059("path");
    public static final C_72847347<List<C_64984079>> INTERACTABLE_DOORS = m_20077059("interactable_doors");
    public static final C_72847347<Set<C_64984079>> OPENED_DOORS = m_20077059("opened_doors");
    public static final C_72847347<BlockPos> NEAREST_BED = m_20077059("nearest_bed");
    public static final C_72847347<DamageSource> HURT_BY = m_20077059("hurt_by");
    public static final C_72847347<LivingEntity> HURT_BY_ENTITY = m_20077059("hurt_by_entity");
    public static final C_72847347<LivingEntity> NEAREST_HOSTILE = m_20077059("nearest_hostile");
    public static final C_72847347<C_64984079> HIDING_PLACE = m_20077059("hiding_place");
    public static final C_72847347<Long> HEARD_BELL_TIME = m_20077059("heard_bell_time");
    public static final C_72847347<Long> CANT_REACH_WALK_TARGET_SINCE = m_20077059("cant_reach_walk_target_since");
    public static final C_72847347<Long> GOLEM_LAST_SEEN_TIME = m_20077059("golem_last_seen_time");
    public static final C_72847347<C_56668520> LAST_SLEPT = m_76973545("last_slept", Optional.of(C_56668520::m_09774749));
    public static final C_72847347<C_56668520> LAST_WORKED_AT_POI = m_76973545("last_worked_at_poi", Optional.of(C_56668520::m_09774749));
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

    private static <U extends C_32694969> C_72847347<U> m_76973545(String string, Optional<Function<Dynamic<?>, U>> optional) {
        return Registry.register(Registry.MEMORY_MODULE_TYPE, new Identifier(string), new C_72847347<>(optional));
    }

    private static <U> C_72847347<U> m_20077059(String string) {
        return Registry.register(Registry.MEMORY_MODULE_TYPE, new Identifier(string), new C_72847347<>(Optional.empty()));
    }
}

