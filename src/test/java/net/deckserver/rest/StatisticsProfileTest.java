package net.deckserver.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.deckserver.game.enums.GameFormat;
import net.deckserver.storage.json.cards.CardSummary;
import net.deckserver.storage.json.system.GameHistory;
import net.deckserver.storage.json.system.PlayerResult;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class StatisticsProfileTest {

    private static final Map<String, CardSummary> CARDS = new HashMap<>();

    static {
        crypt("1", "Tremere Elder", "Tremere", "Camarilla");
        crypt("2", "Ventrue Elder", "Ventrue", "Camarilla");
        crypt("3", "Brujah Anarch", "Brujah", "Anarch");
        library("10", "Deflection");
        library("11", "Govern the Unaligned");
    }

    private static void crypt(String id, String name, String clan, String sect) {
        CardSummary card = new CardSummary();
        card.setId(id);
        card.setDisplayName(name);
        card.setCrypt(true);
        card.setClans(new ArrayList<>(List.of(clan)));
        card.setSect(sect);
        CARDS.put(id, card);
    }

    private static void library(String id, String name) {
        CardSummary card = new CardSummary();
        card.setId(id);
        card.setDisplayName(name);
        CARDS.put(id, card);
    }

    private static PlayerResult result(String player, double vp, boolean win, Map<String, Integer> deck) {
        PlayerResult result = new PlayerResult();
        result.setPlayerName(player);
        result.setDeckName("deck");
        result.setVictoryPoints(vp);
        result.setGameWin(win);
        result.setDeck(deck);
        return result;
    }

    private static GameHistory game(GameFormat format, PlayerResult... results) {
        GameHistory game = new GameHistory();
        game.setName("game");
        game.setStarted("2026-12-01T10:00:00Z");
        game.setEnded("2026-12-02T10:00:00Z");
        game.setGameFormat(format);
        game.setResults(new ArrayList<>(List.of(results)));
        return game;
    }

    @Test
    void countsFormatsClansSectsAndCards() {
        List<GameHistory> games = List.of(
                game(GameFormat.STANDARD,
                        result("alice", 3, true, Map.of("1", 10, "2", 2, "10", 8)),
                        result("bob", 1, false, Map.of("3", 12, "11", 6))),
                game(GameFormat.V5,
                        result("Alice", 1, false, Map.of("1", 6, "2", 6, "10", 4, "11", 2))),
                game(GameFormat.DUEL,
                        result("alice", 1, false, null)),
                // recorded before tracking: no format, no deck
                game(null, result("alice", 2, true, null)));

        StatisticsResource.PlayerProfile profile =
                StatisticsResource.buildProfile(games, "alice", CARDS::get, 25);

        assertThat(profile.gamesWithFormat(), is(3));
        assertThat(profile.gamesWithDeck(), is(2));
        assertThat(profile.formats().stream().map(StatisticsResource.Usage::name).toList(),
                containsInAnyOrder("Standard", "V5", "Duel"));
        // first game: Tremere; second game: split evenly, both count
        assertThat(profile.clans().getFirst(), is(new StatisticsResource.Usage("Tremere", 2, 1)));
        assertThat(profile.clans(), hasItem(new StatisticsResource.Usage("Ventrue", 1, 0)));
        assertThat(profile.sects(), contains(new StatisticsResource.Usage("Camarilla", 2, 1)));

        StatisticsResource.CardUsage deflection = profile.cards().stream()
                .filter(c -> c.id().equals("10")).findFirst().orElseThrow();
        assertThat(deflection.games(), is(2));
        assertThat(deflection.copies(), is(12));
        assertThat(deflection.crypt(), is(false));
        assertThat(profile.cards().stream().map(StatisticsResource.CardUsage::id).toList(), not(hasItem("3")));
    }

    @Test
    void limitsCardList() {
        List<GameHistory> games = List.of(game(GameFormat.STANDARD,
                result("alice", 0, false, Map.of("1", 12, "10", 1, "11", 1))));
        assertThat(StatisticsResource.buildProfile(games, "alice", CARDS::get, 2).cards(), hasSize(2));
    }

    @Test
    void historyRoundTripsAndOldRecordsStillLoad() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        GameHistory game = game(GameFormat.V5, result("alice", 3, true, Map.of("1", 12)));
        String json = mapper.writeValueAsString(game);
        GameHistory read = mapper.readValue(json, GameHistory.class);
        assertThat(read.getGameFormat(), is(GameFormat.V5));
        assertThat(read.getResults().getFirst().getDeck(), is(Map.of("1", 12)));

        String legacy = "{\"name\":\"old\",\"started\":\"x\",\"ended\":\"y\",\"results\":[{\"playerName\":\"a\",\"deckName\":\"d\",\"victoryPoints\":1.0,\"gameWin\":false}]}";
        GameHistory old = mapper.readValue(legacy, GameHistory.class);
        assertThat(old.getGameFormat(), is(nullValue()));
        assertThat(old.getResults().getFirst().getDeck(), is(nullValue()));
    }

    @Test
    void withoutDecksDropsSnapshotsFromSerializedOutput() throws Exception {
        GameHistory game = game(GameFormat.STANDARD, result("alice", 3, true, Map.of("1", 12)));
        String json = new ObjectMapper().writeValueAsString(game.withoutDecks());
        assertThat(json, not(containsString("\"deck\":")));
        assertThat(json, containsString("\"gameFormat\":\"Standard\""));
        assertThat(game.getResults().getFirst().getDeck(), is(Map.of("1", 12)));
    }
}
