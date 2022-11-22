package net.minecraft.world.entity.ai.goal;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final WrappedGoal NO_GOAL = new WrappedGoal(Integer.MAX_VALUE, new Goal() {
        public boolean canUse() {
            return false;
        }
    }) {
        public boolean isRunning() {
            return false;
        }
    };
    private final Map<Goal.Flag, WrappedGoal> lockedFlags = new EnumMap(Goal.Flag.class);
    private final Set<WrappedGoal> availableGoals = Sets.newLinkedHashSet();
    private final Supplier<ProfilerFiller> profiler;
    private final EnumSet<Goal.Flag> disabledFlags = EnumSet.noneOf(Goal.Flag.class);
    private int tickCount;
    private int newGoalRate = 3;

    public GoalSelector(Supplier<ProfilerFiller> supplier) {
        this.profiler = supplier;
    }

    public void addGoal(int i, Goal goal) {
        this.availableGoals.add(new WrappedGoal(i, goal));
    }

    @VisibleForTesting
    public void removeAllGoals(Predicate<Goal> predicate) {
        this.availableGoals.removeIf((wrappedGoal) -> {
            return predicate.test(wrappedGoal.getGoal());
        });
    }

    public void removeGoal(Goal goal) {
        this.availableGoals.stream().filter((wrappedGoal) -> {
            return wrappedGoal.getGoal() == goal;
        }).filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
        this.availableGoals.removeIf((wrappedGoal) -> {
            return wrappedGoal.getGoal() == goal;
        });
    }

    private static boolean goalContainsAnyFlags(WrappedGoal wrappedGoal, EnumSet<Goal.Flag> enumSet) {
        Iterator var2 = wrappedGoal.getFlags().iterator();

        Goal.Flag flag;
        do {
            if (!var2.hasNext()) {
                return false;
            }

            flag = (Goal.Flag)var2.next();
        } while(!enumSet.contains(flag));

        return true;
    }

    private static boolean goalCanBeReplacedForAllFlags(WrappedGoal wrappedGoal, Map<Goal.Flag, WrappedGoal> map) {
        Iterator var2 = wrappedGoal.getFlags().iterator();

        Goal.Flag flag;
        do {
            if (!var2.hasNext()) {
                return true;
            }

            flag = (Goal.Flag)var2.next();
        } while(((WrappedGoal)map.getOrDefault(flag, NO_GOAL)).canBeReplacedBy(wrappedGoal));

        return false;
    }

    public void tick() {
        ProfilerFiller profilerFiller = (ProfilerFiller)this.profiler.get();
        profilerFiller.push("goalCleanup");
        Iterator iterator = this.availableGoals.iterator();

        while(true) {
            WrappedGoal wrappedGoal2;
            do {
                do {
                    if (!iterator.hasNext()) {
                        iterator = this.lockedFlags.entrySet().iterator();

                        while(iterator.hasNext()) {
                            Map.Entry<Goal.Flag, WrappedGoal> entry = (Map.Entry)iterator.next();
                            if (!((WrappedGoal)entry.getValue()).isRunning()) {
                                iterator.remove();
                            }
                        }

                        profilerFiller.pop();
                        profilerFiller.push("goalUpdate");
                        iterator = this.availableGoals.iterator();

                        while(true) {
                            do {
                                do {
                                    do {
                                        do {
                                            if (!iterator.hasNext()) {
                                                profilerFiller.pop();
                                                this.tickRunningGoals(true);
                                                return;
                                            }

                                            wrappedGoal2 = (WrappedGoal)iterator.next();
                                        } while(wrappedGoal2.isRunning());
                                    } while(goalContainsAnyFlags(wrappedGoal2, this.disabledFlags));
                                } while(!goalCanBeReplacedForAllFlags(wrappedGoal2, this.lockedFlags));
                            } while(!wrappedGoal2.canUse());

                            Iterator var4 = wrappedGoal2.getFlags().iterator();

                            while(var4.hasNext()) {
                                Goal.Flag flag = (Goal.Flag)var4.next();
                                WrappedGoal wrappedGoal3 = (WrappedGoal)this.lockedFlags.getOrDefault(flag, NO_GOAL);
                                wrappedGoal3.stop();
                                this.lockedFlags.put(flag, wrappedGoal2);
                            }

                            wrappedGoal2.start();
                        }
                    }

                    wrappedGoal2 = (WrappedGoal)iterator.next();
                } while(!wrappedGoal2.isRunning());
            } while(!goalContainsAnyFlags(wrappedGoal2, this.disabledFlags) && wrappedGoal2.canContinueToUse());

            wrappedGoal2.stop();
        }
    }

    public void tickRunningGoals(boolean bl) {
        ProfilerFiller profilerFiller = (ProfilerFiller)this.profiler.get();
        profilerFiller.push("goalTick");
        Iterator var3 = this.availableGoals.iterator();

        while(true) {
            WrappedGoal wrappedGoal;
            do {
                do {
                    if (!var3.hasNext()) {
                        profilerFiller.pop();
                        return;
                    }

                    wrappedGoal = (WrappedGoal)var3.next();
                } while(!wrappedGoal.isRunning());
            } while(!bl && !wrappedGoal.requiresUpdateEveryTick());

            wrappedGoal.tick();
        }
    }

    public Set<WrappedGoal> getAvailableGoals() {
        return this.availableGoals;
    }

    public Stream<WrappedGoal> getRunningGoals() {
        return this.availableGoals.stream().filter(WrappedGoal::isRunning);
    }

    public void setNewGoalRate(int i) {
        this.newGoalRate = i;
    }

    public void disableControlFlag(Goal.Flag flag) {
        this.disabledFlags.add(flag);
    }

    public void enableControlFlag(Goal.Flag flag) {
        this.disabledFlags.remove(flag);
    }

    public void setControlFlag(Goal.Flag flag, boolean bl) {
        if (bl) {
            this.enableControlFlag(flag);
        } else {
            this.disableControlFlag(flag);
        }

    }
}

