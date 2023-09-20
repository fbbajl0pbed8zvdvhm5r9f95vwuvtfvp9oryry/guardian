package net.minecraft.world.item.armortrim;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public class ArmorTrim {
    public static final Codec<ArmorTrim> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                TrimMaterial.CODEC.fieldOf("material").forGetter(ArmorTrim::material), TrimPattern.CODEC.fieldOf("pattern").forGetter(ArmorTrim::pattern)
            )
            .apply(instance, ArmorTrim::new)
    );
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String TAG_TRIM_ID = "Trim";
    private static final Component UPGRADE_TITLE = Component.translatable(Util.makeDescriptionId("item", new ResourceLocation("smithing_template.upgrade")))
        .withStyle(ChatFormatting.GRAY);
    private final Holder<TrimMaterial> material;
    private final Holder<TrimPattern> pattern;
    private final Function<ArmorMaterial, ResourceLocation> innerTexture;
    private final Function<ArmorMaterial, ResourceLocation> outerTexture;

    public ArmorTrim(Holder<TrimMaterial> material, Holder<TrimPattern> pattern) {
        this.material = material;
        this.pattern = pattern;
        this.innerTexture = Util.memoize(armorMaterial -> {
            ResourceLocation resourceLocation = pattern.value().assetId();
            String string = this.getColorPaletteSuffix(armorMaterial);
            return resourceLocation.withPath(string2 -> "trims/models/armor/" + string2 + "_leggings_" + string);
        });
        this.outerTexture = Util.memoize(armorMaterial -> {
            ResourceLocation resourceLocation = pattern.value().assetId();
            String string = this.getColorPaletteSuffix(armorMaterial);
            return resourceLocation.withPath(string2 -> "trims/models/armor/" + string2 + "_" + string);
        });
    }

    private String getColorPaletteSuffix(ArmorMaterial armorMaterial) {
        Map<ArmorMaterials, String> map = this.material.value().overrideArmorMaterials();
        return armorMaterial instanceof ArmorMaterials && map.containsKey(armorMaterial) ? map.get(armorMaterial) : this.material.value().assetName();
    }

    public boolean hasPatternAndMaterial(Holder<TrimPattern> pattern, Holder<TrimMaterial> material) {
        return pattern == this.pattern && material == this.material;
    }

    public Holder<TrimPattern> pattern() {
        return this.pattern;
    }

    public Holder<TrimMaterial> material() {
        return this.material;
    }

    public ResourceLocation innerTexture(ArmorMaterial armorMaterial) {
        return this.innerTexture.apply(armorMaterial);
    }

    public ResourceLocation outerTexture(ArmorMaterial armorMaterial) {
        return this.outerTexture.apply(armorMaterial);
    }

    @Override
    public boolean equals(Object other) {
        return !(other instanceof ArmorTrim armorTrim) ? false : armorTrim.pattern == this.pattern && armorTrim.material == this.material;
    }

    public static boolean setTrim(RegistryAccess registryAccess, ItemStack armor, ArmorTrim trim) {
        if (armor.is(ItemTags.TRIMMABLE_ARMOR)) {
            armor.getOrCreateTag().put("Trim", CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registryAccess), trim).result().orElseThrow());
            return true;
        } else {
            return false;
        }
    }

    public static Optional<ArmorTrim> getTrim(RegistryAccess registryAccess, ItemStack armor, boolean skipLogging) {
        if (armor.is(ItemTags.TRIMMABLE_ARMOR) && armor.getTag() != null && armor.getTag().contains("Trim")) {
            CompoundTag compoundTag = armor.getTagElement("Trim");
            ArmorTrim armorTrim = CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, registryAccess), compoundTag).resultOrPartial(string -> {
                if (!skipLogging) {
                    LOGGER.warn(string);
                }
            }).orElse(null);
            return Optional.ofNullable(armorTrim);
        } else {
            return Optional.empty();
        }
    }

    public static void appendUpgradeHoverText(ItemStack armor, RegistryAccess registryAccess, List<Component> tooltip) {
        Optional<ArmorTrim> optional = getTrim(registryAccess, armor, true);
        if (optional.isPresent()) {
            ArmorTrim armorTrim = optional.get();
            tooltip.add(UPGRADE_TITLE);
            tooltip.add(CommonComponents.space().append(armorTrim.pattern().value().copyWithStyle(armorTrim.material())));
            tooltip.add(CommonComponents.space().append(armorTrim.material().value().description()));
        }
    }
}

