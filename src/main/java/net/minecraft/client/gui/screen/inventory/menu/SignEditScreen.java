package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_91054669;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private final SignBlockEntity sign;
    private int ticks;
    private int row;
    private C_91054669 doneButton;

    public SignEditScreen(SignBlockEntity signBlockEntity) {
        super(new TranslatableText("sign.edit"));
        this.sign = signBlockEntity;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 4 + 120, 200, 20, I18n.translate("gui.done"), c_01559903 -> this.m_76942676()));
        this.sign.setEditable(false);
        this.doneButton = new C_91054669(
            this.minecraft, () -> this.sign.getLine(this.row).getString(), string -> this.sign.setLine(this.row, new LiteralText(string)), 90
        );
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
        this.doneButton.m_93094211(c);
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
            this.doneButton.m_06925207();
            return true;
        } else if (i == 264 || i == 257 || i == 335) {
            this.row = this.row + 1 & 3;
            this.doneButton.m_06925207();
            return true;
        } else {
            return this.doneButton.m_12727781(i) ? true : super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 40, 16777215);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2, 0.0F, 50.0F);
        float g = 93.75F;
        GlStateManager.scale(-93.75F, -93.75F, -93.75F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        BlockState blockState = this.sign.getBlockState();
        float h;
        if (blockState.getBlock() instanceof StandingSignBlock) {
            h = blockState.get(StandingSignBlock.ROTATION) * 360 / 16.0F;
        } else {
            if (!(blockState.getBlock() instanceof WallSignBlock)) {
                GlStateManager.popMatrix();
                this.m_76942676();
                return;
            }

            h = blockState.get(WallSignBlock.FACING).getRotation();
        }

        GlStateManager.rotate(h, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, -1.0625F, 0.0F);
        this.sign.m_52781928(this.row, this.doneButton.m_55709172(), this.doneButton.m_28015880(), this.ticks / 6 % 2 == 0);
        BlockEntityRenderDispatcher.INSTANCE.render(this.sign, -0.5, -0.75, -0.5, 0.0F);
        this.sign.m_22727185();
        GlStateManager.popMatrix();
        super.render(i, j, f);
    }
}

