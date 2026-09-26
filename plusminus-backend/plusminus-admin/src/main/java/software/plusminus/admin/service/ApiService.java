package software.plusminus.admin.service;

import org.atteo.evo.inflector.English;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.ClassUtils;
import software.plusminus.admin.annotation.Admin;
import software.plusminus.type.model.Type;

import java.util.Locale;

@Service
public class ApiService {

    @Value("${admin.api.prefix:/api}")
    private String apiPrefix;
    /* plusminus-data's DataController: one endpoint for every type, which reads a page at
       {prefix}/{SimpleClassName} and takes every write at {prefix} itself, the type named by
       the body's "class" field */
    @Value("${admin.api.data:false}")
    private boolean data;

    /**
     * Where the panel reads a page of the type from.
     */
    public String getUrl(Type type) {
        String uri = findUri(type);
        if (uri != null) {
            return uri;
        }
        if (data) {
            return apiPrefix + "/" + type.getName();
        }
        String pluralName = English.plural(type.getName());
        String kebabCasePluralName = toLowerHyphen(pluralName);
        return apiPrefix + "/" + kebabCasePluralName;
    }

    /**
     * Where the panel sends a created, updated or deleted object of the type.
     */
    public String getWriteUrl(Type type) {
        if (data && findUri(type) == null) {
            return apiPrefix;
        }
        return getUrl(type);
    }

    @Nullable
    private String findUri(Type type) {
        if (type.getNamespace() == null || type.getName() == null) {
            return null;
        }
        Class<?> typeClass;
        try {
            typeClass = ClassUtils.forName(type.getNamespace() + "." + type.getName(),
                    getClass().getClassLoader());
        } catch (ClassNotFoundException e) {
            return null;
        }
        Admin admin = AnnotationUtils.findAnnotation(typeClass, Admin.class);
        if (admin == null || admin.api().isEmpty()) {
            return null;
        }
        return admin.api();
    }

    private String toLowerHyphen(String upperCamel) {
        return upperCamel.replaceAll("(?<=.)([A-Z])", "-$1")
                .toLowerCase(Locale.ROOT);
    }
}
