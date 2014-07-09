package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class CustomizeWorldPresetsScreen__PresetsWidget extends ListWidget {
    public int selected;

    public CustomizeWorldPresetsScreen__PresetsWidget(CustomizeWorldPresetsScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 80, var1.height - 32, 38);
        this.f_08666951 = var1;
        this.selected = -1;
    }

    @Override
    protected int size() {
        return CustomizeWorldPresetsScreen.m_24257657().size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.selected = var1;
        this.f_08666951.updateButtons();
        CustomizeWorldPresetsScreen.m_59215590(this.f_08666951)
            .setText(
                ((CustomizeWorldPresetsScreen__CustomWorldPreset)CustomizeWorldPresetsScreen.m_24257657()
                        .get(CustomizeWorldPresetsScreen.m_08408408(this.f_08666951).selected))
                    .generatorOptions
                    .toString()
            );
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.selected;
    }

    @Override
    protected void renderBackground() {
    }

    private void renderEntry(int var1, int var2, Identifier var3) {
        int var4 = var1 + 5;
        int var5 = var2;
        CustomizeWorldPresetsScreen.m_76492296(this.f_08666951, var4 - 1, var4 + 32, var5 - 1, -2039584);
        CustomizeWorldPresetsScreen.m_89672532(this.f_08666951, var4 - 1, var4 + 32, var5 + 32, -6250336);
        CustomizeWorldPresetsScreen.m_89620020(this.f_08666951, var4 - 1, var5 - 1, var5 + 32, -2039584);
        CustomizeWorldPresetsScreen.m_85526398(this.f_08666951, var4 + 32, var5 - 1, var5 + 32, -6250336);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(var3);
        byte var6 = 32;
        byte var7 = 32;
        Tesselator var8 = Tesselator.getInstance();
        BufferBuilder var9 = var8.getBuffer();
        var9.begin();
        var9.vertex(var4 + 0, var5 + 32, 0.0, 0.0, 1.0);
        var9.vertex(var4 + 32, var5 + 32, 0.0, 1.0, 1.0);
        var9.vertex(var4 + 32, var5 + 0, 0.0, 1.0, 0.0);
        var9.vertex(var4 + 0, var5 + 0, 0.0, 0.0, 0.0);
        var8.end();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        CustomizeWorldPresetsScreen__CustomWorldPreset var7 = (CustomizeWorldPresetsScreen__CustomWorldPreset)CustomizeWorldPresetsScreen.m_24257657()
            .get(var1);
        this.renderEntry(var2, var3, var7.iconLocation);
        this.f_08666951.textRenderer.draw(var7.name, var2 + 32 + 10, var3 + 14, 16777215);
    }
}

