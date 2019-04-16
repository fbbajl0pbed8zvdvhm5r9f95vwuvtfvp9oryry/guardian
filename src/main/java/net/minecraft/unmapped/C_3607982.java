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

public class C_3607982 {
    public static void m_9446254(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_6094770(livingEntity, livingEntity2);
        m_9078066(livingEntity, livingEntity2);
    }

    public static boolean m_9238732(C_9009409<?> c_9009409, LivingEntity livingEntity) {
        return c_9009409.m_4635818(C_9625670.f_7030087).filter(list -> list.contains(livingEntity)).isPresent();
    }

    public static boolean m_6428554(C_9009409<?> c_9009409, C_9625670<? extends LivingEntity> c_9625670, EntityType<?> entityType) {
        return c_9009409.m_4635818(c_9625670)
            .filter(livingEntity -> livingEntity.getType() == entityType)
            .filter(LivingEntity::isAlive)
            .filter(livingEntity -> m_9238732(c_9009409, livingEntity))
            .isPresent();
    }

    public static void m_6094770(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_2485472(livingEntity, livingEntity2);
        m_2485472(livingEntity2, livingEntity);
    }

    public static void m_2485472(LivingEntity livingEntity, LivingEntity livingEntity2) {
        livingEntity.m_2916169().m_4814735(C_9625670.f_9913996, new C_1567809(livingEntity2));
    }

    public static void m_9078066(LivingEntity livingEntity, LivingEntity livingEntity2) {
        int i = 2;
        m_1991712(livingEntity, livingEntity2, 2);
        m_1991712(livingEntity2, livingEntity, 2);
    }

    public static void m_1991712(LivingEntity livingEntity, LivingEntity livingEntity2, int i) {
        float f = (float)livingEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
        C_1567809 c_1567809 = new C_1567809(livingEntity2);
        C_8555533 c_8555533 = new C_8555533(c_1567809, f, i);
        livingEntity.m_2916169().m_4814735(C_9625670.f_9913996, c_1567809);
        livingEntity.m_2916169().m_4814735(C_9625670.f_4659237, c_8555533);
    }

    public static void m_0335628(LivingEntity livingEntity, ItemStack itemStack, LivingEntity livingEntity2) {
        double d = livingEntity.y - 0.3F + livingEntity.getEyeHeight();
        ItemEntity itemEntity = new ItemEntity(livingEntity.world, livingEntity.x, d, livingEntity.z, itemStack);
        BlockPos blockPos = new BlockPos(livingEntity2);
        BlockPos blockPos2 = new BlockPos(livingEntity);
        float f = 0.3F;
        Vec3d vec3d = new Vec3d(blockPos.subtract(blockPos2));
        vec3d = vec3d.normalize().scale(0.3F);
        itemEntity.m_5189207(vec3d);
        itemEntity.setDefaultPickUpDelay();
        livingEntity.world.addEntity(itemEntity);
    }

    public static SectionPos m_4778167(ServerWorld serverWorld, SectionPos sectionPos, int i) {
        int j = serverWorld.m_9585678(sectionPos);
        return SectionPos.m_9629277(sectionPos, i)
            .filter(sectionPosx -> serverWorld.m_9585678(sectionPosx) < j)
            .min(Comparator.comparingInt(serverWorld::m_9585678))
            .orElse(sectionPos);
    }
}

