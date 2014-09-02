package net.minecraft.client.gui.hud.spectator;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2331;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.SpectatorHud;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class TeamTeleportSpectatorMenu implements SpectatorMenuCommandGroup, SpectatorMenuCommand {
    private final List commands = Lists.newArrayList();

    public TeamTeleportSpectatorMenu() {
        MinecraftClient var1 = MinecraftClient.getInstance();

        for (Team var3 : var1.world.getScoreboard().getTeams()) {
            this.commands.add(new class_2331(this, var3));
        }
    }

    @Override
    public List getCommands() {
        return this.commands;
    }

    @Override
    public Text getPrompt() {
        return new LiteralText("Select a team to teleport to");
    }

    @Override
    public void use(SpectatorMenu var1) {
        var1.selectElement(this);
    }

    @Override
    public Text getName() {
        return new LiteralText("Teleport to team member");
    }

    @Override
    public void renderIcon(float var1, int var2) {
        MinecraftClient.getInstance().getTextureManager().bindTexture(SpectatorHud.SPECTATOR_TEXTURE);
        DrawableHelper.drawTexture(0, 0, 16.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        for (SpectatorMenuCommand var2 : this.commands) {
            if (var2.isEnabled()) {
                return true;
            }
        }

        return false;
    }
}

