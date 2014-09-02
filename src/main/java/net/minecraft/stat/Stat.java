package net.minecraft.stat;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4968;
import net.minecraft.class_4969;
import net.minecraft.class_4970;
import net.minecraft.class_4971;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.StartupParameter;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class Stat {
    public final String name;
    private final Text nameId;
    public boolean localOnly;
    private final StatTypeProvider statTypeProvider;
    private final ScoreboardCriterion criterion;
    private Class jsonElementProvider;
    private static NumberFormat DEFAULT_NUMBER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
    public static StatTypeProvider INTEGER_PROVIDER = new class_4968();
    private static DecimalFormat DEFAULT_DECIMAL_FORMAT = new DecimalFormat("########0.00");
    public static StatTypeProvider TIME_PROVIDER = new class_4969();
    public static StatTypeProvider DISTANCE_PROVIDER = new class_4970();
    public static StatTypeProvider DAMAGE_PROVIDER = new class_4971();

    public Stat(String var1, Text var2, StatTypeProvider var3) {
        this.name = var1;
        this.nameId = var2;
        this.statTypeProvider = var3;
        this.criterion = new StartupParameter(this);
        ScoreboardCriterion.OBJECTIVES.put(this.criterion.getName(), this.criterion);
    }

    public Stat(String var1, Text var2) {
        this(var1, var2, INTEGER_PROVIDER);
    }

    public Stat localOnly() {
        this.localOnly = true;
        return this;
    }

    public Stat addStat() {
        if (Stats.ID_TO_STAT.containsKey(this.name)) {
            throw new RuntimeException(
                "Duplicate stat id: \"" + ((Stat)Stats.ID_TO_STAT.get(this.name)).nameId + "\" and \"" + this.nameId + "\" at id " + this.name
            );
        }

        Stats.ALL.add(this);
        Stats.ID_TO_STAT.put(this.name, this);
        return this;
    }

    public boolean isAchievement() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String formatValue(int var1) {
        return this.statTypeProvider.formatValue(var1);
    }

    public Text getText() {
        Text var1 = this.nameId.copy();
        var1.getStyle().setFormatting(Formatting.GRAY);
        var1.getStyle().setHoverEvent(new HoverEvent(HoverEventAction.SHOW_ACHIEVEMENT, new LiteralText(this.name)));
        return var1;
    }

    public Text method_8281() {
        Text var1 = this.getText();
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
            return this.name.equals(var2.name);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public String toString() {
        return "Stat{id="
            + this.name
            + ", nameId="
            + this.nameId
            + ", awardLocallyOnly="
            + this.localOnly
            + ", formatter="
            + this.statTypeProvider
            + ", objectiveCriteria="
            + this.criterion
            + '}';
    }

    public ScoreboardCriterion getCriterion() {
        return this.criterion;
    }

    public Class getJsonElementProvider() {
        return this.jsonElementProvider;
    }

    public Stat setJsonElementProvider(Class var1) {
        this.jsonElementProvider = var1;
        return this;
    }
}

