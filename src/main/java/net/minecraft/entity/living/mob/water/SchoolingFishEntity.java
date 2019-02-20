package net.minecraft.entity.living.mob.water;

import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.FollowSchoolLeaderGoal;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public abstract class SchoolingFishEntity extends FishEntity {
    private SchoolingFishEntity leader;
    private int schoolSize = 1;

    public SchoolingFishEntity(EntityType<? extends SchoolingFishEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(5, new FollowSchoolLeaderGoal(this));
    }

    @Override
    public int getLimitPerChunk() {
        return this.getShoalMaxSize();
    }

    public int getShoalMaxSize() {
        return super.getLimitPerChunk();
    }

    @Override
    protected boolean canRandomSwim() {
        return !this.isFollower();
    }

    public boolean isFollower() {
        return this.leader != null && this.leader.isAlive();
    }

    public SchoolingFishEntity startFollowing(SchoolingFishEntity schoolingFishEntity) {
        this.leader = schoolingFishEntity;
        schoolingFishEntity.addFollower();
        return schoolingFishEntity;
    }

    public void stopFollowing() {
        this.leader.removeFollower();
        this.leader = null;
    }

    private void addFollower() {
        this.schoolSize++;
    }

    private void removeFollower() {
        this.schoolSize--;
    }

    public boolean canBeFollowed() {
        return this.hasFollowers() && this.schoolSize < this.getShoalMaxSize();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.hasFollowers() && this.world.random.nextInt(200) == 1) {
            List<FishEntity> list = this.world.m_64906942((Class<? extends FishEntity>)this.getClass(), this.getShape().grown(8.0, 8.0, 8.0));
            if (list.size() <= 1) {
                this.schoolSize = 1;
            }
        }
    }

    public boolean hasFollowers() {
        return this.schoolSize > 1;
    }

    public boolean isInRangeOfLeader() {
        return this.squaredDistanceTo(this.leader) <= 121.0;
    }

    public void moveToLeader() {
        if (this.isFollower()) {
            this.getNavigation().moveTo(this.leader, 1.0);
        }
    }

    public void addFollowers(Stream<SchoolingFishEntity> stream) {
        stream.limit(this.getShoalMaxSize() - this.schoolSize)
            .filter(schoolingFishEntity -> schoolingFishEntity != this)
            .forEach(schoolingFishEntity -> schoolingFishEntity.startFollowing(this));
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        if (entityData == null) {
            entityData = new SchoolingFishEntity.Data(this);
        } else {
            this.startFollowing(((SchoolingFishEntity.Data)entityData).leader);
        }

        return entityData;
    }

    public static class Data implements EntityData {
        public final SchoolingFishEntity leader;

        public Data(SchoolingFishEntity schoolingFishEntity) {
            this.leader = schoolingFishEntity;
        }
    }
}

