package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.unmapped.C_8688443;

public class IronGolemLookGoal extends Goal {
    private static final C_8688443 f_0052815 = new C_8688443().m_6070274(6.0).m_0961017().m_4883603();
    private final IronGolemEntity golem;
    private VillagerEntity villager;
    private int lookCountdown;

    public IronGolemLookGoal(IronGolemEntity ironGolemEntity) {
        this.golem = ironGolemEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
    }

    @Override
    public boolean canStart() {
        if (!this.golem.world.isSunny()) {
            return false;
        }

        if (this.golem.getRandom().nextInt(8000) != 0) {
            return false;
        }

        this.villager = this.golem
            .world
            .m_0229661(VillagerEntity.class, f_0052815, this.golem, this.golem.x, this.golem.y, this.golem.z, this.golem.getShape().grown(6.0, 2.0, 6.0));
        return this.villager != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.lookCountdown > 0;
    }

    @Override
    public void start() {
        this.lookCountdown = 400;
        this.golem.setLookingAtVillager(true);
    }

    @Override
    public void stop() {
        this.golem.setLookingAtVillager(false);
        this.villager = null;
    }

    @Override
    public void tick() {
        this.golem.getLookControl().setLookatValues(this.villager, 30.0F, 30.0F);
        this.lookCountdown--;
    }
}

