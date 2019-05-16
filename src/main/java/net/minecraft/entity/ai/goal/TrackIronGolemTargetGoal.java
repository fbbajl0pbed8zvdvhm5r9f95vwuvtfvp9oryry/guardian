package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_8688443;
import net.minecraft.util.math.Box;

public class TrackIronGolemTargetGoal extends TrackTargetGoal {
    private final IronGolemEntity golem;
    private LivingEntity target;
    private final C_8688443 f_6756986 = new C_8688443().m_6070274(64.0);

    public TrackIronGolemTargetGoal(IronGolemEntity ironGolemEntity) {
        super(ironGolemEntity, false, true);
        this.golem = ironGolemEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_7351205));
    }

    @Override
    public boolean canStart() {
        Box box = this.golem.getShape().grown(10.0, 8.0, 10.0);
        List<LivingEntity> list = this.golem.world.m_8888128(VillagerEntity.class, this.f_6756986, this.golem, box);
        List<PlayerEntity> list2 = this.golem.world.m_9906703(this.f_6756986, this.golem, box);

        for (LivingEntity livingEntity : list) {
            VillagerEntity villagerEntity = (VillagerEntity)livingEntity;

            for (PlayerEntity playerEntity : list2) {
                int i = villagerEntity.m_0580909(playerEntity);
                if (i <= -100) {
                    this.target = playerEntity;
                }
            }
        }

        return this.target != null;
    }

    @Override
    public void start() {
        this.golem.setAttackTarget(this.target);
        super.start();
    }
}

