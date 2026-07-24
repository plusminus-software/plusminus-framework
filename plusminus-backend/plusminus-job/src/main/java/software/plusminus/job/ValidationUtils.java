package software.plusminus.job;

import lombok.experimental.UtilityClass;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;

import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

@UtilityClass
public class ValidationUtils {

    /**
     * Process-wide singleton {@link ValidatorFactory}. It is intentionally never closed: it lives
     * for the lifetime of the JVM and backs the shared {@link #VALIDATOR}, so closing it would
     * break every subsequent validation. This is the standard lifecycle for a stateless validator
     * held by a utility class; there is no per-call resource to release.
     */
    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.byDefaultProvider()
            .configure()
            .messageInterpolator(new ParameterMessageInterpolator())
            .buildValidatorFactory();

    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    public <T> Set<ConstraintViolation<T>> validate(T object) {
        return VALIDATOR.validate(object);
    }
}
