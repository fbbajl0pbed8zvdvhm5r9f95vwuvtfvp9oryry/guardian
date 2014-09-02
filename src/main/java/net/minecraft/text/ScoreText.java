package net.minecraft.text;

import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatUtil;

public class ScoreText extends BaseText {
    private final String name;
    private final String objective;
    private String score = "";

    public ScoreText(String var1, String var2) {
        this.name = var1;
        this.objective = var2;
    }

    public String getName() {
        return this.name;
    }

    public String getObjective() {
        return this.objective;
    }

    public void setScore(String var1) {
        this.score = var1;
    }

    @Override
    public String computeValue() {
        MinecraftServer var1 = MinecraftServer.getServer();
        if (var1 != null && var1.hasGameDir() && ChatUtil.isEmpty(this.score)) {
            Scoreboard var2 = var1.getWorld(0).getScoreboard();
            ScoreboardObjective var3 = var2.getNullableObjective(this.objective);
            if (var2.playerHasObjective(this.name, var3)) {
                ScoreboardPlayerScore var4 = var2.getPlayerScore(this.name, var3);
                this.setScore(String.format("%d", var4.getScore()));
            } else {
                this.score = "";
            }
        }

        return this.score;
    }

    public ScoreText copy() {
        ScoreText var1 = new ScoreText(this.name, this.objective);
        var1.setScore(this.score);
        var1.setStyle(this.getStyle().deepCopy());

        for (Text var3 : this.getSiblings()) {
            var1.append(var3.copy());
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof ScoreText)) {
            return false;
        }

        ScoreText var2 = (ScoreText)var1;
        return this.name.equals(var2.name) && this.objective.equals(var2.objective) && super.equals(var1);
    }

    @Override
    public String toString() {
        return "ScoreComponent{name='"
            + this.name
            + '\''
            + "objective='"
            + this.objective
            + '\''
            + ", siblings="
            + this.siblings
            + ", style="
            + this.getStyle()
            + '}';
    }
}

