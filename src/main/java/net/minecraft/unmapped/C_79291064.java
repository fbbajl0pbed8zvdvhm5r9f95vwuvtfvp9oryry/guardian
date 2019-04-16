package net.minecraft.unmapped;

import java.util.Comparator;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_79291064 {
    public static void m_44178858(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_33939731(livingEntity, livingEntity2);
        m_56928486(livingEntity, livingEntity2);
    }

    public static boolean m_24823162(C_51222497<?> c_51222497, LivingEntity livingEntity) {
        return c_51222497.m_82945195(C_72847347.VISIBLE_MOBS).filter(list -> list.contains(livingEntity)).isPresent();
    }

    public static boolean m_78010715(C_51222497<?> c_51222497, C_72847347<? extends LivingEntity> c_72847347, EntityType<?> entityType) {
        return c_51222497.m_82945195(c_72847347)
            .filter(livingEntity -> livingEntity.getType() == entityType)
            .filter(LivingEntity::isAlive)
            .filter(livingEntity -> m_24823162(c_51222497, livingEntity))
            .isPresent();
    }

    public static void m_33939731(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_66133186(livingEntity, livingEntity2);
        m_66133186(livingEntity2, livingEntity);
    }

    public static void m_66133186(LivingEntity livingEntity, LivingEntity livingEntity2) {
        livingEntity.m_14073201().m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntity2));
    }

    public static void m_56928486(LivingEntity livingEntity, LivingEntity livingEntity2) {
        int i = 2;
        m_47425565(livingEntity, livingEntity2, 2);
        m_47425565(livingEntity2, livingEntity, 2);
    }

    public static void m_47425565(LivingEntity livingEntity, LivingEntity livingEntity2, int i) {
        float f = (float)livingEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
        C_12775526 c_12775526 = new C_12775526(livingEntity2);
        C_13556111 c_13556111 = new C_13556111(c_12775526, f, i);
        livingEntity.m_14073201().m_67864849(C_72847347.LOOK_TARGET, c_12775526);
        livingEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, c_13556111);
    }

    public static void m_32878478(LivingEntity livingEntity, ItemStack itemStack, LivingEntity livingEntity2) {
        double d = livingEntity.y - 0.3F + livingEntity.getEyeHeight();
        ItemEntity itemEntity = new ItemEntity(livingEntity.world, livingEntity.x, d, livingEntity.z, itemStack);
        BlockPos blockPos = new BlockPos(livingEntity2);
        BlockPos blockPos2 = new BlockPos(livingEntity);
        float f = 0.3F;
        Vec3d vec3d = new Vec3d(blockPos.subtract(blockPos2));
        vec3d = vec3d.normalize().scale(0.3F);
        itemEntity.m_28162558(vec3d);
        itemEntity.setDefaultPickUpDelay();
        livingEntity.world.addEntity(itemEntity);
    }

    public static SectionPos m_02393403(ServerWorld serverWorld, SectionPos sectionPos, int i) {
        int j = serverWorld.m_33207607(sectionPos);
        return SectionPos.m_62068264(sectionPos, i)
            .filter(sectionPosx -> serverWorld.m_33207607(sectionPosx) < j)
            .min(Comparator.comparingInt(serverWorld::m_33207607))
            .orElse(sectionPos);
    }
}

