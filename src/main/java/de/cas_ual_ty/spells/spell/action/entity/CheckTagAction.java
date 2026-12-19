package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class CheckTagAction extends SpellAction
{
    public static Codec<CheckTagAction> makeCodec(SpellActionType<CheckTagAction> type)
    {
        ActionCodecBuilder<CheckTagAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.paramStringImm("registry_id")), CheckTagAction::getRegistry);
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("tag")), CheckTagAction::getTag);
        var field3 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("entry_id")), CheckTagAction::getEntry);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var registry = values.get(field1);
            var tag = values.get(field2);
            var entry = values.get(field3);
            return new CheckTagAction(type, activation, registry, tag, entry);
        });
    }
    
    public static CheckTagAction make(Object activation, String registry, DynamicCtxVar<String> tag, DynamicCtxVar<String> entry)
    {
        return new CheckTagAction(SpellActionTypes.CHECK_TAG.get(), activation.toString(), registry, tag, entry);
    }
    
    protected String registry;
    protected DynamicCtxVar<String> tag;
    protected DynamicCtxVar<String> entry;
    
    public CheckTagAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public CheckTagAction(SpellActionType<?> type, String activation, String registry, DynamicCtxVar<String> tag, DynamicCtxVar<String> entry)
    {
        super(type, activation);
        this.registry = registry;
        this.tag = tag;
        this.entry = entry;
    }
    
    public String getRegistry()
    {
        return registry;
    }
    
    public DynamicCtxVar<String> getTag()
    {
        return tag;
    }
    
    public DynamicCtxVar<String> getEntry()
    {
        return entry;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        tag.getValue(ctx).ifPresent(tag ->
        {
            entry.getValue(ctx).ifPresent(entry ->
            {
                if(!isTag(registry, tag, entry))
                {
                    ctx.deactivate(activation);
                }
            });
        });
    }
    
    protected <V> boolean isTag(String registryRL, String tagRL, String entryRL)
    {
        Registry<V> registry = (Registry<V>) BuiltInRegistries.REGISTRY.get(ResourceLocation.parse(registryRL));

        if(registry == null)
        {
            return false;
        }

        TagKey<V> tagKey = TagKey.create(registry.key(), ResourceLocation.parse(tagRL));

        return registry.getHolder(ResourceLocation.parse(entryRL)).map(holder -> holder.is(tagKey)).orElse(false);
    }
}
