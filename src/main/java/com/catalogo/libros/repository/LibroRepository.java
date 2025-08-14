package com.catalogo.libros.repository;

import com.catalogo.libros.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    List<Libro> findByTituloContainingIgnoreCase(String titulo);

    List<Libro> findByIdioma(String idioma);

    @Query("SELECT l FROM Libro l WHERE l.numeroDescargas > :minDescargas ORDER BY l.numeroDescargas DESC")
    List<Libro> findLibrosPopulares(@Param("minDescargas") Integer minDescargas);

    @Query(value = "SELECT idioma, COUNT(*) FROM libros GROUP BY idioma", nativeQuery = true)
    List<Object[]> contarLibrosPorIdioma();
}
