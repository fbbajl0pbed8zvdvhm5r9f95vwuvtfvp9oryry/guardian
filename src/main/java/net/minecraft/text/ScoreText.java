package net.minecraft.text;

import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.MinecraftServer;

public class ScoreText extends BaseText {
    private final String owner;
    private final String objective;

    public ScoreText(String var1, String var2) {
        this.owner = var1;
        this.objective = var2;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getObjective() {
        return this.objective;
    }

    @Override
    public String getContent() {
        Scoreboard var1 = MinecraftServer.getInstance().getWorld(0).getScoreboard();
        ScoreboardObjective var2 = var1.getObjective(this.objective);
        if (var1.hasScore(this.owner, var2)) {
            ScoreboardScore var3 = var1.getScore(this.owner, var2);
            return String.format("%d", var3.get());
        } else {
            return "?";
        }
    }

    public ScoreText copy() {
        ScoreText var1 = new ScoreText(this.owner, this.objective);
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
        return this.owner.equals(var2.owner) && this.objective.equals(var2.objective) && super.equals(var1);
    }

    @Override
    public String toString() {
        return "TextComponent{name='"
            + this.owner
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

