package net.minecraft.stat;

import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.util.registry.Registry;

public class Stat<T> extends ScoreboardCriterion {
    private final StatFormatter formatter;
    private final T value;
    private final StatType<T> type;

    protected Stat(StatType<T> statType, T object, StatFormatter statFormatter) {
        super(buildName(statType, object));
        this.type = statType;
        this.formatter = statFormatter;
        this.value = object;
    }

    public static <T> String buildName(StatType<T> statType, T object) {
        return getName(Registry.STAT.getKey(statType)) + ":" + getName(statType.getRegistry().getKey(object));
    }

    private static <T> String getName(@Nullable Identifier identifier) {
        return identifier.toString().replace(':', '.');
    }

    public StatType<T> getType() {
        return this.type;
    }

    public T getValue() {
        return this.value;
    }

    @Environment(EnvType.CLIENT)
    public String format(int i) {
        return this.formatter.format(i);
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof Stat && Objects.equals(this.getName(), ((Stat)object).getName());
    }

    @Override
    public int hashCode() {
        return this.getName().hashCode();
    }

    @Override
    public String toString() {
        return "Stat{name=" + this.getName() + ", formatter=" + this.formatter + '}';
    }
}

