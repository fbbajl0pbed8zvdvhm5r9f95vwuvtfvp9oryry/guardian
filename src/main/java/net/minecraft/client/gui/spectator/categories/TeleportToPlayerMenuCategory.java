package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.spectator.PlayerMenuItem;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuCategory;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.GameType;

@Environment(EnvType.CLIENT)
public class TeleportToPlayerMenuCategory implements SpectatorMenuCategory, SpectatorMenuItem {
    private static final Ordering<PlayerInfo> PROFILE_ORDER = Ordering.from((playerInfo, playerInfo2) -> {
        return ComparisonChain.start().compare((Comparable)playerInfo.getProfile().getId(), (Comparable)playerInfo2.getProfile().getId()).result();
    });
    private static final Component TELEPORT_TEXT = new TranslatableComponent("spectatorMenu.teleport");
    private static final Component TELEPORT_PROMPT = new TranslatableComponent("spectatorMenu.teleport.prompt");
    private final List<SpectatorMenuItem> items;

    public TeleportToPlayerMenuCategory() {
        this(PROFILE_ORDER.sortedCopy(Minecraft.getInstance().getConnection().getOnlinePlayers()));
    }

    public TeleportToPlayerMenuCategory(Collection<PlayerInfo> collection) {
        this.items = Lists.newArrayList();
        Iterator var2 = PROFILE_ORDER.sortedCopy(collection).iterator();

        while(var2.hasNext()) {
            PlayerInfo playerInfo = (PlayerInfo)var2.next();
            if (playerInfo.getGameMode() != GameType.SPECTATOR) {
                this.items.add(new PlayerMenuItem(playerInfo.getProfile()));
            }
        }

    }

    public List<SpectatorMenuItem> getItems() {
        return this.items;
    }

    public Component getPrompt() {
        return TELEPORT_PROMPT;
    }

    public void selectItem(SpectatorMenu spectatorMenu) {
        spectatorMenu.selectCategory(this);
    }

    public Component getName() {
        return TELEPORT_TEXT;
    }

    public void renderIcon(PoseStack poseStack, float f, int i) {
        RenderSystem.setShaderTexture(0, SpectatorGui.SPECTATOR_LOCATION);
        GuiComponent.blit(poseStack, 0, 0, 0.0F, 0.0F, 16, 16, 256, 256);
    }

    public boolean isEnabled() {
        return !this.items.isEmpty();
    }
}

