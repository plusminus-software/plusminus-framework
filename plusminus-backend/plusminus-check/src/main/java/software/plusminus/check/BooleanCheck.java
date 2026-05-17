package software.plusminus.check;

import java.util.List;
import javax.annotation.Nullable;

public class BooleanCheck extends PrimitiveBooleanCheck {

    public BooleanCheck(@Nullable Boolean actual) {
        super(actual);
    }

    public BooleanCheck(@Nullable Boolean actual, List<String> levels) {
        super(actual, levels);
    }

    @Override
    public void isNull() {
        super.isNull();
    }

    @Override
    public void isNotNull() {
        super.isNotNull();
    }
}
