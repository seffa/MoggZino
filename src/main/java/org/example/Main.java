package org.example;

import org.example.bot.MoggzinBot;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);
    /** читает токен, имя, id админа и прокси из переменных окружения и стартует long polling. нет токена - выходим, а не падаем */
    public static void main(String[] args) {
        String token = System.getenv("TELEGRAM_BOT_TOKEN");
        String username = System.getenv("TELEGRAM_BOT_USERNAME");
        if (token == null || token.isBlank()) {
            log.error("не задан токен");
            return;
        }
        if (username == null || username.isBlank()) {
            log.error("не задан username бота");
            return;
        }

        long adminId = 0;
        String admin = System.getenv("TELEGRAM_ADMIN_ID");
        if (admin != null && !admin.isBlank()) {
            try {
                adminId = Long.parseLong(admin.trim());
            } catch (NumberFormatException e) {
                log.error("кривой TELEGRAM_ADMIN_ID");
                return;
            }
        }

        DefaultBotOptions options = new DefaultBotOptions();
        String ph = System.getenv("TELEGRAM_PROXY_HOST");
        String pp = System.getenv("TELEGRAM_PROXY_PORT");
        if (ph != null && !ph.isBlank() && pp != null && !pp.isBlank()) {
            try {
                options.setProxyType(DefaultBotOptions.ProxyType.HTTP);
                options.setProxyHost(ph);
                options.setProxyPort(Integer.parseInt(pp));
                log.info("прокси " + ph + ":" + pp);
            } catch (NumberFormatException e) {
                log.error("кривой порт прокси");
                return;
            }
        }

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            MoggzinBot bot = new MoggzinBot(token, username, options, adminId, scheduler);            api.registerBot(bot);
            Runtime.getRuntime().addShutdownHook(new Thread(bot::shutdown));
            String adminLabel = adminId == 0 ? "не задан" : String.valueOf(adminId);
            log.info("бот запущен, админ: {}", adminLabel);
        } catch (TelegramApiException e) {
            scheduler.shutdownNow();
            log.error("Ошибка при регистрации бота в Telegram API", e);
        }
    }
}