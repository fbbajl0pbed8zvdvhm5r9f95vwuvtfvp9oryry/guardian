package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.realms.dto.RealmsWorldLocationValueObject;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
class CreateRealmsWorldScreen__WorldList extends ListWidget {
    public CreateRealmsWorldScreen__WorldList(CreateRealmsWorldScreen var1) {
        super(CreateRealmsWorldScreen.m_16073399(var1), var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.f_06147367 = var1;
    }

    @Override
    protected int size() {
        return CreateRealmsWorldScreen.m_06418233(this.f_06147367).size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
        CreateRealmsWorldScreen.m_49089139(this.f_06147367, (RealmsWorldLocationValueObject)CreateRealmsWorldScreen.m_06418233(this.f_06147367).get(var1));
        CreateRealmsWorldScreen.m_60459613(this.f_06147367).message = Language.getInstance().translate("gui.done");
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((RealmsWorldLocationValueObject)CreateRealmsWorldScreen.m_06418233(this.f_06147367).get(var1))
            .name
            .equals(CreateRealmsWorldScreen.m_34518839(this.f_06147367).name);
    }

    @Override
    protected int getHeight() {
        return this.size() * 18;
    }

    @Override
    protected void renderBackground() {
        this.f_06147367.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        CreateRealmsWorldScreen.m_88730032(this.f_06147367).setBidirectional(true);
        int var10003 = this.f_06147367.width / 2;
        this.f_06147367
            .drawCenteredString(
                CreateRealmsWorldScreen.m_56218068(this.f_06147367),
                ((RealmsWorldLocationValueObject)CreateRealmsWorldScreen.m_06418233(this.f_06147367).get(var1)).name,
                var10003,
                var3 + 1,
                16777215
            );
    }
}

