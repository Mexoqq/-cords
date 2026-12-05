package dev.cordsmod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class CordsClient implements ClientModInitializer {
    private static boolean openSettings = false;

    @Override
    public void onInitializeClient() {
        CordsConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openSettings) { openSettings = false; mc.setScreen(new CordsScreen(null)); }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            // /cords            -> /msg <me> <coords>
            // /cords <player>   -> /msg <player> <coords>
            // /cords settings   -> opens the editor
            dispatcher.register(ClientCommandManager.literal("cords")
                .executes(c -> { Minecraft mc = Minecraft.getInstance(); send(mc, CordsConfig.INSTANCE.privateCommand, mc.getUser().getName()); return 1; })
                .then(ClientCommandManager.literal("settings").executes(c -> { openSettings = true; return 1; }))
                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                    .suggests((ctx, b) -> SharedSuggestionProvider.suggest(ctx.getSource().getOnlinePlayerNames(), b))
                    .executes(c -> { send(Minecraft.getInstance(), CordsConfig.INSTANCE.privateCommand, StringArgumentType.getString(c, "player")); return 1; })));

            // /cordspublic <player> -> /tell <player> <coords>
            dispatcher.register(ClientCommandManager.literal("cordspublic")
                .executes(c -> { c.getSource().sendFeedback(Component.literal("Usage: /cordspublic <player>")); return 1; })
                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                    .suggests((ctx, b) -> SharedSuggestionProvider.suggest(ctx.getSource().getOnlinePlayerNames(), b))
                    .executes(c -> { send(Minecraft.getInstance(), CordsConfig.INSTANCE.publicCommand, StringArgumentType.getString(c, "player")); return 1; })));
        });
    }

    static String message(Minecraft mc) {
        CordsConfig cfg = CordsConfig.INSTANCE;
        LocalPlayer p = mc.player;
        String x, y, z;
        if (cfg.decimals) {
            x = String.format(Locale.ROOT, "%.1f", p.getX()); y = String.format(Locale.ROOT, "%.1f", p.getY()); z = String.format(Locale.ROOT, "%.1f", p.getZ());
        } else { x = String.valueOf(p.getBlockX()); y = String.valueOf(p.getBlockY()); z = String.valueOf(p.getBlockZ()); }
        // "ResourceKey[minecraft:dimension / minecraft:overworld]" -> "overworld" (works whatever the class is called)
        String key = p.level().dimension().toString();
        String dim = key.substring(key.lastIndexOf(' ') + 1, key.length() - 1).replace("minecraft:", "");
        return cfg.format.replace("{x}", x).replace("{y}", y).replace("{z}", z).replace("{dim}", dim).replace("{name}", mc.getUser().getName());
    }

    static void send(Minecraft mc, String word, String target) {
        if (mc.player == null) return;
        mc.player.connection.sendCommand(word + " " + target + " " + message(mc));
    }
}
