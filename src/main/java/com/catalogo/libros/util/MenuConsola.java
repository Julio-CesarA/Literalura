package com.catalogo.libros.util;

import com.catalogo.libros.model.Autor;
import com.catalogo.libros.model.Libro;
import com.catalogo.libros.service.CatalogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class MenuConsola implements CommandLineRunner {

    @Autowired
    private CatalogoService catalogoService;

    private final Scanner lector = new Scanner(System.in);

    @Override
    public void run(String... args) throws Exception {
        mostarMenuPrincipal();
    }

    private void mostarMenuPrincipal(){
        while (true){
            System.out.println("\n--- CATÁLOGO DE LIBROS ---");
            System.out.println("1. Buscar libro por título");
            System.out.println("2. Listar todos los libros");
            System.out.println("3. Listar autores registrados");
            System.out.println("4. Listar autores vivos en un año");
            System.out.println("5. Listar libros por idioma");
            System.out.println("6. Mostrar estadísticas por idioma");
            System.out.println("7. Salir");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero(lector);

            switch (opcion){
                case 1 -> buscarLibro();
                case 2 -> listarLibro();
                case 3 -> listarAutores();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> mostrarEstadisticasIdiomas();
                case 7 -> {
                    System.out.println("!Hasta Pronto!");
                    System.exit(0);
                }
                default -> System.out.println("Opcion no valida");
            }
        }
    }

    public void buscarLibro(){
        System.out.println("Ingrese el titulo a buscar: ");
        String titulo = lector.nextLine();
        Libro libro = catalogoService.buscarYGuardarLibro(titulo);
        System.out.println(libro != null ?
                "Libro encontrado: " + libro.getTitulo() :
                "No se encontro el libro");
    }

    private void listarLibro(){
        System.out.println("\n--- LIBROS RESGISTRADOS ---");
        List<Libro> libros = catalogoService.listarTodosLosLibros();

        if (libros.isEmpty()){
            System.out.println("No hay libros registrados aun");
            return;
        }
        libros.forEach(libro ->{
                System.out.println("\nTitulo: " + libro.getTitulo());
                System.out.println("Idioma: " + libro.getIdioma());
                System.out.println("Descragas: " + libro.getNumeroDescargas());
                System.out.println("Autor: " + (libro.getAutor() != null ?
                        libro.getAutor().getNombre() : "Desconocido"));
        });
        System.out.println("\nTotal de libros: " + libros.size());
    }

    private void listarAutores(){
        System.out.println("\n--- AUTORES REGISTRADOS ---");
        List<Autor> autores = catalogoService.listarTodosLosLibros().stream()
                .map(Libro::getAutor)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (autores.isEmpty()){
            System.out.println("No hay autores registrados aun");
            return;
        }
        autores.forEach(autor -> {
            System.out.println("\nNombre: " + autor.getNombre());
            System.out.println("Año Nacimiento: " + autor.getAnioNacimiento());
            System.out.println("Año Fallecimiento: " +
                    (autor.getAnioFallecimiento() != null ? autor.getAnioFallecimiento() : "N/A"));
        });
    }

    public void listarAutoresVivos(){
        System.out.println("Ingrese el año historico a consultar");
        int anio = leerEntero(lector);

        List<Autor> autores = catalogoService.listarAutoresVivosEnAnio(anio);

        if (autores.isEmpty()){
            System.out.println("No se encontraron autores vivos en el año " + anio);
            return;
        }

        System.out.println("\nAutores vivos en " + anio + ":");
        autores.forEach(autor -> {
            String periodoVida = autor.getAnioNacimiento() + " - " +
            (autor.getAnioFallecimiento() != null ? autor.getAnioFallecimiento() : "Presente");
            System.out.println("- " + autor.getNombre() + " (" + periodoVida + ")");
        });
    }

    private void listarLibrosPorIdioma(){
        System.out.println("\nIngrese el idioma a filtar (ej: es, en, fr)");
        String idioma = lector.nextLine().trim().toLowerCase();

        List<Libro> libros = catalogoService.listarTodosLosLibros().stream()
                .filter(l -> l.getIdioma().equalsIgnoreCase(idioma))
                .collect(Collectors.toList());

        if (libros.isEmpty()){
            System.out.println("No hay libros en el idioma ' " + idioma + "'");
            return;
        }
        System.out.println("\nLibros en " + idioma.toUpperCase() + ":");
        libros.forEach(libro -> System.out.println("- " + libro.getTitulo()));
        System.out.println("Total: " + libros.size() + " libros");
    }

    private void mostrarEstadisticasIdiomas(){
        System.out.println("\n--- ESTADÍSTICAS POR IDIOMA ---");
        Map<String, Long> estadisticas = catalogoService.contarLibrosPorIdioma();

        if (estadisticas.isEmpty()) {
            System.out.println("No hay datos estadísticos disponibles");
            return;
        }

        estadisticas.forEach((idioma, cantidad) ->
                System.out.println(idioma.toUpperCase() + ": " + cantidad + " libros"));

        estadisticas.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(entry ->
                        System.out.println("\nIdioma predominante: " +
                        entry.getKey().toUpperCase() + " (" + entry.getValue() +
                        " libros)"));
    }

    private int leerEntero(Scanner sc) {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida. Ingrese un número: ");
            }
        }
    }
}
