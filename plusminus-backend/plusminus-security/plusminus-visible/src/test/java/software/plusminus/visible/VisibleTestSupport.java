package software.plusminus.visible;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.Before;
import software.plusminus.context.Context;
import software.plusminus.security.Security;
import software.plusminus.visible.jackson.VisibleSerializerModifier;
import software.plusminus.visible.service.VisibleService;

import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** A mapper wired the way the autoconfiguration wires it, and a caller the test can swap out. */
public abstract class VisibleTestSupport {

    private Security security;
    private ObjectMapper mapper;

    @Before
    public void setUpMapper() {
        security = null;
        // Not Context.of(supplier): that memoizes in a ThreadLocal, so the role would never change.
        Context<Security> context = () -> security;
        SimpleModule module = new SimpleModule("plusminus-visible");
        module.setSerializerModifier(new VisibleSerializerModifier(new VisibleService(context)));
        mapper = new ObjectMapper().registerModule(module);
    }

    protected void callerIsAnonymous() {
        security = null;
    }

    protected void callerHasRoles(String... roles) {
        Set<String> set = new HashSet<>();
        Collections.addAll(set, roles);
        security = Security.builder().username("someone").roles(set).build();
    }

    protected String json(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }
}
