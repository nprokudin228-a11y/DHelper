package io.github.nprokudin228_a11y.dhelper.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Asynchronous client for the Ollama instance running on the Minecraft host.
 * The integrated server handles requests for every player connected to the host's world.
 */
public final class OllamaClient {
    private static final String DEFAULT_ENDPOINT = "http://127.0.0.1:11434/api/chat";
    private static final String DEFAULT_MODEL = "llama3.2";
    private static final String SYSTEM_PROMPT = """
            Ты DHelper — дружелюбный помощник внутри Minecraft 1.20.1.
            Отвечай по-русски, естественно и коротко, как игровой напарник.
            Игрок может обращаться к тебе с любого ника. Учитывай имя автора сообщения.
            Ты пока только разговариваешь: не утверждай, что уже добыл предметы, построил
            что-либо или выполнил действие в мире. Если просят выполнить действие, честно
            объясни, что выполнение игровых поручений ещё подключается.
            Не проси пароли, личные данные и не предлагай выполнять команды сервера.
            """;

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    private static final ConcurrentHashMap<String, List<JsonObject>> HISTORY = new ConcurrentHashMap<>();

    private OllamaClient() {}

    public static CompletableFuture<String> ask(String playerName, String message) {
        String endpoint = System.getProperty("dhelper.ollama.url", DEFAULT_ENDPOINT);
        String model = System.getProperty("dhelper.ollama.model", DEFAULT_MODEL);

        JsonArray messages = new JsonArray();
        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content", SYSTEM_PROMPT);
        messages.add(system);

        List<JsonObject> history = HISTORY.computeIfAbsent(playerName, key -> new ArrayList<>());
        synchronized (history) {
            for (JsonObject item : history) {
                messages.add(item.deepCopy());
            }
        }

        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", playerName + ": " + message);
        messages.add(user);

        JsonObject payload = new JsonObject();
        payload.addProperty("model", model);
        payload.add("messages", messages);
        payload.addProperty("stream", false);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        throw new IllegalStateException("Ollama вернула HTTP " + response.statusCode());
                    }

                    JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
                    String answer = root.getAsJsonObject("message").get("content").getAsString().trim();
                    if (answer.isEmpty()) {
                        throw new IllegalStateException("Ollama вернула пустой ответ");
                    }

                    JsonObject assistant = new JsonObject();
                    assistant.addProperty("role", "assistant");
                    assistant.addProperty("content", answer);

                    synchronized (history) {
                        history.add(user);
                        history.add(assistant);
                        while (history.size() > 12) {
                            history.remove(0);
                        }
                    }
                    return answer;
                });
    }
}
