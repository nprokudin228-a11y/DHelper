package io.github.nprokudin228_a11y.dhelper.event;

import io.github.nprokudin228_a11y.dhelper.DHelper;
import io.github.nprokudin228_a11y.dhelper.entity.DHelperEntity;
import io.github.nprokudin228_a11y.dhelper.registry.ModEntities;
import io.github.nprokudin228_a11y.dhelper.ai.OllamaClient;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = DHelper.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModEvents {
    private ModEvents() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dhelper")
                .then(Commands.literal("spawn").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    Vec3 look = player.getLookAngle();
                    DHelperEntity helper = ModEntities.DHELPER.get().create(player.serverLevel());
                    if (helper == null) {
                        context.getSource().sendFailure(Component.literal("Не удалось создать DHelper."));
                        return 0;
                    }

                    helper.moveTo(player.getX() - look.x * 2.0D, player.getY(),
                            player.getZ() - look.z * 2.0D, player.getYRot(), 0.0F);
                    helper.setOwner(player);
                    helper.setCustomName(Component.literal("DHelper"));
                    helper.setCustomNameVisible(true);
                    helper.setPersistenceRequired();

                    if (!player.serverLevel().addFreshEntity(helper)) {
                        context.getSource().sendFailure(Component.literal("Не удалось добавить DHelper в мир."));
                        return 0;
                    }

                    context.getSource().sendSuccess(() -> Component.literal("DHelper появился рядом! Напиши ему: «Хелпер, здарова»."), false);
                    return 1;
                }))
                .then(Commands.literal("dismiss").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    var helpers = player.serverLevel().getEntitiesOfClass(DHelperEntity.class,
                            player.getBoundingBox().inflate(64.0D),
                            helper -> player.getUUID().equals(helper.getOwnerUUID()));
                    helpers.forEach(DHelperEntity::discard);
                    context.getSource().sendSuccess(
                            () -> Component.literal(helpers.isEmpty() ? "Рядом нет твоего DHelper." : "DHelper отправлен домой."),
                            false);
                    return helpers.size();
                }))
        );
    }

    @SubscribeEvent
    public static void onPlayerChat(ServerChatEvent event) {
        String original = event.getMessage().getString().trim();
        String normalized = original.toLowerCase(Locale.ROOT);
        String[] prefixes = {"хелпер", "дхелпер", "д-хелпер", "dhelper"};
        String request = null;

        for (String prefix : prefixes) {
            if (normalized.equals(prefix)) {
                request = "";
                break;
            }
            if (normalized.startsWith(prefix + " ") || normalized.startsWith(prefix + ",")
                    || normalized.startsWith(prefix + ":")) {
                request = original.substring(prefix.length()).replaceFirst("^[ ,:]+", "").trim();
                break;
            }
        }

        if (request == null) {
            return;
        }

        MinecraftServer server = event.getPlayer().getServer();
        if (server == null) {
            return;
        }

        String playerName = event.getPlayer().getGameProfile().getName();
        OllamaClient.ask(playerName, request).whenComplete((reply, error) -> server.execute(() -> {
            String text;
            if (error != null) {
                text = "Не могу связаться с моей нейросетью. Проверь, запущена ли Ollama на компьютере хоста.";
            } else {
                text = reply;
            }
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("<DHelper> " + text), false);
        }));
    }
}
