package uy.com.meimporta.restaurant.common.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import uy.com.meimporta.restaurant.common.entities.BaseEntity;
import uy.com.meimporta.restaurant.common.dto.BaseDTO;
import uy.com.meimporta.restaurant.common.mapper.BaseMapper;
import uy.com.meimporta.restaurant.common.validators.ServiceValidator;
import uy.com.meimporta.restaurant.exception.MissingResourceException;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public abstract class BaseAuditableCRUDService<T extends BaseEntity, D extends BaseDTO> {

  protected final JpaRepository<T, Long> repository;
  protected final BaseMapper<T, D> mapper;
  protected final List<ServiceValidator<T>> validators = new ArrayList<>();

  public BaseAuditableCRUDService(JpaRepository<T, Long> repository, BaseMapper<T, D> mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Transactional(readOnly = true)
  public D get(Long id) {
    T entity = repository.findById(id).orElseThrow(MissingResourceException::new);
    return mapper.toDto(entity);
  }

  @Transactional(readOnly = true)
  public List<D> getAll() {
    List<T> entities = repository.findAll();
    return mapper.toDtoList(entities);
  }

  @Transactional
  public D create(D dto) throws Exception {
    T entity = mapper.toEntity(dto);

    for (ServiceValidator<T> validator : validators) {
      validator.beforeSave(entity);
    }

    T savedEntity = repository.save(entity);
    return mapper.toDto(savedEntity);
  }

  @Transactional
  public D update(Long id, D dto) throws Exception {
    if (!repository.existsById(id)) {
      throw new MissingResourceException();
    }

    T entity = mapper.toEntity(dto);
    entity.setId(id);
    for (ServiceValidator<T> validator : validators) {
      validator.beforeUpdate(entity, id);
    }

    T updatedEntity = repository.save(entity);
    return mapper.toDto(updatedEntity);
  }

  @Transactional
  public void delete(Long id) throws Exception {
    T entity = repository.findById(id).orElseThrow(MissingResourceException::new);

    for (ServiceValidator<T> validator : validators) {
      validator.beforeRemove(id, entity);
    }

    repository.deleteById(id);
  }
}
