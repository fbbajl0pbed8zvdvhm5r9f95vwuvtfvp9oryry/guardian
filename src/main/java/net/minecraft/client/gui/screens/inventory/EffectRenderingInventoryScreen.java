package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

@Environment(EnvType.CLIENT)
public abstract class EffectRenderingInventoryScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    public EffectRenderingInventoryScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        super.render(poseStack, mouseX, mouseY, partialTick);
        this.renderEffects(poseStack, mouseX, mouseY);
    }

    public boolean canSeeEffects() {
        int i = this.leftPos + this.imageWidth + 2;
        int j = this.width - i;
        return j >= 32;
    }

    private void renderEffects(PoseStack poseStack, int mouseX, int mouseY) {
        int i = this.leftPos + this.imageWidth + 2;
        int j = this.width - i;
        Collection<MobEffectInstance> collection = this.minecraft.player.getActiveEffects();
        if (!collection.isEmpty() && j >= 32) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            boolean bl = j >= 120;
            int k = 33;
            if (collection.size() > 5) {
                k = 132 / (collection.size() - 1);
            }

            Iterable<MobEffectInstance> iterable = Ordering.natural().sortedCopy(collection);
            this.renderBackgrounds(poseStack, i, k, iterable, bl);
            this.renderIcons(poseStack, i, k, iterable, bl);
            if (bl) {
                this.renderLabels(poseStack, i, k, iterable);
            } else if (mouseX >= i && mouseX <= i + 33) {
                int l = this.topPos;
                MobEffectInstance mobEffectInstance = null;

                for (MobEffectInstance mobEffectInstance2 : iterable) {
                    if (mouseY >= l && mouseY <= l + k) {
                        mobEffectInstance = mobEffectInstance2;
                    }

                    l += k;
                }

                if (mobEffectInstance != null) {
                    List<Component> list = List.of(
                        this.getEffectName(mobEffectInstance), new TextComponent(MobEffectUtil.formatDuration(mobEffectInstance, 1.0F))
                    );
                    this.renderTooltip(poseStack, list, Optional.empty(), mouseX, mouseY);
                }
            }
        }
    }

    private void renderBackgrounds(PoseStack poseStack, int renderX, int yOffset, Iterable<MobEffectInstance> effects, boolean bl) {
        RenderSystem.setShaderTexture(0, INVENTORY_LOCATION);
        int i = this.topPos;

        for (MobEffectInstance mobEffectInstance : effects) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (bl) {
                this.blit(poseStack, renderX, i, 0, 166, 120, 32);
            } else {
                this.blit(poseStack, renderX, i, 0, 198, 32, 32);
            }

            i += yOffset;
        }
    }

    private void renderIcons(PoseStack poseStack, int renderX, int yOffset, Iterable<MobEffectInstance> effects, boolean bl) {
        MobEffectTextureManager mobEffectTextureManager = this.minecraft.getMobEffectTextures();
        int i = this.topPos;

        for (MobEffectInstance mobEffectInstance : effects) {
            MobEffect mobEffect = mobEffectInstance.getEffect();
            TextureAtlasSprite textureAtlasSprite = mobEffectTextureManager.get(mobEffect);
            RenderSystem.setShaderTexture(0, textureAtlasSprite.atlas().location());
            blit(poseStack, renderX + (bl ? 6 : 7), i + 7, this.getBlitOffset(), 18, 18, textureAtlasSprite);
            i += yOffset;
        }
    }

    private void renderLabels(PoseStack poseStack, int renderX, int yOffset, Iterable<MobEffectInstance> effects) {
        int i = this.topPos;

        for (MobEffectInstance mobEffectInstance : effects) {
            Component component = this.getEffectName(mobEffectInstance);
            this.font.drawShadow(poseStack, component, renderX + 10 + 18, i + 6, 16777215);
            String string = MobEffectUtil.formatDuration(mobEffectInstance, 1.0F);
            this.font.drawShadow(poseStack, string, renderX + 10 + 18, i + 6 + 10, 8355711);
            i += yOffset;
        }
    }

    private Component getEffectName(MobEffectInstance effect) {
        MutableComponent mutableComponent = effect.getEffect().getDisplayName().copy();
        if (effect.getAmplifier() >= 1 && effect.getAmplifier() <= 9) {
            mutableComponent.append(" ").append(new TranslatableComponent("enchantment.level." + (effect.getAmplifier() + 1)));
        }

        return mutableComponent;
    }
}

