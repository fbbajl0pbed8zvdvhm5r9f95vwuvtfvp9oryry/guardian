package net.minecraft.stat.achievement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stat;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class AchievementStat extends Stat {
    public final int column;
    public final int row;
    public final AchievementStat parent;
    private final String description;
    @Environment(EnvType.CLIENT)
    private AchievementStatFormatter achievementFormatter;
    public final ItemStack icon;
    private boolean challenge;

    public AchievementStat(String var1, String var2, int var3, int var4, Item var5, AchievementStat var6) {
        this(var1, var2, var3, var4, new ItemStack(var5), var6);
    }

    public AchievementStat(String var1, String var2, int var3, int var4, Block var5, AchievementStat var6) {
        this(var1, var2, var3, var4, new ItemStack(var5), var6);
    }

    public AchievementStat(String var1, String var2, int var3, int var4, ItemStack var5, AchievementStat var6) {
        super(var1, new TranslatableText("achievement." + var2));
        this.icon = var5;
        this.description = "achievement." + var2 + ".desc";
        this.column = var3;
        this.row = var4;
        if (var3 < Achievements.minColumn) {
            Achievements.minColumn = var3;
        }

        if (var4 < Achievements.minRow) {
            Achievements.minRow = var4;
        }

        if (var3 > Achievements.maxColumn) {
            Achievements.maxColumn = var3;
        }

        if (var4 > Achievements.maxRow) {
            Achievements.maxRow = var4;
        }

        this.parent = var6;
    }

    public AchievementStat setLocal() {
        this.local = true;
        return this;
    }

    public AchievementStat setChallenge() {
        this.challenge = true;
        return this;
    }

    public AchievementStat register() {
        super.register();
        Achievements.ALL.add(this);
        return this;
    }

    @Override
    public boolean isAchievement() {
        return true;
    }

    @Override
    public Text getDecoratedName() {
        Text var1 = super.getDecoratedName();
        var1.getStyle().setColor(this.isChallenge() ? Formatting.DARK_PURPLE : Formatting.GREEN);
        return var1;
    }

    public AchievementStat setProgressType(Class var1) {
        return (AchievementStat)super.setProgressType(var1);
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return this.achievementFormatter != null ? this.achievementFormatter.format(I18n.translate(this.description)) : I18n.translate(this.description);
    }

    @Environment(EnvType.CLIENT)
    public AchievementStat setFormatter(AchievementStatFormatter var1) {
        this.achievementFormatter = var1;
        return this;
    }

    public boolean isChallenge() {
        return this.challenge;
    }
}

