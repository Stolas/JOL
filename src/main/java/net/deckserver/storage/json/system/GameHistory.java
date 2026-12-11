package net.deckserver.storage.json.system;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import net.deckserver.game.enums.GameFormat;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class GameHistory {
    private String name;
    private String started;
    private String ended;
    /** Format the game was played in. {@code null} for games recorded before this was tracked. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private GameFormat gameFormat;
    private List<PlayerResult> results = new ArrayList<>();

    /**
     * Copy of this record without the per-player deck snapshots, for views (e.g. the past games list)
     * that send the whole history to the browser and have no use for deck contents.
     */
    public GameHistory withoutDecks() {
        GameHistory copy = new GameHistory();
        copy.setName(name);
        copy.setStarted(started);
        copy.setEnded(ended);
        copy.setGameFormat(gameFormat);
        for (PlayerResult result : results) {
            copy.getResults().add(result.withoutDeck());
        }
        return copy;
    }

}
