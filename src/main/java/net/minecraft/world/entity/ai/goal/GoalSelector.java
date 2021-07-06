package net.minecraft.world.entity.ai.goal;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GoalSelector {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final WrappedGoal NO_GOAL = new WrappedGoal(Integer.MAX_VALUE, new Goal() {
        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this method as well.
         */
        @Override
        public boolean canUse() {
            return false;
        }
    }) {
        @Override
        public boolean isRunning() {
            return false;
        }
    };
    /**
     * Goals currently using a particular flag
     */
    private final Map<Goal.Flag, WrappedGoal> lockedFlags = new EnumMap<>(Goal.Flag.class);
    private final Set<WrappedGoal> availableGoals = Sets.newLinkedHashSet();
    private final Supplier<ProfilerFiller> profiler;
    private final EnumSet<Goal.Flag> disabledFlags = EnumSet.noneOf(Goal.Flag.class);
    private int tickCount;
    private int newGoalRate = 3;

    public GoalSelector(Supplier<ProfilerFiller> profiler) {
        this.profiler = profiler;
    }

    /**
     * Add a goal to the GoalSelector with a certain priority. Lower numbers are higher priority.
     */
    public void addGoal(int priority, Goal goal) {
        this.availableGoals.add(new WrappedGoal(priority, goal));
    }

    @VisibleForTesting
    public void removeAllGoals() {
        this.availableGoals.clear();
    }

    /**
     * Remove the goal from the GoalSelector. This must be the same object as the goal you are trying to remove, which may not always be accessible.
     */
    public void removeGoal(Goal goal) {
        this.availableGoals.stream().filter(wrappedGoal -> wrappedGoal.getGoal() == goal).filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
        this.availableGoals.removeIf(wrappedGoal -> wrappedGoal.getGoal() == goal);
    }

    /**
     * Ticks every goal in the selector.
     * Attempts to start each goal based on if it can be used, or stop it if it can't.
     */
    public void tick() {
        ProfilerFiller profilerFiller = this.profiler.get();
        profilerFiller.push("goalCleanup");
        this.getRunningGoals()
            .filter(
                wrappedGoal -> !wrappedGoal.isRunning()
                    || wrappedGoal.getFlags().stream().anyMatch(this.disabledFlags::contains)
                    || !wrappedGoal.canContinueToUse()
            )
            .forEach(Goal::stop);
        this.lockedFlags.forEach((lockedFlag, wrappedGoal) -> {
            if (!wrappedGoal.isRunning()) {
                this.lockedFlags.remove(lockedFlag);
            }
        });
        profilerFiller.pop();
        profilerFiller.push("goalUpdate");
        this.availableGoals
            .stream()
            .filter(wrappedGoal -> !wrappedGoal.isRunning())
            .filter(wrappedGoal -> wrappedGoal.getFlags().stream().noneMatch(this.disabledFlags::contains))
            .filter(wrappedGoal -> wrappedGoal.getFlags().stream().allMatch(flag -> this.lockedFlags.getOrDefault(flag, NO_GOAL).canBeReplacedBy(wrappedGoal)))
            .filter(WrappedGoal::canUse)
            .forEach(wrappedGoal -> {
                wrappedGoal.getFlags().forEach(lockedFlag -> {
                    WrappedGoal wrappedGoal2 = this.lockedFlags.getOrDefault(lockedFlag, NO_GOAL);
                    wrappedGoal2.stop();
                    this.lockedFlags.put(lockedFlag, wrappedGoal);
                });
                wrappedGoal.start();
            });
        profilerFiller.pop();
        profilerFiller.push("goalTick");
        this.getRunningGoals().forEach(WrappedGoal::tick);
        profilerFiller.pop();
    }

    public Set<WrappedGoal> getAvailableGoals() {
        return this.availableGoals;
    }

    public Stream<WrappedGoal> getRunningGoals() {
        return this.availableGoals.stream().filter(WrappedGoal::isRunning);
    }

    public void setNewGoalRate(int newGoalRate) {
        this.newGoalRate = newGoalRate;
    }

    public void disableControlFlag(Goal.Flag flag) {
        this.disabledFlags.add(flag);
    }

    public void enableControlFlag(Goal.Flag flag) {
        this.disabledFlags.remove(flag);
    }

    public void setControlFlag(Goal.Flag flag, boolean enabled) {
        if (enabled) {
            this.enableControlFlag(flag);
        } else {
            this.disableControlFlag(flag);
        }
    }
}

