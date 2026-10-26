package io.github.meyllane.sfmain.domain.menus.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;

public class ButtonUtil {
    private static final String INFO_COLOR = "#8F8F8F";

    public static Component buildComponent(String title, String value) {
        List<Component> comps = new ArrayList<>();

        comps.add(
                Component.text(title)
                        .color(NamedTextColor.WHITE)
                        .decoration(TextDecoration.ITALIC, false)
        );

        comps.add(
                Component.text(value)
                        .color(TextColor.fromHexString(INFO_COLOR))
                        .decoration(TextDecoration.ITALIC, false)
        );

        return Component.text()
                .append(comps)
                .build();
    }
}
