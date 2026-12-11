package net.deckserver.game.storage.cards;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardImageNameTest {

    private static SummaryCard card(String displayName, String group, Boolean advanced) {
        SummaryCard card = new SummaryCard();
        card.setDisplayName(displayName);
        card.setGroup(group);
        card.setAdvanced(advanced);
        return card;
    }

    @Test
    void krcgImageNamePutsTrailingArticleFirst() {
        assertEquals("theartholenewyork.jpg", CardDatabaseBuilder.generateKrcgImageName(card("Art Hole, New York, The", null, null)));
        assertEquals("ananarchmanifesto.jpg", CardDatabaseBuilder.generateKrcgImageName(card("Anarch Manifesto, An", null, null)));
        assertEquals("theankoug5.jpg", CardDatabaseBuilder.generateKrcgImageName(card("Ankou, The", "5", false)));
    }

    @Test
    void krcgImageNameLeavesOtherCommasAlone() {
        assertEquals("aidfrombats.jpg", CardDatabaseBuilder.generateKrcgImageName(card("Aid from Bats", null, null)));
        assertEquals("theobellg2adv.jpg", CardDatabaseBuilder.generateKrcgImageName(card("Theo Bell", "2", true)));
        assertEquals("lucretiacardinalofconstantinopleg7.jpg", CardDatabaseBuilder.generateKrcgImageName(card("Lucretia, Cardinal of Constantinople", "7", false)));
    }
}
