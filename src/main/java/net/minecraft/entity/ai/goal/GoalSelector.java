package net.minecraft.entity.ai.goal;

import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Set<GoalSelector.Entry> goals = Sets.newLinkedHashSet();
    private final Set<GoalSelector.Entry> activeGoals = Sets.newLinkedHashSet();
    private final Profiler profiler;
    private int ticks;
    private int constantThree = 3;
    private int disabledControlFlags = 0;

    public GoalSelector(Profiler profiler) {
        this.profiler = profiler;
    }

    public void addGoal(int i, Goal goal) {
        this.goals.add(new GoalSelector.Entry(i, goal));
    }

    public void removeGoal(Goal goal) {
        Iterator<GoalSelector.Entry> iterator = this.goals.iterator();

        while (iterator.hasNext()) {
            GoalSelector.Entry entry = iterator.next();
            Goal goal2 = entry.goal;
            if (goal2 == goal) {
                if (entry.running) {
                    entry.running = false;
                    entry.goal.stop();
                    this.activeGoals.remove(entry);
                }

                iterator.remove();
                return;
            }
        }
    }

    public void tick() {
        this.profiler.push("goalSetup");
        if (this.ticks++ % this.constantThree == 0) {
            for (GoalSelector.Entry entry : this.goals) {
                if (entry.running) {
                    if (!this.canUse(entry) || !this.canContinue(entry)) {
                        entry.running = false;
                        entry.goal.stop();
                        this.activeGoals.remove(entry);
                    }
                } else if (this.canUse(entry) && entry.goal.canStart()) {
                    entry.running = true;
                    entry.goal.start();
                    this.activeGoals.add(entry);
                }
            }
        } else {
            Iterator<GoalSelector.Entry> iterator2 = this.activeGoals.iterator();

            while (iterator2.hasNext()) {
                GoalSelector.Entry entry2 = iterator2.next();
                if (!this.canContinue(entry2)) {
                    entry2.running = false;
                    entry2.goal.stop();
                    iterator2.remove();
                }
            }
        }

        this.profiler.pop();
        if (!this.activeGoals.isEmpty()) {
            this.profiler.push("goalTick");

            for (GoalSelector.Entry entry3 : this.activeGoals) {
                entry3.goal.tick();
            }

            this.profiler.pop();
        }
    }

    private boolean canContinue(GoalSelector.Entry entry) {
        return entry.goal.shouldContinue();
    }

    private boolean canUse(GoalSelector.Entry entry) {
        if (this.activeGoals.isEmpty()) {
            return true;
        }

        if (this.isControlFlagDisabled(entry.goal.getControls())) {
            return false;
        }

        for (GoalSelector.Entry entry2 : this.activeGoals) {
            if (entry2 != entry) {
                if (entry.priority >= entry2.priority) {
                    if (!this.differentControlBits(entry, entry2)) {
                        return false;
                    }
                } else if (!entry2.goal.canStop()) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean differentControlBits(GoalSelector.Entry entry, GoalSelector.Entry entry2) {
        return (entry.goal.getControls() & entry2.goal.getControls()) == 0;
    }

    public boolean isControlFlagDisabled(int i) {
        return (this.disabledControlFlags & i) > 0;
    }

    public void disableControlFlag(int i) {
        this.disabledControlFlags |= i;
    }

    public void enableControlFlag(int i) {
        this.disabledControlFlags &= ~i;
    }

    public void setControlFlag(int i, boolean bl) {
        if (bl) {
            this.enableControlFlag(i);
        } else {
            this.disableControlFlag(i);
        }
    }

    class Entry {
        public final Goal goal;
        public final int priority;
        public boolean running;

        public Entry(int i, Goal goal) {
            this.priority = i;
            this.goal = goal;
        }

        @Override
        public boolean equals(@Nullable Object object) {
            if (this == object) {
                return true;
            } else {
                return object != null && this.getClass() == object.getClass() ? this.goal.equals(((GoalSelector.Entry)object).goal) : false;
            }
        }

        @Override
        public int hashCode() {
            return this.goal.hashCode();
        }
    }
}

