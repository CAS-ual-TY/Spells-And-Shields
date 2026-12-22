package de.cas_ual_ty.spells.client;

import de.cas_ual_ty.spells.SpellsAndShields;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves placeholders in spell tooltips:
 * <ul>
 *     <li>{@code {name}}: the value of the spell parameter {@code name}</li>
 *     <li>{@code {sec:name}}: the parameter's value converted from ticks to seconds</li>
 *     <li>{@code {nonzero:name}}: nothing, but hides the whole line if the parameter is 0 or false</li>
 *     <li>{@code {icon:clock}}: a single icon from the {@code spells_and_shields:icons} font</li>
 *     <li>{@code {bar:mana:name}}: one icon per 2 units of the parameter's value, 10 per line</li>
 *     <li>{@code {bar_half:mana_half:name}}: one icon if the value is odd, nothing otherwise; meant to follow a {@code bar}</li>
 *     <li>{@code {keybind}}: the key of the spell slot; outside of spell slots the whole line is hidden</li>
 *     <li>{@code {progress:<id>}}: the player's progress counter, eg. {@code {progress:spells_and_shields:fire_ball_hits}}</li>
 * </ul>
 * Unknown placeholders stay visible as text, so typos are easy to spot.
 */
public class SpellTooltipFormatter
{
    public static final ResourceLocation ICON_FONT = ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "icons");
    public static final Style ICON_STYLE = Style.EMPTY.withFont(ICON_FONT).withColor(ChatFormatting.WHITE); // glyphs are tinted by text color

    public static final int ICONS_PER_LINE = 10;
    public static final int MAX_ICONS = 100;

    // must match assets/spells_and_shields/font/icons.json
    public static final Map<String, String> ICONS = new LinkedHashMap<>();

    static
    {
        ICONS.put("mana", "\uE000");
        ICONS.put("mana_half", "\uE001");
        ICONS.put("heart", "\uE002");
        ICONS.put("heart_half", "\uE003");
        ICONS.put("clock", "\uE004");
        ICONS.put("sword", "\uE005");
        ICONS.put("spyglass", "\uE006");
        ICONS.put("xp", "\uE007");
        ICONS.put("bundle", "\uE008");
        ICONS.put("armor", "\uE009");
        ICONS.put("armor_half", "\uE00A");
        ICONS.put("food", "\uE00B");
        ICONS.put("food_half", "\uE00C");
        ICONS.put("air", "\uE00D");
        ICONS.put("air_bursting", "\uE00E");
    }

    private static final Pattern PLACEHOLDER = Pattern.compile("[{]([a-z0-9_.:-]+)[}]");
    private static final Token LINE_BREAK = new Token("\n", Style.EMPTY);
    private static final Token HIDE = new Token("", Style.EMPTY);

    /**
     * Return this as a placeholder value to hide the whole line, eg. {@code {keybind}} outside of spell slots.
     */
    public static final Object HIDE_LINE = new Object();

    private record Token(String text, Style style) {}

    /**
     * @param values placeholder name -> value (Integer, Double, String, Component, ...), or null if unknown
     */
    public static List<Component> format(List<Component> lines, Function<String, Object> values)
    {
        List<Component> out = new ArrayList<>(lines.size());

        for(Component line : lines)
        {
            List<Token> tokens = new ArrayList<>();

            // flattens the line into styled text pieces; translations are resolved here already,
            // so placeholders work both in plain text and in translation strings/arguments
            line.visit((style, text) ->
            {
                resolve(text, style, values, tokens);
                return Optional.empty();
            }, Style.EMPTY);

            // identity check: HIDE equals any other empty unstyled token
            if(tokens.stream().anyMatch(token -> token == HIDE))
            {
                continue;
            }

            MutableComponent current = Component.empty();
            for(Token token : tokens)
            {
                if(token == LINE_BREAK)
                {
                    out.add(current);
                    current = Component.empty();
                }
                else if(!token.text().isEmpty())
                {
                    current.append(Component.literal(token.text()).withStyle(token.style()));
                }
            }
            out.add(current);
        }

        return out;
    }

    private static void resolve(String text, Style style, Function<String, Object> values, List<Token> tokens)
    {
        Matcher m = PLACEHOLDER.matcher(text);
        int last = 0;

        while(m.find())
        {
            tokens.add(new Token(text.substring(last, m.start()), style));

            if(!resolvePlaceholder(m.group(1), style, values, tokens))
            {
                tokens.add(new Token(m.group(), style));
            }

            last = m.end();
        }

        tokens.add(new Token(text.substring(last), style));
    }

    private static boolean resolvePlaceholder(String key, Style style, Function<String, Object> values, List<Token> tokens)
    {
        int colon = key.indexOf(':');

        if(colon < 0)
        {
            Object value = values.apply(key);

            if(value == null)
            {
                return false;
            }

            if(value == HIDE_LINE)
            {
                tokens.add(HIDE);
                return true;
            }

            if(value instanceof Component component)
            {
                // keeps the component's own style (eg. yellow key name) on top of the surrounding one
                component.visit((s, t) ->
                {
                    tokens.add(new Token(t, s.applyTo(style)));
                    return Optional.empty();
                }, Style.EMPTY);
            }
            else
            {
                tokens.add(new Token(formatValue(value), style));
            }

            return true;
        }

        String prefix = key.substring(0, colon);
        String arg = key.substring(colon + 1);

        if(prefix.equals("icon"))
        {
            String icon = ICONS.get(arg);
            if(icon != null)
            {
                tokens.add(new Token(icon, ICON_STYLE));
            }
            return icon != null;
        }

        if(prefix.equals("nonzero"))
        {
            // shows nothing, but hides the whole line if the parameter is 0 or false, eg. "{nonzero:cooldown}Cooldown: ..."
            Object value = values.apply(arg);

            if(value instanceof Number number)
            {
                tokens.add(number.doubleValue() == 0D ? HIDE : new Token("", style));
                return true;
            }

            if(value instanceof Boolean bool)
            {
                tokens.add(bool ? new Token("", style) : HIDE);
                return true;
            }

            return false;
        }

        if(prefix.equals("progress"))
        {
            // the whole key goes to the value function, it knows the player
            if(values.apply(key) instanceof Number number)
            {
                tokens.add(new Token(formatValue(number), style));
                return true;
            }
            return false;
        }

        if(prefix.equals("sec"))
        {
            // ticks -> seconds, eg. {sec:duration} with 400 -> "20"
            if(values.apply(arg) instanceof Number number)
            {
                tokens.add(new Token(formatValue(number.doubleValue() / 20D), style));
                return true;
            }
            return false;
        }

        if(prefix.equals("bar") || prefix.equals("bar_half"))
        {
            // arg = <icon>:<parameter>
            int colon2 = arg.indexOf(':');
            if(colon2 < 0)
            {
                return false;
            }

            String icon = ICONS.get(arg.substring(0, colon2));
            Object value = values.apply(arg.substring(colon2 + 1));

            if(icon == null || !(value instanceof Number number))
            {
                return false;
            }

            int units = (int) Math.ceil(Math.max(0D, number.doubleValue()));
            int fullIcons = Math.min(units / 2, MAX_ICONS);

            if(prefix.equals("bar"))
            {
                for(int i = 0; i < fullIcons; i++)
                {
                    if(i > 0 && i % ICONS_PER_LINE == 0)
                    {
                        tokens.add(LINE_BREAK);
                    }
                    tokens.add(new Token(icon, ICON_STYLE));
                }
            }
            else if(units % 2 == 1 && fullIcons < MAX_ICONS)
            {
                // continues the bar in front of it: a full line of icons pushes the half icon to the next line
                if(fullIcons > 0 && fullIcons % ICONS_PER_LINE == 0)
                {
                    tokens.add(LINE_BREAK);
                }
                tokens.add(new Token(icon, ICON_STYLE));
            }

            return true;
        }

        return false;
    }

    public static String formatValue(Object value)
    {
        if(value instanceof Double || value instanceof Float)
        {
            // 5.0 -> "5", 2.5 -> "2.5", 1.333 -> "1.33"
            return new BigDecimal(((Number) value).doubleValue()).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        }
        return String.valueOf(value);
    }
}
