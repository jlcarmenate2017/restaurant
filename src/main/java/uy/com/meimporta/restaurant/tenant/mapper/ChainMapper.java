package uy.com.meimporta.restaurant.tenant.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import uy.com.meimporta.restaurant.common.mapper.BaseMapper;
import uy.com.meimporta.restaurant.tenant.dto.admin.ChainDTO;
import uy.com.meimporta.restaurant.tenant.entities.admin.Chain;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ChainMapper extends BaseMapper<Chain, ChainDTO> {
}