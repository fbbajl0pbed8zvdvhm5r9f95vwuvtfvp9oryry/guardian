package net.minecraft.world.item;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

public class AnimalArmorItem extends ArmorItem {
    private final ResourceLocation textureLocation;
    private final AnimalArmorItem.BodyType bodyType;

    public AnimalArmorItem(Holder<ArmorMaterial> holder, AnimalArmorItem.BodyType bodyType, Item.Properties properties) {
        super(holder, ArmorItem.Type.BODY, properties);
        this.bodyType = bodyType;
        this.textureLocation = bodyType.textureLocator.apply(holder.unwrapKey().orElseThrow().location());
    }

    public ResourceLocation getTexture() {
        return this.textureLocation;
    }

    public AnimalArmorItem.BodyType getBodyType() {
        return this.bodyType;
    }

    public enum BodyType {
        EQUESTRIAN(resourceLocation -> resourceLocation.withPath(string -> "textures/entity/horse/armor/horse_armor_" + string + ".png")),
        CANINE(resourceLocation -> resourceLocation.withPath("textures/entity/wolf/wolf_armor.png"));

        final Function<ResourceLocation, ResourceLocation> textureLocator;

        BodyType(Function<ResourceLocation, ResourceLocation> function) {
            this.textureLocator = function;
        }
    }
}

