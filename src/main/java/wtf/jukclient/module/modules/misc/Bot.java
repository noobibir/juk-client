package wtf.jukclient.module.modules.misc;

import lombok.Getter;
import me.zero.alpine.listener.Subscribe;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.Vec3;
import wtf.jukclient.bot.BotHelper;
import wtf.jukclient.bot.BotData;
import wtf.jukclient.event.GameLoopEvent;
import wtf.jukclient.event.TickEvent;
import wtf.jukclient.module.EnumCategory;
import wtf.jukclient.module.Module;
import wtf.jukclient.module.setting.InputSetting;
import wtf.jukclient.util.MathUtil;

public class Bot extends Module {
    @Getter
    private BotData bot;

    private final InputSetting username = addSetting(new InputSetting("username"));
    private final InputSetting host = addSetting(new InputSetting("host"));
    private final InputSetting port = addSetting(new InputSetting("port"));

    public Bot() {
        super("Bot", EnumCategory.Misc);

        for (char c = 'a'; c < 'z'; c++) username.addAllowedChar(c);
        for (char c = 'A'; c < 'Z'; c++) username.addAllowedChar(c);
        for (char c = '0'; c < '9'; c++) username.addAllowedChar(c);
        username.addAllowedChar('_');

        for (char c = 'a'; c < 'z'; c++) host.addAllowedChar(c);
        for (char c = 'A'; c < 'Z'; c++) host.addAllowedChar(c);
        host.addAllowedChar('.');
        for (char c = '0'; c < '9'; c++) port.addAllowedChar(c);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (port.get().isEmpty() || host.get().isEmpty() || username.get().length() < 3) {
            super.onDisable();
            return;
        }
        bot = BotHelper.createBot(host.get(), Integer.parseInt(port.get()), username.get());
    }

    @Override
    public void onDisable() {
        super.onDisable();
        bot.disconnectAndKillThread();
        bot = null;
    }

    @Subscribe
    private void onTick(TickEvent event) {
        if (bot.world != null) {
            EntityPlayer target = null;
            for (EntityPlayer player : bot.world.playerEntities) {
                if (player == bot.player) continue;
                if (target == null) {
                    target = player;
                }
                else if (bot.player.getDistanceToEntity(player) < bot.player.getDistanceToEntity(target)) {
                    target = player;
                }
            }
            if (target != null) {
                Vec3 d = bot.player.getPositionVector().subtract(target.getPositionVector());
                float[] rot = MathUtil.vec2angles(d);
                bot.player.rotationYaw = rot[0];
                bot.player.rotationPitch = rot[1];

                if (d.lengthVector() <= 3) {
                    bot.controller.attackEntity(bot.player, target);
                    bot.settings.keyBindForward = false;
                    bot.settings.keyBindSprint = false;
                    bot.settings.keyBindBack = true;
                } else {
                    bot.settings.keyBindForward = true;
                    bot.settings.keyBindSprint = true;
                    bot.settings.keyBindBack = false;
                }
            } else {
                bot.settings.keyBindForward = false;
                bot.settings.keyBindSprint = false;
            }
        }
        bot.runTick();
    }
}
