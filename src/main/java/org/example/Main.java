package org.example;

import org.example.bot.MoggzinBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    /** читает настройки из переменных окружения и стартует long polling; нет токена — выходим, а не падаем */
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
        String proxyHost = System.getenv("TELEGRAM_PROXY_HOST");
        String proxyPort = System.getenv("TELEGRAM_PROXY_PORT");
        if (proxyHost != null && !proxyHost.isBlank() && proxyPort != null && !proxyPort.isBlank()) {
            try {
                options.setProxyType(DefaultBotOptions.ProxyType.HTTP);
                options.setProxyHost(proxyHost);
                options.setProxyPort(Integer.parseInt(proxyPort));
                log.info("прокси {}:{}", proxyHost, proxyPort);
            } catch (NumberFormatException e) {
                log.error("кривой порт прокси");
                return;
            }
        }

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            MoggzinBot bot = new MoggzinBot(token, username, options, adminId, scheduler);
            api.registerBot(bot);
            Runtime.getRuntime().addShutdownHook(new Thread(bot::shutdown));
            log.info("бот запущен, админ: {}", adminId == 0 ? "не задан" : adminId);
        } catch (TelegramApiException e) {
            scheduler.shutdownNow();
            log.error("Ошибка при регистрации бота в Telegram API", e);
        }
    }
}