package com.alura.literalura.models;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String lenguajes;
    private Double numeroDeDescargas;

    @OneToOne(mappedBy = "libros", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Autor autor;


    public Libro() {}

    public Libro(DatosLibro datosLibro) {
        if(datosLibro.titulo().length()>255){
            this.titulo = datosLibro.titulo().substring(0,250);
        }else{
            this.titulo = datosLibro.titulo();
        }
        this.numeroDeDescargas = datosLibro.numeroDeDescargas();
        if (!datosLibro.lenguajes().isEmpty())
            this.lenguajes = datosLibro.lenguajes().get(0);
        if (!datosLibro.autores().isEmpty()) {
            for (DatosAutor autor : datosLibro.autores()) {
                this.autor = new Autor(autor);
                break;
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }


    public String getLenguajes() {
        return lenguajes;
    }

    public void setLenguajes(String lenguajes) {
        this.lenguajes = lenguajes;
    }

    public Double getNumeroDeDescargas() {
        return numeroDeDescargas;
    }

    public void setNumeroDeDescargas(Double numeroDeDescargas) {
        this.numeroDeDescargas = numeroDeDescargas;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }


    @Override
    public String toString() {
        return "Libro{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", lenguajes=" + lenguajes +
                ", numeroDeDescargas=" + numeroDeDescargas +
                ", autor=" + autor +
                '}';
    }
}