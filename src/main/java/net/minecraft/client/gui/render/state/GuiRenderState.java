package net.minecraft.client.gui.render.state;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import org.apache.commons.lang3.mutable.MutableInt;

@Environment(EnvType.CLIENT)
public class GuiRenderState {
    private final List<GuiRenderState.Layer> rootLayers = new ArrayList<>();
    private int blurLayer = Integer.MAX_VALUE;
    private GuiRenderState.Layer currentLayer;
    private final List<GuiRenderState.Layer> checkpointStack = new ArrayList<>();
    private final Set<Object> itemModelKeys = new HashSet<>();

    public GuiRenderState() {
        this.createNewRootLayer();
    }

    public void createNewRootLayer() {
        if (!this.checkpointStack.isEmpty()) {
            throw new IllegalStateException("Checkpoint stack is not empty");
        }

        this.currentLayer = new GuiRenderState.Layer(null);
        this.rootLayers.add(this.currentLayer);
    }

    public void applyBlur() {
        if (this.blurLayer != Integer.MAX_VALUE) {
            throw new IllegalStateException("Can only blur once per frame");
        }

        this.blurLayer = this.rootLayers.size() - 1;
    }

    public void goUpLayer() {
        if (this.currentLayer.up == null) {
            this.currentLayer.up = new GuiRenderState.Layer(this.currentLayer);
        }

        this.currentLayer = this.currentLayer.up;
    }

    public void goTopLayer() {
        while (this.currentLayer.up != null) {
            this.currentLayer = this.currentLayer.up;
        }

        this.currentLayer.up = new GuiRenderState.Layer(this.currentLayer);
        this.currentLayer = this.currentLayer.up;
    }

    public void goDownLayer() {
        if (this.currentLayer.down == null) {
            this.currentLayer.down = new GuiRenderState.Layer(this.currentLayer);
        }

        this.currentLayer = this.currentLayer.down;
    }

    public void pushCheckpoint() {
        this.checkpointStack.add(this.currentLayer);
    }

    public void popCheckpoint() {
        if (this.checkpointStack.isEmpty()) {
            throw new IllegalStateException("Checkpoint stack is empty");
        }

        this.currentLayer = this.checkpointStack.removeLast();
    }

    public void popLayer() {
        if (this.currentLayer.parent == null) {
            throw new IllegalStateException("Can not back out of the root node");
        }

        this.currentLayer = this.currentLayer.parent;
    }

    public void addItem(ItemGuiElementRenderState state) {
        this.itemModelKeys.add(state.itemStackRenderState().getModelKey());
        this.currentLayer.addItem(state);
    }

    public void addText(TextGuiElementRenderState state) {
        this.currentLayer.addText(state);
    }

    public void addSpecialElement(SpecialGuiElementRenderState state) {
        this.currentLayer.addSpecialElement(state);
    }

    public void addSimpleElement(SimpleGuiElementRenderState state) {
        this.currentLayer.addSimpleElement(state);
    }

    public Set<Object> getItemModelKeys() {
        return this.itemModelKeys;
    }

    public void forEachSimpleElement(GuiRenderState.SimpleElementStateConsumer simpleElementStateConsumer, GuiRenderState.LayerFilter filter) {
        if (!this.checkpointStack.isEmpty()) {
            throw new IllegalStateException("Unused checkpoints in checkpoint stack. The GUI tree is most likely corrupted.");
        }

        MutableInt mutableInt = new MutableInt(0);
        this.forEachLayer(layer -> {
            if (layer.simpleElementRenderStates != null) {
                mutableInt.increment();
                int i = mutableInt.intValue();

                for (SimpleGuiElementRenderState simpleGuiElementRenderState : layer.simpleElementRenderStates) {
                    simpleElementStateConsumer.accept(simpleGuiElementRenderState, i);
                }
            }
        }, filter);
    }

    public void forEachItemElement(Consumer<ItemGuiElementRenderState> itemElementStateConsumer) {
        GuiRenderState.Layer layer = this.currentLayer;
        this.forEachLayer(layerx -> {
            if (layerx.itemElementRenderStates != null) {
                this.currentLayer = layerx;

                for (ItemGuiElementRenderState itemGuiElementRenderState : layerx.itemElementRenderStates) {
                    itemElementStateConsumer.accept(itemGuiElementRenderState);
                }
            }
        }, GuiRenderState.LayerFilter.ALL);
        this.currentLayer = layer;
    }

    public void forEachTextElement(Consumer<TextGuiElementRenderState> textElementStateConsumer) {
        GuiRenderState.Layer layer = this.currentLayer;
        this.forEachLayer(layerx -> {
            if (layerx.textElementRenderStates != null) {
                this.currentLayer = layerx;

                for (TextGuiElementRenderState textGuiElementRenderState : layerx.textElementRenderStates) {
                    textElementStateConsumer.accept(textGuiElementRenderState);
                }
            }
        }, GuiRenderState.LayerFilter.ALL);
        this.currentLayer = layer;
    }

    public void forEachSpecialElement(Consumer<SpecialGuiElementRenderState> specialElementStateConsumer) {
        GuiRenderState.Layer layer = this.currentLayer;
        this.forEachLayer(layerx -> {
            if (layerx.specialElementRenderStates != null) {
                this.currentLayer = layerx;

                for (SpecialGuiElementRenderState specialGuiElementRenderState : layerx.specialElementRenderStates) {
                    specialElementStateConsumer.accept(specialGuiElementRenderState);
                }
            }
        }, GuiRenderState.LayerFilter.ALL);
        this.currentLayer = layer;
    }

    public void sortSimpleElements(Comparator<SimpleGuiElementRenderState> simpleElementStateComparator) {
        this.forEachLayer(layer -> {
            if (layer.simpleElementRenderStates != null) {
                layer.simpleElementRenderStates.sort(simpleElementStateComparator);
            }
        }, GuiRenderState.LayerFilter.ALL);
    }

    private void forEachLayer(Consumer<GuiRenderState.Layer> layerConsumer, GuiRenderState.LayerFilter filter) {
        int i = 0;
        int j = this.rootLayers.size();
        if (filter == GuiRenderState.LayerFilter.BEFORE_BLUR) {
            j = Math.min(this.blurLayer, this.rootLayers.size());
        } else if (filter == GuiRenderState.LayerFilter.AFTER_BLUR) {
            i = this.blurLayer;
        }

        for (int k = i; k < j; k++) {
            GuiRenderState.Layer layer = this.rootLayers.get(k);
            this.traverseLayers(layer, layerConsumer);
        }
    }

    private void traverseLayers(GuiRenderState.Layer layer, Consumer<GuiRenderState.Layer> layerConsumer) {
        if (layer.down != null) {
            this.traverseLayers(layer.down, layerConsumer);
        }

        layerConsumer.accept(layer);
        if (layer.up != null) {
            this.traverseLayers(layer.up, layerConsumer);
        }
    }

    public void clear() {
        this.itemModelKeys.clear();
        this.rootLayers.clear();
        this.blurLayer = Integer.MAX_VALUE;
        this.createNewRootLayer();
    }

    @Environment(EnvType.CLIENT)
    static class Layer {
        @Nullable
        public final GuiRenderState.Layer parent;
        @Nullable
        public GuiRenderState.Layer up;
        @Nullable
        public GuiRenderState.Layer down;
        @Nullable
        public List<SimpleGuiElementRenderState> simpleElementRenderStates;
        @Nullable
        public List<ItemGuiElementRenderState> itemElementRenderStates;
        @Nullable
        public List<TextGuiElementRenderState> textElementRenderStates;
        @Nullable
        public List<SpecialGuiElementRenderState> specialElementRenderStates;

        Layer(@Nullable GuiRenderState.Layer parent) {
            this.parent = parent;
        }

        public void addItem(ItemGuiElementRenderState state) {
            if (this.itemElementRenderStates == null) {
                this.itemElementRenderStates = new ArrayList<>();
            }

            this.itemElementRenderStates.add(state);
        }

        public void addText(TextGuiElementRenderState state) {
            if (this.textElementRenderStates == null) {
                this.textElementRenderStates = new ArrayList<>();
            }

            this.textElementRenderStates.add(state);
        }

        public void addSpecialElement(SpecialGuiElementRenderState state) {
            if (this.specialElementRenderStates == null) {
                this.specialElementRenderStates = new ArrayList<>();
            }

            this.specialElementRenderStates.add(state);
        }

        public void addSimpleElement(SimpleGuiElementRenderState state) {
            if (this.simpleElementRenderStates == null) {
                this.simpleElementRenderStates = new ArrayList<>();
            }

            this.simpleElementRenderStates.add(state);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum LayerFilter {
        ALL,
        BEFORE_BLUR,
        AFTER_BLUR;
    }

    @Environment(EnvType.CLIENT)
    public interface SimpleElementStateConsumer {
        void accept(SimpleGuiElementRenderState simpleElementState, int depth);
    }
}

