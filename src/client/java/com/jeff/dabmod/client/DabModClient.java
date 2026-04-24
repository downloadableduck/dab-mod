package com.jeff.dabmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;

public class DabModClient implements ClientModInitializer {
    private String dabPos = "left";
    int i = 0;
    int totalTicks = 0;
    boolean isDabbing = false;
    ChatFormatting chatFormatting;

	@Override
	public void onInitializeClient() {
            ClientCommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess) -> dispatcher.register(ClientCommands.literal("dab").executes(context -> {
                this.assignDabColor();
                dabPos = "right";
                totalTicks = 0;
                isDabbing = true;
                return 1;
            }))));
        ClientTickEvents.END_CLIENT_TICK.register((_) -> {
            if (!isDabbing) return;
            totalTicks++;
            if (i == 20) {
                i = 0;
                switchDabPos();
                displayDab();
            } else {
                i++;
            }

            if (totalTicks == 200) {
                totalTicks = 0;
                cancelDab();
            }
        });
	}

    private void switchDabPos() {
        if (dabPos.equals("left")) {
            dabPos = "right";
        } else if (dabPos.equals("right")) {
            dabPos = "left";
        }
    }

    private void displayDab() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        LocalPlayer player = Minecraft.getInstance().player;
        MutableComponent subtitle = Component.literal(player.getPlainTextName())
                .withStyle(ChatFormatting.AQUA);

        MutableComponent subtitle2 = Component.literal(" dabs!")
                .withStyle(ChatFormatting.GOLD);
        switch (dabPos) {
            case "right" -> {
                connection.setTitleText(new ClientboundSetTitleTextPacket(Component.literal("/o>")
                        .withStyle(chatFormatting, ChatFormatting.BOLD)));
                connection.setSubtitleText(new ClientboundSetSubtitleTextPacket(subtitle.append(subtitle2)));
            }
            case "left" -> {
                connection.setTitleText(new ClientboundSetTitleTextPacket(Component.literal("<o/")
                        .withStyle(chatFormatting, ChatFormatting.BOLD)));
                connection.setSubtitleText(new ClientboundSetSubtitleTextPacket(subtitle.append(subtitle2)));
            }
        }
    }

    private void cancelDab() {
        isDabbing = false;
        dabPos = "null";
    }

    private void assignDabColor() {
        int random = (int) (Math.random() * 16);
        chatFormatting = switch(random) {
            case 1 -> ChatFormatting.AQUA;
            case 2 -> ChatFormatting.BLACK;
            case 3 -> ChatFormatting.BLUE;
            case 4 -> ChatFormatting.DARK_AQUA;
            case 5 -> ChatFormatting.DARK_BLUE;
            case 6 -> ChatFormatting.DARK_GREEN;
            case 7 -> ChatFormatting.DARK_GRAY;
            case 8 -> ChatFormatting.DARK_PURPLE;
            case 9 -> ChatFormatting.DARK_RED;
            case 10 -> ChatFormatting.GOLD;
            case 11 -> ChatFormatting.GREEN;
            case 12 -> ChatFormatting.GRAY;
            case 13 -> ChatFormatting.RED;
            case 14 -> ChatFormatting.LIGHT_PURPLE;
            case 15 -> ChatFormatting.YELLOW;
            default -> ChatFormatting.GOLD;
        };
    }
}