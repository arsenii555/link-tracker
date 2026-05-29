package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.util.Messages;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

public class UnknownCommand implements Command {

    private final Messages messages;

    public UnknownCommand(Messages messages) {
        this.messages = messages;
    }

    @Override
    public String name() {
        return "unknown";
    }

    @Override
    public String description() {
        return "";
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return new SendMessage(chatId, messages.get("command.unknown.response"));
    }

    @Override
    public boolean supports(Update update) {
        return false;
    }
}
