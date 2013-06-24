package net.minecraft.client.gui.screen.world;

import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.storage.WorldSaveInfo;

@Environment(EnvType.CLIENT)
class SelectWorldScreen__WorldListWidget extends ListWidget {
    public SelectWorldScreen__WorldListWidget(SelectWorldScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 32, var1.height - 64, 36);
        this.parent = var1;
    }

    @Override
    protected int size() {
        return SelectWorldScreen.getSaves(this.parent).size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
        SelectWorldScreen.setSelectedWorldId(this.parent, var1);
        boolean var3 = SelectWorldScreen.getSelectedWorldId(this.parent) >= 0 && SelectWorldScreen.getSelectedWorldId(this.parent) < this.size();
        SelectWorldScreen.getPlaySelectedWorldButton(this.parent).active = var3;
        SelectWorldScreen.getDeleteWorldButton(this.parent).active = var3;
        SelectWorldScreen.getRenameWorldButton(this.parent).active = var3;
        SelectWorldScreen.getRecreateWorldButton(this.parent).active = var3;
        if (var2 && var3) {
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
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        WorldSaveInfo var6 = (WorldSaveInfo)SelectWorldScreen.getSaves(this.parent).get(var1);
        String var7 = var6.getName();
        if (var7 == null || MathHelper.isEmpty(var7)) {
            var7 = SelectWorldScreen.getWorldText(this.parent) + " " + (var1 + 1);
        }

        String var8 = var6.getSaveName();
        var8 = var8 + " (" + SelectWorldScreen.getDateFormat(this.parent).format(new Date(var6.getLastPlayed()));
        var8 = var8 + ")";
        String var9 = "";
        if (var6.isSameVersion()) {
            var9 = SelectWorldScreen.getConversionText(this.parent) + " " + var9;
        } else {
            var9 = SelectWorldScreen.getGameModeTexts(this.parent)[var6.getGameMode().getId()];
            if (var6.isHardcore()) {
                var9 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
            }

            if (var6.areCheatsEnabled()) {
                var9 = var9 + ", " + I18n.translate("selectWorld.cheats");
            }
        }

        this.parent.drawString(this.parent.textRenderer, var7, var2 + 2, var3 + 1, 16777215);
        this.parent.drawString(this.parent.textRenderer, var8, var2 + 2, var3 + 12, 8421504);
        this.parent.drawString(this.parent.textRenderer, var9, var2 + 2, var3 + 12 + 10, 8421504);
    }
}

