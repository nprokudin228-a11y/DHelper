package io.github.nprokudin228_a11y.dhelper.event;

import io.github.nprokudin228_a11y.dhelper.DHelper;
import io.github.nprokudin228_a11y.dhelper.entity.DHelperEntity;
import io.github.nprokudin228_a11y.dhelper.registry.ModEntities;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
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
        String message = event.getMessage().getString().trim().toLowerCase(Locale.ROOT);
        if (!(message.startsWith("хелпер") || message.startsWith("дхелпер")
                || message.startsWith("д-хелпер") || message.startsWith("dhelper"))) {
            return;
        }

        String reply;
        if (message.contains("здарова") || message.contains("привет") || message.contains("ку")) {
            reply = "Здарова! Я DHelper. Пока я умею следовать за тобой и отвечать на простые обращения. Скоро у меня появится настоящий ИИ!";
        } else {
            reply = "Я тебя услышал! Мой интеллект пока в разработке, но скоро я научусь выполнять поручения.";
        }

        event.getPlayer().sendSystemMessage(Component.literal("<DHelper> " + reply));
    }
}
