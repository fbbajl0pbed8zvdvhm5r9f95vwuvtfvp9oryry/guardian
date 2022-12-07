package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class MultiLineEditBox extends AbstractScrollWidget {
    private static final int CURSOR_INSERT_WIDTH = 1;
    private static final int CURSOR_INSERT_COLOR = -3092272;
    private static final String CURSOR_APPEND_CHARACTER = "_";
    private static final int TEXT_COLOR = -2039584;
    private static final int PLACEHOLDER_TEXT_COLOR = -857677600;
    private final Font font;
    private final Component placeholder;
    private final MultilineTextField textField;
    private int frame;

    public MultiLineEditBox(Font font, int x, int y, int width, int height, Component placeholder, Component message) {
        super(x, y, width, height, message);
        this.font = font;
        this.placeholder = placeholder;
        this.textField = new MultilineTextField(font, width - this.totalInnerPadding());
        this.textField.setCursorListener(this::scrollToCursor);
    }

    public void setCharacterLimit(int characterLimit) {
        this.textField.setCharacterLimit(characterLimit);
    }

    public void setValueListener(Consumer<String> valueListener) {
        this.textField.setValueListener(valueListener);
    }

    public void setValue(String fullText) {
        this.textField.setValue(fullText);
    }

    public String getValue() {
        return this.textField.value();
    }

    public void tick() {
        this.frame++;
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, Component.translatable("gui.narrate.editBox", this.getMessage(), this.getValue()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        } else if (this.withinContentAreaPoint(mouseX, mouseY) && button == 0) {
            this.textField.setSelecting(Screen.hasShiftDown());
            this.seekCursorScreen(mouseX, mouseY);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
        } else if (this.withinContentAreaPoint(mouseX, mouseY) && button == 0) {
            this.textField.setSelecting(true);
            this.seekCursorScreen(mouseX, mouseY);
            this.textField.setSelecting(Screen.hasShiftDown());
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.textField.keyPressed(keyCode);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.visible && this.isFocused() && SharedConstants.isAllowedChatCharacter(codePoint)) {
            this.textField.insertText(Character.toString(codePoint));
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void renderContents(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        String string = this.textField.value();
        if (string.isEmpty() && !this.isFocused()) {
            this.font
                .drawWordWrap(
                    this.placeholder, this.getX() + this.innerPadding(), this.getY() + this.innerPadding(), this.width - this.totalInnerPadding(), -857677600
                );
        } else {
            int i = this.textField.cursor();
            boolean bl = this.isFocused() && this.frame / 6 % 2 == 0;
            boolean bl2 = i < string.length();
            int j = 0;
            int k = 0;
            int l = this.getY() + this.innerPadding();

            for (MultilineTextField.StringView stringView : this.textField.iterateLines()) {
                boolean bl3 = this.withinContentAreaTopBottom(l, l + 9);
                if (bl && bl2 && i >= stringView.beginIndex() && i <= stringView.endIndex()) {
                    if (bl3) {
                        j = this.font.drawShadow(poseStack, string.substring(stringView.beginIndex(), i), this.getX() + this.innerPadding(), l, -2039584) - 1;
                        GuiComponent.fill(poseStack, j, l - 1, j + 1, l + 1 + 9, -3092272);
                        this.font.drawShadow(poseStack, string.substring(i, stringView.endIndex()), j, l, -2039584);
                    }
                } else {
                    if (bl3) {
                        j = this.font
                                .drawShadow(
                                    poseStack, string.substring(stringView.beginIndex(), stringView.endIndex()), this.getX() + this.innerPadding(), l, -2039584
                                )
                            - 1;
                    }

                    k = l;
                }

                l += 9;
            }

            if (bl && !bl2 && this.withinContentAreaTopBottom(k, k + 9)) {
                this.font.drawShadow(poseStack, "_", j, k, -3092272);
            }

            if (this.textField.hasSelection()) {
                MultilineTextField.StringView stringView2 = this.textField.getSelected();
                int m = this.getX() + this.innerPadding();
                l = this.getY() + this.innerPadding();

                for (MultilineTextField.StringView stringView3 : this.textField.iterateLines()) {
                    if (stringView2.beginIndex() > stringView3.endIndex()) {
                        l += 9;
                    } else {
                        if (stringView3.beginIndex() > stringView2.endIndex()) {
                            break;
                        }

                        if (this.withinContentAreaTopBottom(l, l + 9)) {
                            int n = this.font.width(string.substring(stringView3.beginIndex(), Math.max(stringView2.beginIndex(), stringView3.beginIndex())));
                            int o;
                            if (stringView2.endIndex() > stringView3.endIndex()) {
                                o = this.width - this.innerPadding();
                            } else {
                                o = this.font.width(string.substring(stringView3.beginIndex(), stringView2.endIndex()));
                            }

                            this.renderHighlight(poseStack, m + n, l, m + o, l + 9);
                        }

                        l += 9;
                    }
                }
            }
        }
    }

    @Override
    protected void renderDecorations(PoseStack poseStack) {
        super.renderDecorations(poseStack);
        if (this.textField.hasCharacterLimit()) {
            int i = this.textField.characterLimit();
            Component component = Component.translatable("gui.multiLineEditBox.character_limit", this.textField.value().length(), i);
            drawString(poseStack, this.font, component, this.getX() + this.width - this.font.width(component), this.getY() + this.height + 4, 10526880);
        }
    }

    @Override
    public int getInnerHeight() {
        return 9 * this.textField.getLineCount();
    }

    @Override
    protected boolean scrollbarVisible() {
        return this.textField.getLineCount() > this.getDisplayableLineCount();
    }

    @Override
    protected double scrollRate() {
        return 9.0 / 2.0;
    }

    private void renderHighlight(PoseStack poseStack, int startX, int startY, int endX, int endY) {
        Matrix4f matrix4f = poseStack.last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.setShaderColor(0.0F, 0.0F, 1.0F, 1.0F);
        RenderSystem.disableTexture();
        RenderSystem.enableColorLogicOp();
        RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(matrix4f, startX, endY, 0.0F).endVertex();
        bufferBuilder.vertex(matrix4f, endX, endY, 0.0F).endVertex();
        bufferBuilder.vertex(matrix4f, endX, startY, 0.0F).endVertex();
        bufferBuilder.vertex(matrix4f, startX, startY, 0.0F).endVertex();
        tesselator.end();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableColorLogicOp();
        RenderSystem.enableTexture();
    }

    private void scrollToCursor() {
        double d = this.scrollAmount();
        MultilineTextField.StringView stringView = this.textField.getLineView((int)(d / 9.0));
        if (this.textField.cursor() <= stringView.beginIndex()) {
            d = this.textField.getLineAtCursor() * 9;
        } else {
            MultilineTextField.StringView stringView2 = this.textField.getLineView((int)((d + this.height) / 9.0) - 1);
            if (this.textField.cursor() > stringView2.endIndex()) {
                d = this.textField.getLineAtCursor() * 9 - this.height + 9 + this.totalInnerPadding();
            }
        }

        this.setScrollAmount(d);
    }

    private double getDisplayableLineCount() {
        return (this.height - this.totalInnerPadding()) / 9.0;
    }

    private void seekCursorScreen(double mouseX, double mouseY) {
        double d = mouseX - this.getX() - this.innerPadding();
        double e = mouseY - this.getY() - this.innerPadding() + this.scrollAmount();
        this.textField.seekCursorToPoint(d, e);
    }
}

