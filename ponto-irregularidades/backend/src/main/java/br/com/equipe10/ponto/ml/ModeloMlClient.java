package br.com.equipe10.ponto.ml;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/** Conversa com a API Python (FastAPI) que serve o modelo de machine learning. */
@Component
public class ModeloMlClient {

    private static final Logger log = LoggerFactory.getLogger(ModeloMlClient.class);
    private static final int TEMPO_LIMITE_MS = 2000;

    private final RestClient restClient;

    public ModeloMlClient(@Value("${ml.api.url:http://127.0.0.1:8000}") String url) {
        SimpleClientHttpRequestFactory requisicoes = new SimpleClientHttpRequestFactory();
        requisicoes.setConnectTimeout(TEMPO_LIMITE_MS);
        requisicoes.setReadTimeout(TEMPO_LIMITE_MS);
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(requisicoes).build();
    }

    /** Devolve vazio se a API estiver fora do ar: o ML é um apoio e não pode impedir a batida. */
    public Optional<PrevisaoMl> prever(JornadaMl jornada) {
        try {
            return Optional.ofNullable(restClient.post()
                    .uri("/predict")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jornada)
                    .retrieve()
                    .body(PrevisaoMl.class));
        } catch (RestClientException e) {
            log.warn("API de ML indisponível, batida salva sem score de risco: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
