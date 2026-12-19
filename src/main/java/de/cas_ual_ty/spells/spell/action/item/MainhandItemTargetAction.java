package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import net.minecraft.world.InteractionHand;

public class MainhandItemTargetAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<MainhandItemTargetAction> makeCodec(SpellActionType<MainhandItemTargetAction> type)
    {
        ActionCodecBuilder<MainhandItemTargetAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.destinationTarget("item")), MainhandItemTargetAction::getDst);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var dst = values.get(field2);
            return new MainhandItemTargetAction(type, activation, source, dst);
        });
    }
    
    public static MainhandItemTargetAction make(Object activation, Object source, String dst)
    {
        return new MainhandItemTargetAction(SpellActionTypes.MAINHAND_ITEM_TARGET.get(), activation.toString(), source.toString(), dst);
    }
    
    protected String dst;
    
    public MainhandItemTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public MainhandItemTargetAction(SpellActionType<?> type, String activation, String source, String dst)
    {
        super(type, activation, source);
        this.dst = dst;
    }
    
    public String getDst()
    {
        return dst;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        ctx.getOrCreateTargetGroup(dst).addTargets(Target.of(playerTarget.getLevel(), playerTarget.getPlayer().getMainHandItem(), item -> playerTarget.getPlayer().setItemInHand(InteractionHand.MAIN_HAND, item), playerTarget.getPlayer().isCreative()));
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
}
