package de.cas_ual_ty.spells.spell.action.attribute;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class GetAttributeModifierAction extends AffectSingleTypeAction<LivingEntityTarget>
{
    public static Codec<GetAttributeModifierAction> makeCodec(SpellActionType<GetAttributeModifierAction> type)
    {
        ActionCodecBuilder<GetAttributeModifierAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("attribute")), GetAttributeModifierAction::getAttribute);
        var field3 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("id")), GetAttributeModifierAction::getId);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_present"), "", GetAttributeModifierAction::getIsPresent);
        var field5 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("amount"), "", GetAttributeModifierAction::getAmount);
        var field6 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("operation"), "", GetAttributeModifierAction::getOperation);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var attribute = values.get(field2);
            var id = values.get(field3);
            var position = values.get(field4);
            var amount = values.get(field5);
            var operation = values.get(field6);
            return new GetAttributeModifierAction(type, activation, source, attribute, id, position, amount, operation);
        });
    }

    public static GetAttributeModifierAction make(Object activation, Object source, DynamicCtxVar<String> attribute, DynamicCtxVar<String> id, String isPresent, String amount, String operation)
    {
        return new GetAttributeModifierAction(SpellActionTypes.GET_ATTRIBUTE_MODIFIER.get(), activation.toString(), source.toString(), attribute, id, isPresent, amount, operation);
    }

    protected DynamicCtxVar<String> attribute;
    protected DynamicCtxVar<String> id;
    protected String isPresent;
    protected String amount;
    protected String operation;

    public GetAttributeModifierAction(SpellActionType<?> type)
    {
        super(type);
    }

    public GetAttributeModifierAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<String> attribute, DynamicCtxVar<String> id, String isPresent, String amount, String operation)
    {
        super(type, activation, source);
        this.attribute = attribute;
        this.id = id;
        this.isPresent = isPresent;
        this.amount = amount;
        this.operation = operation;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }

    public DynamicCtxVar<String> getAttribute()
    {
        return attribute;
    }

    public DynamicCtxVar<String> getId()
    {
        return id;
    }

    public String getIsPresent()
    {
        return isPresent;
    }

    public String getAmount()
    {
        return amount;
    }
    
    public String getOperation()
    {
        return operation;
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget t)
    {
        SpellsUtil.stringToHolder(ctx, attribute, BuiltInRegistries.ATTRIBUTE).ifPresent(attribute1 ->
        {
            AttributeInstance a = t.getLivingEntity().getAttribute(attribute1);

            if(a != null)
            {
                id.getValue(ctx).ifPresent(id1 ->
                {
                    ResourceLocation rl = ResourceLocation.parse(id1);

                    if(a.hasModifier(rl))
                    {
                        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isPresent, true);

                        AttributeModifier m = a.getModifier(rl);
                        if(m != null)
                        {
                            ctx.setCtxVar(CtxVarTypes.DOUBLE.get(), amount, m.amount());
                            ctx.setCtxVar(CtxVarTypes.STRING.get(), operation, SpellsUtil.operationToString(m.operation()));
                        }
                    }
                    else
                    {
                        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isPresent, false);
                    }
                });
            }
        });
    }
}
