package net.minecraft.client.renderer.item;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractSkullBlock;

@Environment(EnvType.CLIENT)
public class ItemModelResolver {
    private final Function<ResourceLocation, ItemModel> modelGetter;
    private final Function<ResourceLocation, ClientItem.Properties> clientProperties;

    public ItemModelResolver(ModelManager modelManager) {
        this.modelGetter = modelManager::getItemModel;
        this.clientProperties = modelManager::getItemProperties;
    }

    public void updateForLiving(
        ItemStackRenderState itemStackRenderState, ItemStack itemStack, ItemDisplayContext itemDisplayContext, LivingEntity livingEntity
    ) {
        this.updateForTopItem(
            itemStackRenderState, itemStack, itemDisplayContext, livingEntity.level(), livingEntity, livingEntity.getId() + itemDisplayContext.ordinal()
        );
    }

    public void updateForNonLiving(ItemStackRenderState itemStackRenderState, ItemStack itemStack, ItemDisplayContext itemDisplayContext, Entity entity) {
        this.updateForTopItem(itemStackRenderState, itemStack, itemDisplayContext, entity.level(), null, entity.getId());
    }

    public void updateForTopItem(
        ItemStackRenderState itemStackRenderState,
        ItemStack itemStack,
        ItemDisplayContext itemDisplayContext,
        @Nullable Level level,
        @Nullable LivingEntity livingEntity,
        int i
    ) {
        itemStackRenderState.clear();
        if (!itemStack.isEmpty()) {
            itemStackRenderState.displayContext = itemDisplayContext;
            this.appendItemLayers(itemStackRenderState, itemStack, itemDisplayContext, level, livingEntity, i);
        }
    }

    private static void fixupSkullProfile(ItemStack itemStack) {
        if (itemStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock) {
            ResolvableProfile resolvableProfile = itemStack.get(DataComponents.PROFILE);
            if (resolvableProfile != null && !resolvableProfile.isResolved()) {
                itemStack.remove(DataComponents.PROFILE);
                resolvableProfile.resolve()
                    .thenAcceptAsync(resolvableProfilex -> itemStack.set(DataComponents.PROFILE, resolvableProfilex), Minecraft.getInstance());
            }
        }
    }

    public void appendItemLayers(
        ItemStackRenderState itemStackRenderState,
        ItemStack itemStack,
        ItemDisplayContext itemDisplayContext,
        @Nullable Level level,
        @Nullable LivingEntity livingEntity,
        int i
    ) {
        fixupSkullProfile(itemStack);
        ResourceLocation resourceLocation = itemStack.get(DataComponents.ITEM_MODEL);
        if (resourceLocation != null) {
            this.modelGetter
                .apply(resourceLocation)
                .update(
                    itemStackRenderState, itemStack, this, itemDisplayContext, level instanceof ClientLevel clientLevel ? clientLevel : null, livingEntity, i
                );
        }
    }

    public boolean shouldPlaySwapAnimation(ItemStack itemStack) {
        ResourceLocation resourceLocation = itemStack.get(DataComponents.ITEM_MODEL);
        return resourceLocation == null ? true : this.clientProperties.apply(resourceLocation).handAnimationOnSwap();
    }

    public ItemModel get(ResourceLocation resourceLocation) {
        return this.modelGetter.apply(resourceLocation);
    }
}

