package com.alura.literalura.Interfaz;

import com.alura.literalura.models.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.services.ApiConnector;
import com.alura.literalura.services.ConvierteDatos;

import java.util.List;
import java.util.Scanner;

public class Principal {
    private Scanner entrada = new Scanner(System.in);
    private final String URL_BASE = "https://gutendex.com/books/";
    private ConvierteDatos convierteDatos=new ConvierteDatos();

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;
    public Principal() {
    }

    public void mostrarMenu() {
        final String MENU = """
                Elija la opción que dese
                1.Buscar libro por titulo 
                2.Mostrar libros registrados
                3.Mostrar autores registrados
                4.Mostrar autores vivos en cierto año
                5.Mostrar libros por idioma
                0.Salir 
                """;
        int opcion=8;
        while (opcion != 0) {
            try {
                System.out.print(MENU);
                opcion = Integer.parseInt(entrada.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un valor numerico");
                opcion=8;
            }
            switch (opcion) {
                case 1:
                    buscarLibro();
                    break;
                case 2:
                    mostrarLibros();
                    break;
                case 3:
                    mostrarAutores();
                    break;
                case 4:
                    mostrarAutoresPorAno();
                    break;
                case 5:
                    mostrarLibrosIdioma();
                    break;
                case 0:
                    System.out.println("Gracias por usar el sistema");
                    entrada.close();
                    break;
                default:
                    System.out.println("Ingresa una opcion valida");
            }
        }
    }

    public void buscarLibro() {
        String busquedaLibro;
        System.out.println("Ingresa el libro a buscar");
        busquedaLibro = entrada.nextLine().toLowerCase().replace(" ", "%20");
        String json = ApiConnector.obtenerDatos(URL_BASE + "?search=" + busquedaLibro);
        System.out.println(json);
            DatosLibro datosLibro = obtenerDatosLibro(json);
            System.out.println(datosLibro);
            Libro libro = new Libro(datosLibro);
            Autor autor = new Autor(datosLibro.autores().get(0));
            System.out.println("Intentando poner el "+libro);

            libroRepository.save(libro);


    }
    public DatosLibro obtenerDatosLibro(String json) {
        DatosLibro seleccionado;
        if (!json.contains("\"count\":0,\"next\":null,\"previous\":null,\"results\":[]")) {
            var datos = convierteDatos.obtenerDatos(json, Datos.class);
            var libroBuscado = datos.libros();
            if (libroBuscado.isEmpty()) {
                System.out.println("No se encontraron libros.");
                return null;
            } else if (libroBuscado.size() == 1) {
                seleccionado = libroBuscado.get(0);
                System.out.println("Libro encontrado: " + seleccionado.titulo());
                return seleccionado;
            } else {
                System.out.println("Se encontraron varios libros, ingresa el numero de libro que deseas añadir:");
                System.out.println("0. No es ninguno anterior");
                for (int i = 0; i < libroBuscado.size(); i++) {
                    System.out.println((i + 1) + ". " + libroBuscado.get(i).titulo());
                }
                System.out.print("Selecciona un número: ");
                int opcion = entrada.nextInt();
                entrada.nextLine();
                if (opcion >= 1 && opcion <= libroBuscado.size()) {
                    seleccionado = libroBuscado.get(opcion - 1);
                    System.out.println("Elegiste: " + seleccionado.titulo());
                    return seleccionado;
                } else if (opcion == 0) {
                    System.out.println("Intenta buscar el libro de otra forma.");
                    return null;
                } else {
                    System.out.println("Opción inválida.");
                    return null;
                }
            }
        } else {
            System.out.println("No se encontro libro");
            return null;
        }

    }
    private void mostrarLibros() {
        List<Libro> libros = libroRepository.findAll();
        if (!libros.isEmpty()) {
            libros.stream().forEach(l -> {
                System.out.println("""    
                            Titulo: %s
                            Author: %s
                            Lenguaje: %s
                            Descargas: %s
                        """.formatted(l.getTitulo(),
                        l.getTitulo(),
                        l.getLenguajes(),
                        l.getNumeroDeDescargas().toString(),
                        l.getAutor().getNombre()));
            });
        }else {
            System.out.println("Sin registros ");
        }
    }
    private void mostrarAutores() {
        List<Autor> autores= autorRepository.findAll();
        autores.stream().forEach(a -> {
            System.out.println("""
                        Autor: %s
                        Año de nacimiento: %s
                        Año de defuncion: %s
                    """.formatted(a.getNombre(),a.getFechaDeNacimiento(),a.getFechaDeFallecimiento()));
        });
    }

    public void mostrarAutoresPorAno(){
        System.out.println("Ingresa el año a partir del cual buscar:");

        try {
            int anoBusqueda = entrada.nextInt();
            entrada.nextLine();
            List<Autor> authors = autorRepository.autorPorFecha(anoBusqueda);
            authors.forEach( a -> {
                System.out.println("""
                    Nombre: %s
                    Fecha de nacimiento: %s
                    Fecha de defuncion: %s
                    """.formatted(a.getNombre(),a.getFechaDeFallecimiento(),a.getFechaDeNacimiento()));
            });
        }catch(RuntimeException e){
            System.out.println("Ingresa un año valido");
        }
    }

    public void mostrarLibrosIdioma(){
        System.out.println("Ingresa el lenguaje a buscar");
        System.out.println("ESPAÑOL,INGLES,PORTUGES,FRANCES ");

            String opcLen = entrada.nextLine();
            try {
                Lenguajes enumIdoma = Lenguajes.valueOf(opcLen);
                System.out.println(enumIdoma.getCodigo());
                List<Libro> librosLen = libroRepository.findForLanguaje(enumIdoma.getCodigo());
                if(!librosLen.isEmpty()){
                    librosLen.stream().forEach(l -> {
                     System.out.println("""
                        Titulo: %s
                       Author: %s
                        Lenguaje: %s
                        Descargas: %s
                        """.formatted(l.getTitulo(),
                       l.getAutor(),
                        l.getLenguajes(),
                       l.getNumeroDeDescargas().toString()));
                   });
                }
                else{
                    System.out.println("Sin registros");
                }
            }catch (IllegalArgumentException e){
                System.out.println("Ingresa un lenguaje correcto");
            }
//            libros = libroRepository.findForLanguaje("en");
//
//
//            libros.stream().forEach(l -> {
//                System.out.println("""
//                        Titulo: %s
//                        Author: %s
//                        Lenguaje: %s
//                        Descargas: %s
//                    """.formatted(l.getTitulo(),
//                        l.getAutor(),
//                        l.getLenguaje(),
//                        l.getDescargas().toString()));
//            });
//
//        } catch (Exception e){
//            System.out.println("Ingresa un valor valido");
//        }
    }

}
