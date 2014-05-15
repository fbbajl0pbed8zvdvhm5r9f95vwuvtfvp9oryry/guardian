package net.minecraft.client.gui.spectator;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class TeleportToTeamCategory implements SpectatorMenuCategory, SpectatorMenuItem {
    private final List items = Lists.newArrayList();

    public TeleportToTeamCategory() {
        Minecraft var1 = Minecraft.getInstance();

        for (Team var3 : var1.world.getScoreboard().getTeams()) {
            this.items.add(new TeleportToTeamCategory__TeamMenuItem(this, var3));
        }
    }

    @Override
    public List getItems() {
        return this.items;
    }

    @Override
    public Text getPrompt() {
        return new LiteralText("Select a team to teleport to");
    }

    @Override
    public void select(SpectatorMenu var1) {
        var1.setCategory(this);
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText("Teleport to team member");
    }

    @Override
    public void render(float var1, int var2) {
        Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
        GuiElement.drawTexture(0, 0, 16.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        for (SpectatorMenuItem var2 : this.items) {
            if (var2.isEnabled()) {
                return true;
            }
        }

        return false;
    }
}

