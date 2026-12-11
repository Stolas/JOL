package net.deckserver.dwr.model;

import net.deckserver.game.enums.RegionType;
import net.deckserver.services.GameService;
import net.deckserver.storage.json.deck.Deck;
import net.deckserver.storage.json.game.CardData;
import net.deckserver.storage.json.game.GameData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@SetEnvironmentVariable(key = "JOL_DATA", value = "src/test/resources/data")
@SetEnvironmentVariable(key = "ENABLE_TEST_MODE", value = "true")
public class CommandParserTest {

    private JolGame game;
    private JolGame game2;

    @BeforeEach
    public void setUp() {
        game = GameService.loadGame("command-test");

        game2 = new JolGame("id", new GameData("id", "test2"));
        game2.addPlayer("ShanDow", new Deck());
        game2.addPlayer("shade", new Deck());
        game2.addPlayer("ShanWod", new Deck());
        game2.addPlayer("Mårten", new Deck());
        game2.addPlayer("Marten", new Deck());
    }

    @Test
    public void testMoveWithPeriods() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"move", "ready", "2.1", "ashheap"}, 1, game);
        String player = "Player1";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, sourcePlayer, sourceRegion);
        assertEquals("14", card.getId());
        String destinationPlayer = commandParser.getPlayer(player);
        assertEquals(player, destinationPlayer);
        RegionType destinationRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.ASH_HEAP, destinationRegion);
    }

    @Test
    public void testTargetParse() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"move", "ready", "2.1", "ashheap"}, 1, game);
        String player = "Player1";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, false, sourcePlayer, sourceRegion);
        assertEquals("14", card.getId());
        String destinationPlayer = commandParser.getPlayer(player);
        assertEquals(player, destinationPlayer);
        RegionType destinationRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.ASH_HEAP, destinationRegion);
    }

    @Test
    public void addBloodTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"blood", "ready", "1", "+1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, false, sourcePlayer, sourceRegion);
        assertEquals("111", card.getId());
    }

    @Test
    public void addBloodAttachedCardTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"blood", "ready", "1", "1", "+1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, false, sourcePlayer, sourceRegion);
        assertEquals("111", card.getId());
    }

    @Test
    public void addBloodNonGreedyTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"blood", "ready", "1", "1", "1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, false, sourcePlayer, sourceRegion);
        assertEquals("111", card.getId());
    }

    @Test
    public void addBloodNewFormatNonGreedyTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"blood", "ready", "1.1", "1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, false, sourcePlayer, sourceRegion);
        assertEquals("111", card.getId());
    }

    @Test
    public void addBloodNewFormatTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"blood", "ready", "1.1", "+1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, sourceRegion);
        CardData card = commandParser.findCardData(false, false, sourcePlayer, sourceRegion);
        assertEquals("111", card.getId());
    }

    @Test
    public void moveCardComplicatedTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"move", "hand", "1", "ready", "1.1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.HAND, sourceRegion);
        CardData sourceCard = commandParser.findCardData(false, sourcePlayer, sourceRegion);
        assertEquals("141", sourceCard.getId());
        String destinationPlayer = commandParser.getPlayer(player);
        assertEquals(player, destinationPlayer);
        RegionType destinationRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, destinationRegion);
        CardData destinationCard = commandParser.findCardData(false, destinationPlayer, destinationRegion);
        assertEquals("111", destinationCard.getId());
    }

    @Test
    public void moveCardOldSyntaxComplicatedTest() throws Exception {
        assertNotNull(game);
        CommandParser commandParser = new CommandParser(new String[]{"move", "hand", "1", "ready", "1", "1"}, 1, game);
        String player = "Player2";
        String sourcePlayer = commandParser.getPlayer(player);
        assertEquals(player, sourcePlayer);
        RegionType sourceRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.HAND, sourceRegion);
        CardData sourceCard = commandParser.findCardData(false, sourcePlayer, sourceRegion);
        assertEquals("141", sourceCard.getId());
        String destinationPlayer = commandParser.getPlayer(player);
        assertEquals(player, destinationPlayer);
        RegionType destinationRegion = commandParser.getRegion(RegionType.READY);
        assertEquals(RegionType.READY, destinationRegion);
        CardData destinationCard = commandParser.findCardData(false, destinationPlayer, destinationRegion);
        assertEquals("111", destinationCard.getId());
    }

    private java.util.List<CardData> region(String player, RegionType region) {
        return game.data().getPlayerRegion(player, region).getCards();
    }

    private CardData find(String player, RegionType region, String... positions) throws CommandException {
        CommandParser parser = new CommandParser(positions, 0, game);
        return parser.findCardData(false, false, player, region);
    }

    @Test
    public void resolveIndexTest() {
        assertEquals(0, CommandParser.resolveIndex(1, 3));
        assertEquals(2, CommandParser.resolveIndex(3, 3));
        assertEquals(2, CommandParser.resolveIndex(-1, 3));
        assertEquals(1, CommandParser.resolveIndex(-2, 3));
        assertEquals(0, CommandParser.resolveIndex(-3, 3));
        assertEquals(-1, CommandParser.resolveIndex(-4, 3));
        assertEquals(-1, CommandParser.resolveIndex(0, 3));
        assertEquals(-1, CommandParser.resolveIndex(4, 3));
        assertEquals(-1, CommandParser.resolveIndex(-1, 0));
    }

    @Test
    public void negativePositionTargetsFromEnd() throws Exception {
        var ready = region("Player2", RegionType.READY);
        assertTrue(ready.size() >= 2);
        assertEquals(ready.get(ready.size() - 1).getId(), find("Player2", RegionType.READY, "-1").getId());
        assertEquals(ready.get(ready.size() - 2).getId(), find("Player2", RegionType.READY, "-2").getId());
        assertEquals(ready.get(0).getId(), find("Player2", RegionType.READY, "-" + ready.size()).getId());
        assertNull(find("Player2", RegionType.READY, "-" + (ready.size() + 1)));
    }

    @Test
    public void negativePositionOnAttachedCards() throws Exception {
        var attached = region("Player1", RegionType.READY).get(1).getCards();
        assertFalse(attached.isEmpty());
        String lastAttached = attached.get(attached.size() - 1).getId();
        assertEquals(lastAttached, find("Player1", RegionType.READY, "2.-1").getId());
        assertEquals(lastAttached, find("Player1", RegionType.READY, "2", "-1").getId());
    }

    @Test
    public void negativeAmountIsNotTreatedAsPosition() throws Exception {
        CommandParser parser = new CommandParser(new String[]{"1", "-1"}, 0, game);
        CardData card = parser.findCardData(false, false, true, "Player2", RegionType.READY);
        assertEquals("111", card.getId());
        assertEquals(-1, parser.getAmount(0));
    }

    @Test
    public void negativePositionWithAmountAfter() throws Exception {
        var ready = region("Player2", RegionType.READY);
        CommandParser parser = new CommandParser(new String[]{"-1", "-2"}, 0, game);
        CardData card = parser.findCardData(false, false, true, "Player2", RegionType.READY);
        assertEquals(ready.get(ready.size() - 1).getId(), card.getId());
        assertEquals(-2, parser.getAmount(0));
    }

    @Test
    public void testDefaultPlayer() throws Exception {
        CommandParser commandParser = new CommandParser(new String[]{"move"}, 1, game);
        String player = commandParser.getPlayer("Marten");
        assertEquals("Marten", player);
    }

    @Test
    public void getPlayerFullMatchTest() throws Exception {
        CommandParser commandParser = new CommandParser(new String[]{"move", "ShanDow", "hand", "1", "ready", "1", "1"}, 1, game2);
        String player = commandParser.getPlayer("Marten");
        assertEquals("ShanDow", player);
    }

    @Test
    public void getPlayerShortestMatch() throws Exception {
        CommandParser commandParser = new CommandParser(new String[]{"move", "Sha", "hand", "1", "ready", "1", "1"}, 1, game2);
        String player = commandParser.getPlayer("Marten");
        assertEquals("shade", player);
    }

    @Test
    public void getPlayerCaseInsensitiveMatch() throws Exception {
        CommandParser commandParser = new CommandParser(new String[]{"move", "shand", "hand", "1", "ready", "1", "1"}, 1, game2);
        String player = commandParser.getPlayer("Marten");
        assertEquals("ShanDow", player);
    }

    @Test
    public void getPlayerAccentMatch() throws CommandException {
        CommandParser commandParser = new CommandParser(new String[]{"move", "Mårt", "hand", "1", "ready", "1", "1"}, 1, game2);
        String player = commandParser.getPlayer("Marten");
        assertEquals("Mårten", player);
    }

    @Test
    public void getPlayerAccentPriority() throws CommandException {
        CommandParser commandParser = new CommandParser(new String[]{"move", "Mårt", "hand", "1", "ready", "1", "1"}, 1, game2);
        String player = commandParser.getPlayer("Marten");
        assertEquals("Mårten", player);
    }

    @Test
    public void getPlayerNotSpecificEnough() {
        CommandParser commandParser = new CommandParser(new String[]{"move", "shan", "hand", "1", "ready", "1", "1"}, 1, game2);
        assertThrows(CommandException.class, () -> commandParser.getPlayer("ShanDow"));
    }
}