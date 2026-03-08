package com.alura.literalura.repository;
import com.alura.literalura.models.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface LibroRepository extends JpaRepository<Libro,Long> {
  @Query("SELECT l FROM Libro l WHERE l.lenguajes LIKE :idioma")
    List<Libro> findForLanguaje(String idioma);
}