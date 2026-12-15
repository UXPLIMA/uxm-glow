package com.uxplima.glow.adapter.inbound.gui;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.uxplima.glow.adapter.inbound.ColourText;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.menu.providers.IconProvider;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

/**
 * The icon spec {@code tinted:<material>}, which draws an item dyed with the colour of the square it sits in.
 *
 * <p>The sixteen dye colours and the sixteen chat colours are two different sets, so matching a glow to a wool
 * or a dye means two colours sharing an icon and a player being unable to tell them apart. Leather armour is
 * the only vanilla item that takes an exact value, so it is the only material that can show the sixteen apart,
 * and this is what lets {@code menus/glow.conf} ask for one without naming a colour anywhere.
 *
 * <p>A material this does not recognise, and a material that holds no leather colour, are both answered rather
 * than refused: the first falls through to the engine's own material lookup, and the second is drawn as it is.
 * An operator who names something other than leather made that choice.
 */
public final class TintedIcons implements IconProvider {

    public static final String PREFIX = "tinted:";

    @Override
    public Optional<ItemStack> icon(String spec, MenuContext ctx) {
        Objects.requireNonNull(spec, "spec");
        Objects.requireNonNull(ctx, "ctx");
        String trimmed = spec.trim();
        if (!trimmed.toLowerCase(Locale.ROOT).startsWith(PREFIX)) {
            return Optional.empty();
        }
        Material material =
                Material.matchMaterial(trimmed.substring(PREFIX.length()).trim());
        if (material == null) {
            return Optional.empty();
        }
        ItemBuilder builder = ItemBuilder.of(material);
        ctx.entry()
                .filter(GlowColour.class::isInstance)
                .map(GlowColour.class::cast)
                .ifPresent(colour -> builder.leatherColor(
                        Color.fromRGB(ColourText.textColour(colour).value())));
        return Optional.of(builder.build());
    }
}
