package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2301;
import net.minecraft.class_2302;
import net.minecraft.class_2303;
import net.minecraft.class_2304;
import net.minecraft.class_2305;
import net.minecraft.class_2306;
import net.minecraft.class_2307;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.collection.IntObjectStorage;

@Environment(EnvType.CLIENT)
public class PagedEntryListWidget extends EntryListWidget {
    private final List widgetEntries = Lists.newArrayList();
    private final IntObjectStorage widgets = new IntObjectStorage();
    private final List textFields = Lists.newArrayList();
    private final class_2306[][] field_10384;
    private int currentPageId;
    private class_2302 field_10386;
    private DrawableHelper currentWidget;

    public PagedEntryListWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6, class_2302 var7, class_2306[]... var8) {
        super(var1, var2, var3, var4, var5, var6);
        this.field_10386 = var7;
        this.field_10384 = var8;
        this.centerListVertically = false;
        this.initWidgets();
        this.initWidgetEntries();
    }

    private void initWidgets() {
        for (class_2306[] var4 : this.field_10384) {
            for (byte var5 = 0; var5 < var4.length; var5 += 2) {
                class_2306 var6 = var4[var5];
                class_2306 var7 = var5 < var4.length - 1 ? var4[var5 + 1] : null;
                DrawableHelper var8 = this.method_9480(var6, 0, var7 == null);
                DrawableHelper var9 = this.method_9480(var7, 160, var6 == null);
                class_2304 var10 = new class_2304(var8, var9);
                this.widgetEntries.add(var10);
                if (var6 != null && var8 != null) {
                    this.widgets.set(var6.method_9512(), var8);
                    if (var8 instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)var8);
                    }
                }

                if (var7 != null && var9 != null) {
                    this.widgets.set(var7.method_9512(), var9);
                    if (var9 instanceof TextFieldWidget) {
                        this.textFields.add((TextFieldWidget)var9);
                    }
                }
            }
        }
    }

    private void initWidgetEntries() {
        this.widgetEntries.clear();

        for (byte var1 = 0; var1 < this.field_10384[this.currentPageId].length; var1 += 2) {
            class_2306 var2 = this.field_10384[this.currentPageId][var1];
            class_2306 var3 = var1 < this.field_10384[this.currentPageId].length - 1 ? this.field_10384[this.currentPageId][var1 + 1] : null;
            DrawableHelper var4 = (DrawableHelper)this.widgets.get(var2.method_9512());
            DrawableHelper var5 = var3 != null ? (DrawableHelper)this.widgets.get(var3.method_9512()) : null;
            class_2304 var6 = new class_2304(var4, var5);
            this.widgetEntries.add(var6);
        }
    }

    public void setCurrentPage(int var1) {
        if (var1 != this.currentPageId) {
            int var2 = this.currentPageId;
            this.currentPageId = var1;
            this.initWidgetEntries();
            this.updateWidgetVisibility(var2, var1);
            this.scrollAmount = 0.0F;
        }
    }

    public int getCurrentPageId() {
        return this.currentPageId;
    }

    public int getMaxPages() {
        return this.field_10384.length;
    }

    public DrawableHelper getCurrentWidget() {
        return this.currentWidget;
    }

    public void previousPage() {
        if (this.currentPageId > 0) {
            this.setCurrentPage(this.currentPageId - 1);
        }
    }

    public void nextPage() {
        if (this.currentPageId < this.field_10384.length - 1) {
            this.setCurrentPage(this.currentPageId + 1);
        }
    }

    public DrawableHelper getWidget(int var1) {
        return (DrawableHelper)this.widgets.get(var1);
    }

    private void updateWidgetVisibility(int var1, int var2) {
        for (class_2306 var6 : this.field_10384[var1]) {
            if (var6 != null) {
                this.setVisible((DrawableHelper)this.widgets.get(var6.method_9512()), false);
            }
        }

        for (class_2306 var10 : this.field_10384[var2]) {
            if (var10 != null) {
                this.setVisible((DrawableHelper)this.widgets.get(var10.method_9512()), true);
            }
        }
    }

    private void setVisible(DrawableHelper var1, boolean var2) {
        if (var1 instanceof ButtonWidget) {
            ((ButtonWidget)var1).visible = var2;
        } else if (var1 instanceof TextFieldWidget) {
            ((TextFieldWidget)var1).setVisible(var2);
        } else if (var1 instanceof LabelWidget) {
            ((LabelWidget)var1).visible = var2;
        }
    }

    private DrawableHelper method_9480(class_2306 var1, int var2, boolean var3) {
        if (var1 instanceof class_2307) {
            return this.method_9478(this.width / 2 - 155 + var2, 0, (class_2307)var1);
        } else if (var1 instanceof class_2301) {
            return this.method_9475(this.width / 2 - 155 + var2, 0, (class_2301)var1);
        } else if (var1 instanceof class_2303) {
            return this.method_9476(this.width / 2 - 155 + var2, 0, (class_2303)var1);
        } else {
            return var1 instanceof class_2305 ? this.method_9477(this.width / 2 - 155 + var2, 0, (class_2305)var1, var3) : null;
        }
    }

    public void setActive(boolean var1) {
        for (class_2304 var3 : this.widgetEntries) {
            if (class_2304.method_9506(var3) instanceof ButtonWidget) {
                ((ButtonWidget)class_2304.method_9506(var3)).active = var1;
            }

            if (class_2304.method_9510(var3) instanceof ButtonWidget) {
                ((ButtonWidget)class_2304.method_9510(var3)).active = var1;
            }
        }
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3) {
        boolean var4 = super.mouseClicked(var1, var2, var3);
        int var5 = this.getEntryAt(var1, var2);
        if (var5 >= 0) {
            class_2304 var6 = this.method_9485(var5);
            if (this.currentWidget != class_2304.method_9511(var6) && this.currentWidget != null && this.currentWidget instanceof TextFieldWidget) {
                ((TextFieldWidget)this.currentWidget).setFocused(false);
            }

            this.currentWidget = class_2304.method_9511(var6);
        }

        return var4;
    }

    private SliderWidget method_9478(int var1, int var2, class_2307 var3) {
        SliderWidget var4 = new SliderWidget(
            this.field_10386,
            var3.method_9512(),
            var1,
            var2,
            var3.method_9513(),
            var3.method_9516(),
            var3.method_9517(),
            var3.method_9518(),
            var3.method_9515()
        );
        var4.visible = var3.method_9514();
        return var4;
    }

    private SwitchWidget method_9475(int var1, int var2, class_2301 var3) {
        SwitchWidget var4 = new SwitchWidget(this.field_10386, var3.method_9512(), var1, var2, var3.method_9513(), var3.method_9493());
        var4.visible = var3.method_9514();
        return var4;
    }

    private TextFieldWidget method_9476(int var1, int var2, class_2303 var3) {
        TextFieldWidget var4 = new TextFieldWidget(var3.method_9512(), this.client.textRenderer, var1, var2, 150, 20);
        var4.setText(var3.method_9513());
        var4.method_9456(this.field_10386);
        var4.setVisible(var3.method_9514());
        var4.setTextPredicate(var3.method_9497());
        return var4;
    }

    private LabelWidget method_9477(int var1, int var2, class_2305 var3, boolean var4) {
        LabelWidget var5;
        if (var4) {
            var5 = new LabelWidget(this.client.textRenderer, var3.method_9512(), var1, var2, this.width - var1 * 2, 20, -1);
        } else {
            var5 = new LabelWidget(this.client.textRenderer, var3.method_9512(), var1, var2, 150, 20, -1);
        }

        var5.visible = var3.method_9514();
        var5.addLine(var3.method_9513());
        var5.centered();
        return var5;
    }

    public void updateText(char var1, int var2) {
        if (this.currentWidget instanceof TextFieldWidget) {
            TextFieldWidget var3 = (TextFieldWidget)this.currentWidget;
            if (!Screen.isPaste(var2)) {
                if (var2 == 15) {
                    var3.setFocused(false);
                    int var13 = this.textFields.indexOf(this.currentWidget);
                    if (Screen.hasShiftDown()) {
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

                    this.currentWidget = (DrawableHelper)this.textFields.get(var13);
                    var3 = (TextFieldWidget)this.currentWidget;
                    var3.setFocused(true);
                    int var15 = var3.y + this.entryHeight;
                    int var16 = var3.y;
                    if (var15 > this.yEnd) {
                        this.scrollAmount = this.scrollAmount + (var15 - this.yEnd);
                    } else if (var16 < this.yStart) {
                        this.scrollAmount = var16;
                    }
                } else {
                    var3.keyPressed(var1, var2);
                }
            } else {
                String var4 = Screen.getClipboard();
                String[] var5 = var4.split(";");
                int var6 = this.textFields.indexOf(this.currentWidget);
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

    public class_2304 method_9485(int var1) {
        return (class_2304)this.widgetEntries.get(var1);
    }

    @Override
    public int getEntryCount() {
        return this.widgetEntries.size();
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

