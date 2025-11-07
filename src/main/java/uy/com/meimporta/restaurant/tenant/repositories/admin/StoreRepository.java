package uy.com.meimporta.restaurant.tenant.repositories.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    /**
     * Busca todos los locales de una cadena por el ID de la cadena.
     * Método derivado de Spring Data JPA (no requiere @Query).
     */
    List<Store> findByChainId(Long chainId);

    /**
     * Busca todos los locales de una cadena por la entidad Chain.
     * Método derivado de Spring Data JPA.
     */
    List<Store> findByChain(Chain chain);

    /**
     * Busca todos los locales de una cadena con la información de la cadena precargada.
     * Evita lazy loading adicional si necesitas acceder a datos de la cadena.
     */
    @Query("SELECT s FROM Store s JOIN FETCH s.chain WHERE s.chain.id = :chainId")
    List<Store> findByChainIdWithChainData(@Param("chainId") Long chainId);

    /**
     * Obtiene un local con todos sus terminales en una sola consulta.
     * Evita el problema N+1 al usar JOIN FETCH.
     */
    @Query("SELECT s FROM Store s LEFT JOIN FETCH s.terminals WHERE s.id = :id")
    Optional<Store> findByIdWithTerminals(@Param("id") Long id);

    /**
     * Obtiene un local con todas sus mesas en una sola consulta.
     * Evita el problema N+1 al usar JOIN FETCH.
     */
    @Query("SELECT s FROM Store s LEFT JOIN FETCH s.tables WHERE s.id = :id")
    Optional<Store> findByIdWithTables(@Param("id") Long id);

    /**
     * Obtiene un local con terminales, mesas y datos de la cadena.
     * Usa múltiples JOIN FETCH en una sola query.
     */
    @Query("SELECT DISTINCT s FROM Store s " +
           "LEFT JOIN FETCH s.terminals " +
           "LEFT JOIN FETCH s.tables " +
           "LEFT JOIN FETCH s.chain " +
           "WHERE s.id = :id")
    @Override
    Optional<Store> findById(@Param("id") Long id);

    @Query("SELECT DISTINCT s FROM Store s " +
            "LEFT JOIN FETCH s.terminals " +
            "LEFT JOIN FETCH s.tables " +
            "LEFT JOIN FETCH s.chain ")
    @Override
    List<Store> findAll();
}