package net.deckserver.storage.json.game;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Data
public class ChatData {

    private String timestamp;
    private String message;
    private String source;
    private String command;

    public ChatData() {
    }

    public ChatData(String message, String source, String command) {
        // Stored as ISO-8601 with offset so the browser can render it in the viewer's own time zone.
        // Older entries may still hold the legacy "d-MMM HH:mm" server-time format; the client shows those as-is.
        this.timestamp = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        this.message = message;
        this.source = source;
        this.command = command;
    }

    public ChatData(OffsetDateTime timestamp, String message, String source) {
        this.timestamp = timestamp.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        this.message = message;
        this.source = source;
    }
}