package net.minecraft.client.gui.screen.world;

import com.google.common.collect.Lists;
import java.util.List;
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
    private final List entries = Lists.newArrayList();
    private final Int2ObjectHashMap elements = new Int2ObjectHashMap();
    private final List textFields = Lists.newArrayList();
    private final OverworldGeneratorOptionsWidget__GeneratorOption[][] options;
    private int page;
    private OverworldGeneratorOptionsWidget__Controller controller;
    private GuiElement selected;

    public OverworldGeneratorOptionsWidget(
        Minecraft var1,
        int var2,
        int var3,
        int var4,
        int var5,
        int var6,
        OverworldGeneratorOptionsWidget__Controller var7,
        OverworldGeneratorOptionsWidget__GeneratorOption[]... var8
    ) {
        super(var1, var2, var3, var4, var5, var6);
        this.controller = var7;
        this.options = var8;
        this.centerAlongY = false;
        this.init();
        this.buildPage();
    }

    private void init() {
        for (OverworldGeneratorOptionsWidget__GeneratorOption[] var4 : this.options) {
            for (byte var5 = 0; var5 < var4.length; var5 += 2) {
                OverworldGeneratorOptionsWidget__GeneratorOption var6 = var4[var5];
                OverworldGeneratorOptionsWidget__GeneratorOption var7 = var5 < var4.length - 1 ? var4[var5 + 1] : null;
                GuiElement var8 = this.createElement(var6, 0, var7 == null);
                GuiElement var9 = this.createElement(var7, 160, var6 == null);
                OverworldGeneratorOptionsWidget__GeneratorOptionsEntry var10 = new OverworldGeneratorOptionsWidget__GeneratorOptionsEntry(var8, var9);
                this.entries.add(var10);
                if (var6 != null && var8 != null) {
                    this.elements.put(var6.getId(), var8);
                    if (var8 instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)var8);
                    }
                }

                if (var7 != null && var9 != null) {
                    this.elements.put(var7.getId(), var9);
                    if (var9 instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)var9);
                    }
                }
            }
        }
    }

    private void buildPage() {
        this.entries.clear();

        for (byte var1 = 0; var1 < this.options[this.page].length; var1 += 2) {
            OverworldGeneratorOptionsWidget__GeneratorOption var2 = this.options[this.page][var1];
            OverworldGeneratorOptionsWidget__GeneratorOption var3 = var1 < this.options[this.page].length - 1 ? this.options[this.page][var1 + 1] : null;
            GuiElement var4 = (GuiElement)this.elements.get(var2.getId());
            GuiElement var5 = var3 != null ? (GuiElement)this.elements.get(var3.getId()) : null;
            OverworldGeneratorOptionsWidget__GeneratorOptionsEntry var6 = new OverworldGeneratorOptionsWidget__GeneratorOptionsEntry(var4, var5);
            this.entries.add(var6);
        }
    }

    public void selectPage(int var1) {
        if (var1 != this.page) {
            int var2 = this.page;
            this.page = var1;
            this.buildPage();
            this.changePage(var2, var1);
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

    public GuiElement getElement(int var1) {
        return (GuiElement)this.elements.get(var1);
    }

    private void changePage(int var1, int var2) {
        for (OverworldGeneratorOptionsWidget__GeneratorOption var6 : this.options[var1]) {
            if (var6 != null) {
                this.setVisible((GuiElement)this.elements.get(var6.getId()), false);
            }
        }

        for (OverworldGeneratorOptionsWidget__GeneratorOption var10 : this.options[var2]) {
            if (var10 != null) {
                this.setVisible((GuiElement)this.elements.get(var10.getId()), true);
            }
        }
    }

    private void setVisible(GuiElement var1, boolean var2) {
        if (var1 instanceof ButtonWidget) {
            ((ButtonWidget)var1).visible = var2;
        } else if (var1 instanceof TextFieldWidget) {
            ((TextFieldWidget)var1).setVisible(var2);
        } else if (var1 instanceof LabelWidget) {
            ((LabelWidget)var1).visible = var2;
        }
    }

    private GuiElement createElement(OverworldGeneratorOptionsWidget__GeneratorOption var1, int var2, boolean var3) {
        if (var1 instanceof OverworldGeneratorOptionsWidget__NumberOption) {
            return this.createSlider(this.width / 2 - 155 + var2, 0, (OverworldGeneratorOptionsWidget__NumberOption)var1);
        } else if (var1 instanceof OverworldGeneratorOptionsWidget__ToggleOption) {
            return this.createToggle(this.width / 2 - 155 + var2, 0, (OverworldGeneratorOptionsWidget__ToggleOption)var1);
        } else if (var1 instanceof OverworldGeneratorOptionsWidget__TextOption) {
            return this.createTextField(this.width / 2 - 155 + var2, 0, (OverworldGeneratorOptionsWidget__TextOption)var1);
        } else {
            return var1 instanceof OverworldGeneratorOptionsWidget__Label
                ? this.createLabel(this.width / 2 - 155 + var2, 0, (OverworldGeneratorOptionsWidget__Label)var1, var3)
                : null;
        }
    }

    public void setActive(boolean var1) {
        for (OverworldGeneratorOptionsWidget__GeneratorOptionsEntry var3 : this.entries) {
            if (OverworldGeneratorOptionsWidget__GeneratorOptionsEntry.m_27507715(var3) instanceof ButtonWidget) {
                ((ButtonWidget)OverworldGeneratorOptionsWidget__GeneratorOptionsEntry.m_27507715(var3)).active = var1;
            }

            if (OverworldGeneratorOptionsWidget__GeneratorOptionsEntry.m_85066825(var3) instanceof ButtonWidget) {
                ((ButtonWidget)OverworldGeneratorOptionsWidget__GeneratorOptionsEntry.m_85066825(var3)).active = var1;
            }
        }
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3) {
        boolean var4 = super.mouseClicked(var1, var2, var3);
        int var5 = this.getEntryAt(var1, var2);
        if (var5 >= 0) {
            OverworldGeneratorOptionsWidget__GeneratorOptionsEntry var6 = this.getEntry(var5);
            if (this.selected != OverworldGeneratorOptionsWidget__GeneratorOptionsEntry.m_64272038(var6)
                && this.selected != null
                && this.selected instanceof TextFieldWidget) {
                ((TextFieldWidget)this.selected).setFocused(false);
            }

            this.selected = OverworldGeneratorOptionsWidget__GeneratorOptionsEntry.m_64272038(var6);
        }

        return var4;
    }

    private GeneratorOptionSlider createSlider(int var1, int var2, OverworldGeneratorOptionsWidget__NumberOption var3) {
        GeneratorOptionSlider var4 = new GeneratorOptionSlider(
            this.controller, var3.getId(), var1, var2, var3.getMessage(), var3.getMin(), var3.getMax(), var3.getDefaultValue(), var3.getFormatter()
        );
        var4.visible = var3.isVisible();
        return var4;
    }

    private GeneratorOptionToggle createToggle(int var1, int var2, OverworldGeneratorOptionsWidget__ToggleOption var3) {
        GeneratorOptionToggle var4 = new GeneratorOptionToggle(this.controller, var3.getId(), var1, var2, var3.getMessage(), var3.getDefaultValue());
        var4.visible = var3.isVisible();
        return var4;
    }

    private TextFieldWidget createTextField(int var1, int var2, OverworldGeneratorOptionsWidget__TextOption var3) {
        TextFieldWidget var4 = new TextFieldWidget(var3.getId(), this.minecraft.textRenderer, var1, var2, 150, 20);
        var4.setText(var3.getMessage());
        var4.setController(this.controller);
        var4.setVisible(var3.isVisible());
        var4.setFilter(var3.getValidator());
        return var4;
    }

    private LabelWidget createLabel(int var1, int var2, OverworldGeneratorOptionsWidget__Label var3, boolean var4) {
        LabelWidget var5;
        if (var4) {
            var5 = new LabelWidget(this.minecraft.textRenderer, var3.getId(), var1, var2, this.width - var1 * 2, 20, -1);
        } else {
            var5 = new LabelWidget(this.minecraft.textRenderer, var3.getId(), var1, var2, 150, 20, -1);
        }

        var5.visible = var3.isVisible();
        var5.add(var3.getMessage());
        var5.setCentered();
        return var5;
    }

    public void keyPressed(char var1, int var2) {
        if (this.selected instanceof TextFieldWidget) {
            TextFieldWidget var3 = (TextFieldWidget)this.selected;
            if (!Screen.isPaste(var2)) {
                if (var2 == 15) {
                    var3.setFocused(false);
                    int var13 = this.textFields.indexOf(this.selected);
                    if (Screen.isShiftDown()) {
                        if (var13 == 0) {
                            var13 = this.textFields.size() - 1;
                        } else {
                            var13--;
                        }
                    } else if (var13 == this.textFields.size() - 1) {
                        var13 = 0;
                    } else {
                        var13++;
                    }

                    this.selected = (GuiElement)this.textFields.get(var13);
                    var3 = (TextFieldWidget)this.selected;
                    var3.setFocused(true);
                    int var15 = var3.y + this.entryHeight;
                    int var16 = var3.y;
                    if (var15 > this.maxY) {
                        this.scrollAmount = this.scrollAmount + (var15 - this.maxY);
                    } else if (var16 < this.minY) {
                        this.scrollAmount = var16;
                    }
                } else {
                    var3.keyPressed(var1, var2);
                }
            } else {
                String var4 = Screen.getClipboard();
                String[] var5 = var4.split(";");
                int var6 = this.textFields.indexOf(this.selected);
                int var7 = var6;

                for (String var11 : var5) {
                    ((TextFieldWidget)this.textFields.get(var7)).setText(var11);
                    if (var7 == this.textFields.size() - 1) {
                        var7 = 0;
                    } else {
                        var7++;
                    }

                    if (var7 == var6) {
                        break;
                    }
                }
            }
        }
    }

    public OverworldGeneratorOptionsWidget__GeneratorOptionsEntry getEntry(int var1) {
        return (OverworldGeneratorOptionsWidget__GeneratorOptionsEntry)this.entries.get(var1);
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
}

