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

/**
 * Gets the biome ID at a position.
 */
public class GetBiomeAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<GetBiomeAction> makeCodec(SpellActionType<GetBiomeAction> type)
    {
        ActionCodecBuilder<GetBiomeAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("biome")), GetBiomeAction::getBiome);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var biome = values.get(field2);
            return new GetBiomeAction(type, activation, singleTarget, biome);
        });
    }
    
    public static GetBiomeAction make(Object activation, Object singleTarget, String biome)
    {
        return new GetBiomeAction(SpellActionTypes.GET_BIOME.get(), activation.toString(), singleTarget.toString(), biome);
    }
    
    protected String biome;
    
    public GetBiomeAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetBiomeAction(SpellActionType<?> type, String activation, String singleTarget, String biome)
    {
        super(type, activation, singleTarget);
        this.biome = biome;
    }
    
    public String getBiome()
    {
        return biome;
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
        ctx.level.getBiome(pos).unwrapKey().ifPresent(key -> ctx.setCtxVar(CtxVarTypes.STRING.get(), biome, key.location().toString()));
    }
}
