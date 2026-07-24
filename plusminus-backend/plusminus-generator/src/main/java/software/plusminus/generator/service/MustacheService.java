package software.plusminus.generator.service;

import com.samskivert.mustache.Mustache;
import com.samskivert.mustache.Template;
import org.springframework.stereotype.Service;
import software.plusminus.generator.exception.GeneratorException;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MustacheService {

    private final Mustache.TemplateLoader templateLoader;
    private final Mustache.Compiler compiler;
    private final Map<String, Template> templates = new ConcurrentHashMap<>();

    public MustacheService(Mustache.Compiler compiler, Mustache.TemplateLoader templateLoader) {
        this.compiler = compiler.escapeHTML(false);
        this.templateLoader = templateLoader;
    }

    public <T> String render(String templateName, T context) {
        Template template = getTemplate(templateName);
        return template.execute(context);
    }

    private Template getTemplate(String templateName) {
        return templates.computeIfAbsent(templateName, this::compileTemplate);
    }

    private Template compileTemplate(String templateName) {
        try (Reader reader = loadTemplate(templateName)) {
            return compiler.compile(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Reader loadTemplate(String templateName) {
        try {
            return templateLoader.getTemplate(templateName);
        } catch (Exception e) {
            throw new GeneratorException(e);
        }
    }
}
