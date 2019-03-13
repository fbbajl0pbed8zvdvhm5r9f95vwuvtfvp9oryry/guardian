package net.minecraft.entity.ai.goal;

import com.google.common.collect.Sets;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_2683313;
import net.minecraft.unmapped.C_5142493;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final C_2683313 f_8484218 = new C_2683313(Integer.MAX_VALUE, new Goal() {
        @Override
        public boolean canStart() {
            return false;
        }
    }) {
        @Override
        public boolean m_3660703() {
            return false;
        }
    };
    private final Map<Goal.C_6614172, C_2683313> f_0326397 = new EnumMap<>(Goal.C_6614172.class);
    private final Set<C_2683313> goals = Sets.newLinkedHashSet();
    private final C_5142493 profiler;
    private final EnumSet<Goal.C_6614172> disabledControlFlags = EnumSet.noneOf(Goal.C_6614172.class);
    private int constantThree = 3;

    public GoalSelector(C_5142493 c_5142493) {
        this.profiler = c_5142493;
    }

    public void addGoal(int i, Goal goal) {
        this.goals.add(new C_2683313(i, goal));
    }

    public void removeGoal(Goal goal) {
        this.goals.stream().filter(c_2683313 -> c_2683313.m_3622565() == goal).filter(C_2683313::m_3660703).forEach(C_2683313::stop);
        this.goals.removeIf(c_2683313 -> c_2683313.m_3622565() == goal);
    }

    public void tick() {
        this.profiler.push("goalCleanup");
        this.m_8392261()
            .filter(
                c_2683313 -> !c_2683313.m_3660703()
                    || c_2683313.getControls().stream().anyMatch(this.disabledControlFlags::contains)
                    || !c_2683313.shouldContinue()
            )
            .forEach(Goal::stop);
        this.f_0326397.forEach((c_6614172, c_2683313) -> {
            if (!c_2683313.m_3660703()) {
                this.f_0326397.remove(c_6614172);
            }
        });
        this.profiler.pop();
        this.profiler.push("goalUpdate");
        this.goals
            .stream()
            .filter(c_2683313 -> !c_2683313.m_3660703())
            .filter(c_2683313 -> c_2683313.getControls().stream().noneMatch(this.disabledControlFlags::contains))
            .filter(c_2683313 -> c_2683313.getControls().stream().allMatch(c_6614172 -> this.f_0326397.getOrDefault(c_6614172, f_8484218).m_6026360(c_2683313)))
            .filter(C_2683313::canStart)
            .forEach(c_2683313 -> {
                c_2683313.getControls().forEach(c_6614172 -> {
                    C_2683313 c_26833132 = this.f_0326397.getOrDefault(c_6614172, f_8484218);
                    c_26833132.stop();
                    this.f_0326397.put(c_6614172, c_2683313);
                });
                c_2683313.start();
            });
        this.profiler.pop();
        this.profiler.push("goalTick");
        this.m_8392261().forEach(C_2683313::tick);
        this.profiler.pop();
    }

    public Stream<C_2683313> m_8392261() {
        return this.goals.stream().filter(C_2683313::m_3660703);
    }

    public void disableControlFlag(Goal.C_6614172 c_6614172) {
        this.disabledControlFlags.add(c_6614172);
    }

    public void enableControlFlag(Goal.C_6614172 c_6614172) {
        this.disabledControlFlags.remove(c_6614172);
    }

    public void setControlFlag(Goal.C_6614172 c_6614172, boolean bl) {
        if (bl) {
            this.enableControlFlag(c_6614172);
        } else {
            this.disableControlFlag(c_6614172);
        }
    }
}

