package org.mitsos.stroop.task.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class LanguageProperties {

    private Map<String, Map<String, String>> languages = new LinkedHashMap<>();

}
