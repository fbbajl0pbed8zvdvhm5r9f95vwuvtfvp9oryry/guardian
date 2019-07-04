package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_9865051 extends C_2956943<VillagerEntity> {
    private long f_7808208;

    public C_9865051() {
        super(ImmutableMap.of(C_9625670.f_0201124, C_6869777.f_0436064, C_9625670.f_9913996, C_6869777.f_5419773));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (serverWorld.getTime() - this.f_7808208 < 300L) {
            return false;
        }

        if (serverWorld.random.nextInt(2) != 0) {
            return false;
        }

        this.f_7808208 = serverWorld.getTime();
        C_9000156 c_9000156 = villagerEntity.m_2916169().m_4635818(C_9625670.f_0201124).get();
        return Objects.equals(c_9000156.m_2762688(), serverWorld.getDimension().getType()) && c_9000156.m_3536034().m_6350174(villagerEntity.m_1784731(), 1.73);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_9009409<VillagerEntity> c_9009409 = villagerEntity.m_2916169();
        c_9009409.m_4814735(C_9625670.f_5773798, C_9463392.m_4013442(l));
        c_9009409.m_4635818(C_9625670.f_0201124).ifPresent(c_9000156 -> c_9009409.m_4814735(C_9625670.f_9913996, new C_9284621(c_9000156.m_3536034())));
        villagerEntity.m_1514908();
        if (villagerEntity.m_7087546()) {
            villagerEntity.m_6377127();
        }
    }
}

