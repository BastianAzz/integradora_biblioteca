package biblioteca;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorRepo extends JpaRepository<Autor, Long> {}


//hablan con mysql (guarda y buscar)