package software.plusminus.generator.typescript;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import software.plusminus.generator.TemplateGenerator;
import software.plusminus.generator.typescript.model.TypescriptClass;
import software.plusminus.util.StringUtils;

import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("PMD.CouplingBetweenObjects")
@Component
@AllArgsConstructor
public class TypescriptGenerator extends TemplateGenerator<TypescriptClass> {

    private static final Map<String, String> JAVA_TYPE_TO_TYPESCRIPT_TYPE = javaTypeToTypescriptType();

    private static final List<String> IGNORE_FIELDS = Collections.singletonList("$jacocoData");

    private AngularTypescriptPathResolver pathResolver;

    @SuppressWarnings("squid:S1192")
    private static Map<String, String> javaTypeToTypescriptType() {
        Map<String, String> types = new LinkedHashMap<>();
        types.put(String.class.getName(), "string");
        types.put(Boolean.class.getName(), "boolean");
        types.put(boolean.class.getName(), "boolean");
        types.put(Byte.class.getName(), "number");
        types.put(byte.class.getName(), "number");
        types.put(Character.class.getName(), "number");
        types.put(char.class.getName(), "number");
        types.put(Short.class.getName(), "number");
        types.put(short.class.getName(), "number");
        types.put(Integer.class.getName(), "number");
        types.put(int.class.getName(), "number");
        types.put(Long.class.getName(), "number");
        types.put(long.class.getName(), "number");
        types.put(Float.class.getName(), "number");
        types.put(float.class.getName(), "number");
        types.put(Double.class.getName(), "number");
        types.put(double.class.getName(), "number");
        types.put(Date.class.getName(), "Date");
        types.put(LocalDate.class.getName(), "string");
        types.put(LocalDateTime.class.getName(), "string");
        types.put(LocalTime.class.getName(), "string");
        types.put(Instant.class.getName(), "string");
        types.put(ZonedDateTime.class.getName(), "Date");
        types.put(UUID.class.getName(), "string");
        types.put(BigDecimal.class.getName(), "number");
        types.put(URL.class.getName(), "URL");
        return Collections.unmodifiableMap(types);
    }

    @Override
    public String templateName() {
        return "typescript/class";
    }

    @SuppressFBWarnings("PATH_TRAVERSAL_IN")
    @Override
    public Path targetPath(Class<?> sourceClass, TypescriptClass context) {
        return getTargetPath(sourceClass, context.name());
    }

    @Override
    public TypescriptClass generateModel(Class<?> sourceClass) {
        Set<Class<?>> dependencies = new LinkedHashSet<>();
        String name = sourceClass.getSimpleName();
        String title = generateTitle(sourceClass, name, dependencies);
        List<String> fields = generateFields(sourceClass, dependencies);
        List<String> imports = generateImports(sourceClass, dependencies);

        return new TypescriptClass()
                .imports(imports)
                .title(title)
                .name(name)
                .fields(fields);
    }

    private List<String> generateImports(Class<?> current, Set<Class<?>> imports) {
        Path currentPath = getTargetPath(current, current.getSimpleName());
        return imports.stream()
                .filter(i -> current != i)
                .map(i -> buildImport(currentPath, i))
                .collect(Collectors.toList());
    }

    private String buildImport(Path currentPath, Class<?> toImport) {
        Path toImportPath = getTargetPath(toImport, toImport.getSimpleName());
        List<String> currentFolders = getFolders(currentPath);
        List<String> toImportFolders = getFolders(toImportPath);

        while (!currentFolders.isEmpty()
                && !toImportFolders.isEmpty()
                && currentFolders.get(0).equals(toImportFolders.get(0))) {

            currentFolders.remove(0);
            toImportFolders.remove(0);
        }

        StringBuilder path = new StringBuilder();
        if (currentFolders.isEmpty()) {
            path.append("./");
        } else {
            for (int i = 0; i < currentFolders.size(); i++) {
                path.append("../");
            }
        }

        if (!toImportFolders.isEmpty()) {
            path.append(String.join("/", toImportFolders));
            path.append("/");
        }
        path.append(StringUtils.upperCamelToLowerHyphen(toImport.getSimpleName()));

        return String.format("import { %s } from '%s';", toImport.getSimpleName(), path);
    }

    private String generateTitle(Class<?> sourceClass, String name, Set<Class<?>> imports) {
        StringBuilder title = new StringBuilder();
        addTitleModifiers(sourceClass, title);
        title.append(name);
        if (sourceClass.getTypeParameters().length > 0) {
            title.append("<");
            title.append(Stream.of(sourceClass.getTypeParameters())
                    .map(t -> buildType(t, imports))
                    .collect(Collectors.joining(", ")));
            title.append(">");
        }
        if (sourceClass.getSuperclass() != null
                && sourceClass.getSuperclass() != Object.class
                && sourceClass.getSuperclass() != Enum.class) {
            title.append(" extends ");
            title.append(buildType(sourceClass.getGenericSuperclass(), imports));
        }
        if (sourceClass.getGenericInterfaces().length > 0) {
            title.append(" implements ");
            title.append(buildType(sourceClass.getGenericInterfaces()[0], imports));
            for (int i = 1; i < sourceClass.getGenericInterfaces().length; i++) {
                title.append(", ");
                title.append(buildType(sourceClass.getGenericInterfaces()[i], imports));
            }
        }
        return title.toString();
    }

    private void addTitleModifiers(Class<?> sourceClass, StringBuilder title) {
        if (Modifier.isPublic(sourceClass.getModifiers())) {
            title.append("export ");
        }
        if (sourceClass.isEnum()) {
            title.append("const enum ");
        } else if (sourceClass.isInterface()) {
            title.append("interface ");
        } else {
            if (Modifier.isAbstract(sourceClass.getModifiers())) {
                title.append("abstract ");
            }
            title.append("class ");
        }
    }

    private List<String> generateFields(Class<?> sourceClass, Set<Class<?>> imports) {
        if (sourceClass.isEnum()) {
            return Stream.of(sourceClass.getEnumConstants())
                    .map(enumConstant -> String.format("%s = '%s',", enumConstant, enumConstant))
                    .collect(Collectors.toList());
        }
        return Stream.of(sourceClass.getDeclaredFields())
                .filter(field -> !IGNORE_FIELDS.contains(field.getName()))
                .map(field -> String.format("%s: %s;",
                        field.getName(), buildType(field.getGenericType(), imports)))
                .collect(Collectors.toList());
    }

    private String buildType(Type container, Set<Class<?>> imports) {
        StringBuilder result = new StringBuilder();
        if (container instanceof ParameterizedType
                && ((ParameterizedType) container).getRawType() instanceof Class
                && Iterable.class.isAssignableFrom(
                (Class) ((ParameterizedType) container).getRawType())) {
            result.append(
                    ((ParameterizedType) container).getActualTypeArguments()[0].getTypeName());
            addImports(
                    ((ParameterizedType) container).getActualTypeArguments()[0], result, imports);
            result.append("[]");
        } else {
            result.append(container.getTypeName());
            addImports(container, result, imports);
        }
        return result.toString();
    }

    private void addImports(Type container, StringBuilder result, Set<Class<?>> imports) {
        if (container instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) container;
            addImportsOfParameterizedType(parameterizedType, result, imports);
        } else if (container instanceof Class) {
            Class c = (Class) container;
            addImportsOfClass(c, result, imports);
        } else if (container instanceof WildcardType) {
            WildcardType wildcardType = (WildcardType) container;
            addImportsOfWildcardType(wildcardType, result, imports);
        }
    }

    private void addImportsOfParameterizedType(ParameterizedType parameterizedType, StringBuilder result,
                                               Set<Class<?>> imports) {
        Type rawType = parameterizedType.getRawType();
        if (rawType instanceof Class) {
            addImportsOfClass((Class) rawType, result, imports);
        } else {
            String typeName = rawType.getTypeName();
            String typescriptType = JAVA_TYPE_TO_TYPESCRIPT_TYPE.get(typeName);
            if (typescriptType != null) {
                replaceInResult(result, typeName, typescriptType);
            }
        }
        for (Type subType : parameterizedType.getActualTypeArguments()) {
            addImports(subType, result, imports);
        }
    }

    private void addImportsOfClass(Class c, StringBuilder result,
                                   Set<Class<?>> imports) {
        String typescriptType = JAVA_TYPE_TO_TYPESCRIPT_TYPE.get(c.getName());
        if (typescriptType != null) {
            replaceInResult(result, c.getName(), typescriptType);
        } else if (isJavaType(c)) {
            replaceInResult(result, c.getName(), c.getSimpleName());
        } else {
            imports.add(c);
            replaceInResult(result, c.getName(), c.getSimpleName());
        }
    }

    private void addImportsOfWildcardType(WildcardType wildcardType, StringBuilder result,
                                          Set<Class<?>> imports) {
        Type bound;
        if (wildcardType.getLowerBounds().length > 0) {
            bound = wildcardType.getLowerBounds()[0];
        } else {
            bound = wildcardType.getUpperBounds()[0];
        }
        replaceInResult(result, wildcardType.getTypeName(), bound.getTypeName());
        addImports(bound, result, imports);
    }

    private static boolean isJavaType(Class<?> c) {
        if (c.isArray() || c.isPrimitive()) {
            return true;
        }
        String name = c.getName();
        return name.startsWith("java.") || name.startsWith("javax.");
    }

    private static void replaceInResult(StringBuilder result, String target, String replacement) {
        String newResult = result.toString().replace(target, replacement);
        result.replace(0, result.length(), newResult);
    }
    
    private Path getTargetPath(Class<?> sourceClass, String className) {
        return pathResolver.targetPath(sourceClass, "model", "model", className);
    }
    
    private List<String> getFolders(Path path) {
        Path parent = path.getParent();
        if (parent == null) {
            return Collections.emptyList();
        }
        return StreamSupport.stream(parent.spliterator(), false)
                .map(Path::toString)
                .collect(Collectors.toList());
    }
}
