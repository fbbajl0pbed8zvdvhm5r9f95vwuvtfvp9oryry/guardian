package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class VillageBoundRandomStroll {
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;

    public static OneShot<PathfinderMob> create(float f) {
        return create(f, 10, 7);
    }

    public static OneShot<PathfinderMob> create(float f, int i, int j) {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, (Function)((memoryAccessor) -> {
                return (serverLevel, pathfinderMob, l) -> {
                    BlockPos blockPos = pathfinderMob.blockPosition();
                    Vec3 vec33;
                    if (serverLevel.isVillage(blockPos)) {
                        vec33 = LandRandomPos.getPos(pathfinderMob, i, j);
                    } else {
                        SectionPos sectionPos = SectionPos.of(blockPos);
                        SectionPos sectionPos2 = BehaviorUtils.findSectionClosestToVillage(serverLevel, sectionPos, 2);
                        if (sectionPos2 != sectionPos) {
                            vec33 = DefaultRandomPos.getPosTowards(pathfinderMob, i, j, Vec3.atBottomCenterOf(sectionPos2.center()), 1.5707963705062866);
                        } else {
                            vec33 = LandRandomPos.getPos(pathfinderMob, i, j);
                        }
                    }

                    memoryAccessor.setOrErase(Optional.ofNullable(vec33).map((vec3) -> {
                        return new WalkTarget(vec3, f, 0);
                    }));
                    return true;
                };
            }));
        });
    }
}

