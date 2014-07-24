package net.minecraft.text;

import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.MinecraftServer;

public class ScoreText extends BaseText {
    private final String owner;
    private final String objective;
    private String value = "";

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

    public void setValue(String var1) {
        this.value = var1;
    }

    @Override
    public String getContent() {
        MinecraftServer var1 = MinecraftServer.getInstance();
        if (var1 != null && var1.hasGameDirectory() && StringUtils.isStringEmpty(this.value)) {
            Scoreboard var2 = var1.getWorld(0).getScoreboard();
            ScoreboardObjective var3 = var2.getObjective(this.objective);
            if (var2.hasScore(this.owner, var3)) {
                ScoreboardScore var4 = var2.getScore(this.owner, var3);
                this.setValue(String.format("%d", var4.get()));
            } else {
                this.value = "";
            }
        }

        return this.value;
    }

    public ScoreText copy() {
        ScoreText var1 = new ScoreText(this.owner, this.objective);
        var1.setValue(this.value);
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
        return "ScoreComponent{name='"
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

