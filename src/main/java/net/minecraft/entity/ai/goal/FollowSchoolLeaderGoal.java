package net.minecraft.entity.ai.goal;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.living.mob.water.SchoolingFishEntity;

public class FollowSchoolLeaderGoal extends Goal {
    private final SchoolingFishEntity leader;
    private int cooldown;
    private int nextStartTime;

    public FollowSchoolLeaderGoal(SchoolingFishEntity schoolingFishEntity) {
        this.leader = schoolingFishEntity;
        this.nextStartTime = this.getNextStartTime(schoolingFishEntity);
    }

    protected int getNextStartTime(SchoolingFishEntity schoolingFishEntity) {
        return 200 + schoolingFishEntity.getRandom().nextInt(200) % 20;
    }

    @Override
    public boolean canStart() {
        if (this.leader.hasFollowers()) {
            return false;
        } else if (this.leader.isFollower()) {
            return true;
        } else if (this.nextStartTime > 0) {
            this.nextStartTime--;
            return false;
        } else {
            this.nextStartTime = this.getNextStartTime(this.leader);
            Predicate<SchoolingFishEntity> predicate = schoolingFishEntityx -> schoolingFishEntityx.canBeFollowed() || !schoolingFishEntityx.isFollower();
            List<SchoolingFishEntity> list = this.leader
                .world
                .getEntitiesOfType((Class<? extends SchoolingFishEntity>)this.leader.getClass(), this.leader.getShape().grown(8.0, 8.0, 8.0), predicate);
            SchoolingFishEntity schoolingFishEntity = list.stream().filter(SchoolingFishEntity::canBeFollowed).findAny().orElse(this.leader);
            schoolingFishEntity.addFollowers(list.stream().filter(schoolingFishEntityx -> !schoolingFishEntityx.isFollower()));
            return this.leader.isFollower();
        }
    }

    @Override
    public boolean shouldContinue() {
        return this.leader.isFollower() && this.leader.isInRangeOfLeader();
    }

    @Override
    public void start() {
        this.cooldown = 0;
    }

    @Override
    public void stop() {
        this.leader.stopFollowing();
    }

    @Override
    public void tick() {
        if (--this.cooldown <= 0) {
            this.cooldown = 10;
            this.leader.moveToLeader();
        }
    }
}

