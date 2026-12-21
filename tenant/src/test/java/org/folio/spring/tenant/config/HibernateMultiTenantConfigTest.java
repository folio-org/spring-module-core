package org.folio.spring.tenant.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.sql.DataSource;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

@ExtendWith(MockitoExtension.class)
public class HibernateMultiTenantConfigTest {

  @Mock
  private DataSource dataSource;

  private HibernateMultiTenantConfig hibernateMultiTenantConfig;

  @Mock
  private JpaProperties jpaProperties;

  @Mock
  private MultiTenantConnectionProvider<?> multiTenantConnectionProvider;

  @Mock
  private CurrentTenantIdentifierResolver<?> currentTenantIdentifierResolver;

  @BeforeEach
  void beforeEach() {

    hibernateMultiTenantConfig = new HibernateMultiTenantConfig();
  }

  @Test
  void jpaVendorAdapterWorksTest() {

    final Object bean = hibernateMultiTenantConfig.jpaVendorAdapter();

    assertNotNull(bean);
    assertEquals(HibernateJpaVendorAdapter.class.getSimpleName(), bean.getClass().getSimpleName());
  }

  @Test
  void entityManagerFactoryWorksTest() {

    final Object bean = hibernateMultiTenantConfig.entityManagerFactory(currentTenantIdentifierResolver, dataSource, jpaProperties, multiTenantConnectionProvider);

    assertNotNull(bean);
    assertEquals(LocalContainerEntityManagerFactoryBean.class.getSimpleName(), bean.getClass().getSimpleName());
  }

  @Test
  void multiTenantCustomizerWorksTest() {

    final Object bean = hibernateMultiTenantConfig.multiTenantCustomizer(currentTenantIdentifierResolver, multiTenantConnectionProvider);

    assertNotNull(bean);
    // This returns a lambda class, so the getSimpleName() comparison cannot be performed.
  }

}
