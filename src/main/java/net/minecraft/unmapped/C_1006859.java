package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_1006859 extends C_2956943<VillagerEntity> {
    private long f_1818582;

    public C_1006859() {
        super(ImmutableMap.of(C_9625670.f_8181158, C_6869777.f_0436064, C_9625670.f_7030087, C_6869777.f_0436064), 350, 350);
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return this.m_8922873(villagerEntity);
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return l <= this.f_1818582 && this.m_8922873(villagerEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = this.m_6562058(villagerEntity);
        C_3607982.m_9446254(villagerEntity, villagerEntity2);
        serverWorld.doEntityEvent(villagerEntity2, (byte)18);
        serverWorld.doEntityEvent(villagerEntity, (byte)18);
        int i = 275 + villagerEntity.getRandom().nextInt(50);
        this.f_1818582 = l + i;
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = this.m_6562058(villagerEntity);
        if (!(villagerEntity.squaredDistanceTo(villagerEntity2) > 5.0)) {
            C_3607982.m_9446254(villagerEntity, villagerEntity2);
            if (l >= this.f_1818582) {
                villagerEntity.m_5946931();
                villagerEntity2.m_5946931();
                this.m_2809021(serverWorld, villagerEntity, villagerEntity2);
            } else if (villagerEntity.getRandom().nextInt(35) == 0) {
                serverWorld.doEntityEvent(villagerEntity2, (byte)12);
                serverWorld.doEntityEvent(villagerEntity, (byte)12);
            }
        }
    }

    private void m_2809021(ServerWorld serverWorld, VillagerEntity villagerEntity, VillagerEntity villagerEntity2) {
        Optional<BlockPos> optional = this.m_5368161(serverWorld, villagerEntity);
        if (!optional.isPresent()) {
            serverWorld.doEntityEvent(villagerEntity2, (byte)13);
            serverWorld.doEntityEvent(villagerEntity, (byte)13);
        } else {
            Optional<VillagerEntity> optional2 = this.m_2300042(villagerEntity, villagerEntity2);
            if (optional2.isPresent()) {
                this.m_8598325(serverWorld, optional2.get(), optional.get());
            } else {
                serverWorld.m_4612032().m_4606701(optional.get());
            }
        }
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_2916169().m_7753808(C_9625670.f_8181158);
    }

    private VillagerEntity m_6562058(VillagerEntity villagerEntity) {
        return villagerEntity.m_2916169().m_4635818(C_9625670.f_8181158).get();
    }

    private boolean m_8922873(VillagerEntity villagerEntity) {
        C_9009409<VillagerEntity> c_9009409 = villagerEntity.m_2916169();
        if (!c_9009409.m_4635818(C_9625670.f_8181158).isPresent()) {
            return false;
        }

        VillagerEntity villagerEntity2 = this.m_6562058(villagerEntity);
        return C_3607982.m_6428554(c_9009409, C_9625670.f_8181158, EntityType.VILLAGER) && villagerEntity.m_5227295() && villagerEntity2.m_5227295();
    }

    private Optional<BlockPos> m_5368161(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return serverWorld.m_4612032()
            .m_9844144(C_4402181.f_5473632.m_8988515(), blockPos -> this.m_6393265(villagerEntity, blockPos), new BlockPos(villagerEntity), 48);
    }

    private boolean m_6393265(VillagerEntity villagerEntity, BlockPos blockPos) {
        Path path = villagerEntity.getNavigation().findPath(blockPos, C_4402181.f_5473632.m_5936231());
        return path != null && path.m_5354604();
    }

    private Optional<VillagerEntity> m_2300042(VillagerEntity villagerEntity, VillagerEntity villagerEntity2) {
        VillagerEntity villagerEntity3 = villagerEntity.makeChild(villagerEntity2);
        if (villagerEntity3 == null) {
            return Optional.empty();
        }

        villagerEntity.setBreedingAge(6000);
        villagerEntity2.setBreedingAge(6000);
        villagerEntity3.setBreedingAge(-24000);
        villagerEntity3.setPositionAndAngles(villagerEntity.x, villagerEntity.y, villagerEntity.z, 0.0F, 0.0F);
        villagerEntity.world.addEntity(villagerEntity3);
        villagerEntity.world.doEntityEvent(villagerEntity3, (byte)12);
        return Optional.of(villagerEntity3);
    }

    private void m_8598325(ServerWorld serverWorld, VillagerEntity villagerEntity, BlockPos blockPos) {
        C_9000156 c_9000156 = C_9000156.m_3340575(serverWorld.getDimension().getType(), blockPos);
        villagerEntity.m_2916169().m_4814735(C_9625670.f_7187062, c_9000156);
    }
}

