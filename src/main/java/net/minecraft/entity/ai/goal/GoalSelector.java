package net.minecraft.entity.ai.goal;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private List goals = Lists.newArrayList();
    private List activeGoals = Lists.newArrayList();
    private final Profiler profiler;
    private int ticks;
    private int constantThree = 3;

    public GoalSelector(Profiler var1) {
        this.profiler = var1;
    }

    public void addGoal(int var1, Goal var2) {
        this.goals.add(new GoalSelector__Entry(this, var1, var2));
    }

    public void removeGoal(Goal var1) {
        Iterator var2 = this.goals.iterator();

        while (var2.hasNext()) {
            GoalSelector__Entry var3 = (GoalSelector__Entry)var2.next();
            Goal var4 = var3.goal;
            if (var4 == var1) {
                if (this.activeGoals.contains(var3)) {
                    var4.stop();
                    this.activeGoals.remove(var3);
                }

                var2.remove();
            }
        }
    }

    public void tick() {
        this.profiler.push("goalSetup");
        ArrayList var1 = Lists.newArrayList();
        if (this.ticks++ % this.constantThree == 0) {
            for (GoalSelector__Entry var3 : this.goals) {
                this.profiler.push(var3.goal.getClass().getSimpleName());
                boolean var4 = this.activeGoals.contains(var3);
                if (var4) {
                    if (this.canUse(var3) && this.canContinue(var3)) {
                        this.profiler.pop();
                        continue;
                    }

                    var3.goal.stop();
                    this.activeGoals.remove(var3);
                }

                if (this.canUse(var3) && var3.goal.canStart()) {
                    var1.add(var3);
                    this.activeGoals.add(var3);
                    this.profiler.pop();
                } else {
                    this.profiler.pop();
                }
            }
        } else {
            for (Iterator var5 = this.activeGoals.iterator(); var5.hasNext(); this.profiler.pop()) {
                GoalSelector__Entry var8 = (GoalSelector__Entry)var5.next();
                this.profiler.push(var8.goal.getClass().getSimpleName());
                if (!this.canContinue(var8)) {
                    var8.goal.stop();
                    var5.remove();
                }
            }
        }

        this.profiler.pop();
        this.profiler.push("goalStart");

        for (GoalSelector__Entry var9 : var1) {
            this.profiler.push(var9.goal.getClass().getSimpleName());
            var9.goal.start();
            this.profiler.pop();
        }

        this.profiler.pop();
        this.profiler.push("goalTick");

        for (GoalSelector__Entry var10 : this.activeGoals) {
            this.profiler.push(var10.goal.getClass().getSimpleName());
            var10.goal.tick();
            this.profiler.pop();
        }

        this.profiler.pop();
    }

    private boolean canContinue(GoalSelector__Entry var1) {
        return var1.goal.shouldContinue();
    }

    private boolean canUse(GoalSelector__Entry var1) {
        for (GoalSelector__Entry var3 : this.goals) {
            if (var3 != var1) {
                if (var1.priority >= var3.priority) {
                    if (this.activeGoals.contains(var3) && !this.differentControlBits(var1, var3)) {
                        return false;
                    }
                } else if (this.activeGoals.contains(var3) && !var3.goal.canStop()) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean differentControlBits(GoalSelector__Entry var1, GoalSelector__Entry var2) {
        return (var1.goal.getControls() & var2.goal.getControls()) == 0;
    }
}

