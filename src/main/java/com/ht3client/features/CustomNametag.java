package com.ht3client.features;

import com.ht3client.HT3Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class CustomNametag {

    public Text buildNametag(MinecraftClient client) {
        String name = HT3Client.CONFIG.playerName;
        if (name == null || name.isEmpty()) {
            if (client.player != null) {
                name = client.player.getName().getString();
            } else {
                name = "Player";
            }
        }

        MutableText star = Text.literal("✦ ")
                .styled(s -> s.withColor(0xAA00FF));

        MutableText prefix = Text.literal("HT3 ")
                .styled(s -> s.withColor(0x8B4513));

        MutableText sep = Text.literal("| ")
                .styled(s -> s.withColor(0xAAAAAA));

        MutableText playerName = Text.literal(name)
                .styled(s -> s.withColor(0xFFFFFF));

        return star.append(prefix).append(sep).append(playerName);
    }

    public boolean isEnabled() {
        return HT3Client.CONFIG.customNametagEnabled;
    }
}
