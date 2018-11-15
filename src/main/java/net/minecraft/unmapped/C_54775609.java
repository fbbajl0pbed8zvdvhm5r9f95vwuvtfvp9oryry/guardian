package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_54775609 extends Screen {
    private final JigsawBlockEntity f_77950218;
    private TextFieldWidget f_81387755;
    private TextFieldWidget f_43216799;
    private TextFieldWidget f_03489587;
    private final List<TextFieldWidget> f_39289420 = Lists.newArrayList();

    public C_54775609(JigsawBlockEntity jigsawBlockEntity) {
        this.f_77950218 = jigsawBlockEntity;
    }

    @Override
    public void tick() {
        this.f_81387755.tick();
        this.f_43216799.tick();
        this.f_03489587.tick();
    }

    private void m_44929168() {
        this.m_26459511();
        this.minecraft.openScreen(null);
    }

    private void m_81756251() {
        this.minecraft.openScreen(null);
    }

    private void m_26459511() {
        this.minecraft
            .getNetworkHandler()
            .sendPacket(
                new C_83417865(
                    this.f_77950218.getPos(), new Identifier(this.f_81387755.getText()), new Identifier(this.f_43216799.getText()), this.f_03489587.getText()
                )
            );
    }

    @Override
    public void close() {
        this.m_81756251();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addButton(new ButtonWidget(0, this.width / 2 - 4 - 150, 210, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                C_54775609.this.m_44929168();
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 + 4, 210, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                C_54775609.this.m_81756251();
            }
        });
        this.f_39289420.clear();
        this.f_43216799 = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 152, 40, 300, 20);
        this.f_43216799.setMaxLength(128);
        this.f_43216799.setText(this.f_77950218.getTargetPool().toString());
        this.f_39289420.add(this.f_43216799);
        this.f_81387755 = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 152, 80, 300, 20);
        this.f_81387755.setMaxLength(128);
        this.f_81387755.setText(this.f_77950218.getAttachmentType().toString());
        this.f_39289420.add(this.f_81387755);
        this.f_03489587 = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 152, 120, 300, 20);
        this.f_03489587.setMaxLength(256);
        this.f_03489587.setText(this.f_77950218.getFinalState());
        this.f_39289420.add(this.f_03489587);
        this.children.addAll(this.f_39289420);
        this.f_81387755.setFocused(true);
        this.setFocused(this.f_81387755);
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.f_81387755.getText();
        String string2 = this.f_43216799.getText();
        String string3 = this.f_03489587.getText();
        this.init(minecraft, i, j);
        this.f_81387755.setText(string);
        this.f_43216799.setText(string2);
        this.f_03489587.setText(string3);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (super.mouseClicked(d, e, i)) {
            for (TextFieldWidget textFieldWidget : this.f_39289420) {
                textFieldWidget.setFocused(this.getFocused() == textFieldWidget);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i != 258) {
            if (i != 257 && i != 335) {
                return super.keyPressed(i, j, k);
            }

            this.m_44929168();
            return true;
        } else {
            TextFieldWidget textFieldWidget = null;
            TextFieldWidget textFieldWidget2 = null;

            for (TextFieldWidget textFieldWidget3 : this.f_39289420) {
                if (textFieldWidget != null && textFieldWidget3.isVisible()) {
                    textFieldWidget2 = textFieldWidget3;
                    break;
                }

                if (textFieldWidget3.isFocused() && textFieldWidget3.isVisible()) {
                    textFieldWidget = textFieldWidget3;
                }
            }

            if (textFieldWidget != null && textFieldWidget2 == null) {
                for (TextFieldWidget textFieldWidget4 : this.f_39289420) {
                    if (textFieldWidget4.isVisible() && textFieldWidget4 != textFieldWidget) {
                        textFieldWidget2 = textFieldWidget4;
                        break;
                    }
                }
            }

            if (textFieldWidget2 != null && textFieldWidget2 != textFieldWidget) {
                textFieldWidget.setFocused(false);
                textFieldWidget2.setFocused(true);
                this.setFocused(textFieldWidget2);
            }

            return true;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawString(this.textRenderer, I18n.translate("jigsaw_block.target_pool"), this.width / 2 - 153, 30, 10526880);
        this.f_43216799.render(i, j, f);
        this.drawString(this.textRenderer, I18n.translate("jigsaw_block.attachement_type"), this.width / 2 - 153, 70, 10526880);
        this.f_81387755.render(i, j, f);
        this.drawString(this.textRenderer, I18n.translate("jigsaw_block.final_state"), this.width / 2 - 153, 110, 10526880);
        this.f_03489587.render(i, j, f);
        super.render(i, j, f);
    }
}

