package software.plusminus.scope.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.core.ResolvableType;
import org.springframework.core.ResolvableTypeProvider;

@AllArgsConstructor
@Getter
public class ScopeFailedEvent<E extends Exception> implements ResolvableTypeProvider {

    private E exception;

    @Override
    public ResolvableType getResolvableType() {
        return ResolvableType.forClassWithGenerics(
                getClass(),
                ResolvableType.forInstance(exception)
        );
    }
}
