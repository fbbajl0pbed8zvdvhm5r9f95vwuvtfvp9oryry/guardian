package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.tag.BlockTags;
import net.minecraft.text.LiteralText;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private final SignBlockEntity sign;
    private int ticks;
    private int row;
    private ButtonWidget doneButton;

    public SignEditScreen(SignBlockEntity signBlockEntity) {
        this.sign = signBlockEntity;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                SignEditScreen.this.m_76942676();
            }
        });
        this.sign.setEditable(false);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.getNetworkHandler();
        if (clientPlayNetworkHandler != null) {
            clientPlayNetworkHandler.sendPacket(
                new SignUpdateC2SPacket(this.sign.getPos(), this.sign.getLine(0), this.sign.getLine(1), this.sign.getLine(2), this.sign.getLine(3))
            );
        }

        this.sign.setEditable(true);
    }

    @Override
    public void tick() {
        this.ticks++;
    }

    private void m_76942676() {
        this.sign.markDirty();
        this.minecraft.openScreen(null);
    }

    @Override
    public boolean charTyped(char c, int i) {
        String string = this.sign.getLine(this.row).getString();
        if (SharedConstants.isValidChatChar(c) && this.textRenderer.getWidth(string + c) <= 90) {
            string = string + c;
        }

        this.sign.setLine(this.row, new LiteralText(string));
        return true;
    }

    @Override
    public void close() {
        this.m_76942676();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 265) {
            this.row = this.row - 1 & 3;
            return true;
        }

        if (i == 264 || i == 257 || i == 335) {
            this.row = this.row + 1 & 3;
            return true;
        }

        if (i == 259) {
            String string = this.sign.getLine(this.row).getString();
            if (!string.isEmpty()) {
                string = string.substring(0, string.length() - 1);
                this.sign.setLine(this.row, new LiteralText(string));
            }

            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("sign.edit"), this.width / 2, 40, 16777215);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.m_55305366();
        GlStateManager.m_36201038(this.width / 2, 0.0F, 50.0F);
        float g = 93.75F;
        GlStateManager.m_77345436(-93.75F, -93.75F, -93.75F);
        GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
        BlockState blockState = this.sign.getBlockState();
        float h;
        if (blockState.getBlock().is(BlockTags.STANDING_SIGNS)) {
            h = blockState.get(StandingSignBlock.ROTATION) * 360 / 16.0F;
        } else {
            h = blockState.get(WallSignBlock.FACING).getRotation();
        }

        GlStateManager.m_51248307(h, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_36201038(0.0F, -1.0625F, 0.0F);
        if (this.ticks / 6 % 2 == 0) {
            this.sign.currentRow = this.row;
        }

        BlockEntityRenderDispatcher.INSTANCE.render(this.sign, -0.5, -0.75, -0.5, 0.0F);
        this.sign.currentRow = -1;
        GlStateManager.m_23590488();
        super.render(i, j, f);
    }
}

