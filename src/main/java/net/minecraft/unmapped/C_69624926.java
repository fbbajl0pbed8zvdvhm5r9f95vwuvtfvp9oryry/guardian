package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_69624926 extends C_87953623<VillagerEntity> {
    private long f_66050413;

    public C_69624926() {
        super(ImmutableMap.of(C_72847347.BREED_TARGET, C_10635490.VALUE_PRESENT, C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT), 350, 350);
    }

    protected boolean m_47693488(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return this.m_64279307(villagerEntity);
    }

    protected boolean m_94962758(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return l <= this.f_66050413 && this.m_64279307(villagerEntity);
    }

    protected void m_77452660(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = this.m_89928200(villagerEntity);
        C_79291064.m_44178858(villagerEntity, villagerEntity2);
        serverWorld.doEntityEvent(villagerEntity2, (byte)18);
        serverWorld.doEntityEvent(villagerEntity, (byte)18);
        int i = 275 + villagerEntity.getRandom().nextInt(50);
        this.f_66050413 = l + i;
    }

    protected void m_88678529(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = this.m_89928200(villagerEntity);
        if (!(villagerEntity.squaredDistanceTo(villagerEntity2) > 5.0)) {
            C_79291064.m_44178858(villagerEntity, villagerEntity2);
            if (l >= this.f_66050413) {
                villagerEntity.m_24933337();
                villagerEntity2.m_24933337();
                this.m_77681970(serverWorld, villagerEntity, villagerEntity2);
            } else if (villagerEntity.getRandom().nextInt(35) == 0) {
                serverWorld.doEntityEvent(villagerEntity2, (byte)12);
                serverWorld.doEntityEvent(villagerEntity, (byte)12);
            }
        }
    }

    private void m_77681970(ServerWorld serverWorld, VillagerEntity villagerEntity, VillagerEntity villagerEntity2) {
        Optional<BlockPos> optional = this.m_71209078(serverWorld, villagerEntity);
        if (!optional.isPresent()) {
            serverWorld.doEntityEvent(villagerEntity2, (byte)13);
            serverWorld.doEntityEvent(villagerEntity, (byte)13);
        } else {
            Optional<VillagerEntity> optional2 = this.m_95904346(villagerEntity, villagerEntity2);
            if (optional2.isPresent()) {
                this.m_26439256(serverWorld, optional2.get(), optional.get());
            } else {
                serverWorld.m_57890485().m_06617955(optional.get());
            }
        }
    }

    protected void m_29627634(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_14073201().m_23697047(C_72847347.BREED_TARGET);
    }

    private VillagerEntity m_89928200(VillagerEntity villagerEntity) {
        return villagerEntity.m_14073201().m_82945195(C_72847347.BREED_TARGET).get();
    }

    private boolean m_64279307(VillagerEntity villagerEntity) {
        C_51222497<VillagerEntity> c_51222497 = villagerEntity.m_14073201();
        if (!c_51222497.m_82945195(C_72847347.BREED_TARGET).isPresent()) {
            return false;
        }

        VillagerEntity villagerEntity2 = this.m_89928200(villagerEntity);
        return C_79291064.m_78010715(c_51222497, C_72847347.BREED_TARGET, EntityType.VILLAGER) && villagerEntity.m_88209898() && villagerEntity2.m_88209898();
    }

    private Optional<BlockPos> m_71209078(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return serverWorld.m_57890485()
            .m_09254502(C_99937716.HOME.m_07288650(), blockPos -> this.m_50937490(villagerEntity, blockPos), new BlockPos(villagerEntity), 48);
    }

    private boolean m_50937490(VillagerEntity villagerEntity, BlockPos blockPos) {
        Path path = villagerEntity.getNavigation().findPath(blockPos, C_99937716.HOME.m_57448681());
        return path != null && path.m_69206874();
    }

    private Optional<VillagerEntity> m_95904346(VillagerEntity villagerEntity, VillagerEntity villagerEntity2) {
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

    private void m_26439256(ServerWorld serverWorld, VillagerEntity villagerEntity, BlockPos blockPos) {
        C_64984079 c_64984079 = C_64984079.m_49106864(serverWorld.getDimension().getType(), blockPos);
        villagerEntity.m_14073201().m_67864849(C_72847347.HOME, c_64984079);
    }
}

