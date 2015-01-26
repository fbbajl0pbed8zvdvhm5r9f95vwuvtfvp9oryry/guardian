package net.minecraft.entity.ai.goal;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private List<GoalSelector.Entry> goals = Lists.newArrayList();
    private List<GoalSelector.Entry> activeGoals = Lists.newArrayList();
    private final Profiler profiler;
    private int ticks;
    private int constantThree = 3;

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
                if (this.activeGoals.contains(entry)) {
                    goal2.stop();
                    this.activeGoals.remove(entry);
                }

                iterator.remove();
            }
        }
    }

    public void tick() {
        this.profiler.push("goalSetup");
        if (this.ticks++ % this.constantThree == 0) {
            for (GoalSelector.Entry entry : this.goals) {
                boolean bl = this.activeGoals.contains(entry);
                if (bl) {
                    if (this.canUse(entry) && this.canContinue(entry)) {
                        continue;
                    }

                    entry.goal.stop();
                    this.activeGoals.remove(entry);
                }

                if (this.canUse(entry) && entry.goal.canStart()) {
                    entry.goal.start();
                    this.activeGoals.add(entry);
                }
            }
        } else {
            Iterator<GoalSelector.Entry> iterator2 = this.activeGoals.iterator();

            while (iterator2.hasNext()) {
                GoalSelector.Entry entry2 = iterator2.next();
                if (!this.canContinue(entry2)) {
                    entry2.goal.stop();
                    iterator2.remove();
                }
            }
        }

        this.profiler.pop();
        this.profiler.push("goalTick");

        for (GoalSelector.Entry entry3 : this.activeGoals) {
            entry3.goal.tick();
        }

        this.profiler.pop();
    }

    private boolean canContinue(GoalSelector.Entry entry) {
        return entry.goal.shouldContinue();
    }

    private boolean canUse(GoalSelector.Entry entry) {
        for (GoalSelector.Entry entry2 : this.goals) {
            if (entry2 != entry) {
                if (entry.priority >= entry2.priority) {
                    if (!this.differentControlBits(entry, entry2) && this.activeGoals.contains(entry2)) {
                        return false;
                    }
                } else if (!entry2.goal.canStop() && this.activeGoals.contains(entry2)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean differentControlBits(GoalSelector.Entry entry, GoalSelector.Entry entry2) {
        return (entry.goal.getControls() & entry2.goal.getControls()) == 0;
    }

    class Entry {
        public Goal goal;
        public int priority;

        public Entry(int i, Goal goal) {
            this.priority = i;
            this.goal = goal;
        }
    }
}

