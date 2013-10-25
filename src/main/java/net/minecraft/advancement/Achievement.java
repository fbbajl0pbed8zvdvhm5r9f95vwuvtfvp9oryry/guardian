package net.minecraft.advancement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatFormatter;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;

public class Achievement extends Stat {
    public final int column;
    public final int row;
    public final Achievement parent;
    private final String translationKey;
    @Environment(EnvType.CLIENT)
    private StatFormatter statFormatter;
    public final ItemStack logo;
    private boolean challenge;

    public Achievement(String var1, String var2, int var3, int var4, Item var5, Achievement var6) {
        this(var1, var2, var3, var4, new ItemStack(var5), var6);
    }

    public Achievement(String var1, String var2, int var3, int var4, Block var5, Achievement var6) {
        this(var1, var2, var3, var4, new ItemStack(var5), var6);
    }

    public Achievement(String var1, String var2, int var3, int var4, ItemStack var5, Achievement var6) {
        super(var1, new TranslatableText("achievement." + var2));
        this.logo = var5;
        this.translationKey = "achievement." + var2 + ".desc";
        this.column = var3;
        this.row = var4;
        if (var3 < AchievementsAndCriterions.minColumn) {
            AchievementsAndCriterions.minColumn = var3;
        }

        if (var4 < AchievementsAndCriterions.minRow) {
            AchievementsAndCriterions.minRow = var4;
        }

        if (var3 > AchievementsAndCriterions.maxColumn) {
            AchievementsAndCriterions.maxColumn = var3;
        }

        if (var4 > AchievementsAndCriterions.maxRow) {
            AchievementsAndCriterions.maxRow = var4;
        }

        this.parent = var6;
    }

    public Achievement localOnly() {
        this.localOnly = true;
        return this;
    }

    public Achievement challenge() {
        this.challenge = true;
        return this;
    }

    public Achievement addStat() {
        super.addStat();
        AchievementsAndCriterions.ACHIEVEMENTS.add(this);
        return this;
    }

    @Override
    public boolean isAchievement() {
        return true;
    }

    @Override
    public Text getText() {
        Text var1 = super.getText();
        var1.getStyle().setFormatting(this.isChallenge() ? Formatting.DARK_PURPLE : Formatting.GREEN);
        return var1;
    }

    public Achievement setJsonElementProvider(Class var1) {
        return (Achievement)super.setJsonElementProvider(var1);
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return this.statFormatter != null ? this.statFormatter.format(CommonI18n.translate(this.translationKey)) : CommonI18n.translate(this.translationKey);
    }

    @Environment(EnvType.CLIENT)
    public Achievement setStatFormatter(StatFormatter var1) {
        this.statFormatter = var1;
        return this;
    }

    public boolean isChallenge() {
        return this.challenge;
    }
}

