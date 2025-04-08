package net.minecraft.client.gui.render.state;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;

@Environment(EnvType.CLIENT)
public class GuiRenderState {
    private final List<SimpleGuiElementRenderState> simpleElementRenderStates = new ArrayList<>();
    private final List<ItemGuiElementRenderState> itemRenderStates = new ArrayList<>();
    private final List<TextGuiElementRenderState> textRenderStates = new ArrayList<>();
    private final List<SpecialGuiElementRenderState> specialElementRenderStates = new ArrayList<>();

    public void addItem(ItemGuiElementRenderState state) {
        this.itemRenderStates.add(state);
    }

    public void addText(TextGuiElementRenderState state) {
        this.textRenderStates.add(state);
    }

    public void addSpecialElement(SpecialGuiElementRenderState state) {
        this.specialElementRenderStates.add(state);
    }

    public void addSimpleElement(SimpleGuiElementRenderState state) {
        this.simpleElementRenderStates.add(state);
    }

    public List<SimpleGuiElementRenderState> getSimpleElementRenderStates() {
        return this.simpleElementRenderStates;
    }

    public List<ItemGuiElementRenderState> getItemRenderStates() {
        return this.itemRenderStates;
    }

    public List<TextGuiElementRenderState> getTextRenderStates() {
        return this.textRenderStates;
    }

    public List<SpecialGuiElementRenderState> getSpecialElementRenderStates() {
        return this.specialElementRenderStates;
    }

    public void clear() {
        this.simpleElementRenderStates.clear();
        this.itemRenderStates.clear();
        this.textRenderStates.clear();
        this.specialElementRenderStates.clear();
    }
}

