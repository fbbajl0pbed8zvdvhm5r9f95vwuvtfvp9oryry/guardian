package net.minecraft.stat.achievement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatProgress;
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

    public AchievementStat(String string, String string2, int i, int j, Item item, AchievementStat achievementStat) {
        this(string, string2, i, j, new ItemStack(item), achievementStat);
    }

    public AchievementStat(String string, String string2, int i, int j, Block block, AchievementStat achievementStat) {
        this(string, string2, i, j, new ItemStack(block), achievementStat);
    }

    public AchievementStat(String string, String string2, int i, int j, ItemStack itemStack, AchievementStat achievementStat) {
        super(string, new TranslatableText("achievement." + string2));
        this.icon = itemStack;
        this.description = "achievement." + string2 + ".desc";
        this.column = i;
        this.row = j;
        if (i < Achievements.minColumn) {
            Achievements.minColumn = i;
        }

        if (j < Achievements.minRow) {
            Achievements.minRow = j;
        }

        if (i > Achievements.maxColumn) {
            Achievements.maxColumn = i;
        }

        if (j > Achievements.maxRow) {
            Achievements.maxRow = j;
        }

        this.parent = achievementStat;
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
        Text text = super.getDecoratedName();
        text.getStyle().setColor(this.isChallenge() ? Formatting.DARK_PURPLE : Formatting.GREEN);
        return text;
    }

    public AchievementStat setProgressType(Class<? extends StatProgress> class_) {
        return (AchievementStat)super.setProgressType(class_);
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return this.achievementFormatter != null ? this.achievementFormatter.format(I18n.translate(this.description)) : I18n.translate(this.description);
    }

    @Environment(EnvType.CLIENT)
    public AchievementStat setFormatter(AchievementStatFormatter achievementStatFormatter) {
        this.achievementFormatter = achievementStatFormatter;
        return this;
    }

    public boolean isChallenge() {
        return this.challenge;
    }
}

