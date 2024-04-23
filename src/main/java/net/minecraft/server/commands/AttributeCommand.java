package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.UUID;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AttributeCommand {
    private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(
        entityName -> Component.translatableEscape("commands.attribute.failed.entity", entityName)
    );
    private static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ATTRIBUTE = new Dynamic2CommandExceptionType(
        (entityName, attributeName) -> Component.translatableEscape("commands.attribute.failed.no_attribute", entityName, attributeName)
    );
    private static final Dynamic3CommandExceptionType ERROR_NO_SUCH_MODIFIER = new Dynamic3CommandExceptionType(
        (entityName, attributeName, attributeUuid) -> Component.translatableEscape(
            "commands.attribute.failed.no_modifier", attributeName, entityName, attributeUuid
        )
    );
    private static final Dynamic3CommandExceptionType ERROR_MODIFIER_ALREADY_PRESENT = new Dynamic3CommandExceptionType(
        (entityName, attributeName, attributeUuid) -> Component.translatableEscape(
            "commands.attribute.failed.modifier_already_present", attributeUuid, attributeName, entityName
        )
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
            Commands.literal("attribute")
                .requires(source -> source.hasPermission(2))
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .then(
                            Commands.argument("attribute", ResourceArgument.resource(context, Registries.ATTRIBUTE))
                                .then(
                                    Commands.literal("get")
                                        .executes(
                                            contextx -> getAttributeValue(
                                                (CommandSourceStack)contextx.getSource(),
                                                EntityArgument.getEntity(contextx, "target"),
                                                ResourceArgument.getAttribute(contextx, "attribute"),
                                                1.0
                                            )
                                        )
                                        .then(
                                            Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                .executes(
                                                    contextx -> getAttributeValue(
                                                        (CommandSourceStack)contextx.getSource(),
                                                        EntityArgument.getEntity(contextx, "target"),
                                                        ResourceArgument.getAttribute(contextx, "attribute"),
                                                        DoubleArgumentType.getDouble(contextx, "scale")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("base")
                                        .then(
                                            Commands.literal("set")
                                                .then(
                                                    Commands.argument("value", DoubleArgumentType.doubleArg())
                                                        .executes(
                                                            contextx -> setAttributeBase(
                                                                (CommandSourceStack)contextx.getSource(),
                                                                EntityArgument.getEntity(contextx, "target"),
                                                                ResourceArgument.getAttribute(contextx, "attribute"),
                                                                DoubleArgumentType.getDouble(contextx, "value")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            Commands.literal("get")
                                                .executes(
                                                    contextx -> getAttributeBase(
                                                        (CommandSourceStack)contextx.getSource(),
                                                        EntityArgument.getEntity(contextx, "target"),
                                                        ResourceArgument.getAttribute(contextx, "attribute"),
                                                        1.0
                                                    )
                                                )
                                                .then(
                                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                        .executes(
                                                            contextx -> getAttributeBase(
                                                                (CommandSourceStack)contextx.getSource(),
                                                                EntityArgument.getEntity(contextx, "target"),
                                                                ResourceArgument.getAttribute(contextx, "attribute"),
                                                                DoubleArgumentType.getDouble(contextx, "scale")
                                                            )
                                                        )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("modifier")
                                        .then(
                                            Commands.literal("add")
                                                .then(
                                                    Commands.argument("uuid", UuidArgument.uuid())
                                                        .then(
                                                            Commands.argument("name", StringArgumentType.string())
                                                                .then(
                                                                    Commands.argument("value", DoubleArgumentType.doubleArg())
                                                                        .then(
                                                                            Commands.literal("add_value")
                                                                                .executes(
                                                                                    contextx -> addModifier(
                                                                                        (CommandSourceStack)contextx.getSource(),
                                                                                        EntityArgument.getEntity(contextx, "target"),
                                                                                        ResourceArgument.getAttribute(contextx, "attribute"),
                                                                                        UuidArgument.getUuid(contextx, "uuid"),
                                                                                        StringArgumentType.getString(contextx, "name"),
                                                                                        DoubleArgumentType.getDouble(contextx, "value"),
                                                                                        AttributeModifier.Operation.ADD_VALUE
                                                                                    )
                                                                                )
                                                                        )
                                                                        .then(
                                                                            Commands.literal("add_multiplied_base")
                                                                                .executes(
                                                                                    contextx -> addModifier(
                                                                                        (CommandSourceStack)contextx.getSource(),
                                                                                        EntityArgument.getEntity(contextx, "target"),
                                                                                        ResourceArgument.getAttribute(contextx, "attribute"),
                                                                                        UuidArgument.getUuid(contextx, "uuid"),
                                                                                        StringArgumentType.getString(contextx, "name"),
                                                                                        DoubleArgumentType.getDouble(contextx, "value"),
                                                                                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                                                                                    )
                                                                                )
                                                                        )
                                                                        .then(
                                                                            Commands.literal("add_multiplied_total")
                                                                                .executes(
                                                                                    contextx -> addModifier(
                                                                                        (CommandSourceStack)contextx.getSource(),
                                                                                        EntityArgument.getEntity(contextx, "target"),
                                                                                        ResourceArgument.getAttribute(contextx, "attribute"),
                                                                                        UuidArgument.getUuid(contextx, "uuid"),
                                                                                        StringArgumentType.getString(contextx, "name"),
                                                                                        DoubleArgumentType.getDouble(contextx, "value"),
                                                                                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                                                                                    )
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                        .then(
                                            Commands.literal("remove")
                                                .then(
                                                    Commands.argument("uuid", UuidArgument.uuid())
                                                        .executes(
                                                            contextx -> removeModifier(
                                                                (CommandSourceStack)contextx.getSource(),
                                                                EntityArgument.getEntity(contextx, "target"),
                                                                ResourceArgument.getAttribute(contextx, "attribute"),
                                                                UuidArgument.getUuid(contextx, "uuid")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            Commands.literal("value")
                                                .then(
                                                    Commands.literal("get")
                                                        .then(
                                                            Commands.argument("uuid", UuidArgument.uuid())
                                                                .executes(
                                                                    contextx -> getAttributeModifier(
                                                                        (CommandSourceStack)contextx.getSource(),
                                                                        EntityArgument.getEntity(contextx, "target"),
                                                                        ResourceArgument.getAttribute(contextx, "attribute"),
                                                                        UuidArgument.getUuid(contextx, "uuid"),
                                                                        1.0
                                                                    )
                                                                )
                                                                .then(
                                                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                                        .executes(
                                                                            contextx -> getAttributeModifier(
                                                                                (CommandSourceStack)contextx.getSource(),
                                                                                EntityArgument.getEntity(contextx, "target"),
                                                                                ResourceArgument.getAttribute(contextx, "attribute"),
                                                                                UuidArgument.getUuid(contextx, "uuid"),
                                                                                DoubleArgumentType.getDouble(contextx, "scale")
                                                                            )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static AttributeInstance getAttributeInstance(Entity entity, Holder<Attribute> attribute) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getLivingEntity(entity).getAttributes().getInstance(attribute);
        if (attributeInstance == null) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(entity.getName(), getAttributeDescription(attribute));
        } else {
            return attributeInstance;
        }
    }

    private static LivingEntity getLivingEntity(Entity target) throws CommandSyntaxException {
        if (!(target instanceof LivingEntity)) {
            throw ERROR_NOT_LIVING_ENTITY.create(target.getName());
        } else {
            return (LivingEntity)target;
        }
    }

    private static LivingEntity getEntityWithAttribute(Entity entity, Holder<Attribute> attribute) throws CommandSyntaxException {
        LivingEntity livingEntity = getLivingEntity(entity);
        if (!livingEntity.getAttributes().hasAttribute(attribute)) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(entity.getName(), getAttributeDescription(attribute));
        } else {
            return livingEntity;
        }
    }

    private static int getAttributeValue(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(entity, attribute);
        double d = livingEntity.getAttributeValue(attribute);
        source.sendSuccess(() -> Component.translatable("commands.attribute.value.get.success", getAttributeDescription(attribute), entity.getName(), d), false);
        return (int)(d * scale);
    }

    private static int getAttributeBase(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(entity, attribute);
        double d = livingEntity.getAttributeBaseValue(attribute);
        source.sendSuccess(
            () -> Component.translatable("commands.attribute.base_value.get.success", getAttributeDescription(attribute), entity.getName(), d), false
        );
        return (int)(d * scale);
    }

    private static int getAttributeModifier(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, UUID uuid, double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(entity, attribute);
        AttributeMap attributeMap = livingEntity.getAttributes();
        if (!attributeMap.hasModifier(attribute, uuid)) {
            throw ERROR_NO_SUCH_MODIFIER.create(entity.getName(), getAttributeDescription(attribute), uuid);
        }

        double d = attributeMap.getModifierValue(attribute, uuid);
        source.sendSuccess(
            () -> Component.translatable(
                "commands.attribute.modifier.value.get.success", Component.translationArg(uuid), getAttributeDescription(attribute), entity.getName(), d
            ),
            false
        );
        return (int)(d * scale);
    }

    private static int setAttributeBase(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, double value) throws CommandSyntaxException {
        getAttributeInstance(entity, attribute).setBaseValue(value);
        source.sendSuccess(
            () -> Component.translatable("commands.attribute.base_value.set.success", getAttributeDescription(attribute), entity.getName(), value), false
        );
        return 1;
    }

    private static int addModifier(
        CommandSourceStack source, Entity entity, Holder<Attribute> attribute, UUID uuid, String name, double amount, AttributeModifier.Operation operation
    ) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getAttributeInstance(entity, attribute);
        AttributeModifier attributeModifier = new AttributeModifier(uuid, name, amount, operation);
        if (attributeInstance.hasModifier(attributeModifier)) {
            throw ERROR_MODIFIER_ALREADY_PRESENT.create(entity.getName(), getAttributeDescription(attribute), uuid);
        }

        attributeInstance.addPermanentModifier(attributeModifier);
        source.sendSuccess(
            () -> Component.translatable(
                "commands.attribute.modifier.add.success", Component.translationArg(uuid), getAttributeDescription(attribute), entity.getName()
            ),
            false
        );
        return 1;
    }

    private static int removeModifier(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, UUID uuid) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getAttributeInstance(entity, attribute);
        if (attributeInstance.removePermanentModifier(uuid)) {
            source.sendSuccess(
                () -> Component.translatable(
                    "commands.attribute.modifier.remove.success", Component.translationArg(uuid), getAttributeDescription(attribute), entity.getName()
                ),
                false
            );
            return 1;
        } else {
            throw ERROR_NO_SUCH_MODIFIER.create(entity.getName(), getAttributeDescription(attribute), uuid);
        }
    }

    private static Component getAttributeDescription(Holder<Attribute> attribute) {
        return Component.translatable(attribute.value().getDescriptionId());
    }
}

