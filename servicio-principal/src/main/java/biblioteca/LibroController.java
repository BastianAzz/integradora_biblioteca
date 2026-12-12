package biblioteca;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LibroController {
    private final LibroRepo libros;
    private final AutorRepo autores;
    private final ClienteMultas multas;

    LibroController(LibroRepo libros, AutorRepo autores, ClienteMultas multas) {
        this.libros = libros;
        this.autores = autores;
        this.multas = multas;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record LibroDto(Long id, String titulo, String seccion, String autor, Integer multaPorDia) {}
    record AutorDto(Long id, String nombre, List<String> libros) {}
    record NuevoLibro(@NotBlank String titulo,
                      @NotNull @Pattern(regexp = "(?i)infantil|general|fantasia|gays|eutopia") String seccion,
                      @NotNull Long autorId) {}

    private LibroDto dto(Libro l) {
        return new LibroDto(l.id, l.titulo, l.seccion, l.autor.nombre, multas.porDia(l.seccion));
    }
//enpoints , validacion y codigos 200...
    @GetMapping("/api/libros")
    List<LibroDto> listar() {
        return libros.findAll().stream().map(this::dto).toList();
    }

    @GetMapping("/api/libros/{id}")
    LibroDto buscar(@PathVariable Long id) {
        return libros.findById(id).map(this::dto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/api/autores")
    List<AutorDto> autores() {
        return autores.findAll().stream()
                .map(a -> new AutorDto(a.id, a.nombre, a.libros.stream().map(l -> l.titulo).toList()))
                .toList();
    }

    @GetMapping("/api/autores/{id}/libros")
    List<LibroDto> librosDeAutor(@PathVariable Long id) {
        Autor a = autores.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return a.libros.stream().map(this::dto).toList();
    }

    @PostMapping("/api/libros")
    @ResponseStatus(HttpStatus.CREATED)
    LibroDto crear(@Valid @RequestBody NuevoLibro n) {
        Autor a = autores.findById(n.autorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        return dto(libros.save(new Libro(n.titulo(), n.seccion(), a)));
    }
}
