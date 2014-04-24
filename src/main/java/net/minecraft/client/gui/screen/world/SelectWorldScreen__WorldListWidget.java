package net.minecraft.client.gui.screen.world;

import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.storage.WorldSaveInfo;

@Environment(EnvType.CLIENT)
class SelectWorldScreen__WorldListWidget extends ListWidget {
    public SelectWorldScreen__WorldListWidget(SelectWorldScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 64, 36);
        this.parent = var1;
    }

    @Override
    protected int size() {
        return SelectWorldScreen.getSaves(this.parent).size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        SelectWorldScreen.setSelectedWorldId(this.parent, var1);
        boolean var5 = SelectWorldScreen.getSelectedWorldId(this.parent) >= 0 && SelectWorldScreen.getSelectedWorldId(this.parent) < this.size();
        SelectWorldScreen.getPlaySelectedWorldButton(this.parent).active = var5;
        SelectWorldScreen.getDeleteWorldButton(this.parent).active = var5;
        SelectWorldScreen.getRenameWorldButton(this.parent).active = var5;
        SelectWorldScreen.getRecreateWorldButton(this.parent).active = var5;
        if (var2 && var5) {
            this.parent.selectWorld(var1);
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == SelectWorldScreen.getSelectedWorldId(this.parent);
    }

    @Override
    protected int getHeight() {
        return SelectWorldScreen.getSaves(this.parent).size() * 36;
    }

    @Override
    protected void renderBackground() {
        this.parent.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        WorldSaveInfo var8 = (WorldSaveInfo)SelectWorldScreen.getSaves(this.parent).get(var1);
        String var9 = var8.getName();
        if (var9 == null || MathHelper.isEmpty(var9)) {
            var9 = SelectWorldScreen.getWorldText(this.parent) + " " + (var1 + 1);
        }

        String var10 = var8.getSaveName();
        var10 = var10 + " (" + SelectWorldScreen.getDateFormat(this.parent).format(new Date(var8.getLastPlayed()));
        var10 = var10 + ")";
        String var11 = "";
        if (var8.isSameVersion()) {
            var11 = SelectWorldScreen.getConversionText(this.parent) + " " + var11;
        } else {
            var11 = SelectWorldScreen.getGameModeTexts(this.parent)[var8.getGameMode().getId()];
            if (var8.isHardcore()) {
                var11 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
            }

            if (var8.areCheatsEnabled()) {
                var11 = var11 + ", " + I18n.translate("selectWorld.cheats");
            }
        }

        this.parent.drawString(this.parent.textRenderer, var9, var2 + 2, var3 + 1, 16777215);
        this.parent.drawString(this.parent.textRenderer, var10, var2 + 2, var3 + 12, 8421504);
        this.parent.drawString(this.parent.textRenderer, var11, var2 + 2, var3 + 12 + 10, 8421504);
    }
}

