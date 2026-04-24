package com.jeff.dabmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class ChatDab implements ClientModInitializer {
    String dab;
    String emojiDab;
    int i = 0;
    int totalTicks;
    private boolean isDabbing;
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess) -> dispatcher.register(ClientCommands.literal("chatdab").executes(context -> {
            dab = "left";
            isDabbing = true;
            return 1;
        }))));
        ClientTickEvents.END_CLIENT_TICK.register((client) -> {
            if (!isDabbing) return;
            totalTicks++;
            if (i == 10) {
                i = 0;
                this.switchDab();
                this.assignDab();
                if (client.player != null) this.chatDab();
            } else {
                i++;
            }
            if (totalTicks == 200) {
                totalTicks = 0;
                isDabbing = false;
            }
        });
    }
    private void chatDab() {
        Minecraft.getInstance().player.connection.sendChat(emojiDab);
    }

    private void switchDab() {
        dab = switch(dab) {
            case "left" -> "right";
            case "right" -> "left";
            default -> "left";
        };
    }

    private void assignDab() {
        emojiDab = switch (dab) {
            case "left" -> "<o/";
            case "right" -> "/o>";
            default -> "<o/";
        };
    }
}
