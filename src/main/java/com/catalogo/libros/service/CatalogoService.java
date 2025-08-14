package com.catalogo.libros.service;

import com.catalogo.libros.client.ClienteGutendex;
import com.catalogo.libros.model.Autor;
import com.catalogo.libros.model.Libro;
import com.catalogo.libros.repository.AutorRepository;
import com.catalogo.libros.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CatalogoService {

    @Autowired
    private ClienteGutendex clienteGutendex;

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private static AutorRepository autorRepository;

    @Transactional
    public Libro buscarYGuardarLibro(String titulo) {
        try {
            Libro libro = clienteGutendex.buscarLibroPorTitulo(titulo);
            if (libro != null && libro.getAutor() != null) {
                Autor autorExistente = autorRepository.findByNombre(libro.getAutor().getNombre());
                libro.setAutor(autorExistente != null ? autorExistente : autorRepository.save(libro.getAutor()));
                return libroRepository.save(libro);
            }
        } catch(Exception e) {
            System.err.println("Error al buscar libro: " + e.getMessage());
        }
        return null;
    }

    public List<Libro> listarTodosLosLibros() {
        return libroRepository.findAll();
    }

    public List<Autor> listarAutoresVivosEnAnio(int anio) {
        return autorRepository.findByAnioNacimientoLessThanEqualAndAnioFallecimientoGreaterThanEqual(anio, anio);
    }

    public Map<String, Long> contarLibrosPorIdioma() {
        return libroRepository.findAll().stream()
                .collect(Collectors.groupingBy(Libro::getIdioma, Collectors.counting()));
    }
}