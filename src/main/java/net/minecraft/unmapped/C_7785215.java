package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_7785215 extends C_2956943<PathFinderMobEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_4659237, C_6869777.f_9124570),
            Pair.of(C_9625670.f_9913996, C_6869777.f_5419773),
            Pair.of(C_9625670.f_7030087, C_6869777.f_0436064)
        );
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return serverWorld.getRandom().nextInt(10) == 0 && this.m_2006861(pathFinderMobEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        LivingEntity livingEntity = this.m_0329802(pathFinderMobEntity);
        if (livingEntity != null) {
            this.m_4686209(serverWorld, pathFinderMobEntity, livingEntity);
        } else {
            Optional<LivingEntity> optional = this.m_1670369(pathFinderMobEntity);
            if (optional.isPresent()) {
                m_6473940(pathFinderMobEntity, optional.get());
            } else {
                this.m_1724955(pathFinderMobEntity).ifPresent(livingEntityx -> m_6473940(pathFinderMobEntity, livingEntityx));
            }
        }
    }

    private void m_4686209(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, LivingEntity livingEntity) {
        for (int i = 0; i < 10; i++) {
            Vec3d vec3d = TargetFinder.getTargetOnLand(pathFinderMobEntity, 20, 8);
            if (vec3d != null && serverWorld.m_9130187(new BlockPos(vec3d))) {
                pathFinderMobEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(vec3d, 0.6F, 0));
                return;
            }
        }
    }

    private static void m_6473940(PathFinderMobEntity pathFinderMobEntity, LivingEntity livingEntity) {
        C_9009409<?> c_9009409 = pathFinderMobEntity.m_2916169();
        c_9009409.m_4814735(C_9625670.f_6235287, livingEntity);
        c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntity));
        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(new C_1567809(livingEntity), 0.6F, 1));
    }

    private Optional<LivingEntity> m_1724955(PathFinderMobEntity pathFinderMobEntity) {
        return this.m_2005182(pathFinderMobEntity).stream().filter(this::m_3504434).findAny();
    }

    private Optional<LivingEntity> m_1670369(PathFinderMobEntity pathFinderMobEntity) {
        Map<LivingEntity, Integer> map = this.m_4515371(pathFinderMobEntity);
        return map.entrySet()
            .stream()
            .sorted(Comparator.comparingInt(Entry::getValue))
            .filter(entry -> entry.getValue() > 0 && entry.getValue() <= 5)
            .map(Entry::getKey)
            .findFirst();
    }

    private Map<LivingEntity, Integer> m_4515371(PathFinderMobEntity pathFinderMobEntity) {
        Map<LivingEntity, Integer> map = Maps.newHashMap();
        this.m_2005182(pathFinderMobEntity).stream().filter(this::m_3504434).filter(this::m_4683002).forEach(livingEntity -> {
            Integer var10000 = map.compute(this.m_3288958(livingEntity), (livingEntityx, integer) -> integer == null ? 1 : integer + 1);
        });
        return map;
    }

    private List<LivingEntity> m_2005182(PathFinderMobEntity pathFinderMobEntity) {
        return pathFinderMobEntity.m_2916169().m_5688486(C_9625670.f_7030087).get();
    }

    private LivingEntity m_3288958(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_5688486(C_9625670.f_6235287).get();
    }

    @Nullable
    private LivingEntity m_0329802(LivingEntity livingEntity) {
        return livingEntity.m_2916169()
            .m_5688486(C_9625670.f_7030087)
            .get()
            .stream()
            .filter(this::m_3504434)
            .filter(livingEntity2 -> this.m_9362355(livingEntity, livingEntity2))
            .findAny()
            .orElse(null);
    }

    private boolean m_3504434(LivingEntity livingEntity) {
        return EntityType.VILLAGER.equals(livingEntity.getType()) && livingEntity.isBaby() && livingEntity.isAlive() && !livingEntity.isSleeping();
    }

    private boolean m_4683002(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_5688486(C_9625670.f_6235287).isPresent();
    }

    private boolean m_9362355(LivingEntity livingEntity, LivingEntity livingEntity2) {
        return livingEntity2.m_2916169().m_5688486(C_9625670.f_6235287).filter(livingEntity2x -> livingEntity2x == livingEntity).isPresent();
    }

    private boolean m_2006861(PathFinderMobEntity pathFinderMobEntity) {
        return this.m_2005182(pathFinderMobEntity).stream().anyMatch(this::m_3504434);
    }
}

