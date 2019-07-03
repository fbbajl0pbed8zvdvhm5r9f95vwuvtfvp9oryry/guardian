package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_54775609 extends Screen {
    private final JigsawBlockEntity f_77950218;
    private TextFieldWidget f_81387755;
    private TextFieldWidget f_43216799;
    private TextFieldWidget f_03489587;
    private C_01559903 f_96576209;

    public C_54775609(JigsawBlockEntity jigsawBlockEntity) {
        super(NarratorChatListener.f_24725610);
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
        this.f_96576209 = this.addButton(new C_01559903(this.width / 2 - 4 - 150, 210, 150, 20, I18n.translate("gui.done"), c_01559903 -> this.m_44929168()));
        this.addButton(new C_01559903(this.width / 2 + 4, 210, 150, 20, I18n.translate("gui.cancel"), c_01559903 -> this.m_81756251()));
        this.f_43216799 = new TextFieldWidget(this.textRenderer, this.width / 2 - 152, 40, 300, 20, I18n.translate("jigsaw_block.target_pool"));
        this.f_43216799.setMaxLength(128);
        this.f_43216799.setText(this.f_77950218.getTargetPool().toString());
        this.f_43216799.setResponder(string -> this.m_56877758());
        this.children.add(this.f_43216799);
        this.f_81387755 = new TextFieldWidget(this.textRenderer, this.width / 2 - 152, 80, 300, 20, I18n.translate("jigsaw_block.attachement_type"));
        this.f_81387755.setMaxLength(128);
        this.f_81387755.setText(this.f_77950218.getAttachmentType().toString());
        this.f_81387755.setResponder(string -> this.m_56877758());
        this.children.add(this.f_81387755);
        this.f_03489587 = new TextFieldWidget(this.textRenderer, this.width / 2 - 152, 120, 300, 20, I18n.translate("jigsaw_block.final_state"));
        this.f_03489587.setMaxLength(256);
        this.f_03489587.setText(this.f_77950218.getFinalState());
        this.children.add(this.f_03489587);
        this.m_53778949(this.f_43216799);
        this.m_56877758();
    }

    protected void m_56877758() {
        this.f_96576209.active = Identifier.m_14705766(this.f_81387755.getText()) & Identifier.m_14705766(this.f_43216799.getText());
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
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        if (!this.f_96576209.active || i != 257 && i != 335) {
            return false;
        }

        this.m_44929168();
        return true;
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

