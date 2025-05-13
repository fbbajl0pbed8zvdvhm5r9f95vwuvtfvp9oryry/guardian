package net.minecraft.dialog;

import com.mojang.serialization.MapCodec;
import net.minecraft.dialog.submit.CommandTemplateSubmitMethod;
import net.minecraft.dialog.submit.CustomFormSubmitMethod;
import net.minecraft.dialog.submit.CustomTemplateSubmitMethod;
import net.minecraft.dialog.submit.SubmitMethod;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class SubmitMethodTypes {
    public static MapCodec<? extends SubmitMethod> registerAndGetDefault(Registry<MapCodec<? extends SubmitMethod>> registry) {
        Registry.register(registry, Identifier.ofVanilla("command_template"), CommandTemplateSubmitMethod.CODEC);
        Registry.register(registry, Identifier.ofVanilla("custom_template"), CustomTemplateSubmitMethod.CODEC);
        return Registry.register(registry, Identifier.ofVanilla("custom_form"), CustomFormSubmitMethod.CODEC);
    }
}

