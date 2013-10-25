package net.minecraft.entity.ai.goal;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private List goals = new ArrayList();
    private List field_3507 = new ArrayList();
    private final Profiler profiler;
    private int field_3509;
    private int timeInterval = 3;

    public GoalSelector(Profiler var1) {
        this.profiler = var1;
    }

    public void add(int var1, Goal var2) {
        this.goals.add(new class_898(this, var1, var2));
    }

    public void method_4497(Goal var1) {
        Iterator var2 = this.goals.iterator();

        while (var2.hasNext()) {
            class_898 var3 = (class_898)var2.next();
            Goal var4 = var3.field_3511;
            if (var4 == var1) {
                if (this.field_3507.contains(var3)) {
                    var4.stop();
                    this.field_3507.remove(var3);
                }

                var2.remove();
            }
        }
    }

    public void tick() {
        ArrayList var1 = new ArrayList();
        if (this.field_3509++ % this.timeInterval == 0) {
            for (class_898 var3 : this.goals) {
                boolean var4 = this.field_3507.contains(var3);
                if (var4) {
                    if (this.method_2754(var3) && this.method_2752(var3)) {
                        continue;
                    }

                    var3.field_3511.stop();
                    this.field_3507.remove(var3);
                }

                if (this.method_2754(var3) && var3.field_3511.canStart()) {
                    var1.add(var3);
                    this.field_3507.add(var3);
                }
            }
        } else {
            Iterator var5 = this.field_3507.iterator();

            while (var5.hasNext()) {
                class_898 var8 = (class_898)var5.next();
                if (!var8.field_3511.shouldContinue()) {
                    var8.field_3511.stop();
                    var5.remove();
                }
            }
        }

        this.profiler.push("goalStart");

        for (class_898 var9 : var1) {
            this.profiler.push(var9.field_3511.getClass().getSimpleName());
            var9.field_3511.start();
            this.profiler.pop();
        }

        this.profiler.pop();
        this.profiler.push("goalTick");

        for (class_898 var10 : this.field_3507) {
            var10.field_3511.tick();
        }

        this.profiler.pop();
    }

    private boolean method_2752(class_898 var1) {
        this.profiler.push("canContinue");
        boolean var2 = var1.field_3511.shouldContinue();
        this.profiler.pop();
        return var2;
    }

    private boolean method_2754(class_898 var1) {
        this.profiler.push("canUse");

        for (class_898 var3 : this.goals) {
            if (var3 != var1) {
                if (var1.field_3512 >= var3.field_3512) {
                    if (this.field_3507.contains(var3) && !this.method_2753(var1, var3)) {
                        this.profiler.pop();
                        return false;
                    }
                } else if (this.field_3507.contains(var3) && !var3.field_3511.canStop()) {
                    this.profiler.pop();
                    return false;
                }
            }
        }

        this.profiler.pop();
        return true;
    }

    private boolean method_2753(class_898 var1, class_898 var2) {
        return (var1.field_3511.getCategoryBits() & var2.field_3511.getCategoryBits()) == 0;
    }
}

