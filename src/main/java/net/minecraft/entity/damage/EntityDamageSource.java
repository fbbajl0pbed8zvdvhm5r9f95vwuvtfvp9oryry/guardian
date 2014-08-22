package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class EntityDamageSource extends DamageSource {
    protected Entity source;
    private boolean thorns = false;

    public EntityDamageSource(String var1, Entity var2) {
        super(var1);
        this.source = var2;
    }

    public EntityDamageSource setThorns() {
        this.thorns = true;
        return this;
    }

    public boolean hasThorns() {
        return this.thorns;
    }

    @Override
    public Entity getAttacker() {
        return this.source;
    }

    @Override
    public Text getDeathMessage(LivingEntity var1) {
        ItemStack var2 = this.source instanceof LivingEntity ? ((LivingEntity)this.source).getDisplayItemInHand() : null;
        String var3 = "death.attack." + this.name;
        String var4 = var3 + ".item";
        return var2 != null && var2.hasCustomHoverName() && I18n.hasTranslation(var4)
            ? new TranslatableText(var4, var1.getDisplayName(), this.source.getDisplayName(), var2.getDisplayName())
            : new TranslatableText(var3, var1.getDisplayName(), this.source.getDisplayName());
    }

    @Override
    public boolean isScaledWithDifficulty() {
        return this.source != null && this.source instanceof LivingEntity && !(this.source instanceof PlayerEntity);
    }
}

