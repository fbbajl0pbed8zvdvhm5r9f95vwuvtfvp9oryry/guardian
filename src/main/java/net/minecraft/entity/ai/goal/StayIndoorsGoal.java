package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.unmapped.C_08779115;
import net.minecraft.unmapped.C_93958940;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.VillageDoor;

public class StayIndoorsGoal extends Goal {
    private final PathFinderMobEntity entity;
    private VillageDoor door;
    private int x = -1;
    private int y = -1;

    public StayIndoorsGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.entity = pathFinderMobEntity;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        BlockPos blockPos = new BlockPos(this.entity);
        if (this.entity instanceof C_93958940) {
            C_93958940 c_93958940 = (C_93958940)this.entity;
            C_08779115 c_08779115 = c_93958940.m_75949317();
            if (c_08779115 != null && c_08779115.m_28392676()) {
                Village village = c_93958940.m_89151864();
                this.door = village.getNearestTickingDoor(blockPos);
                if (village != null && this.door != null && !this.m_10998187()) {
                    return true;
                }
            }
        }

        if ((
                !this.entity.world.isSunny()
                    || this.entity.world.isRaining() && this.entity.world.getBiome(blockPos).getPrecipitation() != Biome.Precipitation.RAIN
            )
            && this.entity.world.dimension.hasSkyLight()) {
            if (this.entity.getRandom().nextInt(50) != 0) {
                return false;
            }

            if (this.m_10998187()) {
                return false;
            }

            Village village2 = this.entity.world.getVillages().getNearestVillage(blockPos, 14);
            if (village2 == null) {
                return false;
            }

            this.door = village2.getNearestTickingDoor(blockPos);
            return this.door != null;
        } else {
            return false;
        }
    }

    private boolean m_10998187() {
        return this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0;
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.x = -1;
        BlockPos blockPos = this.door.getIndoorsPos();
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (this.entity.getSquaredDistanceTo(blockPos) > 256.0) {
            Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(this.entity, 14, 3, new Vec3d(i + 0.5, j, k + 0.5));
            if (vec3d != null) {
                this.entity.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.0);
            }
        } else {
            this.entity.getNavigation().moveTo(i + 0.5, j, k + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.getIndoorsPos().getX();
        this.y = this.door.getIndoorsPos().getZ();
        this.door = null;
    }
}

