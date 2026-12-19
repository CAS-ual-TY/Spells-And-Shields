package de.cas_ual_ty.spells.spell.action.level;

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
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class GetFluidAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<GetFluidAction> makeCodec(SpellActionType<GetFluidAction> type)
    {
        ActionCodecBuilder<GetFluidAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("fluid"), "", GetFluidAction::getFluid);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("fluid_state"), "", GetFluidAction::getFluidState);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_fluid"), "", GetFluidAction::getIsFluid);
        var field5 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_source"), "", GetFluidAction::getIsSource);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var fluid = values.get(field2);
            var fluidState = values.get(field3);
            var isFluid = values.get(field4);
            var isSource = values.get(field5);
            return new GetFluidAction(type, activation, singleTarget, fluid, fluidState, isFluid, isSource);
        });
    }
    
    public static GetFluidAction make(Object activation, Object singleTarget, String fluid, String fluidState, String isFluid, String isSource)
    {
        return new GetFluidAction(SpellActionTypes.GET_FLUID.get(), activation.toString(), singleTarget.toString(), fluid, fluidState, isFluid, isSource);
    }
    
    protected String fluid;
    protected String fluidState;
    protected String isFluid;
    protected String isSource;
    
    public GetFluidAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetFluidAction(SpellActionType<?> type, String activation, String singleTarget, String fluid, String fluidState, String isFluid, String isSource)
    {
        super(type, activation, singleTarget);
        this.fluid = fluid;
        this.fluidState = fluidState;
        this.isFluid = isFluid;
        this.isSource = isSource;
    }
    
    public String getFluid()
    {
        return fluid;
    }
    
    public String getFluidState()
    {
        return fluidState;
    }
    
    public String getIsFluid()
    {
        return isFluid;
    }
    
    public String getIsSource()
    {
        return isSource;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        FluidState fluidState = ctx.level.getFluidState(positionTarget.getBlockPos());
        ResourceLocation id = NeoForgeRegistries.FLUID_TYPES.getKey(fluidState.getFluidType());
        
        if(id == null)
        {
            return;
        }
        
        if(!fluidState.isEmpty())
        {
            ctx.setCtxVar(CtxVarTypes.TAG.get(), this.fluidState, SpellsUtil.stateToTag(fluidState));
        }
        
        ctx.setCtxVar(CtxVarTypes.STRING.get(), fluid, id.toString());
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isFluid, !fluidState.isEmpty());
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isSource, fluidState.isSource());
    }
}
