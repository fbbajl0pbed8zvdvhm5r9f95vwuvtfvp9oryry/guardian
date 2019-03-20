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

public class C_80540570 extends C_87953623<PathFinderMobEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(
            Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT),
            Pair.of(C_72847347.LOOK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT)
        );
    }

    protected boolean m_98643792(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return serverWorld.getRandom().nextInt(10) == 0 && this.m_81100320(pathFinderMobEntity);
    }

    protected void m_88938818(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        LivingEntity livingEntity = this.m_74512357(pathFinderMobEntity);
        if (livingEntity != null) {
            this.m_15817517(serverWorld, pathFinderMobEntity, livingEntity);
        } else {
            Optional<LivingEntity> optional = this.m_09574233(pathFinderMobEntity);
            if (optional.isPresent()) {
                m_32754100(pathFinderMobEntity, optional.get());
            } else {
                this.m_90863984(pathFinderMobEntity).ifPresent(livingEntityx -> m_32754100(pathFinderMobEntity, livingEntityx));
            }
        }
    }

    private void m_15817517(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, LivingEntity livingEntity) {
        for (int i = 0; i < 10; i++) {
            Vec3d vec3d = TargetFinder.getTargetOnLand(pathFinderMobEntity, 20, 8);
            if (vec3d != null && serverWorld.m_26091050(new BlockPos(vec3d))) {
                pathFinderMobEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(vec3d, 0.6F, 0));
                return;
            }
        }
    }

    private static void m_32754100(PathFinderMobEntity pathFinderMobEntity, LivingEntity livingEntity) {
        C_51222497<?> c_51222497 = pathFinderMobEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.INTERACTION_TARGET, livingEntity);
        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntity));
        c_51222497.m_67864849(C_72847347.WALK_TARGET, new C_13556111(new C_12775526(livingEntity), 0.6F, 1));
    }

    private Optional<LivingEntity> m_90863984(PathFinderMobEntity pathFinderMobEntity) {
        return this.m_00236946(pathFinderMobEntity).stream().filter(this::m_83110843).findAny();
    }

    private Optional<LivingEntity> m_09574233(PathFinderMobEntity pathFinderMobEntity) {
        Map<LivingEntity, Integer> map = this.m_29903114(pathFinderMobEntity);
        return map.entrySet()
            .stream()
            .sorted(Comparator.comparingInt(Entry::getValue))
            .filter(entry -> entry.getValue() > 0 && entry.getValue() <= 5)
            .map(Entry::getKey)
            .findFirst();
    }

    private Map<LivingEntity, Integer> m_29903114(PathFinderMobEntity pathFinderMobEntity) {
        Map<LivingEntity, Integer> map = Maps.newHashMap();
        this.m_00236946(pathFinderMobEntity).stream().filter(this::m_83110843).filter(this::m_07130926).forEach(livingEntity -> {
            Integer var10000 = map.compute(this.m_62517503(livingEntity), (livingEntityx, integer) -> integer == null ? 1 : integer + 1);
        });
        return map;
    }

    private List<LivingEntity> m_00236946(PathFinderMobEntity pathFinderMobEntity) {
        return pathFinderMobEntity.m_14073201().m_55745361(C_72847347.VISIBLE_MOBS).get();
    }

    private LivingEntity m_62517503(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_55745361(C_72847347.INTERACTION_TARGET).get();
    }

    @Nullable
    private LivingEntity m_74512357(LivingEntity livingEntity) {
        return livingEntity.m_14073201()
            .m_55745361(C_72847347.VISIBLE_MOBS)
            .get()
            .stream()
            .filter(this::m_83110843)
            .filter(livingEntity2 -> this.m_61970537(livingEntity, livingEntity2))
            .findAny()
            .orElse(null);
    }

    private boolean m_83110843(LivingEntity livingEntity) {
        return EntityType.VILLAGER.equals(livingEntity.getType()) && livingEntity.isBaby() && livingEntity.isAlive() && !livingEntity.isSleeping();
    }

    private boolean m_07130926(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_55745361(C_72847347.INTERACTION_TARGET).isPresent();
    }

    private boolean m_61970537(LivingEntity livingEntity, LivingEntity livingEntity2) {
        return livingEntity2.m_14073201().m_55745361(C_72847347.INTERACTION_TARGET).filter(livingEntity2x -> livingEntity2x == livingEntity).isPresent();
    }

    private boolean m_81100320(PathFinderMobEntity pathFinderMobEntity) {
        return this.m_00236946(pathFinderMobEntity).stream().anyMatch(this::m_83110843);
    }
}

