package com.eventos;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class EventCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("evento")
                .requires(s -> s.hasPermission(2));

        // Se aceptan mayúsculas y minúsculas: /evento UHC iniciar  y  /evento uhc iniciar
        for (String name : new String[]{"lifesteal", "LIFESTEAL", "uhc", "UHC"}) {
            final boolean lifesteal = name.equalsIgnoreCase("lifesteal");
            root.then(Commands.literal(name)
                    .then(Commands.literal("iniciar")
                            .executes(c -> start(c.getSource(), lifesteal, EventManager.DEFAULT_RADIUS))
                            .then(Commands.argument("radio", IntegerArgumentType.integer(100, 29999984))
                                    .executes(c -> start(c.getSource(), lifesteal,
                                            IntegerArgumentType.getInteger(c, "radio"))))));
        }

        root.then(Commands.literal("terminar").executes(c -> {
            String err = EventManager.end(c.getSource().getServer());
            if (err != null) {
                c.getSource().sendFailure(Component.literal(err));
                return 0;
            }
            return 1;
        }));

        dispatcher.register(root);
    }

    private static int start(CommandSourceStack src, boolean lifesteal, int radius) {
        String err = EventManager.start(src.getServer(), lifesteal, radius);
        if (err != null) {
            src.sendFailure(Component.literal(err));
            return 0;
        }
        return 1;
    }
}
