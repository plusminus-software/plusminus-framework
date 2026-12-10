package software.plusminus.visible.fixture;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Overrides a getter for its own unrelated reason while stating no rule of its own, so it has
 * nothing to take the property over with and {@link Parent}'s rule still stands.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlainChild extends Parent {

    @Override
    public String getTopSecret() {
        String value = super.getTopSecret();
        return value == null ? "" : value;
    }
}
