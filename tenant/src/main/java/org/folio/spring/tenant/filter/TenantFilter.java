package org.folio.spring.tenant.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Iterator;
import org.folio.spring.tenant.config.JpaPropertiesHibernateConfig;
import org.folio.spring.tenant.config.TenantConfig;
import org.folio.spring.tenant.enums.SchemaState;
import org.folio.spring.tenant.service.SchemaService;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.folio.spring.tenant.utility.SchemaUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Extract Tenant ID from incoming requests.
 *
 * This sets the tenant on the thread local storage.
 */
@Component
@Order(1)
public class TenantFilter extends OncePerRequestFilter {

  private static final Logger LOG = LoggerFactory.getLogger(TenantFilter.class);

  private final JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig;

  private final SchemaService schemaService;

  private final TenantConfig tenantConfig;

  /**
   * Initializer.
   *
   * @param jpaPropertiesHibernateConfig The JPA hibernate config.
   * @param schemaService                The schema service.
   * @param tenantConfig                 The tenant configuration.
   */
  public TenantFilter(JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig, SchemaService schemaService, TenantConfig tenantConfig) {

    this.jpaPropertiesHibernateConfig = jpaPropertiesHibernateConfig;
    this.schemaService = schemaService;
    this.tenantConfig = tenantConfig;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
    throws ServletException, IOException
  {

    String tenant = request.getHeader(tenantConfig.getHeaderName());

    if (tenant == null) {
      final Iterator<String> iter = tenantConfig.getTenantlessPaths().iterator();
      final String uri = request.getRequestURI();
      boolean requireTenant = true;

      if (uri == null) {
        LOG.warn("Skipping filtering with NULL URI, tenant is NULL for thread '{}'.", Thread.currentThread().threadId());

        filterChain.doFilter(request, response);
        return;
      }

      while (iter.hasNext()) {
        final String path = iter.next();

        if (uri.startsWith(path)) {
          requireTenant = false;
          break;
        }
      }

      if (requireTenant) {
        throw new IllegalArgumentException(String.format("Tenant is missing for path '%s'.", request.getRequestURI()));
      } else {
        LOG.debug("Filtering with tenantless URL '{}', skipping tenant logic for thread '{}'.", request.getRequestURI(), Thread.currentThread().threadId());

        filterChain.doFilter(request, response);
        return;
      }
    }

    if (tenant.isBlank()) {
      throw new IllegalArgumentException("Tenant is invalid, must contain more than just white space.");
    }

    if (SchemaState.NONE.equals(schemaService.getTenentSchemaState(tenant))) {
      final Iterator<String> iter = tenantConfig.getTenantlessPaths().iterator();
      final String uri = request.getRequestURI();
      boolean requireTenant = true;

      while (iter.hasNext()) {
        final String path = iter.next();

        if (uri.startsWith(path)) {
          requireTenant = false;
          break;
        }
      }

      if (requireTenant) {
        throw new IllegalArgumentException(String.format("No tenant by the name of '%s' exists.", tenant));
      } else {
        LOG.debug("Filtering with tenantless URL '{}', tenant is provided, but schema for tenant does not currently exist '{}'.", request.getRequestURI(), Thread.currentThread().threadId());
      }
    }

    final String baseSchema = jpaPropertiesHibernateConfig.getDefaultSchema();

    if (baseSchema == null || baseSchema.trim().isEmpty()) {
      throw new IllegalArgumentException("The base schema is not and must be defined, such as via DB_SCHEMA.");
    }

    final String schema = SchemaUtility.buildSchema(tenant, baseSchema);

    LOG.debug("Filtering tenant '{}' and schema '{}' from request into TLS for thread '{}'.", tenant, schema, Thread.currentThread().threadId());

    ThreadLocalStorage.setSchema(schema);
    ThreadLocalStorage.setTenant(tenant);

    try {
      filterChain.doFilter(request, response);
    } finally {
      ThreadLocalStorage.removeSchema();
      ThreadLocalStorage.removeTenant();
    }
  }

}
