package software.plusminus.generator.typescript;

import org.junit.Test;
import software.plusminus.generator.typescript.model.ClassToTypescriptChild;
import software.plusminus.generator.typescript.model.EnumToTypescript;
import software.plusminus.generator.typescript.model.TypescriptClass;

import java.math.BigInteger;
import java.net.URL;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static software.plusminus.check.Checks.check;

/**
 * Exercises the branch-heavy paths of {@link TypescriptGenerator#generateModel} directly
 * (collections, wildcards, generics, extends/implements, abstract/interface, and the
 * additional Java-to-TypeScript type mappings) without golden-file resources.
 */
public class TypescriptGeneratorBranchTest {

    private TypescriptGenerator generator = new TypescriptGenerator(new AngularTypescriptPathResolver());

    @Test
    public void generatesGenericClassWithExtendsImplementsAndCollections() {
        TypescriptClass model = generator.generateModel(Generic.class);

        check(model.name()).is("Generic");
        check(model.title().contains("class Generic")).isTrue();
        check(model.title().contains("extends")).isTrue();
        check(model.title().contains("implements")).isTrue();
        check(model.fields().isEmpty()).isFalse();
    }

    @Test
    public void generatesInterface() {
        TypescriptClass model = generator.generateModel(IfaceA.class);
        check(model.title().contains("interface")).isTrue();
    }

    @Test
    public void generatesAbstractClass() {
        TypescriptClass model = generator.generateModel(Base.class);
        check(model.title().contains("abstract")).isTrue();
    }

    @Test
    public void generatesEnum() {
        TypescriptClass model = generator.generateModel(EnumToTypescript.class);
        check(model.title().contains("enum")).isTrue();
        check(model.fields().isEmpty()).isFalse();
    }

    @Test
    public void handlesLowerBoundWildcardAndSkipsBogusJdkImports() {
        TypescriptClass model = generator.generateModel(JdkTypes.class);

        check(model.fields().contains("superList: number[];")).isTrue();
        check(model.fields().contains("map: Map<string, string>;")).isTrue();
        check(model.fields().contains("bigInteger: BigInteger;")).isTrue();
        check(model.imports().stream()
                .anyMatch(i -> i.contains("ClassToTypescriptChild"))).isTrue();
        check(model.imports().stream()
                .anyMatch(i -> i.contains("BigInteger") || i.contains("Map")
                        || i.contains("Integer"))).isFalse();
    }

    interface IfaceA {
    }

    interface IfaceB {
    }

    abstract static class Base {
    }

    @SuppressWarnings("unused")
    static class Generic<T> extends Base implements IfaceA, IfaceB {
        private List<String> stringList;
        private Set<ClassToTypescriptChild> childSet;
        private List<? extends Number> wildcardList;
        private Map<String, String> map;
        private double primitiveDouble;
        private Double wrappedDouble;
        private URL url;
        private LocalDateTime localDateTime;
        private LocalTime localTime;
        private Instant instant;
        private ZonedDateTime zonedDateTime;
        private ClassToTypescriptChild child;
    }

    @SuppressWarnings("unused")
    static class JdkTypes {
        private List<? super Integer> superList;
        private Map<String, String> map;
        private BigInteger bigInteger;
        private ClassToTypescriptChild child;
    }
}
