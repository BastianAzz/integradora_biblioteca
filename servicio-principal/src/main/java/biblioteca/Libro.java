package biblioteca;

import jakarta.persistence.*;

@Entity
public class Libro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String titulo;
    String seccion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id")
    Autor autor;

    protected Libro() {}
    Libro(String titulo, String seccion, Autor autor) {
        this.titulo = titulo;
        this.seccion = seccion;
        this.autor = autor;
    }
}
//tiene many to one hacia autor (autor id)
