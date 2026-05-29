package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.dispatcher.UpdateDispatcher;
import backend.academy.linktracker.bot.util.Messages;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

class CommandHandlerTest {

    private UpdateDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        Messages messages = mock(Messages.class);
        when(messages.get("command.start.description")).thenReturn("Начало работы");
        when(messages.get("command.help.description")).thenReturn("Список доступных команд");
        when(messages.get("command.start.response"))
                .thenReturn("Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.");
        when(messages.get("command.help.header")).thenReturn("Доступные команды:\n");
        when(messages.get("command.help.item", "start", "Начало работы")).thenReturn("/start — Начало работы\n");
        when(messages.get("command.help.item", "help", "Список доступных команд"))
                .thenReturn("/help — Список доступных команд\n");
        when(messages.get("command.unknown.response"))
                .thenReturn("Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");

        StartCommand startCommand = new StartCommand(messages);
        HelpCommand helpCommand = new HelpCommand(mockContext(startCommand), messages);

        ApplicationContext ctx = mockContext(startCommand, helpCommand);
        helpCommand = new HelpCommand(ctx, messages);

        dispatcher = new UpdateDispatcher(List.of(startCommand, helpCommand), messages);
    }

    private ApplicationContext mockContext(Command... commands) {
        ApplicationContext ctx = mock(ApplicationContext.class);
        Map<String, Command> beansMap = new LinkedHashMap<>();
        for (Command cmd : commands) {
            beansMap.put(cmd.name(), cmd);
        }
        when(ctx.getBeansOfType(Command.class)).thenReturn(beansMap);
        return ctx;
    }

    private Update mockUpdate(long chatId, String text) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        when(chat.id()).thenReturn(chatId);
        when(message.chat()).thenReturn(chat);
        when(message.text()).thenReturn(text);
        when(update.message()).thenReturn(message);
        return update;
    }

    @Test
    void startCommand_shouldReturnWelcomeMessage() {
        Update update = mockUpdate(100L, "/start");
        SendMessage response = dispatcher.dispatch(update);
        assertThat(response).isNotNull();
        assertThat(response.getParameters().get("text").toString()).contains("Добро пожаловать");
    }

    @Test
    void helpCommand_shouldReturnCommandList() {
        Update update = mockUpdate(100L, "/help");
        SendMessage response = dispatcher.dispatch(update);
        assertThat(response).isNotNull();
        assertThat(response.getParameters().get("text").toString())
                .contains("/start")
                .contains("/help");
    }

    @Test
    void unknownCommand_shouldReturnErrorMessage() {
        Update update = mockUpdate(100L, "/unknownxyz");
        SendMessage response = dispatcher.dispatch(update);
        assertThat(response).isNotNull();
        assertThat(response.getParameters().get("text").toString()).contains("Неизвестная команда");
    }
}
