package uy.com.meimporta.restaurant.common.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import uy.com.meimporta.restaurant.common.entities.BaseEntity;
import uy.com.meimporta.restaurant.common.dto.BaseDTO;
import uy.com.meimporta.restaurant.common.services.BaseAuditableCRUDService;

import java.util.List;

@RequiredArgsConstructor
public abstract class BaseRestCRUDController
        <T extends BaseEntity,
                D extends BaseDTO,
                S extends BaseAuditableCRUDService<T, D>> {

  protected final S service;

  @GetMapping("")
  public List<D> getAll() {
    return service.getAll();
  }

  @GetMapping("/{id}")
  public D getOne(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public D create(@RequestBody D dto) throws Exception {
    return service.create(dto);
  }

  @PutMapping("/{id}")
  public D update(@PathVariable Long id, @RequestBody D dto) throws Exception {
    return service.update(id, dto);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) throws Exception {
    service.delete(id);
  }
}
