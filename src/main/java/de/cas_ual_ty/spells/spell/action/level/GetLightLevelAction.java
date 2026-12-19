package de.cas_ual_ty.spells.spell.action.level;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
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
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

/**
 * Gets the light levels (0-15) at a position.
 */
public class GetLightLevelAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<GetLightLevelAction> makeCodec(SpellActionType<GetLightLevelAction> type)
    {
        ActionCodecBuilder<GetLightLevelAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("light"), "", GetLightLevelAction::getLight);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("block_light"), "", GetLightLevelAction::getBlockLight);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("sky_light"), "", GetLightLevelAction::getSkyLight);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var light = values.get(field2);
            var blockLight = values.get(field3);
            var skyLight = values.get(field4);
            return new GetLightLevelAction(type, activation, singleTarget, light, blockLight, skyLight);
        });
    }
    
    public static GetLightLevelAction make(Object activation, Object singleTarget, String light, String blockLight, String skyLight)
    {
        return new GetLightLevelAction(SpellActionTypes.GET_LIGHT_LEVEL.get(), activation.toString(), singleTarget.toString(), light, blockLight, skyLight);
    }
    
    protected String light;
    protected String blockLight;
    protected String skyLight;
    
    public GetLightLevelAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetLightLevelAction(SpellActionType<?> type, String activation, String singleTarget, String light, String blockLight, String skyLight)
    {
        super(type, activation, singleTarget);
        this.light = light;
        this.blockLight = blockLight;
        this.skyLight = skyLight;
    }
    
    public String getLight()
    {
        return light;
    }
    
    public String getBlockLight()
    {
        return blockLight;
    }
    
    public String getSkyLight()
    {
        return skyLight;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        BlockPos pos = positionTarget.getBlockPos();
        // effective light: max of block light and sky light, sky light reduced by night and weather
        ctx.setCtxVar(CtxVarTypes.INT.get(), light, ctx.level.getMaxLocalRawBrightness(pos));
        ctx.setCtxVar(CtxVarTypes.INT.get(), blockLight, ctx.level.getBrightness(LightLayer.BLOCK, pos));
        ctx.setCtxVar(CtxVarTypes.INT.get(), skyLight, ctx.level.getBrightness(LightLayer.SKY, pos));
    }
}
