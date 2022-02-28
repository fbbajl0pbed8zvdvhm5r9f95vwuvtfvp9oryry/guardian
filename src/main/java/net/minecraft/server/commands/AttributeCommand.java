package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AttributeCommand {
    private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(
        object -> new TranslatableComponent("commands.attribute.failed.entity", object)
    );
    private static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ATTRIBUTE = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableComponent("commands.attribute.failed.no_attribute", object, object2)
    );
    private static final Dynamic3CommandExceptionType ERROR_NO_SUCH_MODIFIER = new Dynamic3CommandExceptionType(
        (object, object2, object3) -> new TranslatableComponent("commands.attribute.failed.no_modifier", object2, object, object3)
    );
    private static final Dynamic3CommandExceptionType ERROR_MODIFIER_ALREADY_PRESENT = new Dynamic3CommandExceptionType(
        (object, object2, object3) -> new TranslatableComponent("commands.attribute.failed.modifier_already_present", object3, object2, object)
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("attribute")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .then(
                            Commands.argument("attribute", ResourceKeyArgument.key(Registry.ATTRIBUTE_REGISTRY))
                                .then(
                                    Commands.literal("get")
                                        .executes(
                                            commandContext -> getAttributeValue(
                                                commandContext.getSource(),
                                                EntityArgument.getEntity(commandContext, "target"),
                                                ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                1.0
                                            )
                                        )
                                        .then(
                                            Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                .executes(
                                                    commandContext -> getAttributeValue(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntity(commandContext, "target"),
                                                        ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                        DoubleArgumentType.getDouble(commandContext, "scale")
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
                                                            commandContext -> setAttributeBase(
                                                                commandContext.getSource(),
                                                                EntityArgument.getEntity(commandContext, "target"),
                                                                ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                DoubleArgumentType.getDouble(commandContext, "value")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            Commands.literal("get")
                                                .executes(
                                                    commandContext -> getAttributeBase(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntity(commandContext, "target"),
                                                        ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                        1.0
                                                    )
                                                )
                                                .then(
                                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                        .executes(
                                                            commandContext -> getAttributeBase(
                                                                commandContext.getSource(),
                                                                EntityArgument.getEntity(commandContext, "target"),
                                                                ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                DoubleArgumentType.getDouble(commandContext, "scale")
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
                                                                            Commands.literal("add")
                                                                                .executes(
                                                                                    commandContext -> addModifier(
                                                                                        commandContext.getSource(),
                                                                                        EntityArgument.getEntity(commandContext, "target"),
                                                                                        ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                                        UuidArgument.getUuid(commandContext, "uuid"),
                                                                                        StringArgumentType.getString(commandContext, "name"),
                                                                                        DoubleArgumentType.getDouble(commandContext, "value"),
                                                                                        AttributeModifier.Operation.ADDITION
                                                                                    )
                                                                                )
                                                                        )
                                                                        .then(
                                                                            Commands.literal("multiply")
                                                                                .executes(
                                                                                    commandContext -> addModifier(
                                                                                        commandContext.getSource(),
                                                                                        EntityArgument.getEntity(commandContext, "target"),
                                                                                        ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                                        UuidArgument.getUuid(commandContext, "uuid"),
                                                                                        StringArgumentType.getString(commandContext, "name"),
                                                                                        DoubleArgumentType.getDouble(commandContext, "value"),
                                                                                        AttributeModifier.Operation.MULTIPLY_TOTAL
                                                                                    )
                                                                                )
                                                                        )
                                                                        .then(
                                                                            Commands.literal("multiply_base")
                                                                                .executes(
                                                                                    commandContext -> addModifier(
                                                                                        commandContext.getSource(),
                                                                                        EntityArgument.getEntity(commandContext, "target"),
                                                                                        ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                                        UuidArgument.getUuid(commandContext, "uuid"),
                                                                                        StringArgumentType.getString(commandContext, "name"),
                                                                                        DoubleArgumentType.getDouble(commandContext, "value"),
                                                                                        AttributeModifier.Operation.MULTIPLY_BASE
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
                                                            commandContext -> removeModifier(
                                                                commandContext.getSource(),
                                                                EntityArgument.getEntity(commandContext, "target"),
                                                                ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                UuidArgument.getUuid(commandContext, "uuid")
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
                                                                    commandContext -> getAttributeModifier(
                                                                        commandContext.getSource(),
                                                                        EntityArgument.getEntity(commandContext, "target"),
                                                                        ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                        UuidArgument.getUuid(commandContext, "uuid"),
                                                                        1.0
                                                                    )
                                                                )
                                                                .then(
                                                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                                                        .executes(
                                                                            commandContext -> getAttributeModifier(
                                                                                commandContext.getSource(),
                                                                                EntityArgument.getEntity(commandContext, "target"),
                                                                                ResourceKeyArgument.getAttribute(commandContext, "attribute"),
                                                                                UuidArgument.getUuid(commandContext, "uuid"),
                                                                                DoubleArgumentType.getDouble(commandContext, "scale")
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

    private static AttributeInstance getAttributeInstance(Entity target, Attribute attribute) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getLivingEntity(target).getAttributes().getInstance(attribute);
        if (attributeInstance == null) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(target.getName(), new TranslatableComponent(attribute.getDescriptionId()));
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

    private static LivingEntity getEntityWithAttribute(Entity target, Attribute attribute) throws CommandSyntaxException {
        LivingEntity livingEntity = getLivingEntity(target);
        if (!livingEntity.getAttributes().hasAttribute(attribute)) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(target.getName(), new TranslatableComponent(attribute.getDescriptionId()));
        } else {
            return livingEntity;
        }
    }

    private static int getAttributeValue(CommandSourceStack source, Entity target, Attribute attribute, double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(target, attribute);
        double d = livingEntity.getAttributeValue(attribute);
        source.sendSuccess(
            new TranslatableComponent("commands.attribute.value.get.success", new TranslatableComponent(attribute.getDescriptionId()), target.getName(), d),
            false
        );
        return (int)(d * scale);
    }

    private static int getAttributeBase(CommandSourceStack source, Entity target, Attribute attribute, double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(target, attribute);
        double d = livingEntity.getAttributeBaseValue(attribute);
        source.sendSuccess(
            new TranslatableComponent("commands.attribute.base_value.get.success", new TranslatableComponent(attribute.getDescriptionId()), target.getName(), d),
            false
        );
        return (int)(d * scale);
    }

    private static int getAttributeModifier(CommandSourceStack source, Entity target, Attribute attribute, UUID uuid, double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(target, attribute);
        AttributeMap attributeMap = livingEntity.getAttributes();
        if (!attributeMap.hasModifier(attribute, uuid)) {
            throw ERROR_NO_SUCH_MODIFIER.create(target.getName(), new TranslatableComponent(attribute.getDescriptionId()), uuid);
        }

        double d = attributeMap.getModifierValue(attribute, uuid);
        source.sendSuccess(
            new TranslatableComponent(
                "commands.attribute.modifier.value.get.success", uuid, new TranslatableComponent(attribute.getDescriptionId()), target.getName(), d
            ),
            false
        );
        return (int)(d * scale);
    }

    private static int setAttributeBase(CommandSourceStack source, Entity target, Attribute attribute, double value) throws CommandSyntaxException {
        getAttributeInstance(target, attribute).setBaseValue(value);
        source.sendSuccess(
            new TranslatableComponent(
                "commands.attribute.base_value.set.success", new TranslatableComponent(attribute.getDescriptionId()), target.getName(), value
            ),
            false
        );
        return 1;
    }

    private static int addModifier(
        CommandSourceStack source, Entity target, Attribute attribute, UUID uuid, String name, double value, AttributeModifier.Operation operation
    ) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getAttributeInstance(target, attribute);
        AttributeModifier attributeModifier = new AttributeModifier(uuid, name, value, operation);
        if (attributeInstance.hasModifier(attributeModifier)) {
            throw ERROR_MODIFIER_ALREADY_PRESENT.create(target.getName(), new TranslatableComponent(attribute.getDescriptionId()), uuid);
        }

        attributeInstance.addPermanentModifier(attributeModifier);
        source.sendSuccess(
            new TranslatableComponent(
                "commands.attribute.modifier.add.success", uuid, new TranslatableComponent(attribute.getDescriptionId()), target.getName()
            ),
            false
        );
        return 1;
    }

    private static int removeModifier(CommandSourceStack source, Entity target, Attribute attribute, UUID uuid) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getAttributeInstance(target, attribute);
        if (attributeInstance.removePermanentModifier(uuid)) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.attribute.modifier.remove.success", uuid, new TranslatableComponent(attribute.getDescriptionId()), target.getName()
                ),
                false
            );
            return 1;
        } else {
            throw ERROR_NO_SUCH_MODIFIER.create(target.getName(), new TranslatableComponent(attribute.getDescriptionId()), uuid);
        }
    }
}

