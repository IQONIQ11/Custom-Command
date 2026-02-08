package com.customcommands;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import java.util.Timer;
import java.util.TimerTask;

public class CustomCommandsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CommandMapper.load();
        System.out.println("Custom Commands: Initializing with Categories...");

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            Runnable openMenu = () -> {
                new Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        Minecraft.getInstance().execute(() -> {
                            Minecraft.getInstance().setScreen(new ExampleScreen());
                        });
                    }
                }, 100);
            };

            dispatcher.register(ClientCommandManager.literal("customcommand")
                    .executes(context -> {
                        openMenu.run();
                        return 1;
                    })
            );

            dispatcher.register(ClientCommandManager.literal("cc")
                    .executes(context -> {
                        openMenu.run();
                        return 1;
                    })
            );

            for (String alias : CommandMapper.aliases.keySet()) {
                dispatcher.register(ClientCommandManager.literal(alias)
                        .executes(context -> {
                            return 1;
                        })
                );
            }
        });

        ClientSendMessageEvents.COMMAND.register((command) -> {
            if (CommandMapper.aliases.containsKey(command)) {
                String[] data = CommandMapper.aliases.get(command);
                String realCommand = data[0];

                Minecraft.getInstance().execute(() -> {
                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.connection.sendCommand(realCommand);
                    }
                });
            }
        });
    }
}