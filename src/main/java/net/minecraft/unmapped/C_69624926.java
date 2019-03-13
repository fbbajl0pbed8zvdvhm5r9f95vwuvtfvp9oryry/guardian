package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_69624926 extends C_87953623<VillagerEntity> {
    private final int f_76122954 = 5;
    private long f_66050413 = 0L;

    public C_69624926() {
        super(350, 350);
    }

    protected boolean m_64279307(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        VillagerEntity villagerEntity2 = c_51222497.m_82945195(C_72847347.BREED_TARGET).get();
        return villagerEntity.getType() == EntityType.VILLAGER
            && this.m_18830142(c_51222497, C_72847347.BREED_TARGET, EntityType.VILLAGER)
            && villagerEntity.m_88209898()
            && villagerEntity2.m_88209898();
    }

    protected boolean m_94962758(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        return l <= this.f_66050413
            && this.m_18830142(c_51222497, C_72847347.BREED_TARGET, EntityType.VILLAGER)
            && villagerEntity.m_88209898()
            && c_51222497.m_82945195(C_72847347.BREED_TARGET).get().m_88209898();
    }

    protected void m_77452660(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = villagerEntity.m_14073201().m_82945195(C_72847347.BREED_TARGET).get();
        this.m_46554185(villagerEntity, villagerEntity2);
        serverWorld.doEntityEvent(villagerEntity2, (byte)18);
        serverWorld.doEntityEvent(villagerEntity, (byte)18);
        this.f_66050413 = l + 275L + villagerEntity.getRandom().nextInt(50);
    }

    protected void m_88678529(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = villagerEntity.m_14073201().m_82945195(C_72847347.BREED_TARGET).get();
        if (!(villagerEntity.squaredDistanceTo(villagerEntity2) > 5.0)) {
            this.m_46554185(villagerEntity, villagerEntity2);
            if (l >= this.f_66050413) {
                Optional<BlockPos> optional = serverWorld.m_57890485()
                    .m_09254502(C_99937716.HOME.m_07288650(), blockPos -> true, new BlockPos(villagerEntity), 48);
                if (!optional.isPresent()) {
                    serverWorld.doEntityEvent(villagerEntity2, (byte)13);
                    serverWorld.doEntityEvent(villagerEntity, (byte)13);
                    return;
                }

                villagerEntity.m_37421382();
                villagerEntity2.m_37421382();
                Optional<VillagerEntity> optional2 = this.m_95904346(villagerEntity, villagerEntity2);
                if (optional2.isPresent()) {
                    villagerEntity.m_13271937(12);
                    villagerEntity2.m_13271937(12);
                    optional2.get().m_14073201().m_67864849(C_72847347.HOME, C_64984079.m_49106864(serverWorld.getDimension().getType(), optional.get()));
                } else {
                    serverWorld.m_57890485().m_06617955(optional.get());
                }
            }

            if (villagerEntity.getRandom().nextInt(35) == 0) {
                serverWorld.doEntityEvent(villagerEntity2, (byte)12);
                serverWorld.doEntityEvent(villagerEntity, (byte)12);
            }
        }
    }

    protected void m_29627634(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_14073201().m_23697047(C_72847347.BREED_TARGET);
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.BREED_TARGET, C_10635490.SET), Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.SET));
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
}

