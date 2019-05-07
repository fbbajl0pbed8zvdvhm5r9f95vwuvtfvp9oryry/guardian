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

public class C_61403009 extends C_87953623<LivingEntity> {
    private final float f_62398505;

    public C_61403009(float f) {
        super(ImmutableMap.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
        this.f_62398505 = f;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        Optional<Vec3d> optional = Optional.ofNullable(this.m_08798175(serverWorld, livingEntity));
        if (optional.isPresent()) {
            livingEntity.m_14073201().m_08908582(C_72847347.WALK_TARGET, optional.map(vec3d -> new C_13556111(vec3d, this.f_62398505, 0)));
        }
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return !serverWorld.hasSkyAccess(new BlockPos(livingEntity.x, livingEntity.getShape().minY, livingEntity.z));
    }

    @Nullable
    private Vec3d m_08798175(ServerWorld serverWorld, LivingEntity livingEntity) {
        Random random = livingEntity.getRandom();
        BlockPos blockPos = new BlockPos(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);

        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(20) - 10, random.nextInt(6) - 3, random.nextInt(20) - 10);
            if (m_29128903(serverWorld, livingEntity)) {
                return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            }
        }

        return null;
    }

    public static boolean m_29128903(ServerWorld serverWorld, LivingEntity livingEntity) {
        return serverWorld.hasSkyAccess(new BlockPos(livingEntity))
            && serverWorld.getHeight(HeightMap.Type.MOTION_BLOCKING, new BlockPos(livingEntity)).getY() <= livingEntity.y;
    }
}

