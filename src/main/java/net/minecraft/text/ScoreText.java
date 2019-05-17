package net.minecraft.text;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.command.argument.EntitySelectorParser;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.unmapped.C_38850284;

public class ScoreText extends BaseText implements C_38850284 {
    private final String owner;
    @Nullable
    private final EntitySelector selector;
    private final String objective;
    private String value = "";

    public ScoreText(String string, String string2) {
        this.owner = string;
        this.objective = string2;
        EntitySelector entitySelector = null;

        try {
            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(string));
            entitySelector = entitySelectorParser.parse();
        } catch (CommandSyntaxException var5) {
        }

        this.selector = entitySelector;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getObjective() {
        return this.objective;
    }

    public void setValue(String string) {
        this.value = string;
    }

    @Override
    public String getContent() {
        return this.value;
    }

    private void resolve(CommandSourceStack commandSourceStack) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        if (minecraftServer != null && minecraftServer.hasGameDirectory() && StringUtils.isStringEmpty(this.value)) {
            Scoreboard scoreboard = minecraftServer.getScoreboard();
            ScoreboardObjective scoreboardObjective = scoreboard.getObjective(this.objective);
            if (scoreboard.hasScore(this.owner, scoreboardObjective)) {
                ScoreboardScore scoreboardScore = scoreboard.getScore(this.owner, scoreboardObjective);
                this.setValue(String.format("%d", scoreboardScore.get()));
            } else {
                this.value = "";
            }
        }
    }

    public ScoreText copy() {
        ScoreText scoreText = new ScoreText(this.owner, this.objective);
        scoreText.setValue(this.value);
        return scoreText;
    }

    @Override
    public Text m_26995187(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int i) throws CommandSyntaxException {
        if (commandSourceStack == null) {
            return this.copy();
        }

        String string;
        if (this.selector != null) {
            List<? extends Entity> list = this.selector.findEntities(commandSourceStack);
            if (list.isEmpty()) {
                string = this.owner;
            } else {
                if (list.size() != 1) {
                    throw EntityArgument.TOO_MANY_ENTITIES_EXCEPTION.create();
                }

                string = list.get(0).getScoreboardName();
            }
        } else {
            string = this.owner;
        }

        String string5 = entity != null && string.equals("*") ? entity.getScoreboardName() : string;
        ScoreText scoreText = new ScoreText(string5, this.objective);
        scoreText.setValue(this.value);
        scoreText.resolve(commandSourceStack);
        return scoreText;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ScoreText)) {
            return false;
        }

        ScoreText scoreText = (ScoreText)object;
        return this.owner.equals(scoreText.owner) && this.objective.equals(scoreText.objective) && super.equals(object);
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

