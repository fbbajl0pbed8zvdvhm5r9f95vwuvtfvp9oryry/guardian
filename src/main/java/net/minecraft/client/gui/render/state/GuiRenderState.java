package net.minecraft.client.gui.render.state;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;

@Environment(EnvType.CLIENT)
public class GuiRenderState {
    private final List<GuiElementRenderState> elementStates = new ArrayList<>();
    private final List<GuiItemRenderState> itemStates = new ArrayList<>();
    private final List<GuiTextRenderState> textStates = new ArrayList<>();
    private final List<PictureInPictureRenderState> picturesInPictureStates = new ArrayList<>();

    public void submitItem(GuiItemRenderState guiItemRenderState) {
        this.itemStates.add(guiItemRenderState);
    }

    public void submitText(GuiTextRenderState guiTextRenderState) {
        this.textStates.add(guiTextRenderState);
    }

    public void submitPicturesInPictureState(PictureInPictureRenderState pictureInPictureRenderState) {
        this.picturesInPictureStates.add(pictureInPictureRenderState);
    }

    public void submitGuiElement(GuiElementRenderState guiElementRenderState) {
        this.elementStates.add(guiElementRenderState);
    }

    public List<GuiElementRenderState> getElementStates() {
        return this.elementStates;
    }

    public List<GuiItemRenderState> getItemStates() {
        return this.itemStates;
    }

    public List<GuiTextRenderState> getTextStates() {
        return this.textStates;
    }

    public List<PictureInPictureRenderState> getPicturesInPictureStates() {
        return this.picturesInPictureStates;
    }

    public void reset() {
        this.elementStates.clear();
        this.itemStates.clear();
        this.textStates.clear();
        this.picturesInPictureStates.clear();
    }
}

