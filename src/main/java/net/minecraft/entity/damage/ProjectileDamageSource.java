package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.CommonI18n;

public class ProjectileDamageSource extends EntityDamageSource {
    private Entity attacker;

    public ProjectileDamageSource(String var1, Entity var2, Entity var3) {
        super(var1, var2);
        this.attacker = var3;
    }

    @Override
    public Entity getSource() {
        return this.source;
    }

    @Override
    public Entity getAttacker() {
        return this.attacker;
    }

    @Override
    public ChatMessage method_6079(LivingEntity var1) {
        String var2 = this.attacker == null ? this.source.getLocalizationKey() : this.attacker.getLocalizationKey();
        ItemStack var3 = this.attacker instanceof LivingEntity ? ((LivingEntity)this.attacker).getStackInHand() : null;
        String var4 = "death.attack." + this.name;
        String var5 = var4 + ".item";
        return var3 != null && var3.hasCustomName() && CommonI18n.hasTranslation(var5)
            ? ChatMessage.createTranslateMessage(var5, var1.getLocalizationKey(), var2, var3.getCustomName())
            : ChatMessage.createTranslateMessage(var4, var1.getLocalizationKey(), var2);
    }
}

