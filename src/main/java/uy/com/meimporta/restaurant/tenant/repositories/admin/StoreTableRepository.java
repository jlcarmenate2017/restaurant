package uy.com.meimporta.restaurant.tenant.repositories.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;
import uy.com.meimporta.restaurant.tenant.entities.admin.StoreTable;

import java.util.List;

@Repository
public interface StoreTableRepository extends JpaRepository<StoreTable, Long> {

    /**
     * Busca todas las mesas de un local por el ID del local.
     * Método derivado de Spring Data JPA (no requiere @Query).
     */
    List<StoreTable> findByStoreId(Long storeId);

    /**
     * Busca todas las mesas de un local por la entidad Store.
     * Método derivado de Spring Data JPA.
     */
    List<StoreTable> findByStore(Store store);

    /**
     * Busca todas las mesas de un local con la información del local precargada.
     * Evita lazy loading adicional si necesitas acceder a datos del local.
     */
    @Query("SELECT t FROM StoreTable t JOIN FETCH t.store WHERE t.store.id = :storeId")
    List<StoreTable> findByStoreIdWithStoreData(@Param("storeId") Long storeId);

    /**
     * Busca mesas de un local por nombre.
     * Útil para buscar mesas específicas como "Mesa 1", "Mesa VIP", etc.
     */
    List<StoreTable> findByStoreIdAndName(Long storeId, String name);

    /**
     * Busca mesas por nombre con datos del local precargados.
     */
    @Query("SELECT t FROM StoreTable t JOIN FETCH t.store WHERE t.store.id = :storeId AND t.name = :name")
    List<StoreTable> findByStoreIdAndNameWithStoreData(@Param("storeId") Long storeId, @Param("name") String name);
}