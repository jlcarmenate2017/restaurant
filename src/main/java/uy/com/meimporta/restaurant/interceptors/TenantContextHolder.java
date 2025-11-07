package uy.com.meimporta.restaurant.interceptors;


import uy.com.meimporta.restaurant.config.TenantContext;

public class TenantContextHolder {
  private static final ThreadLocal<TenantContext> context = ThreadLocal.withInitial(TenantContext::new);
  public static TenantContext getContext() {
    return context.get();
  }
  public static void setContext(TenantContext expressContext) {
    context.set(expressContext);
  }

  public static void setTenantId(String tenantId) {
    context.get().setTenantId(tenantId);
  }

  public static void clear() {
    context.remove();
  }
}
