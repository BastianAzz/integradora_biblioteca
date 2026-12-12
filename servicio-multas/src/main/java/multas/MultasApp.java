package multas;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@RestController
public class MultasApp {
    // Tarifa por dia de cada seccion
    private static final Map<String, Integer> TARIFAS = Map.of("infantil", 3, "general", 5, "referencia", 10, "fantasia", 4, "eutopia", 5, "gays",2);
    record Multa(String seccion, int diasAtraso, int multaPorDia, int multaTotal) {}

    public static void main(String[] args) {
        SpringApplication.run(MultasApp.class, args);
    }

    @GetMapping("/api/multas")
    Multa calcular(@RequestParam String seccion, @RequestParam int dias) {
        Integer tarifa = TARIFAS.get(seccion.toLowerCase());
        if (tarifa == null || dias < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return new Multa(seccion, dias, tarifa, tarifa * dias);
    }
}

//tiene mapa de tarifas y endpoint /api/multas