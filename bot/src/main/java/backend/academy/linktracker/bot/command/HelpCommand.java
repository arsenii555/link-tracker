package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.util.Messages;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements Command {

    private final ApplicationContext ctx;
    private final Messages messages;

    public HelpCommand(ApplicationContext ctx, Messages messages) {
        this.ctx = ctx;
        this.messages = messages;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String description() {
        return messages.get("command.help.description");
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();

        StringBuilder sb = new StringBuilder(messages.get("command.help.header"));
        ctx.getBeansOfType(Command.class)
                .values()
                .forEach(cmd -> sb.append(messages.get("command.help.item", cmd.name(), cmd.description())));

        return new SendMessage(chatId, sb.toString());
    }
}
