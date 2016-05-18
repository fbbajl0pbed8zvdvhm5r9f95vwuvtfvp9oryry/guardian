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
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class Stat {
    public final String key;
    private final Text name;
    public boolean local;
    private final StatFormatter formatter;
    private final ScoreboardCriterion criterion;
    private Class<? extends StatProgress> progressType;
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
    public static StatFormatter NUMBER_FORMATTER = new StatFormatter() {
        @Environment(EnvType.CLIENT)
        @Override
        public String format(int i) {
            return Stat.NUMBER_FORMAT.format(i);
        }
    };
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.00");
    public static StatFormatter TIME_FORMATTER = new StatFormatter() {
        @Environment(EnvType.CLIENT)
        @Override
        public String format(int i) {
            double d = i / 20.0;
            double e = d / 60.0;
            double f = e / 60.0;
            double g = f / 24.0;
            double h = g / 365.0;
            if (h > 0.5) {
                return Stat.DECIMAL_FORMAT.format(h) + " y";
            } else if (g > 0.5) {
                return Stat.DECIMAL_FORMAT.format(g) + " d";
            } else if (f > 0.5) {
                return Stat.DECIMAL_FORMAT.format(f) + " h";
            } else {
                return e > 0.5 ? Stat.DECIMAL_FORMAT.format(e) + " m" : d + " s";
            }
        }
    };
    public static StatFormatter DISTANCE_FORMATTER = new StatFormatter() {
        @Environment(EnvType.CLIENT)
        @Override
        public String format(int i) {
            double d = i / 100.0;
            double e = d / 1000.0;
            if (e > 0.5) {
                return Stat.DECIMAL_FORMAT.format(e) + " km";
            } else {
                return d > 0.5 ? Stat.DECIMAL_FORMAT.format(d) + " m" : i + " cm";
            }
        }
    };
    public static StatFormatter DIVIDE_BY_TEN_FORMATTER = new StatFormatter() {
        @Environment(EnvType.CLIENT)
        @Override
        public String format(int i) {
            return Stat.DECIMAL_FORMAT.format(i * 0.1);
        }
    };

    public Stat(String string, Text text, StatFormatter statFormatter) {
        this.key = string;
        this.name = text;
        this.formatter = statFormatter;
        this.criterion = new StatCriterion(this);
        ScoreboardCriterion.BY_NAME.put(this.criterion.getName(), this.criterion);
    }

    public Stat(String string, Text text) {
        this(string, text, NUMBER_FORMATTER);
    }

    public Stat setLocal() {
        this.local = true;
        return this;
    }

    public Stat register() {
        if (Stats.BY_KEY.containsKey(this.key)) {
            throw new RuntimeException("Duplicate stat id: \"" + Stats.BY_KEY.get(this.key).name + "\" and \"" + this.name + "\" at id " + this.key);
        }

        Stats.ALL.add(this);
        Stats.BY_KEY.put(this.key, this);
        return this;
    }

    public boolean isAchievement() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String format(int i) {
        return this.formatter.format(i);
    }

    public Text getDecoratedName() {
        Text text = this.name.copy();
        text.getStyle().setColor(Formatting.GRAY);
        text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ACHIEVEMENT, new LiteralText(this.key)));
        return text;
    }

    public Text getNameForChat() {
        Text text = this.getDecoratedName();
        Text text2 = new LiteralText("[").append(text).append("]");
        text2.setStyle(text.getStyle());
        return text2;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            Stat stat = (Stat)object;
            return this.key.equals(stat.key);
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

    public Class<? extends StatProgress> getProgressType() {
        return this.progressType;
    }

    public Stat setProgressType(Class<? extends StatProgress> class_) {
        this.progressType = class_;
        return this;
    }
}

