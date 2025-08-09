package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.models.Autor;
import com.aluracursos.literalura.models.DatosLibro;
import com.aluracursos.literalura.models.Libro;
import com.aluracursos.literalura.services.AutorRepository;
import com.aluracursos.literalura.repository.LibroRepository;
import com.aluracursos.literalura.services.ConvierteDatos;
import com.aluracursos.literalura.services.RequestAPI;

import java.util.List;
import java.util.Scanner;

public class Principal {
    private RequestAPI requestAPI = new RequestAPI();
    private Scanner scanner = new Scanner(System.in);
    private String urlBase ="https://gutendex.com/books/";
    private ConvierteDatos convierteDatos = new ConvierteDatos();
    private LibroRepository libroRepository;
    private AutorRepository autorRepository;
    private List<Libro> libros;
    private List<Autor> autores;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    // Mostrar el menu en consola
    public void showMenu()
    {
        var opcion = -1;
        while (opcion != 0){
            var menu ="""
                    -------------------------------------------------
                        LiterAlura - Búsqueda de Libros y Autores
                    -------------------------------------------------
                    
                    Selecciona una opción a continuación: 
                    
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                     
                    0 - Salir               
                    """;

            try {
                System.out.println(menu);
                opcion = scanner.nextInt();
                scanner.nextLine();
            }catch (Exception e){

                System.out.println("Ingresa una opción valida");
            }

            switch (opcion){
                case 1:
                    buscarLibro();
                    break;
                case 2:
                    consultarLibros();
                    break;
                case 3:
                    consultarAutores();
                    break;
                case 4:
                    consultarAutoresPorAnio();
                    break;
                case 5:
                    consultarLibrosIdioma();
                    break;
                case 0:
                    System.out.println("Hasta luego");
                    break;
                default:
                    System.out.println("Ingresa una opcion valida");
            }
        }
    }

    // Extrae los datos de un libro
    private DatosLibro getDatosLibro() {
        System.out.println("Ingrese el nombre del libro");
        var busqueda = scanner.nextLine().toLowerCase().replace(" ","%20");
        var json = requestAPI.getData(urlBase + "?search=" + busqueda);

        DatosLibro datosLibro = convierteDatos.obtenerDatos(json, DatosLibro.class);
        return datosLibro;
    }

    // Busca un libro y guarda infromacion en la BD en sus tablas correspondientes
    private void buscarLibro()
    {
        DatosLibro datosLibro = getDatosLibro();

        try {
            Libro libro = new Libro(datosLibro.resultados().get(0));
            Autor autor = new Autor(datosLibro.resultados().get(0).autorList().get(0));

            System.out.println("""
                    ----------- LIBRO ------------------------
                        Título: %s
                        Autor: %s
                        Idioma: %s
                        N° de descargas: %s
                    -------------------------------------------
                    """.formatted(  libro.getTitulo(),
                                    libro.getAutor(),
                                    libro.getLenguaje(),
                                    libro.getDescargas().toString()));

            libroRepository.save(libro);
            autorRepository.save(autor);

        }catch (Exception e){
            System.out.println("No se encuentra el libro solicitado");
        }

    }

    // Trae los libros guardados en la BD
    private void consultarLibros() {
        libros = libroRepository.findAll();
        libros.stream().forEach(l -> {
            System.out.println("""    
                    ----------- LIBRO------------------------
                        Título: %s
                        Autor: %s
                        Idioma: %s
                        N° de descargas: %s
                    -------------------------------------------
                    """.formatted(l.getTitulo(),
                    l.getAutor(),
                    l.getLenguaje(),
                    l.getDescargas().toString()));
        });
    }

    // Trae todos los autores de los libros consultados en la BD
    private void consultarAutores() {
        autores = autorRepository.findAll();
        autores.stream().forEach(a -> {
            System.out.println("""
                      -----------------------------  
                        AUTOR: %s
                        Año de nacimiento: %s
                        Año de defunción: %s
                      ------------------------------  
                    """.formatted(a.getAutor(),
                    a.getNacimiento().toString(),
                    a.getDefuncion().toString()));
        });
    }

    // Trae a los autores apartir de cierto año
    public void consultarAutoresPorAnio()
    {
        System.out.println("Ingrese el año a consultar:");
        var anioBusqueda = scanner.nextInt();
        scanner.nextLine();

        List<Autor> autores = autorRepository.autorPorFecha(anioBusqueda);
        autores.forEach(a -> {
            System.out.println("""
                    ------------------------------
                    Nombre: %s
                    Fecha de nacimiento: %s
                    Fecha de defunción: %s
                    ------------------------------
                    """.formatted(a.getAutor(),a.getNacimiento().toString(),a.getDefuncion().toString()));
        });
    }


    private void consultarLibrosIdioma()
    {
        System.out.println("""
                ----------------------------------------
                    Seleccione el lenguaje a consultar
                ----------------------------------------
                1 - En (Inglés)
                2 - Es (Español)
                """);

        try {

            var opcion2 = scanner.nextInt();
            scanner.nextLine();

            switch (opcion2) {
                case 1:
                    libros = libroRepository.findByLenguaje("en");
                    break;
                case 2:
                    libros = libroRepository.findByLenguaje("es");
                    break;

                default:
                    System.out.println("Ingrese una opción válida");
            }

            libros.stream()
                    .forEach(l -> {
                System.out.println("""    
                    ----------- LIBRO-------------------------
                        Título: %s
                        Autor: %s
                        Idioma: %s
                        N° de descargas: %s
                    -------------------------------------------
                    """.formatted(l.getTitulo(),
                        l.getAutor(),
                        l.getLenguaje(),
                        l.getDescargas().toString()));
            });

        } catch (Exception e){
            System.out.println("Ingrese una opción válida");
        }
    }
}
