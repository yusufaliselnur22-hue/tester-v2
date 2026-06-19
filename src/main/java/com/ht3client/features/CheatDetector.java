package com.ht3client.features;

import com.ht3client.HT3Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class CheatDetector {

    private final Map<UUID, PlayerData> playerDataMap = new HashMap<>();
    private final List<Alert> activeAlerts = new ArrayList<>();

    private static final float MAX_NORMAL_SPEED = 0.35f;
    private static final float MAX_SPRINT_SPEED = 0.55f;
    private static final float MAX_NORMAL_REACH = 4.5f;
    private static final int FLY_TICK_THRESHOLD = 30;

    public void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        activeAlerts.clear();

        float range = HT3Client.CONFIG.detectionRange;

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) continue;
            if (player.getPos().distanceTo(client.player.getPos()) > range) continue;

            UUID uuid = player.getUuid();
            PlayerData data = playerDataMap.computeIfAbsent(uuid, k -> new PlayerData());

            Vec3d currentPos = player.getPos();
            Vec3d lastPos = data.lastPos;

            if (lastPos != null) {
                double dx = currentPos.x - lastPos.x;
                double dz = currentPos.z - lastPos.z;
                double horizontalSpeed = Math.sqrt(dx * dx + dz * dz);
                double verticalSpeed = currentPos.y - lastPos.y;

                float speedLimit = player.isSprinting() ? MAX_SPRINT_SPEED : MAX_NORMAL_SPEED;
                if (horizontalSpeed > speedLimit * 1.8) {
                    data.speedViolations++;
                    if (data.speedViolations >= 3) {
                        addAlert(player.getName().getString(), CheatType.SPEED);
                    }
                } else {
                    data.speedViolations = Math.max(0, data.speedViolations - 1);
                }

                boolean onGround = player.isOnGround();
                if (!onGround && verticalSpeed > 0.05 && !player.hasVehicle()) {
                    data.airTicks++;
                } else {
                    data.airTicks = 0;
                }

                if (data.airTicks > FLY_TICK_THRESHOLD) {
                    addAlert(player.getName().getString(), CheatType.FLY);
                }

                if (player.horizontalCollision && horizontalSpeed > speedLimit * 1.5) {
                    addAlert(player.getName().getString(), CheatType.NOCLIP);
                }
            }

            data.lastPos = currentPos;

            int attackCount = data.getAndResetAttackCount();
            if (attackCount >= 3) {
                addAlert(player.getName().getString(), CheatType.KILLAURA);
            }
        }

        playerDataMap.entrySet().removeIf(e ->
                client.world.getPlayers().stream()
                        .noneMatch(p -> p.getUuid().equals(e.getKey()))
        );
    }

    public void registerAttack(UUID attackerUuid) {
        playerDataMap.computeIfAbsent(attackerUuid, k -> new PlayerData()).attackCount++;
    }

    private void addAlert(String playerName, CheatType type) {
        for (Alert a : activeAlerts) {
            if (a.playerName.equals(playerName) && a.type == type) return;
        }
        activeAlerts.add(new Alert(playerName, type));
    }

    public void renderHud(DrawContext context, MinecraftClient client) {
        if (activeAlerts.isEmpty()) return;

        TextRenderer tr = client.textRenderer;
        int x = 5;
        int y = 5;
        int padding = 4;
        int lineHeight = tr.fontHeight + 3;
        int bgWidth = 180;
        int bgHeight = padding * 2 + lineHeight * activeAlerts.size() + 14;

        context.fill(x - 2, y - 2, x + bgWidth, y + bgHeight, 0xAA000000);

        context.drawText(tr, "§c§l⚠ HT3 Hile Tespiti", x + padding, y + padding, 0xFFFFFFFF, false);

        for (int i = 0; i < activeAlerts.size(); i++) {
            Alert alert = activeAlerts.get(i);
            int iy = y + padding + 14 + i * lineHeight;
            String line = "§7» §e" + alert.playerName + " §7- §c" + alert.type.displayName;
            context.drawText(tr, line, x + padding, iy, 0xFFFFFFFF, false);
        }
    }

    public enum CheatType {
        SPEED("Speed"),
        FLY("Fly"),
        KILLAURA("KillAura"),
        NOCLIP("NoClip"),
        REACH("Reach");

        public final String displayName;

        CheatType(String displayName) {
            this.displayName = displayName;
        }
    }

    public static class Alert {
        public final String playerName;
        public final CheatType type;

        public Alert(String playerName, CheatType type) {
            this.playerName = playerName;
            this.type = type;
        }
    }

    private static class PlayerData {
        Vec3d lastPos = null;
        int speedViolations = 0;
        int airTicks = 0;
        int attackCount = 0;

        int getAndResetAttackCount() {
            int c = attackCount;
            attackCount = 0;
            return c;
        }
    }
}
