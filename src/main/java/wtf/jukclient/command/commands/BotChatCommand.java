package wtf.jukclient.command.commands;

import net.minecraft.network.play.client.C01PacketChatMessage;
import wtf.jukclient.Juk;
import wtf.jukclient.bot.BotData;
import wtf.jukclient.command.Command;
import wtf.jukclient.module.modules.misc.Bot;
import wtf.jukclient.util.ChatUtil;

public class BotChatCommand extends Command {
    public BotChatCommand() {
        super("botc");
    }

    @Override
    public void execute(String[] args) {
        Bot botModule = Juk.getInstance().moduleManager.getModule(Bot.class);
        BotData bot = botModule.getBot();
        if (bot == null) {
            ChatUtil.send("Bot is not enabled");
            return;
        }
        if (bot.getNetHandler() == null) {
            ChatUtil.send("Bot didn't connect yet");
            return;
        }
        StringBuilder message = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            message.append(arg);
            if (i != args.length - 1) {
                message.append(" ");
            }
        }
        bot.getNetHandler().addToSendQueue(new C01PacketChatMessage(message.toString()));
    }
}
