package uy.com.meimporta.restaurant.common.validators;

public interface ServiceValidator<T> {
  void beforeSave(T object) throws Exception;

  void beforeUpdate(T object, Long id) throws Exception;

  void beforeRemove(Long id, T object) throws Exception;
}
