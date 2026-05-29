package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.UnknownCommand;
import backend.academy.linktracker.bot.util.Messages;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UpdateDispatcher {

    private static final Logger log = LoggerFactory.getLogger(UpdateDispatcher.class);

    private final List<Command> commands;
    private final UnknownCommand unknownCommand;

    public UpdateDispatcher(List<Command> commands, Messages messages) {
        this.commands = commands;
        this.unknownCommand = new UnknownCommand(messages);
    }

    public SendMessage dispatch(Update update) {
        if (update.message() == null || update.message().text() == null) {
            log.info("event=skip_update reason=no_message");
            return null;
        }

        String text = update.message().text();
        long chatId = update.message().chat().id();

        log.info("event=incoming_message chat_id={} text={}", chatId, text);

        return commands.stream()
                .filter(cmd -> cmd.supports(update))
                .findFirst()
                .map(cmd -> {
                    log.info("event=command_matched command={} chat_id={}", cmd.name(), chatId);
                    return cmd.handle(update);
                })
                .orElseGet(() -> {
                    if (text.startsWith("/")) {
                        log.info("event=unknown_command chat_id={} text={}", chatId, text);
                        return unknownCommand.handle(update);
                    }
                    return null;
                });
    }
}
