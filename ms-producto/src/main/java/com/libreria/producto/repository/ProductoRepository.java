package com.libreria.producto.repository;

import com.libreria.producto.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigo(String codigo);
    List<Producto> findByActivoTrue();
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByPrecioBetween(BigDecimal min, BigDecimal max);
    
    @Query("SELECT p FROM Producto p WHERE p.stock < :threshold")
    List<Producto> findLowStockProducts(@Param("threshold") Integer threshold);
    
    boolean existsByCodigo(String codigo);
}