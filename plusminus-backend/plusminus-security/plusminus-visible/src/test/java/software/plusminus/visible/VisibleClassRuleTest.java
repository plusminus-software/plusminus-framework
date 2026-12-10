package software.plusminus.visible;

import org.junit.Test;
import software.plusminus.visible.annotation.Visible;
import software.plusminus.visible.fixture.PlainChild;
import software.plusminus.visible.fixture.PublicChild;

import static software.plusminus.check.Checks.check;

/**
 * How a class-level rule behaves across a hierarchy: it covers what its own class declares, a
 * subclass does not pick it up, and a subclass takes a property over only by declaring one of its
 * members itself.
 */
public class VisibleClassRuleTest extends VisibleTestSupport {

    /**
     * A child that opens itself to everyone does not thereby open what its base restricted. The
     * base still declares the field, so the base's rule is the one that applies.
     */
    @Test
    public void keepsBaseClassRuleInsideAMorePermissiveChild() {
        String json = json(publicChild());

        check(json).doesNotContain("internalNote");
    }

    /**
     * Overriding the getter makes the child a declarer of that property too, so the child's own
     * rule applies instead of the base's.
     */
    @Test
    public void letsAChildTakeOverAPropertyByOverridingItsGetter() {
        String json = json(publicChild());

        check(json).contains("\"topSecret\":\"classified\"");
    }

    /**
     * Overriding a getter in a class that states no rule of its own must widen nothing: there is
     * nothing to take the property over with, so the base's rule still stands.
     */
    @Test
    public void keepsBaseClassRuleWhenTheOverridingChildStatesNoRule() {
        String json = json(plainChild());

        check(json).doesNotContain("topSecret");
    }

    /** Admin sees all of it either way -- the rules decide which roles apply, not whether any do. */
    @Test
    public void showsEverythingToTheRoleTheBaseClassNamed() {
        callerHasRoles(Visible.ADMIN);

        String json = json(plainChild());

        check(json)
                .contains("topSecret")
                .contains("internalNote");
    }

    private PublicChild publicChild() {
        PublicChild child = new PublicChild();
        child.setId(7L);
        child.setTopSecret("classified");
        child.setInternalNote("note");
        return child;
    }

    private PlainChild plainChild() {
        PlainChild child = new PlainChild();
        child.setId(7L);
        child.setTopSecret("classified");
        child.setInternalNote("note");
        return child;
    }
}
