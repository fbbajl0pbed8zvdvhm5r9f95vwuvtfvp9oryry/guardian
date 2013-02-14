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
        super(CreateRealmsWorldScreen.m_4026636(var1), var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.f_6945176 = var1;
    }

    @Override
    protected int size() {
        return CreateRealmsWorldScreen.m_0159315(this.f_6945176).size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
        CreateRealmsWorldScreen.m_2001122(this.f_6945176, (RealmsWorldLocationValueObject)CreateRealmsWorldScreen.m_0159315(this.f_6945176).get(var1));
        CreateRealmsWorldScreen.m_7372364(this.f_6945176).message = Language.getInstance().translate("gui.done");
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((RealmsWorldLocationValueObject)CreateRealmsWorldScreen.m_0159315(this.f_6945176).get(var1))
            .locationName
            .equals(CreateRealmsWorldScreen.m_7174301(this.f_6945176).locationName);
    }

    @Override
    protected int getHeight() {
        return this.size() * 18;
    }

    @Override
    protected void renderBackground() {
        this.f_6945176.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        CreateRealmsWorldScreen.m_9800526(this.f_6945176).setBidirectional(true);
        int var10003 = this.f_6945176.width / 2;
        this.f_6945176
            .drawCenteredString(
                CreateRealmsWorldScreen.m_6165954(this.f_6945176),
                ((RealmsWorldLocationValueObject)CreateRealmsWorldScreen.m_0159315(this.f_6945176).get(var1)).locationName,
                var10003,
                var3 + 1,
                16777215
            );
    }
}

