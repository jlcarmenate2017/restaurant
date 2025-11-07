package uy.com.meimporta.restaurant.tenant.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import uy.com.meimporta.restaurant.common.mapper.BaseMapper;
import uy.com.meimporta.restaurant.tenant.dto.admin.StoreDTO;
import uy.com.meimporta.restaurant.tenant.dto.admin.TerminalDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;


@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface TerminalMapper extends BaseMapper<Terminal, TerminalDTO> {
  @Mapping(source = "store.id", target = "storeId")
  @Mapping(source = "store.name", target = "storeName")
  @Override
  TerminalDTO toDto(Terminal entity);

  @Mapping(source = "storeId", target = "store", qualifiedByName = "mapStoreFromId")
  @Override
  Terminal toEntity(TerminalDTO dto);

  @Named("mapStoreFromId")
  default Store mapStoreFromId(Long storeId) {
    if (storeId == null) {
      return null;
    }
    Store store = new Store();
    store.setId(storeId);
    return store;
  }
}