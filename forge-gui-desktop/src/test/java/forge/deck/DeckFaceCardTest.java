package forge.deck;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.testng.annotations.Test;

import forge.card.CardMockTestCase;
import forge.deck.io.DeckSerializer;
import forge.item.PaperCard;
import forge.model.FModel;

/**
 * The card shown on a deck's box in the deck chooser (Card-Forge/forge#7583): the face card chosen in the deck editor,
 * then the first commander, then the first key card in the deck, then the card with the highest mana value.
 */
public class DeckFaceCardTest extends CardMockTestCase {

    private static PaperCard card(final String name) {
        final PaperCard pc = FModel.getMagicDb().getCommonCards().getCard(name);
        assertNotNull(pc, name);
        return pc;
    }

    /** Two printings of the same card from different sets. */
    private static PaperCard[] twoPrintings(final String name) {
        final List<PaperCard> all = FModel.getMagicDb().getCommonCards().getAllCards(name);
        for (final PaperCard a : all) {
            for (final PaperCard b : all) {
                if (!a.getEdition().equalsIgnoreCase(b.getEdition())) {
                    return new PaperCard[] {a, b};
                }
            }
        }
        throw new AssertionError("no two sets print " + name);
    }

    private static Deck deck(final String... names) {
        final Deck d = new Deck("Face test");
        for (final String n : names) {
            d.getMain().add(card(n));
        }
        return d;
    }

    @Test
    public void theHighestManaValueCardIsTheFaceWhenNothingElseIsSet() {
        final Deck d = deck("Lightning Bolt", "Serra Angel", "Llanowar Elves");
        assertEquals(DeckProxy.getFaceCard(d).getName(), "Serra Angel");
    }

    @Test
    public void aTieOnManaValueGoesToTheFirstNameSoTheFaceDoesNotChangeBetweenRuns() {
        // Air Elemental and Serra Angel both cost 5
        final Deck d = deck("Serra Angel", "Air Elemental", "Lightning Bolt");
        assertEquals(DeckProxy.getFaceCard(d).getName(), "Air Elemental");
    }

    @Test
    public void theFirstKeyCardInTheDeckBeatsTheHighestManaValue() {
        final Deck d = deck("Lightning Bolt", "Shivan Dragon", "Llanowar Elves", "Counterspell");
        d.addKeyCard("Black Lotus"); // not in the deck: skipped
        d.addKeyCard("Llanowar Elves");
        d.addKeyCard("Counterspell");
        assertEquals(DeckProxy.getFaceCard(d).getName(), "Llanowar Elves");
    }

    @Test
    public void theCommanderBeatsTheKeyCards() {
        final Deck d = deck("Lightning Bolt", "Llanowar Elves");
        d.getOrCreate(DeckSection.Commander).add(card("Captain Sisay"));
        d.addKeyCard("Llanowar Elves");
        assertEquals(DeckProxy.getFaceCard(d).getName(), "Captain Sisay");
    }

    @Test
    public void theChosenFaceCardBeatsEverything() {
        final Deck d = deck("Lightning Bolt", "Shivan Dragon", "Llanowar Elves");
        d.getOrCreate(DeckSection.Commander).add(card("Captain Sisay"));
        d.addKeyCard("Llanowar Elves");
        final PaperCard bolt = card("Lightning Bolt");
        d.setFaceCard(bolt);
        assertTrue(d.isFaceCard(bolt));
        assertEquals(DeckProxy.getFaceCard(d), bolt);

        d.setFaceCard(null);
        assertEquals(d.getFaceCardKey(), "");
        assertEquals(DeckProxy.getFaceCard(d).getName(), "Captain Sisay");
    }

    @Test
    public void aFaceCardThatLeftTheDeckIsIgnored() {
        final Deck d = deck("Lightning Bolt", "Serra Angel");
        final PaperCard bolt = card("Lightning Bolt");
        d.setFaceCard(bolt);
        d.getMain().remove(bolt);
        assertNull(d.getFaceCard());
        assertEquals(DeckProxy.getFaceCard(d).getName(), "Serra Angel");
    }

    @Test
    public void theFaceIsTheDecksOwnPrintingWhenTheChosenOneWasSwapped() {
        final PaperCard[] bolts = twoPrintings("Lightning Bolt");
        final Deck d = new Deck("Printings");
        d.getMain().add(bolts[0]);
        d.setFaceCard(bolts[0]);
        assertTrue(d.isFaceCard(bolts[0]));
        assertFalse(d.isFaceCard(bolts[1]));

        d.getMain().remove(bolts[0]);
        d.getMain().add(bolts[1]);
        assertEquals(d.getFaceCard(), bolts[1]);
    }

    @Test
    public void theFaceCardIsSavedLoadedAndCopied() throws IOException {
        final PaperCard[] bolts = twoPrintings("Lightning Bolt");
        final Deck d = deck("Serra Angel");
        d.getMain().add(bolts[0]);
        d.getMain().add(bolts[1]);
        d.setFaceCard(bolts[1]);

        final File f = Files.createTempFile("face", ".dck").toFile();
        try {
            DeckSerializer.writeDeck(d, f);
            assertTrue(Files.readString(f.toPath()).contains("FaceCard=Lightning Bolt|" + bolts[1].getEdition()));
            final Deck loaded = DeckSerializer.fromFile(f);
            assertEquals(loaded.getFaceCardKey(), d.getFaceCardKey());
            assertEquals(DeckProxy.getFaceCard(loaded), bolts[1]);
            assertNotEquals(DeckProxy.getFaceCard(loaded), bolts[0]);
        } finally {
            f.delete();
        }

        final Deck copy = (Deck) d.copyTo("Copy");
        assertEquals(copy.getFaceCardKey(), d.getFaceCardKey());
    }

    @Test
    public void aDeckWithoutAFaceCardWritesNoHeader() throws IOException {
        final File f = Files.createTempFile("noface", ".dck").toFile();
        try {
            DeckSerializer.writeDeck(deck("Serra Angel"), f);
            assertFalse(Files.readString(f.toPath()).contains("FaceCard"));
        } finally {
            f.delete();
        }
    }
}
