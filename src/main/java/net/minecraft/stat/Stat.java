package net.minecraft.stat;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.criterion.StatCriterion;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class Stat {
    public final String key;
    private final Text name;
    public boolean local;
    private final StatFormatter formatter;
    private final ScoreboardCriterion criterion;
    private Class progressType;
    private static NumberFormat NUMBER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
    public static StatFormatter NUMBER_FORMATTER = new Stat__57916369();
    private static DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.00");
    public static StatFormatter TIME_FORMATTER = new Stat__04534631();
    public static StatFormatter DISTANCE_FORMATTER = new Stat__67983403();
    public static StatFormatter DIVIDE_BY_TEN_FORMATTER = new Stat__93992031();

    public Stat(String var1, Text var2, StatFormatter var3) {
        this.key = var1;
        this.name = var2;
        this.formatter = var3;
        this.criterion = new StatCriterion(this);
        ScoreboardCriterion.BY_NAME.put(this.criterion.getName(), this.criterion);
    }

    public Stat(String var1, Text var2) {
        this(var1, var2, NUMBER_FORMATTER);
    }

    public Stat setLocal() {
        this.local = true;
        return this;
    }

    public Stat register() {
        if (Stats.BY_KEY.containsKey(this.key)) {
            throw new RuntimeException("Duplicate stat id: \"" + ((Stat)Stats.BY_KEY.get(this.key)).name + "\" and \"" + this.name + "\" at id " + this.key);
        }

        Stats.ALL.add(this);
        Stats.BY_KEY.put(this.key, this);
        return this;
    }

    public boolean isAchievement() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String format(int var1) {
        return this.formatter.format(var1);
    }

    public Text getDecoratedName() {
        Text var1 = this.name.copy();
        var1.getStyle().setColor(Formatting.GRAY);
        var1.getStyle().setHoverEvent(new HoverEvent(HoverEvent__Action.SHOW_ACHIEVEMENT, new LiteralText(this.key)));
        return var1;
    }

    public Text getNameForChat() {
        Text var1 = this.getDecoratedName();
        Text var2 = new LiteralText("[").append(var1).append("]");
        var2.setStyle(var1.getStyle());
        return var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            Stat var2 = (Stat)var1;
            return this.key.equals(var2.key);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.key.hashCode();
    }

    @Override
    public String toString() {
        return "Stat{id="
            + this.key
            + ", nameId="
            + this.name
            + ", awardLocallyOnly="
            + this.local
            + ", formatter="
            + this.formatter
            + ", objectiveCriteria="
            + this.criterion
            + '}';
    }

    public ScoreboardCriterion getCriterion() {
        return this.criterion;
    }

    public Class getProgressType() {
        return this.progressType;
    }

    public Stat setProgressType(Class var1) {
        this.progressType = var1;
        return this;
    }
}

