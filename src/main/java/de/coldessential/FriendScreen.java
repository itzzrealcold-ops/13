package de.coldessential;

import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class FriendScreen extends ListScreen {
    private String input = "";
    private static Set<String> before = new HashSet<>();

    public FriendScreen() { super("Freunde"); }

    private static Set<String> online(MinecraftClient client) {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (client.getNetworkHandler() != null)
            client.getNetworkHandler().getPlayerList().forEach(e -> names.add(e.getProfile().name()));
        return names;
    }

    static void register() {
        // Freunde nicht aus Versehen schlagen
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
                world.isClient() && Config.data.enabled && Config.data.noFriendHit
                        && Config.data.friends.contains(entity.getName().getString()) ? ActionResult.FAIL : ActionResult.PASS);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.player.age % 40 != 0) return;
            Set<String> now = online(client);
            if (Config.data.enabled) for (String f : Config.data.friends)
                if (now.contains(f) && !before.contains(f))
                    client.player.sendMessage(Text.literal("§b[Cold] §f" + f + " ist online"), false);
            before = now;
        });
    }

    protected void header(int l, int t) {
        var field = new TextFieldWidget(textRenderer, l + 24, t + 20, 110, 18, Text.literal("Name"));
        field.setMaxLength(16);
        field.setText(input);
        field.setPlaceholder(Text.literal("Spielername"));
        field.setChangedListener(v -> input = v);
        addDrawableChild(field);
        button("Hinzufügen", l + 138, t + 20, 70, () -> {
            if (!input.isBlank()) Config.data.friends.add(input.trim());
            input = "";
            Config.save();
            clearAndInit();
        });
        button(Config.data.noFriendHit ? "Schutz: AN" : "Schutz: AUS", l + 212, t + 20, 88, () -> {
            Config.data.noFriendHit = !Config.data.noFriendHit;
            Config.save();
            clearAndInit();
        });
    }

    protected List<Row> rows() {
        Set<String> now = online(client);
        List<Row> out = new ArrayList<>();
        for (String f : Config.data.friends)
            out.add(new Row((now.contains(f) ? "§a● " : "§7○ ") + f + "  §c(entfernen)", new ItemStack(Items.PLAYER_HEAD),
                    () -> Config.data.friends.remove(f)));
        for (String n : now)
            if (!Config.data.friends.contains(n) && !n.equals(client.player.getName().getString()))
                out.add(new Row("§e+ " + n + " als Freund", new ItemStack(Items.EMERALD), () -> Config.data.friends.add(n)));
        return out;
    }
}
