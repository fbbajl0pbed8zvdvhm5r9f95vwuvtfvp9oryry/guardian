package net.minecraft.stat;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.I18n;
import net.minecraft.stat.achievement.AchievementMap;

public class Stat {
    public final int id;
    private final String key;
    public boolean local = false;
    public String uuid;
    private final StatFormatter formatter;
    private static NumberFormat NUMBER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
    public static StatFormatter NUMBER_FORMATTER = new Stat__57916369();
    private static DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.00");
    public static StatFormatter TIME_FORMATTER = new Stat__04534631();
    public static StatFormatter DISTANCE_FORMATTER = new Stat__67983403();
    public static StatFormatter DIVIDE_BY_TEN_FORMATTER = new Stat__93992031();

    public Stat(int var1, String var2, StatFormatter var3) {
        this.id = var1;
        this.key = var2;
        this.formatter = var3;
    }

    public Stat(int var1, String var2) {
        this(var1, var2, NUMBER_FORMATTER);
    }

    public Stat setLocal() {
        this.local = true;
        return this;
    }

    public Stat register() {
        if (Stats.BY_ID.containsKey(this.id)) {
            throw new RuntimeException("Duplicate stat id: \"" + ((Stat)Stats.BY_ID.get(this.id)).key + "\" and \"" + this.key + "\" at id " + this.id);
        }

        Stats.ALL.add(this);
        Stats.BY_ID.put(this.id, this);
        this.uuid = AchievementMap.getUuid(this.id);
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isAchievement() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String format(int var1) {
        return this.formatter.format(var1);
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    @Override
    public String toString() {
        return I18n.translate(this.key);
    }
}

