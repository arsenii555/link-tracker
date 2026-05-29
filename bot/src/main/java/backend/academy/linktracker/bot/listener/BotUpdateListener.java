package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.dispatcher.UpdateDispatcher;
import backend.academy.linktracker.bot.util.Messages;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class BotUpdateListener implements UpdatesListener {

    private static final Logger log = LoggerFactory.getLogger(BotUpdateListener.class);

    private final TelegramBot bot;
    private final UpdateDispatcher dispatcher;
    private final Messages messages;

    public BotUpdateListener(TelegramBot bot, UpdateDispatcher dispatcher, Messages messages) {
        this.bot = bot;
        this.dispatcher = dispatcher;
        this.messages = messages;
    }

    @PostConstruct
    public void init() {
        try {
            bot.execute(new SetMyCommands(
                    new BotCommand("start", messages.get("command.start.description")),
                    new BotCommand("help", messages.get("command.help.description"))));
            log.info("event=commands_registered");
        } catch (Exception e) {
            log.warn("event=commands_registration_failed error={}", e.getMessage());
        }

        bot.setUpdatesListener(this);
        log.info("event=bot_started");
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            try {
                SendMessage response = dispatcher.dispatch(update);
                if (response != null) {
                    bot.execute(response);
                }
            } catch (Exception e) {
                log.error("event=update_processing_error update_id={} error={}", update.updateId(), e.getMessage(), e);
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
