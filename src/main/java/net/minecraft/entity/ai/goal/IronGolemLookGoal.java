package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CopperGolemEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.util.math.Box;

public class IronGolemLookGoal extends Goal {
    private static final TargetPredicate CLOSE_VILLAGER_PREDICATE = TargetPredicate.createNonAttackable().setBaseMaxDistance(6.0);
    private static final Item field_61986 = Items.POPPY;
    public static final int MAX_LOOK_COOLDOWN = 400;
    private final IronGolemEntity golem;
    @Nullable
    private LivingEntity field_61987;
    private int lookCountdown;

    public IronGolemLookGoal(IronGolemEntity golem) {
        this.golem = golem;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        if (!this.golem.getEntityWorld().isDay()) {
            return false;
        }

        if (this.golem.getRandom().nextInt(8000) != 0) {
            return false;
        }

        this.field_61987 = getServerWorld(this.golem)
            .method_73182(
                EntityTypeTags.CANDIDATE_FOR_IRON_GOLEM_GIFT,
                CLOSE_VILLAGER_PREDICATE,
                this.golem,
                this.golem.getX(),
                this.golem.getY(),
                this.golem.getZ(),
                this.method_73191()
            );
        return this.field_61987 != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.lookCountdown > 0;
    }

    @Override
    public void start() {
        this.lookCountdown = this.getTickCount(400);
        this.golem.setLookingAtVillager(true);
    }

    @Override
    public void stop() {
        this.golem.setLookingAtVillager(false);
        if (this.lookCountdown == 0
            && this.field_61987 instanceof MobEntity mobEntity
            && mobEntity.getType().isIn(EntityTypeTags.ACCEPTS_IRON_GOLEM_GIFT)
            && mobEntity.getEquippedStack(CopperGolemEntity.field_62430).isEmpty()
            && this.method_73191().intersects(mobEntity.getBoundingBox())) {
            mobEntity.equipStack(CopperGolemEntity.field_62430, field_61986.getDefaultStack());
            mobEntity.setDropGuaranteed(CopperGolemEntity.field_62430);
        }

        this.field_61987 = null;
    }

    @Override
    public void tick() {
        if (this.field_61987 != null) {
            this.golem.getLookControl().lookAt(this.field_61987, 30.0F, 30.0F);
        }

        this.lookCountdown--;
    }

    private Box method_73191() {
        return this.golem.getBoundingBox().expand(6.0, 2.0, 6.0);
    }
}

