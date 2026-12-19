package de.cas_ual_ty.spells.spell.action.server;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class ExecutePlayerCommandAction extends AffectTypeAction<PlayerTarget>
{
    public static final int MAX_PERMISSION_LEVEL = 4;
    
    public static Codec<ExecutePlayerCommandAction> makeCodec(SpellActionType<ExecutePlayerCommandAction> type)
    {
        ActionCodecBuilder<ExecutePlayerCommandAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("command")), ExecutePlayerCommandAction::getCommand);
        var field3 = codecBuilder.field(Codec.INT.optionalFieldOf(ParamNames.paramIntImm("permission_level")).xmap(o -> o.orElse(MAX_PERMISSION_LEVEL), Optional::ofNullable), ExecutePlayerCommandAction::getPermissionLevel, ParamNames.paramIntImm("permission_level"), Codec.INT, MAX_PERMISSION_LEVEL);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var command = values.get(field2);
            var permissionLevel = values.get(field3);
            return new ExecutePlayerCommandAction(type, activation, multiTargets, command, permissionLevel);
        });
    }
    
    public static ExecutePlayerCommandAction make(Object activation, Object multiTargets, DynamicCtxVar<String> command, int permissionLevel)
    {
        return new ExecutePlayerCommandAction(SpellActionTypes.EXECUTE_PLAYER_COMMAND.get(), activation.toString(), multiTargets.toString(), command, permissionLevel);
    }
    
    protected DynamicCtxVar<String> command;
    protected int permissionLevel;
    
    public ExecutePlayerCommandAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ExecutePlayerCommandAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<String> command, int permissionLevel)
    {
        super(type, activation, multiTargets);
        this.command = command;
        this.permissionLevel = permissionLevel;
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    public DynamicCtxVar<String> getCommand()
    {
        return command;
    }
    
    public int getPermissionLevel()
    {
        return permissionLevel;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PlayerTarget target)
    {
        if(target.getPlayer() instanceof ServerPlayer player && ctx.level instanceof ServerLevel level)
        {
            command.getValue(ctx).ifPresent(command ->
            {
                CommandSourceStack css = player.createCommandSourceStack().withPermission(permissionLevel);
                if(permissionLevel != -1)
                {
                    css = css.withPermission(permissionLevel);
                }
                level.getServer().getCommands().performPrefixedCommand(css, command);
            });
        }
    }
}
