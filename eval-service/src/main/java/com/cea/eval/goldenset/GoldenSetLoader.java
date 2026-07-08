package com.cea.eval.goldenset;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * Carrega o golden set do classpath na inicialização. Em um cenário mais
 * maduro, isso viraria uma coleção Mongo administrável via console (permitindo
 * o time de produto/QA adicionar casos sem deploy) — aqui, arquivo versionado
 * no Git é suficiente e tem a vantagem de aparecer no diff de PRs.
 */
@Component
public class GoldenSetLoader {

    private final List<GoldenCase> cases;

    public GoldenSetLoader(ObjectMapper objectMapper) throws IOException {
        try (var input = new ClassPathResource("goldenset/golden-set.json").getInputStream()) {
            this.cases = List.of(objectMapper.readValue(input, GoldenCase[].class));
        }
    }

    public List<GoldenCase> all() {
        return cases;
    }
}
