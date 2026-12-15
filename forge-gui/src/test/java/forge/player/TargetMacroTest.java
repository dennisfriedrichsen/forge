package forge.player;

import forge.game.ability.AbilityFactory;
import forge.game.card.Card;
import forge.game.spellability.SpellAbility;
import forge.game.zone.ZoneType;
import forge.gamemodes.match.input.InputSelectTargets;
import forge.gui.GuiBase;
import forge.gui.interfaces.IGuiBase;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class TargetMacroTest {
    @Test
    public void replayConfirmsTheOnlyPreselectedTarget() {
        final HumanControlledGame g = new HumanControlledGame();
        final Card selected = land(g, "Selected land", true);
        final SpellAbility sa = untapAbility(g, 1);

        final InputSelectTargets input = new InputSelectTargets(g.controller, List.of(selected),
                sa, false, null, null, null, false);
        assertThat(sa.getTargets().getTargetCards()).containsExactly(selected);

        withGuiBase(() -> assertThat(input.selectCardForMacro(selected, null)).isTrue());
        assertThat(sa.getTargets().getTargetCards()).containsExactly(selected);
        assertThat(input.hasPressedOk()).isTrue();
    }

    @Test
    public void replayCanReplaceAnUnconfirmedTargetWithoutIncreasingTheTargetCount() {
        final HumanControlledGame g = new HumanControlledGame();
        final Card confirmed = land(g, "Confirmed land", true);
        final Card suggested = land(g, "Suggested land", true);
        final Card replacement = land(g, "Replacement land", false);
        final SpellAbility sa = untapAbility(g, 2);

        final InputSelectTargets input = new InputSelectTargets(g.controller, List.of(confirmed, suggested, replacement),
                sa, false, null, null, null, false);
        assertThat(sa.getTargets().getTargetCards()).containsExactly(confirmed, suggested);

        withGuiBase(() -> {
            assertThat(input.selectCardForMacro(confirmed, null)).isTrue();
            assertThat(input.hasPressedOk()).isFalse();
            assertThat(input.selectCardForMacro(replacement, null)).isTrue();
        });
        assertThat(sa.getTargets().getTargetCards()).containsExactly(confirmed, replacement);
        assertThat(input.hasPressedOk()).isTrue();
    }

    private static Card land(final HumanControlledGame g, final String name, final boolean tapped) {
        final Card land = g.card(g.human, name, "Types:Land");
        g.human.getZone(ZoneType.Battlefield).add(land);
        land.setTapped(tapped);
        return land;
    }

    private static SpellAbility untapAbility(final HumanControlledGame g, final int targetCount) {
        final Card source = g.card(g.human, "Untap source", "Types:Artifact");
        final SpellAbility sa = AbilityFactory.getAbility("AB$ Untap | Cost$ 0 | ValidTgts$ Land"
                + " | TargetMin$ " + targetCount + " | TargetMax$ " + targetCount, source);
        sa.setActivatingPlayer(g.human);
        return sa;
    }

    private static void withGuiBase(final Runnable test) {
        final IGuiBase previous = GuiBase.getInterface();
        GuiBase.setInterface(mock(IGuiBase.class));
        try {
            test.run();
        } finally {
            GuiBase.setInterface(previous);
        }
    }
}
