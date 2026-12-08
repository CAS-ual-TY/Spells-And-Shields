package de.cas_ual_ty.spells.spell.action.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
        return RecordCodecBuilder.create(instance -> instance.group(
                activationCodec(),
                singleTargetCodec(),
                Codec.STRING.fieldOf(ParamNames.var("light")).forGetter(GetLightLevelAction::getLight),
                Codec.STRING.fieldOf(ParamNames.var("block_light")).forGetter(GetLightLevelAction::getBlockLight),
                Codec.STRING.fieldOf(ParamNames.var("sky_light")).forGetter(GetLightLevelAction::getSkyLight)
        ).apply(instance, (activation, singleTarget, light, blockLight, skyLight) -> new GetLightLevelAction(type, activation, singleTarget, light, blockLight, skyLight)));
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
