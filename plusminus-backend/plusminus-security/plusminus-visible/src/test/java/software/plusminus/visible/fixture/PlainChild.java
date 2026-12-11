package software.plusminus.visible.fixture;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlainChild extends Parent {

    @Override
    public String getTopSecret() {
        String value = super.getTopSecret();
        return value == null ? "" : value;
    }
}
