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
public class C_2749474 extends Screen {
    private final JigsawBlockEntity f_0109473;
    private TextFieldWidget f_2498382;
    private TextFieldWidget f_0469753;
    private TextFieldWidget f_6111861;
    private C_0818095 f_3606408;

    public C_2749474(JigsawBlockEntity jigsawBlockEntity) {
        super(NarratorChatListener.f_9799699);
        this.f_0109473 = jigsawBlockEntity;
    }

    @Override
    public void tick() {
        this.f_2498382.tick();
        this.f_0469753.tick();
        this.f_6111861.tick();
    }

    private void m_5662527() {
        this.m_4775110();
        this.minecraft.openScreen(null);
    }

    private void m_6123542() {
        this.minecraft.openScreen(null);
    }

    private void m_4775110() {
        this.minecraft
            .getNetworkHandler()
            .sendPacket(
                new C_8588874(
                    this.f_0109473.getPos(), new Identifier(this.f_2498382.getText()), new Identifier(this.f_0469753.getText()), this.f_6111861.getText()
                )
            );
    }

    @Override
    public void onClose() {
        this.m_6123542();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_3606408 = this.addButton(new C_0818095(this.width / 2 - 4 - 150, 210, 150, 20, I18n.translate("gui.done"), c_0818095 -> this.m_5662527()));
        this.addButton(new C_0818095(this.width / 2 + 4, 210, 150, 20, I18n.translate("gui.cancel"), c_0818095 -> this.m_6123542()));
        this.f_0469753 = new TextFieldWidget(this.font, this.width / 2 - 152, 40, 300, 20, I18n.translate("jigsaw_block.target_pool"));
        this.f_0469753.setMaxLength(128);
        this.f_0469753.setText(this.f_0109473.getTargetPool().toString());
        this.f_0469753.setResponder(string -> this.m_5875413());
        this.children.add(this.f_0469753);
        this.f_2498382 = new TextFieldWidget(this.font, this.width / 2 - 152, 80, 300, 20, I18n.translate("jigsaw_block.attachement_type"));
        this.f_2498382.setMaxLength(128);
        this.f_2498382.setText(this.f_0109473.getAttachmentType().toString());
        this.f_2498382.setResponder(string -> this.m_5875413());
        this.children.add(this.f_2498382);
        this.f_6111861 = new TextFieldWidget(this.font, this.width / 2 - 152, 120, 300, 20, I18n.translate("jigsaw_block.final_state"));
        this.f_6111861.setMaxLength(256);
        this.f_6111861.setText(this.f_0109473.getFinalState());
        this.children.add(this.f_6111861);
        this.m_6584723(this.f_0469753);
        this.m_5875413();
    }

    protected void m_5875413() {
        this.f_3606408.active = Identifier.m_1724915(this.f_2498382.getText()) & Identifier.m_1724915(this.f_0469753.getText());
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.f_2498382.getText();
        String string2 = this.f_0469753.getText();
        String string3 = this.f_6111861.getText();
        this.init(minecraft, i, j);
        this.f_2498382.setText(string);
        this.f_0469753.setText(string2);
        this.f_6111861.setText(string3);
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

        if (!this.f_3606408.active || i != 257 && i != 335) {
            return false;
        }

        this.m_5662527();
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawString(this.font, I18n.translate("jigsaw_block.target_pool"), this.width / 2 - 153, 30, 10526880);
        this.f_0469753.render(i, j, f);
        this.drawString(this.font, I18n.translate("jigsaw_block.attachement_type"), this.width / 2 - 153, 70, 10526880);
        this.f_2498382.render(i, j, f);
        this.drawString(this.font, I18n.translate("jigsaw_block.final_state"), this.width / 2 - 153, 110, 10526880);
        this.f_6111861.render(i, j, f);
        super.render(i, j, f);
    }
}

