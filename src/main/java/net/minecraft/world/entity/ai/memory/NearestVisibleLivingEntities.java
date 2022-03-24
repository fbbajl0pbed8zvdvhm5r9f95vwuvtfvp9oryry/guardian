package net.minecraft.world.entity.ai.memory;

import com.google.common.collect.Iterables;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensor;

public class NearestVisibleLivingEntities {
    private static final NearestVisibleLivingEntities EMPTY = new NearestVisibleLivingEntities();
    private final List<LivingEntity> nearbyEntities;
    private final Predicate<LivingEntity> lineOfSightTest;

    private NearestVisibleLivingEntities() {
        this.nearbyEntities = List.of();
        this.lineOfSightTest = (livingEntity) -> {
            return false;
        };
    }

    public NearestVisibleLivingEntities(LivingEntity livingEntity, List<LivingEntity> list) {
        this.nearbyEntities = list;
        Object2BooleanOpenHashMap<LivingEntity> object2BooleanOpenHashMap = new Object2BooleanOpenHashMap(list.size());
        Predicate<LivingEntity> predicate = (livingEntity2) -> {
            return Sensor.isEntityTargetable(livingEntity, livingEntity2);
        };
        this.lineOfSightTest = (livingEntityx) -> {
            return object2BooleanOpenHashMap.computeIfAbsent(livingEntityx, (Predicate)predicate);
        };
    }

    public static NearestVisibleLivingEntities empty() {
        return EMPTY;
    }

    public Optional<LivingEntity> findClosest(Predicate<LivingEntity> predicate) {
        Iterator var2 = this.nearbyEntities.iterator();

        LivingEntity livingEntity;
        do {
            if (!var2.hasNext()) {
                return Optional.empty();
            }

            livingEntity = (LivingEntity)var2.next();
        } while(!predicate.test(livingEntity) || !this.lineOfSightTest.test(livingEntity));

        return Optional.of(livingEntity);
    }

    @SafeVarargs
    public final Optional<LivingEntity> findClosest(Predicate<LivingEntity>... predicates) {
        return (Optional)Stream.of(predicates).map(this::findClosest).filter(Optional::isPresent).findAny().orElse(Optional.empty());
    }

    public Iterable<LivingEntity> findAll(Predicate<LivingEntity> predicate) {
        return Iterables.filter(this.nearbyEntities, (com.google.common.base.Predicate)((livingEntity) -> {
            return predicate.test(livingEntity) && this.lineOfSightTest.test(livingEntity);
        }));
    }

    public Stream<LivingEntity> find(Predicate<LivingEntity> predicate) {
        return this.nearbyEntities.stream().filter((livingEntity) -> {
            return predicate.test(livingEntity) && this.lineOfSightTest.test(livingEntity);
        });
    }

    public boolean contains(LivingEntity livingEntity) {
        return this.nearbyEntities.contains(livingEntity) && this.lineOfSightTest.test(livingEntity);
    }

    public boolean contains(Predicate<LivingEntity> predicate) {
        Iterator var2 = this.nearbyEntities.iterator();

        LivingEntity livingEntity;
        do {
            if (!var2.hasNext()) {
                return false;
            }

            livingEntity = (LivingEntity)var2.next();
        } while(!predicate.test(livingEntity) || !this.lineOfSightTest.test(livingEntity));

        return true;
    }
}

