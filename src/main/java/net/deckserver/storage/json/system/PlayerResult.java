package net.deckserver.storage.json.system;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.text.DecimalFormat;
import java.util.Map;

@Data
@NoArgsConstructor
@EqualsAndHashCode(of = "playerName")
public class PlayerResult {
    private String playerName;
    private String deckName;
    private Double victoryPoints;
    private boolean gameWin;
    /**
     * Snapshot of the deck played, as card id to number of copies (crypt and library together).
     * Taken when the game ends; {@code null} for games recorded before this was tracked.
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Integer> deck;

    public PlayerResult withoutDeck() {
        PlayerResult copy = new PlayerResult();
        copy.setPlayerName(playerName);
        copy.setDeckName(deckName);
        copy.setVictoryPoints(victoryPoints);
        copy.setGameWin(gameWin);
        return copy;
    }

    @JsonIgnore
    public String getVP() {
        return DecimalFormat.getCompactNumberInstance().format(victoryPoints);
    }
}
