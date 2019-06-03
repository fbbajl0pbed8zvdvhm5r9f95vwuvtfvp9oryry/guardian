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

public class C_9625670<U> {
    public static final C_9625670<Void> f_0029631 = m_4280668("dummy", Optional.empty());
    public static final C_9625670<C_9000156> f_7187062 = m_4280668("home", Optional.of(C_9000156::m_3787813));
    public static final C_9625670<C_9000156> f_0201124 = m_4280668("job_site", Optional.of(C_9000156::m_3787813));
    public static final C_9625670<C_9000156> f_0223361 = m_4280668("meeting_point", Optional.of(C_9000156::m_3787813));
    public static final C_9625670<List<C_9000156>> f_1679933 = m_4280668("secondary_job_site", Optional.empty());
    public static final C_9625670<List<LivingEntity>> f_4905796 = m_4280668("mobs", Optional.empty());
    public static final C_9625670<List<LivingEntity>> f_7030087 = m_4280668("visible_mobs", Optional.empty());
    public static final C_9625670<List<LivingEntity>> f_2495080 = m_4280668("visible_villager_babies", Optional.empty());
    public static final C_9625670<List<PlayerEntity>> f_0372329 = m_4280668("nearest_players", Optional.empty());
    public static final C_9625670<PlayerEntity> f_1632940 = m_4280668("nearest_visible_player", Optional.empty());
    public static final C_9625670<C_8555533> f_4659237 = m_4280668("walk_target", Optional.empty());
    public static final C_9625670<C_6780151> f_9913996 = m_4280668("look_target", Optional.empty());
    public static final C_9625670<LivingEntity> f_6235287 = m_4280668("interaction_target", Optional.empty());
    public static final C_9625670<VillagerEntity> f_8181158 = m_4280668("breed_target", Optional.empty());
    public static final C_9625670<Path> f_7398453 = m_4280668("path", Optional.empty());
    public static final C_9625670<List<C_9000156>> f_5100423 = m_4280668("interactable_doors", Optional.empty());
    public static final C_9625670<BlockPos> f_5681584 = m_4280668("nearest_bed", Optional.empty());
    public static final C_9625670<DamageSource> f_0077127 = m_4280668("hurt_by", Optional.empty());
    public static final C_9625670<LivingEntity> f_4674264 = m_4280668("hurt_by_entity", Optional.empty());
    public static final C_9625670<LivingEntity> f_8129931 = m_4280668("nearest_hostile", Optional.empty());
    public static final C_9625670<VillagerEntity.C_6449768> f_9317649 = m_4280668("golem_spawn_conditions", Optional.empty());
    public static final C_9625670<C_9000156> f_8702981 = m_4280668("hiding_place", Optional.empty());
    public static final C_9625670<Long> f_6517305 = m_4280668("heard_bell_time", Optional.empty());
    public static final C_9625670<Long> f_2674530 = m_4280668("cant_reach_walk_target_since", Optional.empty());
    public static final C_9625670<Long> f_2786363 = m_4280668("golem_last_seen_time", Optional.empty());
    private final Optional<Function<Dynamic<?>, U>> f_2445960;

    private C_9625670(Optional<Function<Dynamic<?>, U>> optional) {
        this.f_2445960 = optional;
    }

    @Override
    public String toString() {
        return Registry.f_5665685.getKey(this).toString();
    }

    public Optional<Function<Dynamic<?>, U>> m_5081229() {
        return this.f_2445960;
    }

    private static <U> C_9625670<U> m_4280668(String string, Optional<Function<Dynamic<?>, U>> optional) {
        return Registry.register(Registry.f_5665685, new Identifier(string), new C_9625670<>(optional));
    }
}

