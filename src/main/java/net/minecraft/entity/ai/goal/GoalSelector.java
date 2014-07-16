package net.minecraft.entity.ai.goal;

import com.google.common.collect.Lists;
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
        if (this.ticks++ % this.constantThree == 0) {
            for (GoalSelector__Entry var2 : this.goals) {
                boolean var3 = this.activeGoals.contains(var2);
                if (var3) {
                    if (this.canUse(var2) && this.canContinue(var2)) {
                        this.profiler.pop();
                        continue;
                    }

                    var2.goal.stop();
                    this.activeGoals.remove(var2);
                }

                if (this.canUse(var2) && var2.goal.canStart()) {
                    var2.goal.start();
                    this.activeGoals.add(var2);
                } else {
                    this.profiler.pop();
                }
            }
        } else {
            Iterator var4 = this.activeGoals.iterator();

            while (var4.hasNext()) {
                GoalSelector__Entry var6 = (GoalSelector__Entry)var4.next();
                if (!this.canContinue(var6)) {
                    var6.goal.stop();
                    var4.remove();
                }
            }
        }

        this.profiler.pop();
        this.profiler.push("goalTick");

        for (GoalSelector__Entry var7 : this.activeGoals) {
            var7.goal.tick();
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
                    if (!this.differentControlBits(var1, var3) && this.activeGoals.contains(var3)) {
                        return false;
                    }
                } else if (!var3.goal.canStop() && this.activeGoals.contains(var3)) {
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

