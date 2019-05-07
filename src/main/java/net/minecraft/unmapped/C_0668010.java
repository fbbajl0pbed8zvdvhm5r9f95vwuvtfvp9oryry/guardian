package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;

public class C_0668010 extends C_2956943<LivingEntity> {
    private final float f_4001669;

    public C_0668010(float f) {
        super(ImmutableMap.of(C_9625670.f_4659237, C_6869777.f_9124570));
        this.f_4001669 = f;
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        Optional<Vec3d> optional = Optional.ofNullable(this.m_8767023(serverWorld, livingEntity));
        if (optional.isPresent()) {
            livingEntity.m_2916169().m_5713492(C_9625670.f_4659237, optional.map(vec3d -> new C_8555533(vec3d, this.f_4001669, 0)));
        }
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return !serverWorld.hasSkyAccess(new BlockPos(livingEntity.x, livingEntity.getShape().minY, livingEntity.z));
    }

    @Nullable
    private Vec3d m_8767023(ServerWorld serverWorld, LivingEntity livingEntity) {
        Random random = livingEntity.getRandom();
        BlockPos blockPos = new BlockPos(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);

        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(20) - 10, random.nextInt(6) - 3, random.nextInt(20) - 10);
            if (m_1587533(serverWorld, livingEntity)) {
                return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            }
        }

        return null;
    }

    public static boolean m_1587533(ServerWorld serverWorld, LivingEntity livingEntity) {
        return serverWorld.hasSkyAccess(new BlockPos(livingEntity))
            && serverWorld.getHeight(HeightMap.Type.MOTION_BLOCKING, new BlockPos(livingEntity)).getY() <= livingEntity.y;
    }
}

