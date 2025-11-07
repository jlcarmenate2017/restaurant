package uy.com.meimporta.restaurant.tenant.repositories.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;

import java.util.List;
import java.util.Optional;

@Repository
public interface TerminalRepository extends JpaRepository<Terminal, Long> {

    @Query("SELECT t FROM Terminal t " +
            "LEFT JOIN FETCH t.store s " +
            "LEFT JOIN FETCH s.chain " +
            "WHERE t.id = :id")
    Optional<Terminal> findByIdWithStoreAndChain(@Param("id") Long id);

    /**
     * Busca todos los terminales de un local por el ID del local.
     * Método derivado de Spring Data JPA (no requiere @Query).
     */
    List<Terminal> findByStoreId(Long storeId);

    /**
     * Busca todos los terminales de un local por la entidad Store.
     * Método derivado de Spring Data JPA.
     */
    List<Terminal> findByStore(Store store);

    /**
     * Busca todos los terminales de un local con la información del local precargada.
     * Evita lazy loading adicional si necesitas acceder a datos del local.
     */
    @Query("SELECT t FROM Terminal t JOIN FETCH t.store WHERE t.store.id = :storeId")
    List<Terminal> findByStoreIdWithStoreData(@Param("storeId") Long storeId);

    /**
     * Busca un terminal por su código.
     * Método derivado de Spring Data JPA.
     */
    Optional<Terminal> findByTerminalCode(String terminalCode);

    /**
     * Busca un terminal por código con datos del local precargados.
     */
    @Query("SELECT t FROM Terminal t JOIN FETCH t.store WHERE t.terminalCode = :terminalCode")
    Optional<Terminal> findByTerminalCodeWithStoreData(@Param("terminalCode") String terminalCode);

    /**
     * Obtiene un local con terminales, mesas y datos de la cadena.
     * Usa múltiples JOIN FETCH en una sola query.
     */
    @Query("SELECT DISTINCT t FROM Terminal t " +
            "LEFT JOIN FETCH t.store " +
            "WHERE t.id = :id")
    @Override
    Optional<Terminal> findById(@Param("id") Long id);

    @Query("SELECT DISTINCT t FROM Terminal t " +
            "LEFT JOIN FETCH t.store ")
    @Override
    List<Terminal> findAll();
}