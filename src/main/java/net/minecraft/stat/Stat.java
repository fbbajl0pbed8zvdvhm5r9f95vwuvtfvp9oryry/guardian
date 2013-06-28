package net.minecraft.stat;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.class_825;
import net.minecraft.util.CommonI18n;

public class Stat {
    public final int id;
    private final String stringId;
    public boolean localOnly;
    public String field_3013;
    private final StatTypeProvider statTypeProvider;
    private static NumberFormat DEFAULT_NUMBER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
    public static StatTypeProvider INTEGER_PROVIDER = new class_820();
    private static DecimalFormat DEFAULT_DECIMAL_FORMAT = new DecimalFormat("########0.00");
    public static StatTypeProvider TIME_PROVIDER = new class_821();
    public static StatTypeProvider DISTANCE_PROVIDER = new class_822();
    public static StatTypeProvider DAMAGE_PROVIDER = new class_1694();

    public Stat(int var1, String var2, StatTypeProvider var3) {
        this.id = var1;
        this.stringId = var2;
        this.statTypeProvider = var3;
    }

    public Stat(int var1, String var2) {
        this(var1, var2, INTEGER_PROVIDER);
    }

    public Stat localOnly() {
        this.localOnly = true;
        return this;
    }

    public Stat addStat() {
        if (Stats.ID_TO_STAT.containsKey(this.id)) {
            throw new RuntimeException(
                "Duplicate stat id: \"" + ((Stat)Stats.ID_TO_STAT.get(this.id)).stringId + "\" and \"" + this.stringId + "\" at id " + this.id
            );
        }

        Stats.ALL.add(this);
        Stats.ID_TO_STAT.put(this.id, this);
        this.field_3013 = class_825.method_2279(this.id);
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isAchievement() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String formatValue(int var1) {
        return this.statTypeProvider.formatValue(var1);
    }

    @Environment(EnvType.CLIENT)
    public String getStringId() {
        return this.stringId;
    }

    @Override
    public String toString() {
        return CommonI18n.translate(this.stringId);
    }
}

