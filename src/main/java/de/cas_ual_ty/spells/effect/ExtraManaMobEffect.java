package de.cas_ual_ty.spells.effect;

import de.cas_ual_ty.spells.capability.ManaHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Works like vanilla absorption: fills the extra mana up to a fixed amount per level (applying it again does not
 * stack), ends early once the extra mana is used up, and what is left is lost when it ends ({@link ManaHolder#tick()}).
 */
public class ExtraManaMobEffect extends MobEffect
{
    public ExtraManaMobEffect(MobEffectCategory mobEffectCategory, int color)
    {
        super(mobEffectCategory, color);
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier)
    {
        return true;
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier)
    {
        return livingEntity.level().isClientSide || ManaHolder.getManaHolder(livingEntity).map(manaHolder -> manaHolder.getExtraMana() > 0F).orElse(true);
    }
    
    @Override
    public void onEffectStarted(LivingEntity livingEntity, int amplifier)
    {
        super.onEffectStarted(livingEntity, amplifier);
        ManaHolder.getManaHolder(livingEntity).ifPresent(manaHolder -> manaHolder.setExtraMana(Math.max(manaHolder.getExtraMana(), getMaxExtraMana(amplifier))));
    }
    
    public static float getMaxExtraMana(int amplifier)
    {
        return 4F * (amplifier + 1);
    }
}
