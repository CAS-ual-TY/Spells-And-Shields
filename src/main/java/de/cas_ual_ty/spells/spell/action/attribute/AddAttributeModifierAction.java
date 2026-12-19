package de.cas_ual_ty.spells.spell.action.attribute;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AddAttributeModifierAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<AddAttributeModifierAction> makeCodec(SpellActionType<AddAttributeModifierAction> type)
    {
        ActionCodecBuilder<AddAttributeModifierAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("attribute")), AddAttributeModifierAction::getAttribute);
        var field3 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("name")), AddAttributeModifierAction::getName);
        var field4 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("amount")), AddAttributeModifierAction::getAmount);
        var field5 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("operation")), AddAttributeModifierAction::getOperation);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var targets = values.get(field1);
            var attribute = values.get(field2);
            var name = values.get(field3);
            var amount = values.get(field4);
            var operation = values.get(field5);
            return new AddAttributeModifierAction(type, activation, targets, attribute, name, amount, operation);
        });
    }

    public static AddAttributeModifierAction make(Object activation, Object targets, DynamicCtxVar<String> attribute, DynamicCtxVar<String> name, DynamicCtxVar<Double> amount, DynamicCtxVar<String> operation)
    {
        return new AddAttributeModifierAction(SpellActionTypes.ADD_ATTRIBUTE_MODIFIER.get(), activation.toString(), targets.toString(), attribute, name, amount, operation);
    }

    protected DynamicCtxVar<String> attribute;
    protected DynamicCtxVar<String> name;
    protected DynamicCtxVar<Double> amount;
    protected DynamicCtxVar<String> operation;

    public AddAttributeModifierAction(SpellActionType<?> type)
    {
        super(type);
    }

    public AddAttributeModifierAction(SpellActionType<?> type, String activation, String targets, DynamicCtxVar<String> attribute, DynamicCtxVar<String> name, DynamicCtxVar<Double> amount, DynamicCtxVar<String> operation)
    {
        super(type, activation, targets);
        this.attribute = attribute;
        this.name = name;
        this.amount = amount;
        this.operation = operation;
    }

    public DynamicCtxVar<String> getAttribute()
    {
        return attribute;
    }

    public DynamicCtxVar<String> getName()
    {
        return name;
    }

    public DynamicCtxVar<Double> getAmount()
    {
        return amount;
    }

    public DynamicCtxVar<String> getOperation()
    {
        return operation;
    }

    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }

    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        SpellsUtil.stringToHolder(ctx, attribute, BuiltInRegistries.ATTRIBUTE).ifPresent(attribute ->
        {
            AttributeInstance a = target.getLivingEntity().getAttribute(attribute);

            if(a != null)
            {
                name.getValue(ctx).ifPresent(name ->
                {
                    amount.getValue(ctx).ifPresent(amount ->
                    {
                        operation.getValue(ctx).map(SpellsUtil::operationFromString).ifPresent(op ->
                        {
                            if(!a.hasModifier(ResourceLocation.parse(name)))
                            {
                                a.addPermanentModifier(new AttributeModifier(ResourceLocation.parse(name), amount, op));
                            }
                        });
                    });
                });
            }
        });
    }
}
