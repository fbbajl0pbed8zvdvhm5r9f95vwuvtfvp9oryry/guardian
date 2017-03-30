package net.minecraft.client.gui.screen.world;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Int2ObjectHashMap;

@Environment(EnvType.CLIENT)
public class OverworldGeneratorOptionsWidget extends EntryListWidget {
    private final List<OverworldGeneratorOptionsWidget.GeneratorOptionsEntry> entries = Lists.newArrayList();
    private final Int2ObjectHashMap<GuiElement> elements = new Int2ObjectHashMap<>();
    private final List<TextFieldWidget> textFields = Lists.newArrayList();
    private final OverworldGeneratorOptionsWidget.GeneratorOption[][] options;
    private int page;
    private final OverworldGeneratorOptionsWidget.Controller controller;
    private GuiElement selected;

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
                GuiElement guiElement = this.createElement(generatorOption, 0, generatorOption2 == null);
                GuiElement guiElement2 = this.createElement(generatorOption2, 160, generatorOption == null);
                OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = new OverworldGeneratorOptionsWidget.GeneratorOptionsEntry(
                    guiElement, guiElement2
                );
                this.entries.add(generatorOptionsEntry);
                if (generatorOption != null && guiElement != null) {
                    this.elements.put(generatorOption.getId(), guiElement);
                    if (guiElement instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)guiElement);
                    }
                }

                if (generatorOption2 != null && guiElement2 != null) {
                    this.elements.put(generatorOption2.getId(), guiElement2);
                    if (guiElement2 instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)guiElement2);
                    }
                }
            }
        }
    }

    private void buildPage() {
        this.entries.clear();

        for (int i = 0; i < this.options[this.page].length; i += 2) {
            OverworldGeneratorOptionsWidget.GeneratorOption generatorOption = this.options[this.page][i];
            OverworldGeneratorOptionsWidget.GeneratorOption generatorOption2 = i < this.options[this.page].length - 1 ? this.options[this.page][i + 1] : null;
            GuiElement guiElement = this.elements.get(generatorOption.getId());
            GuiElement guiElement2 = generatorOption2 != null ? this.elements.get(generatorOption2.getId()) : null;
            OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = new OverworldGeneratorOptionsWidget.GeneratorOptionsEntry(
                guiElement, guiElement2
            );
            this.entries.add(generatorOptionsEntry);
        }
    }

    public void selectPage(int i) {
        if (i != this.page) {
            int j = this.page;
            this.page = i;
            this.buildPage();
            this.changePage(j, i);
            this.scrollAmount = 0.0F;
        }
    }

    public int getPage() {
        return this.page;
    }

    public int getOptionCount() {
        return this.options.length;
    }

    public GuiElement getSelected() {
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

    public GuiElement getElement(int i) {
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

    private void setVisible(GuiElement guiElement, boolean bl) {
        if (guiElement instanceof ButtonWidget) {
            ((ButtonWidget)guiElement).visible = bl;
        } else if (guiElement instanceof TextFieldWidget) {
            ((TextFieldWidget)guiElement).setVisible(bl);
        } else if (guiElement instanceof LabelWidget) {
            ((LabelWidget)guiElement).visible = bl;
        }
    }

    @Nullable
    private GuiElement createElement(@Nullable OverworldGeneratorOptionsWidget.GeneratorOption generatorOption, int i, boolean bl) {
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

    public void setActive(boolean bl) {
        for (OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry : this.entries) {
            if (generatorOptionsEntry.left instanceof ButtonWidget) {
                ((ButtonWidget)generatorOptionsEntry.left).active = bl;
            }

            if (generatorOptionsEntry.right instanceof ButtonWidget) {
                ((ButtonWidget)generatorOptionsEntry.right).active = bl;
            }
        }
    }

    @Override
    public boolean mouseClicked(int i, int j, int k) {
        boolean bl = super.mouseClicked(i, j, k);
        int l = this.getEntryAt(i, j);
        if (l >= 0) {
            OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = this.getEntry(l);
            if (this.selected != generatorOptionsEntry.selected && this.selected != null && this.selected instanceof TextFieldWidget) {
                ((TextFieldWidget)this.selected).setFocused(false);
            }

            this.selected = generatorOptionsEntry.selected;
        }

        return bl;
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
        textFieldWidget.setController(this.controller);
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

    public void keyPressed(char c, int i) {
        if (this.selected instanceof TextFieldWidget) {
            TextFieldWidget textFieldWidget = (TextFieldWidget)this.selected;
            if (!Screen.isPaste(i)) {
                if (i == 15) {
                    textFieldWidget.setFocused(false);
                    int l = this.textFields.indexOf(this.selected);
                    if (Screen.isShiftDown()) {
                        if (l == 0) {
                            l = this.textFields.size() - 1;
                        } else {
                            l--;
                        }
                    } else if (l == this.textFields.size() - 1) {
                        l = 0;
                    } else {
                        l++;
                    }

                    this.selected = this.textFields.get(l);
                    textFieldWidget = (TextFieldWidget)this.selected;
                    textFieldWidget.setFocused(true);
                    int m = textFieldWidget.y + this.entryHeight;
                    int n = textFieldWidget.y;
                    if (m > this.maxY) {
                        this.scrollAmount = this.scrollAmount + (m - this.maxY);
                    } else if (n < this.minY) {
                        this.scrollAmount = n;
                    }
                } else {
                    textFieldWidget.keyPressed(c, i);
                }
            } else {
                String string = Screen.getClipboard();
                String[] strings = string.split(";");
                int j = this.textFields.indexOf(this.selected);
                int k = j;

                for (String string2 : strings) {
                    TextFieldWidget textFieldWidget2 = this.textFields.get(k);
                    textFieldWidget2.setText(string2);
                    textFieldWidget2.onTextChanged(textFieldWidget2.getId(), string2);
                    if (k == this.textFields.size() - 1) {
                        k = 0;
                    } else {
                        k++;
                    }

                    if (k == j) {
                        break;
                    }
                }
            }
        }
    }

    public OverworldGeneratorOptionsWidget.GeneratorOptionsEntry getEntry(int i) {
        return this.entries.get(i);
    }

    @Override
    public int size() {
        return this.entries.size();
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

        void setValue(int i, float f);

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
    public static class GeneratorOptionsEntry implements EntryListWidget.Entry {
        private final Minecraft minecraft = Minecraft.getInstance();
        private final GuiElement left;
        private final GuiElement right;
        private GuiElement selected;

        public GeneratorOptionsEntry(@Nullable GuiElement guiElement, @Nullable GuiElement guiElement2) {
            this.left = guiElement;
            this.right = guiElement2;
        }

        public GuiElement getLeft() {
            return this.left;
        }

        public GuiElement getRight() {
            return this.right;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.renderOption(this.left, k, n, o, false, f);
            this.renderOption(this.right, k, n, o, false, f);
        }

        private void renderOption(GuiElement guiElement, int i, int j, int k, boolean bl, float f) {
            if (guiElement != null) {
                if (guiElement instanceof ButtonWidget) {
                    this.renderButton((ButtonWidget)guiElement, i, j, k, bl, f);
                } else if (guiElement instanceof TextFieldWidget) {
                    this.renderTextField((TextFieldWidget)guiElement, i, bl);
                } else if (guiElement instanceof LabelWidget) {
                    this.renderLabel((LabelWidget)guiElement, i, j, k, bl);
                }
            }
        }

        private void renderButton(ButtonWidget buttonWidget, int i, int j, int k, boolean bl, float f) {
            buttonWidget.y = i;
            if (!bl) {
                buttonWidget.render(this.minecraft, j, k, f);
            }
        }

        private void renderTextField(TextFieldWidget textFieldWidget, int i, boolean bl) {
            textFieldWidget.y = i;
            if (!bl) {
                textFieldWidget.render();
            }
        }

        private void renderLabel(LabelWidget labelWidget, int i, int j, int k, boolean bl) {
            labelWidget.y = i;
            if (!bl) {
                labelWidget.render(this.minecraft, j, k);
            }
        }

        @Override
        public void renderOutOfBounds(int i, int j, int k, float f) {
            this.renderOption(this.left, k, 0, 0, true, f);
            this.renderOption(this.right, k, 0, 0, true, f);
        }

        @Override
        public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
            boolean bl = this.mouseClicked(this.left, j, k, l);
            boolean bl2 = this.mouseClicked(this.right, j, k, l);
            return bl || bl2;
        }

        private boolean mouseClicked(GuiElement guiElement, int i, int j, int k) {
            if (guiElement == null) {
                return false;
            }

            if (guiElement instanceof ButtonWidget) {
                return this.mouseClicked((ButtonWidget)guiElement, i, j, k);
            }

            if (guiElement instanceof TextFieldWidget) {
                this.mouseClicked((TextFieldWidget)guiElement, i, j, k);
            }

            return false;
        }

        private boolean mouseClicked(ButtonWidget buttonWidget, int i, int j, int k) {
            boolean bl = buttonWidget.mouseClicked(this.minecraft, i, j);
            if (bl) {
                this.selected = buttonWidget;
            }

            return bl;
        }

        private void mouseClicked(TextFieldWidget textFieldWidget, int i, int j, int k) {
            textFieldWidget.mouseClicked(i, j, k);
            if (textFieldWidget.isFocused()) {
                this.selected = textFieldWidget;
            }
        }

        @Override
        public void mouseReleased(int i, int j, int k, int l, int m, int n) {
            this.mouseReleased(this.left, j, k, l);
            this.mouseReleased(this.right, j, k, l);
        }

        private void mouseReleased(GuiElement guiElement, int i, int j, int k) {
            if (guiElement != null) {
                if (guiElement instanceof ButtonWidget) {
                    this.mouseReleased((ButtonWidget)guiElement, i, j, k);
                }
            }
        }

        private void mouseReleased(ButtonWidget buttonWidget, int i, int j, int k) {
            buttonWidget.mouseReleased(i, j);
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
            this.validator = (Predicate<String>)Objects.firstNonNull(predicate, Predicates.alwaysTrue());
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

