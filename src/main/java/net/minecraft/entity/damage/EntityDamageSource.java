package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.CommonI18n;

public class EntityDamageSource extends DamageSource {
    protected Entity source;

    public EntityDamageSource(String var1, Entity var2) {
        super(var1);
        this.source = var2;
    }

    @Override
    public Entity getAttacker() {
        return this.source;
    }

    @Override
    public ChatMessage method_6079(LivingEntity var1) {
        ItemStack var2 = this.source instanceof LivingEntity ? ((LivingEntity)this.source).getStackInHand() : null;
        String var3 = "death.attack." + this.name;
        String var4 = var3 + ".item";
        return var2 != null && var2.hasCustomName() && CommonI18n.hasTranslation(var4)
            ? ChatMessage.createTranslateMessage(var4, var1.getLocalizationKey(), this.source.getLocalizationKey(), var2.getCustomName())
            : ChatMessage.createTranslateMessage(var3, var1.getLocalizationKey(), this.source.getLocalizationKey());
    }

    @Override
    public boolean isScaledWithDifficulty() {
        return this.source != null && this.source instanceof LivingEntity && !(this.source instanceof PlayerEntity);
    }
}

