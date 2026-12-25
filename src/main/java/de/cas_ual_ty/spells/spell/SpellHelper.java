package de.cas_ual_ty.spells.spell;

import de.cas_ual_ty.spells.capability.SpellHolder;
import de.cas_ual_ty.spells.network.FireSpellMessage;
import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import de.cas_ual_ty.spells.spell.context.BuiltinEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public class SpellHelper
{
    public static void fireSpellSlot(Player player, int slot)
    {
        if(player.level().isClientSide)
        {
            PacketDistributor.sendToServer(new FireSpellMessage(slot));
        }
        // silence is checked by the spell itself (get_silenced, check_can_cast), like cooldowns
        else if(player instanceof ServerPlayer)
        {
            SpellHolder.getSpellHolder(player).ifPresent(spellHolder ->
            {
                SpellInstance spell = spellHolder.getSpell(slot);

                if(spell != null)
                {
                    spell.runEquipped(spellHolder.getPlayer(), BuiltinEvents.ACTIVE.event, slot);
                }
            });
        }
    }
    
    public static boolean isSilenced(LivingEntity player)
    {
        return player.hasEffect(BuiltInRegisters.SILENCE_EFFECT);
    }
}
