package net.minecraft.entity.ai.goal;

import com.google.common.base.Function;
import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SkeletonType;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.Box;

public class ActiveTargetGoal<T extends LivingEntity> extends TrackTargetGoal {
    protected final Class<T> targetType;
    private final int chanceToStartGoal;
    protected final ActiveTargetGoal.EntityDistanceComparator comparator;
    protected final Predicate<? super T> targetFilter;
    protected T target;

    public ActiveTargetGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, boolean bl) {
        this(pathFinderMobEntity, class_, bl, false);
    }

    public ActiveTargetGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, boolean bl, boolean bl2) {
        this(pathFinderMobEntity, class_, 10, bl, bl2, null);
    }

    public ActiveTargetGoal(
        PathFinderMobEntity pathFinderMobEntity, Class<T> class_, int i, boolean bl, boolean bl2, @Nullable final Predicate<? super T> predicate
    ) {
        super(pathFinderMobEntity, bl, bl2);
        this.targetType = class_;
        this.chanceToStartGoal = i;
        this.comparator = new ActiveTargetGoal.EntityDistanceComparator(pathFinderMobEntity);
        this.setControls(1);
        this.targetFilter = new Predicate<T>() {
            public boolean apply(@Nullable T livingEntity) {
                if (livingEntity == null) {
                    return false;
                } else if (predicate != null && !predicate.apply(livingEntity)) {
                    return false;
                } else {
                    return !EntityFilter.NOT_SPECTATOR.apply(livingEntity) ? false : ActiveTargetGoal.this.canTarget(livingEntity, false);
                }
            }
        };
    }

    @Override
    public boolean canStart() {
        if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
            return false;
        }

        if (this.targetType != PlayerEntity.class && this.targetType != ServerPlayerEntity.class) {
            List<T> list = this.mob.world.getEntitiesOfType(this.targetType, this.getSearchBox(this.getFollowRange()), this.targetFilter);
            if (list.isEmpty()) {
                return false;
            }

            Collections.sort(list, this.comparator);
            this.target = list.get(0);
            return true;
        } else {
            this.target = (T)this.mob
                .world
                .getNearestPlayer(
                    this.mob.x,
                    this.mob.y + this.mob.getEyeHeight(),
                    this.mob.z,
                    this.getFollowRange(),
                    this.getFollowRange(),
                    new Function<PlayerEntity, Double>() {
                        @Nullable
                        public Double apply(@Nullable PlayerEntity playerEntity) {
                            ItemStack itemStack = playerEntity.getEquipment(EquipmentSlot.HEAD);
                            if (itemStack != null && itemStack.getItem() == Items.SKULL) {
                                int i = itemStack.getDamage();
                                boolean bl = ActiveTargetGoal.this.mob instanceof SkeletonEntity
                                    && ((SkeletonEntity)ActiveTargetGoal.this.mob).getType() == SkeletonType.NORMAL
                                    && i == 0;
                                boolean bl2 = ActiveTargetGoal.this.mob instanceof ZombieEntity && i == 2;
                                boolean bl3 = ActiveTargetGoal.this.mob instanceof CreeperEntity && i == 4;
                                if (bl || bl2 || bl3) {
                                    return 0.5;
                                }
                            }

                            return 1.0;
                        }
                    },
                    this.targetFilter
                );
            return this.target != null;
        }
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

