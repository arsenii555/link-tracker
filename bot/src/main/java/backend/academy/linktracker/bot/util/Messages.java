package backend.academy.linktracker.bot.util;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class Messages {

    private static final Object[] NO_ARGS = new Object[0];

    private final MessageSource messageSource;

    public Messages(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String get(String code) {
        return messageSource.getMessage(code, NO_ARGS, Locale.getDefault());
    }

    public String get(String code, Object... args) {
        return messageSource.getMessage(code, args, Locale.getDefault());
    }
}
