package uy.com.meimporta.restaurant.tenant.repositories.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChainRepository extends JpaRepository<Chain, Long> {

    /**
     * Obtiene una cadena con todos sus locales en una sola consulta usando JOIN FETCH.
     * Esto evita el problema N+1 y es la forma más eficiente.
     * Usar cuando necesites la cadena Y sus locales al mismo tiempo.
     */
    @Query("SELECT c FROM Chain c LEFT JOIN FETCH c.stores WHERE c.id = :id")
    Optional<Chain> findByIdWithStores(@Param("id") Long id);

    /**
     * Obtiene todas las cadenas con sus locales en una sola consulta.
     * Útil cuando necesitas listar todas las cadenas con sus locales.
     */
    @Query("SELECT DISTINCT c FROM Chain c LEFT JOIN FETCH c.stores")
    List<Chain> findAllWithStores();
}