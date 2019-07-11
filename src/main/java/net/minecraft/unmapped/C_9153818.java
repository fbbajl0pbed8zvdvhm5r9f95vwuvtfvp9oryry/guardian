package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_9153818 extends C_2956943<VillagerEntity> {
    private final C_9625670<C_9000156> f_9777660;
    private final float f_6125066;
    private final int f_4308653;
    private final int f_8411791;
    private final int f_9803567;

    public C_9153818(C_9625670<C_9000156> c_9625670, float f, int i, int j, int k) {
        super(ImmutableMap.of(C_9625670.f_2674530, C_6869777.f_5419773, C_9625670.f_4659237, C_6869777.f_9124570, c_9625670, C_6869777.f_0436064));
        this.f_9777660 = c_9625670;
        this.f_6125066 = f;
        this.f_4308653 = i;
        this.f_8411791 = j;
        this.f_9803567 = k;
    }

    private void m_0372765(VillagerEntity villagerEntity, long l) {
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        villagerEntity.m_6232024(this.f_9777660);
        c_9009409.m_7753808(this.f_9777660);
        c_9009409.m_4814735(C_9625670.f_2674530, l);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        c_9009409.m_4635818(this.f_9777660)
            .ifPresent(
                c_9000156 -> {
                    if (this.m_7461939(serverWorld, villagerEntity)) {
                        this.m_0372765(villagerEntity, l);
                    } else if (this.m_3669810(serverWorld, villagerEntity, c_9000156)) {
                        Vec3d vec3d = null;
                        int i = 0;
                        int j = 1000;

                        while (
                            i < 1000
                                && (
                                    vec3d == null
                                        || this.m_3669810(serverWorld, villagerEntity, C_9000156.m_3340575(villagerEntity.dimension, new BlockPos(vec3d)))
                                )
                        ) {
                            vec3d = TargetFinder.getTargetAwayFromPosition(villagerEntity, 15, 7, new Vec3d(c_9000156.m_3536034()));
                            i++;
                        }

                        if (i == 1000) {
                            this.m_0372765(villagerEntity, l);
                            return;
                        }

                        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(vec3d, this.f_6125066, this.f_4308653));
                    } else if (!this.m_0012412(serverWorld, villagerEntity, c_9000156)) {
                        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(c_9000156.m_3536034(), this.f_6125066, this.f_4308653));
                    }
                }
            );
    }

    private boolean m_7461939(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        Optional<Long> optional = villagerEntity.m_2916169().m_4635818(C_9625670.f_2674530);
        return optional.isPresent() ? serverWorld.getTime() - optional.get() > this.f_9803567 : false;
    }

    private boolean m_3669810(ServerWorld serverWorld, VillagerEntity villagerEntity, C_9000156 c_9000156) {
        return c_9000156.m_2762688() != serverWorld.getDimension().getType() || c_9000156.m_3536034().m_8908606(new BlockPos(villagerEntity)) > this.f_8411791;
    }

    private boolean m_0012412(ServerWorld serverWorld, VillagerEntity villagerEntity, C_9000156 c_9000156) {
        return c_9000156.m_2762688() == serverWorld.getDimension().getType() && c_9000156.m_3536034().m_8908606(new BlockPos(villagerEntity)) <= this.f_4308653;
    }
}

