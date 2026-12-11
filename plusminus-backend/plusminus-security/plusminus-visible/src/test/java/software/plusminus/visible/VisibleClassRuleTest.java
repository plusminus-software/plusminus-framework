package software.plusminus.visible;

import org.junit.Test;
import software.plusminus.visible.annotation.Visible;
import software.plusminus.visible.fixture.PlainChild;
import software.plusminus.visible.fixture.PublicChild;

import static software.plusminus.check.Checks.check;

public class VisibleClassRuleTest extends VisibleTestSupport {

    @Test
    public void keepsBaseClassRuleInsideAMorePermissiveChild() {
        String json = json(publicChild());

        check(json).doesNotContain("internalNote");
    }

    @Test
    public void letsAChildTakeOverAPropertyByOverridingItsGetter() {
        String json = json(publicChild());

        check(json).contains("\"topSecret\":\"classified\"");
    }

    @Test
    public void keepsBaseClassRuleWhenTheOverridingChildStatesNoRule() {
        String json = json(plainChild());

        check(json).doesNotContain("topSecret");
    }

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
