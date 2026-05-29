package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

public interface Command {

    String name();

    String description();

    SendMessage handle(Update update);

    default boolean supports(Update update) {
        if (update.message() == null || update.message().text() == null) {
            return false;
        }
        return update.message().text().startsWith("/" + name());
    }
}
