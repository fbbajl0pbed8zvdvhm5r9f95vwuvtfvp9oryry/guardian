package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;

public class ActiveTargetGoal<T extends LivingEntity> extends TrackTargetGoal {
    protected final Class<T> targetType;
    private final int chanceToStartGoal;
    protected final ActiveTargetGoal.EntityDistanceComparator comparator;
    protected Predicate<? super T> targetFilter;
    protected LivingEntity target;

    public ActiveTargetGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, boolean bl) {
        this(pathFinderMobEntity, class_, bl, false);
    }

    public ActiveTargetGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, boolean bl, boolean bl2) {
        this(pathFinderMobEntity, class_, 10, bl, bl2, null);
    }

    public ActiveTargetGoal(
        final PathFinderMobEntity pathFinderMobEntity, Class<T> class_, int i, boolean bl, boolean bl2, final Predicate<? super T> predicate
    ) {
        super(pathFinderMobEntity, bl, bl2);
        this.targetType = class_;
        this.chanceToStartGoal = i;
        this.comparator = new ActiveTargetGoal.EntityDistanceComparator(pathFinderMobEntity);
        this.setControls(1);
        this.targetFilter = new Predicate<T>() {
            public boolean apply(T livingEntity) {
                if (predicate != null && !predicate.apply(livingEntity)) {
                    return false;
                }

                if (livingEntity instanceof PlayerEntity) {
                    double d = ActiveTargetGoal.this.getFollowRange();
                    if (livingEntity.isSneaking()) {
                        d *= 0.8F;
                    }

                    if (livingEntity.isInvisible()) {
                        float f = ((PlayerEntity)livingEntity).getArmorEquippedRatio();
                        if (f < 0.1F) {
                            f = 0.1F;
                        }

                        d *= 0.7F * f;
                    }

                    ItemStack itemStack = livingEntity.getEquipment(EquipmentSlot.HEAD);
                    if (itemStack != null && itemStack.getItem() == Items.SKULL) {
                        int ix = itemStack.getDamage();
                        boolean blx = pathFinderMobEntity instanceof SkeletonEntity && ((SkeletonEntity)pathFinderMobEntity).getType() == 0 && ix == 0;
                        boolean bl2x = pathFinderMobEntity instanceof ZombieEntity && ix == 2;
                        boolean bl3 = pathFinderMobEntity instanceof CreeperEntity && ix == 4;
                        if (blx || bl2x || bl3) {
                            d *= 0.375;
                        }
                    }

                    if (livingEntity.distanceTo(ActiveTargetGoal.this.mob) > d) {
                        return false;
                    }
                }

                return ActiveTargetGoal.this.canTarget(livingEntity, false);
            }
        };
    }

    @Override
    public boolean canStart() {
        if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
            return false;
        }

        double d = this.getFollowRange();
        List<T> list = this.mob.world.getEntitiesOfType(this.targetType, this.getSearchBox(d), Predicates.and(this.targetFilter, EntityFilter.NOT_SPECTATOR));
        Collections.sort(list, this.comparator);
        if (list.isEmpty()) {
            return false;
        }

        this.target = list.get(0);
        return true;
    }

    protected Box getSearchBox(double d) {
        return this.mob.getShape().grown(d, 4.0, d);
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        super.start();
    }

    public static class EntityDistanceComparator implements Comparator<Entity> {
        private final Entity entity;

        public EntityDistanceComparator(Entity entity) {
            this.entity = entity;
        }

        public int compare(Entity entity, Entity entity2) {
            double d = this.entity.squaredDistanceTo(entity);
            double e = this.entity.squaredDistanceTo(entity2);
            if (d < e) {
                return -1;
            } else {
                return d > e ? 1 : 0;
            }
        }
    }
}

