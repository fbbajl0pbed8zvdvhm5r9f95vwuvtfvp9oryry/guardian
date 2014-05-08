package net.minecraft.client.gui.spectator;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class TeleportToTeamCategory__TeamMenuItem implements SpectatorMenuItem {
    private final Team team;
    private final Identifier textures;

    public TeleportToTeamCategory__TeamMenuItem(TeleportToTeamCategory var1, Team var2) {
        this.f_09676988 = var1;
        this.team = var2;
        ArrayList var3 = Lists.newArrayList(var2.getMembers());
        String var4 = (String)var3.get(new Random().nextInt(var3.size()));
        this.textures = ClientPlayerEntity.getSkinTextureLocation(var4);
        ClientPlayerEntity.loadSkinTexture(this.textures, var4);
    }

    @Override
    public void select(SpectatorMenu var1) {
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.team.getMembers()) {
            PlayerInfo var5 = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(var4);
            if (var5 != null) {
                var2.add(var5.getProfile());
            }
        }

        var1.setCategory(new TeleportToPlayerCategory(var2));
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.team.getDisplayName());
    }

    @Override
    public void render(int var1) {
        int var2 = -1;
        String var3 = TextRenderer.isolateFormatting(this.team.getPrefix());
        if (var3.length() >= 2) {
            var2 = Minecraft.getInstance().textRenderer.getColor(var3.charAt(1));
        }

        if (var2 >= 0) {
            GuiElement.fill(1, 1, 15, 15, var2 | var1 << 24);
        }

        Minecraft.getInstance().getTextureManager().bind(this.textures);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var1 / 255.0F);
        GuiElement.drawTexture(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
    }
}

