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
    private List field_3507 = Lists.newArrayList();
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
        this.profiler.push("goalSetup");
        if (this.field_3509++ % this.timeInterval == 0) {
            for (class_898 var2 : this.goals) {
                boolean var3 = this.field_3507.contains(var2);
                if (var3) {
                    if (this.method_11010(var2) && this.method_11009(var2)) {
                        continue;
                    }

                    var2.field_3511.stop();
                    this.field_3507.remove(var2);
                }

                if (this.method_11010(var2) && var2.field_3511.canStart()) {
                    var2.field_3511.start();
                    this.field_3507.add(var2);
                }
            }
        } else {
            Iterator var4 = this.field_3507.iterator();

            while (var4.hasNext()) {
                class_898 var6 = (class_898)var4.next();
                if (!this.method_11009(var6)) {
                    var6.field_3511.stop();
                    var4.remove();
                }
            }
        }

        this.profiler.pop();
        this.profiler.push("goalTick");

        for (class_898 var7 : this.field_3507) {
            var7.field_3511.tick();
        }

        this.profiler.pop();
    }

    private boolean method_11009(class_898 var1) {
        return var1.field_3511.shouldContinue();
    }

    private boolean method_11010(class_898 var1) {
        for (class_898 var3 : this.goals) {
            if (var3 != var1) {
                if (var1.field_3512 >= var3.field_3512) {
                    if (!this.method_2753(var1, var3) && this.field_3507.contains(var3)) {
                        return false;
                    }
                } else if (!var3.field_3511.canStop() && this.field_3507.contains(var3)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean method_2753(class_898 var1, class_898 var2) {
        return (var1.field_3511.getCategoryBits() & var2.field_3511.getCategoryBits()) == 0;
    }
}

