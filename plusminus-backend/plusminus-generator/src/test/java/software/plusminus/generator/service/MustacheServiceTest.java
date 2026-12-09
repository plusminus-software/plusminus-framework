package software.plusminus.generator.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import software.plusminus.generator.java.model.AccessLevel;
import software.plusminus.generator.java.model.Argument;
import software.plusminus.generator.java.model.Class;
import software.plusminus.generator.java.model.Constructor;
import software.plusminus.generator.java.model.Field;
import software.plusminus.generator.java.model.Interface;
import software.plusminus.generator.java.model.Method;

import java.util.Arrays;
import java.util.Collections;

import static software.plusminus.check.Checks.check;

@RunWith(SpringRunner.class)
@SpringBootTest
public class MustacheServiceTest {

    @Autowired
    private MustacheService mustacheService;

    @Test
    public void rendersClassWithFieldConstructorMethodAndTwoInterfaces() {
        Field field = new Field();
        field.setAccessLevel(AccessLevel.PRIVATE);
        field.setType("String");
        field.setName("name");

        Argument argument = new Argument();
        argument.setType("String");
        argument.setName("name");

        Constructor constructor = new Constructor();
        constructor.setAccessLevel(AccessLevel.PUBLIC);
        constructor.setArguments(Collections.singletonList(argument));
        constructor.setLines(Collections.singletonList("this.name = name;"));

        Method method = new Method();
        method.setAccessLevel(AccessLevel.PUBLIC);
        method.setReturnType("String");
        method.setName("getName");
        method.setArguments(Collections.emptyList());
        method.setLines(Collections.singletonList("return name;"));

        Class model = new Class();
        model.setPackageName("software.plusminus.test");
        model.setName("TestModel");
        model.setImports(Collections.emptyList());
        model.setAnnotations(Collections.emptyList());
        model.setInterfaces(Arrays.asList("Serializable", "Comparable<TestModel>"));
        model.setFields(Collections.singletonList(field));
        model.setConstructors(Collections.singletonList(constructor));
        model.setMethods(Collections.singletonList(method));

        String code = mustacheService.render("java/class", model);

        check(code.contains(
                "public class TestModel implements Serializable, Comparable<TestModel> {")).isTrue();
        check(code.contains("    private String name;")).isTrue();
        check(code.contains("    public TestModel (String name) {")).isTrue();
        check(code.contains("        this.name = name;")).isTrue();
        check(code.contains("    public String getName () {")).isTrue();
        check(code.contains("        return name;")).isTrue();
    }

    @Test
    public void rendersInterfaceExtendingTwoInterfaces() {
        Interface model = new Interface();
        model.setPackageName("software.plusminus.test");
        model.setName("TestInterface");
        model.setImports(Collections.emptyList());
        model.setAnnotations(Collections.emptyList());
        model.setInterfaces(Arrays.asList("Serializable", "Cloneable"));
        model.setMethods(Collections.emptyList());

        String code = mustacheService.render("java/interface", model);

        check(code.contains(
                "public interface TestInterface extends Serializable, Cloneable {")).isTrue();
    }
}
