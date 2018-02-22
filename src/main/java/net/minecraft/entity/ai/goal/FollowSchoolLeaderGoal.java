package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.living.mob.water.FishEntity;

public class FollowSchoolLeaderGoal extends Goal {
    private final FishEntity leader;
    private FishEntity nextStartTime;
    private int cooldown;

    public FollowSchoolLeaderGoal(FishEntity fishEntity) {
        this.leader = fishEntity;
    }

    @Override
    public boolean canStart() {
        if (!this.leader.m_86205123() && !this.leader.m_87399932()) {
            List<FishEntity> list = this.leader
                .world
                .getEntitiesOfType((Class<? extends FishEntity>)this.leader.getClass(), this.leader.getShape().grown(8.0, 8.0, 8.0));
            if (list.size() <= 1) {
                return false;
            }

            for (FishEntity fishEntity : list) {
                if (fishEntity.m_28473684() && !fishEntity.equals(this.leader)) {
                    fishEntity.f_41039430++;
                    this.nextStartTime = fishEntity;
                    return true;
                }
            }

            for (FishEntity fishEntity2 : list) {
                if (!fishEntity2.equals(this.leader) && !fishEntity2.m_87399932() && !fishEntity2.m_86205123()) {
                    fishEntity2.m_96174273(true);
                    fishEntity2.f_41039430++;
                    this.nextStartTime = fishEntity2;
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldContinue() {
        if (this.nextStartTime.isAlive() && this.nextStartTime.m_86205123()) {
            double d = this.leader.squaredDistanceTo(this.nextStartTime);
            return !(d > 121.0);
        } else {
            return false;
        }
    }

    @Override
    public void start() {
        this.leader.m_12588829(true);
        this.cooldown = 0;
    }

    @Override
    public void stop() {
        this.leader.m_12588829(false);
        this.nextStartTime.f_41039430--;
        this.nextStartTime = null;
    }

    @Override
    public void tick() {
        if (--this.cooldown <= 0) {
            this.cooldown = 10;
            this.leader.getNavigation().moveTo(this.nextStartTime, 1.0);
        }
    }
}

