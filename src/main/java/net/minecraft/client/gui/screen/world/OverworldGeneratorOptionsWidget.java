package net.minecraft.client.gui.screen.world;

import com.google.common.base.MoreObjects;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Int2ObjectHashMap;

@Environment(EnvType.CLIENT)
public final class OverworldGeneratorOptionsWidget extends EntryListWidget<OverworldGeneratorOptionsWidget.GeneratorOptionsEntry> {
    private final Int2ObjectHashMap<GuiEventListener> elements = new Int2ObjectHashMap<>();
    private final List<TextFieldWidget> textFields = Lists.newArrayList();
    private final OverworldGeneratorOptionsWidget.GeneratorOption[][] options;
    private int page;
    private final OverworldGeneratorOptionsWidget.Controller controller;
    @Nullable
    private GuiEventListener selected;

    public OverworldGeneratorOptionsWidget(
        Minecraft minecraft,
        int i,
        int j,
        int k,
        int l,
        int m,
        OverworldGeneratorOptionsWidget.Controller controller,
        OverworldGeneratorOptionsWidget.GeneratorOption[]... generatorOptions
    ) {
        super(minecraft, i, j, k, l, m);
        this.controller = controller;
        this.options = generatorOptions;
        this.centerAlongY = false;
        this.init();
        this.buildPage();
    }

    private void init() {
        for (OverworldGeneratorOptionsWidget.GeneratorOption[] generatorOptions : this.options) {
            for (int i = 0; i < generatorOptions.length; i += 2) {
                OverworldGeneratorOptionsWidget.GeneratorOption generatorOption = generatorOptions[i];
                OverworldGeneratorOptionsWidget.GeneratorOption generatorOption2 = i < generatorOptions.length - 1 ? generatorOptions[i + 1] : null;
                GuiEventListener guiEventListener = this.createElement(generatorOption, 0, generatorOption2 == null);
                GuiEventListener guiEventListener2 = this.createElement(generatorOption2, 160, generatorOption == null);
                OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = new OverworldGeneratorOptionsWidget.GeneratorOptionsEntry(
                    guiEventListener, guiEventListener2
                );
                this.add(generatorOptionsEntry);
                if (generatorOption != null && guiEventListener != null) {
                    this.elements.put(generatorOption.getId(), guiEventListener);
                    if (guiEventListener instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)guiEventListener);
                    }
                }

                if (generatorOption2 != null && guiEventListener2 != null) {
                    this.elements.put(generatorOption2.getId(), guiEventListener2);
                    if (guiEventListener2 instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)guiEventListener2);
                    }
                }
            }
        }
    }

    private void buildPage() {
        this.clear();

        for (int i = 0; i < this.options[this.page].length; i += 2) {
            OverworldGeneratorOptionsWidget.GeneratorOption generatorOption = this.options[this.page][i];
            OverworldGeneratorOptionsWidget.GeneratorOption generatorOption2 = i < this.options[this.page].length - 1 ? this.options[this.page][i + 1] : null;
            GuiEventListener guiEventListener = this.elements.get(generatorOption.getId());
            GuiEventListener guiEventListener2 = generatorOption2 != null ? this.elements.get(generatorOption2.getId()) : null;
            OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = new OverworldGeneratorOptionsWidget.GeneratorOptionsEntry(
                guiEventListener, guiEventListener2
            );
            this.add(generatorOptionsEntry);
        }
    }

    public void selectPage(int i) {
        if (i != this.page) {
            int j = this.page;
            this.page = i;
            this.buildPage();
            this.changePage(j, i);
            this.scrollAmount = 0.0;
        }
    }

    public int getPage() {
        return this.page;
    }

    public int getOptionCount() {
        return this.options.length;
    }

    public GuiEventListener getSelected() {
        if (this.selected == null) {
            this.selected = this.children().get(0).selected;
        }

        return this.selected;
    }

    public void prevPage() {
        if (this.page > 0) {
            this.selectPage(this.page - 1);
        }
    }

    public void nextPage() {
        if (this.page < this.options.length - 1) {
            this.selectPage(this.page + 1);
        }
    }

    public GuiEventListener getElement(int i) {
        return this.elements.get(i);
    }

    private void changePage(int i, int j) {
        for (OverworldGeneratorOptionsWidget.GeneratorOption generatorOption : this.options[i]) {
            if (generatorOption != null) {
                this.setVisible(this.elements.get(generatorOption.getId()), false);
            }
        }

        for (OverworldGeneratorOptionsWidget.GeneratorOption generatorOption2 : this.options[j]) {
            if (generatorOption2 != null) {
                this.setVisible(this.elements.get(generatorOption2.getId()), true);
            }
        }
    }

    private void setVisible(GuiEventListener guiEventListener, boolean bl) {
        if (guiEventListener instanceof ButtonWidget) {
            ((ButtonWidget)guiEventListener).visible = bl;
        } else if (guiEventListener instanceof TextFieldWidget) {
            ((TextFieldWidget)guiEventListener).setVisible(bl);
        } else if (guiEventListener instanceof LabelWidget) {
            ((LabelWidget)guiEventListener).visible = bl;
        }
    }

    @Nullable
    private GuiEventListener createElement(@Nullable OverworldGeneratorOptionsWidget.GeneratorOption generatorOption, int i, boolean bl) {
        if (generatorOption instanceof OverworldGeneratorOptionsWidget.NumberOption) {
            return this.createSlider(this.width / 2 - 155 + i, 0, (OverworldGeneratorOptionsWidget.NumberOption)generatorOption);
        } else if (generatorOption instanceof OverworldGeneratorOptionsWidget.ToggleOption) {
            return this.createToggle(this.width / 2 - 155 + i, 0, (OverworldGeneratorOptionsWidget.ToggleOption)generatorOption);
        } else if (generatorOption instanceof OverworldGeneratorOptionsWidget.TextOption) {
            return this.createTextField(this.width / 2 - 155 + i, 0, (OverworldGeneratorOptionsWidget.TextOption)generatorOption);
        } else {
            return generatorOption instanceof OverworldGeneratorOptionsWidget.Label
                ? this.createLabel(this.width / 2 - 155 + i, 0, (OverworldGeneratorOptionsWidget.Label)generatorOption, bl)
                : null;
        }
    }

    public void m_46820690(boolean bl) {
        for (OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry : this.children()) {
            if (generatorOptionsEntry.left instanceof ButtonWidget) {
                ((ButtonWidget)generatorOptionsEntry.left).active = bl;
            }

            if (generatorOptionsEntry.right instanceof ButtonWidget) {
                ((ButtonWidget)generatorOptionsEntry.right).active = bl;
            }
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.getSelected();
        boolean bl = super.mouseClicked(d, e, i);
        int j = this.getEntryAt(d, e);
        if (j >= 0) {
            OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = this.children().get(j);
            if (this.selected != generatorOptionsEntry.selected && this.selected instanceof TextFieldWidget) {
                ((TextFieldWidget)this.selected).setFocused(false);
            }

            this.selected = generatorOptionsEntry.selected;
            return true;
        } else {
            return bl;
        }
    }

    private GeneratorOptionSlider createSlider(int i, int j, OverworldGeneratorOptionsWidget.NumberOption numberOption) {
        GeneratorOptionSlider generatorOptionSlider = new GeneratorOptionSlider(
            this.controller,
            numberOption.getId(),
            i,
            j,
            numberOption.getMessage(),
            numberOption.getMin(),
            numberOption.getMax(),
            numberOption.getDefaultValue(),
            numberOption.getFormatter()
        );
        generatorOptionSlider.visible = numberOption.isVisible();
        return generatorOptionSlider;
    }

    private GeneratorOptionToggle createToggle(int i, int j, OverworldGeneratorOptionsWidget.ToggleOption toggleOption) {
        GeneratorOptionToggle generatorOptionToggle = new GeneratorOptionToggle(
            this.controller, toggleOption.getId(), i, j, toggleOption.getMessage(), toggleOption.getDefaultValue()
        );
        generatorOptionToggle.visible = toggleOption.isVisible();
        return generatorOptionToggle;
    }

    private TextFieldWidget createTextField(int i, int j, OverworldGeneratorOptionsWidget.TextOption textOption) {
        TextFieldWidget textFieldWidget = new TextFieldWidget(textOption.getId(), this.minecraft.textRenderer, i, j, 150, 20);
        textFieldWidget.setText(textOption.getMessage());
        textFieldWidget.setResponder(this.controller::setValue);
        textFieldWidget.setVisible(textOption.isVisible());
        textFieldWidget.setFilter(textOption.getValidator());
        return textFieldWidget;
    }

    private LabelWidget createLabel(int i, int j, OverworldGeneratorOptionsWidget.Label label, boolean bl) {
        LabelWidget labelWidget;
        if (bl) {
            labelWidget = new LabelWidget(this.minecraft.textRenderer, label.getId(), i, j, this.width - i * 2, 20, -1);
        } else {
            labelWidget = new LabelWidget(this.minecraft.textRenderer, label.getId(), i, j, 150, 20, -1);
        }

        labelWidget.visible = label.isVisible();
        labelWidget.add(label.getMessage());
        labelWidget.setCentered();
        return labelWidget;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        this.getSelected();
        if (this.selected instanceof TextFieldWidget) {
            TextFieldWidget textFieldWidget = (TextFieldWidget)this.selected;
            if (Screen.isPaste(i)) {
                String string = this.minecraft.keyboardHandler.getClipboard();
                String[] strings = string.split(";");
                int l = this.textFields.indexOf(this.selected);
                int m = l;

                for (String string2 : strings) {
                    TextFieldWidget textFieldWidget2 = this.textFields.get(m);
                    textFieldWidget2.setText(string2);
                    textFieldWidget2.onTextChanged(textFieldWidget2.getId(), string2);
                    if (m == this.textFields.size() - 1) {
                        m = 0;
                    } else {
                        m++;
                    }

                    if (m == l) {
                        break;
                    }
                }

                return true;
            }

            if (i == 258) {
                textFieldWidget.setFocused(false);
                int n = this.textFields.indexOf(this.selected);
                if (Screen.isShiftDown()) {
                    if (n == 0) {
                        n = this.textFields.size() - 1;
                    } else {
                        n--;
                    }
                } else if (n == this.textFields.size() - 1) {
                    n = 0;
                } else {
                    n++;
                }

                this.selected = this.textFields.get(n);
                textFieldWidget = (TextFieldWidget)this.selected;
                textFieldWidget.setFocused(true);
                int o = textFieldWidget.y + this.entryHeight;
                int p = textFieldWidget.y;
                if (o > this.maxY) {
                    this.scrollAmount = this.scrollAmount + (o - this.maxY);
                } else if (p < this.minY) {
                    this.scrollAmount = p;
                }

                return true;
            }
        }

        return this.selected.keyPressed(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.getSelected().charTyped(c, i);
    }

    @Override
    public int getRowWidth() {
        return 400;
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 32;
    }

    @Environment(EnvType.CLIENT)
    public interface Controller {
        void setValue(int i, boolean bl);

        void setValue(int i, double d);

        void setValue(int i, String string);
    }

    @Environment(EnvType.CLIENT)
    public static class GeneratorOption {
        private final int id;
        private final String message;
        private final boolean visible;

        public GeneratorOption(int i, String string, boolean bl) {
            this.id = i;
            this.message = string;
            this.visible = bl;
        }

        public int getId() {
            return this.id;
        }

        public String getMessage() {
            return this.message;
        }

        public boolean isVisible() {
            return this.visible;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class GeneratorOptionsEntry extends EntryListWidget.Entry<OverworldGeneratorOptionsWidget.GeneratorOptionsEntry> {
        @Nullable
        private final GuiEventListener left;
        @Nullable
        private final GuiEventListener right;
        private GuiEventListener selected;

        public GeneratorOptionsEntry(@Nullable GuiEventListener guiEventListener, @Nullable GuiEventListener guiEventListener2) {
            this.left = guiEventListener;
            this.right = guiEventListener2;
            this.selected = guiEventListener;
        }

        public GuiEventListener getLeft() {
            return this.left;
        }

        public GuiEventListener getRight() {
            return this.right;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            this.renderOption(this.left, this.getY(), k, l, false, f);
            this.renderOption(this.right, this.getY(), k, l, false, f);
        }

        private void renderOption(GuiEventListener guiEventListener, int i, int j, int k, boolean bl, float f) {
            if (guiEventListener != null) {
                if (guiEventListener instanceof ButtonWidget) {
                    this.renderButton((ButtonWidget)guiEventListener, i, j, k, bl, f);
                } else if (guiEventListener instanceof TextFieldWidget) {
                    this.renderTextField((TextFieldWidget)guiEventListener, i, j, k, bl, f);
                } else if (guiEventListener instanceof LabelWidget) {
                    this.renderLabel((LabelWidget)guiEventListener, i, j, k, bl, f);
                }
            }
        }

        private void renderButton(ButtonWidget buttonWidget, int i, int j, int k, boolean bl, float f) {
            buttonWidget.y = i;
            if (!bl) {
                buttonWidget.render(j, k, f);
            }
        }

        private void renderTextField(TextFieldWidget textFieldWidget, int i, int j, int k, boolean bl, float f) {
            textFieldWidget.y = i;
            if (!bl) {
                textFieldWidget.render(j, k, f);
            }
        }

        private void renderLabel(LabelWidget labelWidget, int i, int j, int k, boolean bl, float f) {
            labelWidget.y = i;
            if (!bl) {
                labelWidget.render(j, k, f);
            }
        }

        @Override
        public void renderOutOfBounds(float f) {
            this.renderOption(this.left, this.getY(), 0, 0, true, f);
            this.renderOption(this.right, this.getY(), 0, 0, true, f);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (this.mouseClicked(this.left, d, e, i)) {
                this.selected = this.left;
                return true;
            } else if (this.mouseClicked(this.right, d, e, i)) {
                this.selected = this.right;
                return true;
            } else {
                return false;
            }
        }

        private boolean mouseClicked(GuiEventListener guiEventListener, double d, double e, int i) {
            return guiEventListener != null && guiEventListener.mouseClicked(d, e, i);
        }

        @Override
        public boolean mouseReleased(double d, double e, int i) {
            return this.mouseReleased(this.left, d, e, i) || this.mouseReleased(this.right, d, e, i);
        }

        private boolean mouseReleased(GuiEventListener guiEventListener, double d, double e, int i) {
            return guiEventListener != null && guiEventListener.mouseReleased(d, e, i);
        }

        @Override
        public boolean mouseDragged(double d, double e, int i, double f, double g) {
            return this.selected != null && this.selected.mouseDragged(d, e, i, f, g);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Label extends OverworldGeneratorOptionsWidget.GeneratorOption {
        public Label(int i, String string, boolean bl) {
            super(i, string, bl);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class NumberOption extends OverworldGeneratorOptionsWidget.GeneratorOption {
        private final GeneratorOptionSlider.ValueFormatter formatter;
        private final float min;
        private final float max;
        private final float defaultValue;

        public NumberOption(int i, String string, boolean bl, GeneratorOptionSlider.ValueFormatter valueFormatter, float f, float g, float h) {
            super(i, string, bl);
            this.formatter = valueFormatter;
            this.min = f;
            this.max = g;
            this.defaultValue = h;
        }

        public GeneratorOptionSlider.ValueFormatter getFormatter() {
            return this.formatter;
        }

        public float getMin() {
            return this.min;
        }

        public float getMax() {
            return this.max;
        }

        public float getDefaultValue() {
            return this.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TextOption extends OverworldGeneratorOptionsWidget.GeneratorOption {
        private final Predicate<String> validator;

        public TextOption(int i, String string, boolean bl, Predicate<String> predicate) {
            super(i, string, bl);
            this.validator = MoreObjects.firstNonNull(predicate, Predicates.alwaysTrue());
        }

        public Predicate<String> getValidator() {
            return this.validator;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ToggleOption extends OverworldGeneratorOptionsWidget.GeneratorOption {
        private final boolean defaultValue;

        public ToggleOption(int i, String string, boolean bl, boolean bl2) {
            super(i, string, bl);
            this.defaultValue = bl2;
        }

        public boolean getDefaultValue() {
            return this.defaultValue;
        }
    }
}

