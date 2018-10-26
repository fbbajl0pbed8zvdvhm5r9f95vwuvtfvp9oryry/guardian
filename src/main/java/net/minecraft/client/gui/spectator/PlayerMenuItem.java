package net.minecraft.client.gui.spectator;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerSpectateC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class PlayerMenuItem implements SpectatorMenuItem {
    private final GameProfile profile;
    private final Identifier texture;

    public PlayerMenuItem(GameProfile gameProfile) {
        this.profile = gameProfile;
        Minecraft minecraft = Minecraft.getInstance();
        Map<Type, MinecraftProfileTexture> map = minecraft.getSkinManager().getTextures(gameProfile);
        if (map.containsKey(Type.SKIN)) {
            this.texture = minecraft.getSkinManager().register(map.get(Type.SKIN), Type.SKIN);
        } else {
            this.texture = DefaultSkinUtils.getDefaultSkin(PlayerEntity.getUuid(gameProfile));
        }
    }

    @Override
    public void select(SpectatorMenu spectatorMenu) {
        Minecraft.getInstance().getNetworkHandler().sendPacket(new PlayerSpectateC2SPacket(this.profile.getId()));
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.profile.getName());
    }

    @Override
    public void render(float f, int i) {
        Minecraft.getInstance().getTextureManager().bind(this.texture);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, i / 255.0F);
        GuiElement.drawTexture(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
        GuiElement.drawTexture(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

