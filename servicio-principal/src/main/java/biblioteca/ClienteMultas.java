package biblioteca;

import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
//hace llamada http al aux, es la que havce el papel de service
@Component
public class ClienteMultas {
    private final RestClient http;
    private long caidoHasta = 0;


    ClienteMultas(@Value("${multas.url}") String url) {
        var espera = new SimpleClientHttpRequestFactory();
        espera.setConnectTimeout(Duration.ofSeconds(2));
        espera.setReadTimeout(Duration.ofSeconds(3));
        http = RestClient.builder().baseUrl(url).requestFactory(espera).build();
    }

    // Si el auxiliar falla regresa null: el libro se responde sin la multa
    Integer porDia(String seccion) {
        if (System.currentTimeMillis() < caidoHasta) return null;
        try {
            Map<?, ?> r = http.get().uri("/api/multas?seccion={s}&dias=1", seccion).retrieve().body(Map.class);
            return (Integer) r.get("multaPorDia");
        } catch (Exception e) {
            System.out.println("Multas fallo: " + e.getMessage());
            caidoHasta = System.currentTimeMillis() + 15000;
            return null;
        }
    }
}

//hace la llamada http al servicio de multas con tiempo lim y try/catch