package uy.com.meimporta.restaurant.tenant.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import uy.com.meimporta.restaurant.common.mapper.BaseMapper;
import uy.com.meimporta.restaurant.tenant.dto.admin.StoreDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;
import uy.com.meimporta.restaurant.tenant.entities.admin.Store;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StoreMapper extends BaseMapper<Store, StoreDTO> {

  @Mapping(source = "chain.id", target = "chainId")
  @Mapping(source = "chain.fantasyName", target = "fantasyName")
  @Override
  StoreDTO toDto(Store entity);

  @Mapping(source = "chainId", target = "chain", qualifiedByName = "mapChainFromId")
  @Mapping(target = "terminals", ignore = true)
  @Mapping(target = "tables", ignore = true)
  @Override
  Store toEntity(StoreDTO dto);

  // DTO -> Entity existente (para UPDATE)
  @Mapping(source = "chainId", target = "chain", qualifiedByName = "mapChainFromId")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "terminals", ignore = true)
  @Mapping(target = "tables", ignore = true)
  @Override
  void updateEntityFromDto(StoreDTO dto, @MappingTarget Store entity);

  @Named("mapChainFromId")
  default Chain mapChainFromId(Long chainId) {
    if (chainId == null) {
      return null;
    }
    Chain chain = new Chain();
    chain.setId(chainId);
    return chain;
  }
}