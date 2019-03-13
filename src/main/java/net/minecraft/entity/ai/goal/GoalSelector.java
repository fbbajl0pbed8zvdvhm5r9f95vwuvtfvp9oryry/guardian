package net.minecraft.entity.ai.goal;

import com.google.common.collect.Sets;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_78921992;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final C_78921992 f_25133743 = new C_78921992(Integer.MAX_VALUE, new Goal() {
        @Override
        public boolean canStart() {
            return false;
        }
    }) {
        @Override
        public boolean m_24698836() {
            return false;
        }
    };
    private final Map<Goal.C_33472295, C_78921992> f_59756236 = new EnumMap<>(Goal.C_33472295.class);
    private final Set<C_78921992> goals = Sets.newLinkedHashSet();
    private final C_74621486 profiler;
    private final EnumSet<Goal.C_33472295> disabledControlFlags = EnumSet.noneOf(Goal.C_33472295.class);
    private int constantThree = 3;

    public GoalSelector(C_74621486 c_74621486) {
        this.profiler = c_74621486;
    }

    public void addGoal(int i, Goal goal) {
        this.goals.add(new C_78921992(i, goal));
    }

    public void removeGoal(Goal goal) {
        this.goals.stream().filter(c_78921992 -> c_78921992.m_77147170() == goal).filter(C_78921992::m_24698836).forEach(C_78921992::stop);
        this.goals.removeIf(c_78921992 -> c_78921992.m_77147170() == goal);
    }

    public void tick() {
        this.profiler.push("goalCleanup");
        this.m_79459904()
            .filter(
                c_78921992 -> !c_78921992.m_24698836()
                    || c_78921992.getControls().stream().anyMatch(this.disabledControlFlags::contains)
                    || !c_78921992.shouldContinue()
            )
            .forEach(Goal::stop);
        this.f_59756236.forEach((c_33472295, c_78921992) -> {
            if (!c_78921992.m_24698836()) {
                this.f_59756236.remove(c_33472295);
            }
        });
        this.profiler.pop();
        this.profiler.push("goalUpdate");
        this.goals
            .stream()
            .filter(c_78921992 -> !c_78921992.m_24698836())
            .filter(c_78921992 -> c_78921992.getControls().stream().noneMatch(this.disabledControlFlags::contains))
            .filter(
                c_78921992 -> c_78921992.getControls()
                    .stream()
                    .allMatch(c_33472295 -> this.f_59756236.getOrDefault(c_33472295, f_25133743).m_19126729(c_78921992))
            )
            .filter(C_78921992::canStart)
            .forEach(c_78921992 -> {
                c_78921992.getControls().forEach(c_33472295 -> {
                    C_78921992 c_789219922 = this.f_59756236.getOrDefault(c_33472295, f_25133743);
                    c_789219922.stop();
                    this.f_59756236.put(c_33472295, c_78921992);
                });
                c_78921992.start();
            });
        this.profiler.pop();
        this.profiler.push("goalTick");
        this.m_79459904().forEach(C_78921992::tick);
        this.profiler.pop();
    }

    public Stream<C_78921992> m_79459904() {
        return this.goals.stream().filter(C_78921992::m_24698836);
    }

    public void disableControlFlag(Goal.C_33472295 c_33472295) {
        this.disabledControlFlags.add(c_33472295);
    }

    public void enableControlFlag(Goal.C_33472295 c_33472295) {
        this.disabledControlFlags.remove(c_33472295);
    }

    public void setControlFlag(Goal.C_33472295 c_33472295, boolean bl) {
        if (bl) {
            this.enableControlFlag(c_33472295);
        } else {
            this.disableControlFlag(c_33472295);
        }
    }
}

