package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.unmapped.C_33411697;

public class IronGolemLookGoal extends Goal {
    private static final C_33411697 f_75011960 = new C_33411697().m_19840068(6.0).m_80974451().m_43016773();
    private final IronGolemEntity golem;
    private VillagerEntity villager;
    private int lookCountdown;

    public IronGolemLookGoal(IronGolemEntity ironGolemEntity) {
        this.golem = ironGolemEntity;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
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
            .m_51778944(VillagerEntity.class, f_75011960, this.golem, this.golem.x, this.golem.y, this.golem.z, this.golem.getShape().grown(6.0, 2.0, 6.0));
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

