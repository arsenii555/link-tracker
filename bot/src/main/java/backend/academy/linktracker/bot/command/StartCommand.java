package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.util.Messages;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class StartCommand implements Command {

    private final Messages messages;

    public StartCommand(Messages messages) {
        this.messages = messages;
    }

    @Override
    public String name() {
        return "start";
    }

    @Override
    public String description() {
        return messages.get("command.start.description");
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return new SendMessage(chatId, messages.get("command.start.response"));
    }
}
