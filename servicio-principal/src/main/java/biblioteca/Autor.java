package biblioteca;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Autor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String nombre;

    @OneToMany(mappedBy = "autor")
    List<Libro> libros = new ArrayList<>();

    protected Autor() {}
    Autor(String nombre) { this.nombre = nombre; }
}

//enteudades que tiene de uno a muchos hacia autor