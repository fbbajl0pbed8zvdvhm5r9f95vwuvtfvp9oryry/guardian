package net.minecraft.scoreboard.team;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;

public class Team extends AbstractTeam {
    private final Scoreboard scoreboard;
    private final String name;
    private final Set<String> members = Sets.newHashSet();
    private String displayName;
    private Text prefix = new LiteralText("");
    private Text suffix = new LiteralText("");
    private boolean allowFriendlyFire = true;
    private boolean showFriendlyInvisibles = true;
    private AbstractTeam.Visibility nameTagVisibility = AbstractTeam.Visibility.ALWAYS;
    private AbstractTeam.Visibility deathMessageVisibility = AbstractTeam.Visibility.ALWAYS;
    private Formatting color = Formatting.RESET;
    private AbstractTeam.CollisionRule collisionRule = AbstractTeam.CollisionRule.ALWAYS;

    public Team(Scoreboard scoreboard, String string) {
        this.scoreboard = scoreboard;
        this.name = string;
        this.displayName = string;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public Text getDecoratedDisplayName() {
        Text text = TextUtils.wrapInSquareBrackets(new LiteralText(this.displayName));
        text.getStyle().setInsertion(this.name);
        text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText(this.name)));
        if (this.color != Formatting.RESET) {
            text.getStyle().setColor(this.getColor());
        }

        return text;
    }

    public void setDisplayName(String string) {
        if (string == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }

        this.displayName = string;
        this.scoreboard.onTeamUpdated(this);
    }

    public void setPrefix(@Nullable Text text) {
        this.prefix = text == null ? new LiteralText("") : text.copy();
        this.scoreboard.onTeamUpdated(this);
    }

    public Text getPrefix() {
        return this.prefix;
    }

    public void setSuffix(@Nullable Text text) {
        this.suffix = text == null ? new LiteralText("") : text.copy();
        this.scoreboard.onTeamUpdated(this);
    }

    public Text getSuffix() {
        return this.suffix;
    }

    @Override
    public Collection<String> getMembers() {
        return this.members;
    }

    @Override
    public Text getMemberDisplayName(Text text) {
        Text text2 = text.copy();
        Text text3 = new LiteralText("");
        if (this.color != Formatting.RESET) {
            text2.getStyle().setColor(this.color);
            text3.getStyle().setColor(this.color);
        }

        text3.append(this.prefix);
        text3.append(text2);
        text3.append(this.suffix);
        return text3;
    }

    public static Text getMemberDisplayName(@Nullable AbstractTeam abstractTeam, Text text) {
        return abstractTeam == null ? text.copy() : abstractTeam.getMemberDisplayName(text);
    }

    @Override
    public boolean allowFriendlyFire() {
        return this.allowFriendlyFire;
    }

    public void setShowFriendlyInvisibles(boolean bl) {
        this.allowFriendlyFire = bl;
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
    public boolean showFriendlyInvisibles() {
        return this.showFriendlyInvisibles;
    }

    public void setAllowFriendlyFire(boolean bl) {
        this.showFriendlyInvisibles = bl;
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
    public AbstractTeam.Visibility getNameTagVisibility() {
        return this.nameTagVisibility;
    }

    @Override
    public AbstractTeam.Visibility getDeathMessageVisibility() {
        return this.deathMessageVisibility;
    }

    public void setNameTagVisibility(AbstractTeam.Visibility visibility) {
        this.nameTagVisibility = visibility;
        this.scoreboard.onTeamUpdated(this);
    }

    public void setDeathMessageVisibility(AbstractTeam.Visibility visibility) {
        this.deathMessageVisibility = visibility;
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
    public AbstractTeam.CollisionRule getCollisionRule() {
        return this.collisionRule;
    }

    public void setCollisionRule(AbstractTeam.CollisionRule collisionRule) {
        this.collisionRule = collisionRule;
        this.scoreboard.onTeamUpdated(this);
    }

    public int packFriendlyFlags() {
        int i = 0;
        if (this.allowFriendlyFire()) {
            i |= 1;
        }

        if (this.showFriendlyInvisibles()) {
            i |= 2;
        }

        return i;
    }

    @Environment(EnvType.CLIENT)
    public void unpackFriendlyFlags(int i) {
        this.setShowFriendlyInvisibles((i & 1) > 0);
        this.setAllowFriendlyFire((i & 2) > 0);
    }

    public void setColor(Formatting formatting) {
        this.color = formatting;
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
    public Formatting getColor() {
        return this.color;
    }
}

