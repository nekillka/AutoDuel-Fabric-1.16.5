package com.autoduel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.LiteralText;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class AutoDuelClient implements ClientModInitializer {

    public static boolean isModEnabled = false;
    public static DuelMode currentMode = DuelMode.SHARI;
    private static KeyBinding menuKey;

    private static final Pattern PLAYER_NAME_PATTERN = Pattern.compile("^\\w{3,16}$");
    private final List<String> sentPlayers = new ArrayList<>();
    private int currentPlayerIndex = 0;

    private int timerCounter = 0;
    private int guiTimer = 0;
    private int resetTimer = 0;

    public enum DuelMode {
        SHIT(0, "Щит"),
        SHIPY(1, "Шипы 3"),
        LUK(2, "Лук"),
        TOTEMS(3, "Тотемы"),
        NODEBUFF(4, "Нодебафф"),
        SHARI(5, "Шары"),
        CLASSIC(6, "Классик"),
        CHEAT(7, "Читерский рай"),
        NETHERITE(8, "Незеритка");

        public final int slotId;
        public final String name;

        DuelMode(int slotId, String name) {
            this.slotId = slotId;
            this.name = name;
        }
    }

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoduel.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "category.autoduel"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (menuKey.wasPressed()) {
                client.openScreen(new DuelMenuScreen());
            }

            if (!isModEnabled || client.player == null) return;

            handleAutoDuelLogic(client);
        });
    }

    private void handleAutoDuelLogic(MinecraftClient client) {
        List<String> players = getValidPlayers(client);
        if (players.isEmpty()) return;

        if (resetTimer++ > 800 * players.size()) {
            sentPlayers.clear();
            currentPlayerIndex = 0;
            resetTimer = 0;
        }

        if (client.currentScreen instanceof HandledScreen) {
            handleMenus(client);
            return;
        }

        if (timerCounter++ >= 20) {
            if (currentPlayerIndex >= players.size()) currentPlayerIndex = 0;

            String target = players.get(currentPlayerIndex);
            if (!sentPlayers.contains(target) && !target.equals(client.player.getEntityName())) {
                client.player.sendChatMessage("/duel " + target);
                sentPlayers.add(target);
            }
            currentPlayerIndex++;
            timerCounter = 0;
        }
    }

    private void handleMenus(MinecraftClient client) {
        HandledScreen<?> screen = (HandledScreen<?>) client.currentScreen;
        String title = screen.getTitle().getString();

        if (guiTimer++ < 3) return;

        if (title.contains("Настройка поединка")) {
            clickSlot(client, screen, 0);
            guiTimer = 0;
        } else if (title.contains("Выбор набора (1/1)")) {
            clickSlot(client, screen, currentMode.slotId);
            client.player.sendMessage(new LiteralText("§a[AutoDuel] §fВыбран режим: §e" + currentMode.name), true);
            guiTimer = 0;
        }
    }

    private void clickSlot(MinecraftClient client, HandledScreen<?> screen, int slot) {
        if (screen.getScreenHandler().slots.size() > slot) {
            client.interactionManager.clickSlot(
                    screen.getScreenHandler().syncId,
                    slot,
                    0,
                    SlotActionType.QUICK_MOVE,
                    client.player
            );
        }
    }

    private List<String> getValidPlayers(MinecraftClient client) {
        if (client.getNetworkHandler() == null) return new ArrayList<>();
        return client.getNetworkHandler().getPlayerList().stream()
                .map(entry -> entry.getProfile().getName())
                .filter(name -> name != null && PLAYER_NAME_PATTERN.matcher(name).matches())
                .collect(Collectors.toList());
    }
}