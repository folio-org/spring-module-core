package org.folio.spring.tenant.service;

import jakarta.persistence.Entity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.folio.spring.tenant.config.JpaPropertiesHibernateConfig;
import org.folio.spring.tenant.config.TenantConfig;
import org.folio.spring.tenant.exception.TenantAlreadyExistsException;
import org.folio.spring.tenant.exception.TenantDoesNotExistsException;
import org.folio.spring.tenant.hibernate.HibernateTenantInit;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.folio.spring.tenant.utility.SchemaUtility;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.spi.MetadataImplementor;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.hibernate.autoconfigure.HibernateProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Service;

@Service("hibernateSchemaService")
public class SchemaService implements InitializingBean {

  /**
   * The packages to scan string for the entity manager.
   */
  public static final String PACKAGES_TO_SCAN = "org.folio.rest";

  private static final Logger LOG = LoggerFactory.getLogger(SchemaService.class);

  private static final String CONNECTION_DRIVER_CLASS = "connection.driver_class";
  private static final String DIALECT = "dialect";
  private static final String DATABASE_PLATFORM = "database-platform";
  private static final String HIBERNATE_DEFAULT_SCHEMA = "hibernate.default_schema";
  private static final String HIBERNATE_DDLAUTO = "hibernate.ddl-auto";
  private static final String HIBERNATE_CONNECTION_URL = "hibernate.connection.url";
  private static final String HIBERNATE_CONNECTION_DRIVER_CLASS = "hibernate.connection.driver_class";
  private static final String HIBERNATE_CONNECTION_USERNAME = "hibernate.connection.username";
  private static final String HIBERNATE_CONNECTION_PASSWORD = "hibernate.connection.password";
  private static final String HIBERNATE_HBM2DDL_AUTO = "hibernate.hbm2ddl.auto";
  private static final String HIBERNATE_JDBC_LOB_NON_CONTEXTUAL_CREATION = "hibernate.jdbc.lob.non_contextual_creation";
  private static final String HIBERNATE_OPENINVIEW = "hibernate.open-in-view";
  private static final String HIBERNATE_SHOWSQL = "hibernate.show-sql";

  private static final String QUERY_SELECT_EXISTS_SCHEMA = "SELECT EXISTS(SELECT 1 FROM information_schema.schemata WHERE schema_name = ?)";

  private final DataSourceProperties dataSourceProperties;

  private final List<String> domainPackages;

  private final HibernateProperties hibernateProperties;

  private final List<HibernateTenantInit> hibernateTenantInitializations;

  private final JpaProperties jpaProperties;

  private final JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig;

  private final DataSource provisioningDataSource;

  private final ResourceLoader resourceLoader;

  private final SqlTemplateService sqlTemplateService;

  private final TenantConfig tenantProperties;

  /**
   * Initializer.
   *
   * @param dataSourceProperties           The data source properties.
   * @param hibernateProperties            The hibernate properties.
   * @param hibernateTenantInitializations The hibernate tenant initializations.
   * @param jpaProperties                  The JPA properties.
   * @param jpaPropertiesHibernateConfig   The JPA properties hibernate config.
   * @param provisioningDataSource         The provisioning data source.
   * @param resourceLoader                 The resource loader.
   * @param sqlTemplateService             The SQL template service.
   * @param tenantProperties               The tenant properties.
   */
  public SchemaService(
    DataSourceProperties dataSourceProperties, HibernateProperties hibernateProperties,
    List<HibernateTenantInit> hibernateTenantInitializations, JpaProperties jpaProperties,
    JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig, ResourceLoader resourceLoader,
    DataSource provisioningDataSource, SqlTemplateService sqlTemplateService, TenantConfig tenantProperties
  ) {

    this.dataSourceProperties = dataSourceProperties;
    this.hibernateProperties = hibernateProperties;
    this.hibernateTenantInitializations = hibernateTenantInitializations;
    this.jpaProperties = jpaProperties;
    this.jpaPropertiesHibernateConfig = jpaPropertiesHibernateConfig;
    this.provisioningDataSource = provisioningDataSource;
    this.resourceLoader = resourceLoader;
    this.sqlTemplateService = sqlTemplateService;
    this.tenantProperties = tenantProperties;

    this.domainPackages = new ArrayList<String>();
  }

  @Override
  public void afterPropertiesSet() throws Exception {

    domainPackages.add("org.folio.rest.model");
    for (String additionalDomainPackage : tenantProperties.getDomainPackages()) {
      domainPackages.add(additionalDomainPackage);
    }

    if (tenantProperties.isInitializeDefaultTenant()) {
      final String tenant = tenantProperties.getDefaultTenant();

      if (tenant == null) {
        throw new IllegalArgumentException("Default tenant is missing.");
      }

      if (tenant.isBlank()) {
        throw new IllegalArgumentException("Default tenant is invalid, must contain more than just white space.");
      }

      final String baseSchema = jpaPropertiesHibernateConfig.getDefaultSchema();

      if (baseSchema == null || baseSchema.trim().isEmpty()) {
        throw new IllegalArgumentException("The base schema is not and must be defined, such as via DB_SCHEMA.");
      }

      final String schema = SchemaUtility.buildSchema(tenant, baseSchema);

      LOG.debug("Initializing default tenant '{}' and schema '{}' from request into thread local storage for thread '{}'.", tenant, schema, Thread.currentThread().threadId());

      final Map<String, String> settings = getSettings();

      try (final Connection connection = getConnection(settings)) {

        ThreadLocalStorage.setSchema(schema);
        ThreadLocalStorage.setTenant(tenant);

        if (tenantProperties.isRecreateDefaultTenant()) {
          if (schemaExists(connection, settings)) {
            dropSchema(connection, schema);
          }

          initializeSchema(connection, schema);
        } else if (!schemaExists(connection, settings)) {
          initializeSchema(connection, schema);
        }
      } finally {
        ThreadLocalStorage.removeSchema();
        ThreadLocalStorage.removeTenant();
      }
    }
  }

  public void createTenant() throws SQLException, IOException {

    final Map<String, String> settings = getSettings();

    try (final Connection connection = getConnection(settings)) {
      if (schemaExists(connection, settings)) {
        throw new TenantAlreadyExistsException("Tenant already exists: " + ThreadLocalStorage.getTenant());
      }

      initializeSchema(connection, ThreadLocalStorage.getSchema());
    }
  }

  public void deleteTenant() throws SQLException {

    final Map<String, String> settings = getSettings();

    try (final Connection connection = getConnection(settings)) {
      if (!schemaExists(connection, settings)) {
        throw new TenantDoesNotExistsException("Tenant does not exist: " + ThreadLocalStorage.getTenant());
      }

      dropSchema(connection, getSchema(settings));
    }
  }

  /**
   * Ensure that the given schema exists.
   *
   * @param schema The schema name.
   *
   * @throws SQLException On error.
   * @throws IOException  On error.
   */
  public void ensureSchemaExists(String schema) throws SQLException, IOException {

    final Map<String, String> settings = getSettings();

    try (final Connection connection = getConnection(settings)) {
      if (!schemaExists(connection, settings)) {
        initializeSchema(connection, schema);
      }
    }
  }

  public boolean schemaExists() throws SQLException {

    final Map<String, String> settings = getSettings();

    try (final Connection connection = getConnection(settings)) {
      return schemaExists(connection, settings);
    }
  }

  private void createSchema(Connection connection, String schema) throws SQLException {
    try (final Statement statement = connection.createStatement()) {
      statement.execute(String.format("CREATE SCHEMA IF NOT EXISTS %s", schema));
    }
  }

  private void createTables(Map<String, String> settings) {
    final MetadataImplementor metadata = buildMetadata(settings);
    final SchemaExport schemaExport = new SchemaExport();

    schemaExport.create(EnumSet.of(TargetType.DATABASE), metadata);
  }

  private void initializeData(Connection connection, String schema) throws SQLException {
    try (final Statement statement = connection.createStatement()) {
      statement.execute(sqlTemplateService.templateImportSql(schema));
    }
  }

  /**
   * Initialize the schema.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @throws SQLException On error.
   * @throws IOException  On error.
   */
  private void initializeSchema(Connection connection, String schema) throws SQLException, IOException {

    final Map<String, String> settings = getSettings();

    settings.put(HIBERNATE_DEFAULT_SCHEMA, schema);

    if (schemaExists(connection, settings)) return;

    createSchema(connection, schema);
    createTables(settings);
    createAdditionalSchema(connection, schema);
    initializeData(connection, schema);

    for (final HibernateTenantInit hibernateTenantInitialization : hibernateTenantInitializations) {
      hibernateTenantInitialization.initialize(connection, schema);
    }
  }

  private void createAdditionalSchema(Connection connection, String schema) throws SQLException, IOException {
    try (final Statement statement = connection.createStatement()) {
      statement.execute(sqlTemplateService.templateSelectSchemaSql(schema));

      for (final String path : tenantProperties.getSchemaScripts()) {
        final Resource resource = resourceLoader.getResource(path);

        final File script;
        if (resource.getURI().getScheme().equals("jar")) {
          script = File.createTempFile("schema", ".sql");
          script.deleteOnExit();
          IOUtils.copy(resource.getInputStream(), new FileOutputStream(script));
        } else {
          script = resource.getFile();
        }

        statement.execute(FileUtils.readFileToString(script, StandardCharsets.UTF_8));
      }
    }
  }

  private void dropSchema(Connection connection, String schema) throws SQLException {
    try (final Statement statement = connection.createStatement()) {
      statement.executeUpdate(String.format("DROP SCHEMA IF EXISTS %s CASCADE;", schema));
    }
  }

  private boolean schemaExists(Connection connection, Map<String, String> settings) throws SQLException {

    try (final PreparedStatement statement = connection.prepareStatement(QUERY_SELECT_EXISTS_SCHEMA)) {
      statement.setString(1, getSchema(settings));

      final ResultSet resultSet = statement.executeQuery();
      if (resultSet.next()) {
        return resultSet.getBoolean(1);
      }

      return false;
    }
  }

  private Map<String, String> getSettings() {

    String ddlAuto = hibernateProperties.getDdlAuto();
    if (ddlAuto == null) {
      ddlAuto = "none";
    }

    final Map<String, String> settings = new HashMap<String, String>();
    settings.put(CONNECTION_DRIVER_CLASS, dataSourceProperties.getDriverClassName());
    settings.put(DATABASE_PLATFORM, jpaProperties.getDatabasePlatform());
    settings.put(DIALECT, jpaProperties.getDatabasePlatform());
    settings.put(HIBERNATE_CONNECTION_URL, dataSourceProperties.getUrl());
    settings.put(HIBERNATE_CONNECTION_DRIVER_CLASS, dataSourceProperties.getDriverClassName());
    settings.put(HIBERNATE_CONNECTION_USERNAME, dataSourceProperties.getUsername());
    settings.put(HIBERNATE_CONNECTION_PASSWORD, dataSourceProperties.getPassword());
    settings.put(HIBERNATE_DDLAUTO, ddlAuto);
    settings.put(HIBERNATE_HBM2DDL_AUTO, ddlAuto);
    settings.put(HIBERNATE_JDBC_LOB_NON_CONTEXTUAL_CREATION, jpaProperties.getProperties().getOrDefault(HIBERNATE_JDBC_LOB_NON_CONTEXTUAL_CREATION, "true"));
    settings.put(HIBERNATE_OPENINVIEW, jpaProperties.getOpenInView() ? "true" : "false");
    settings.put(HIBERNATE_SHOWSQL, jpaProperties.isShowSql() ? "true" : "false");

    return settings;
  }

  private String getSchema(Map<String, String> settings) {
    return settings.get(HIBERNATE_DEFAULT_SCHEMA);
  }

  private Connection getConnection(Map<String, String> settings) throws SQLException {
    final String jdbcUrl = settings.get(HIBERNATE_CONNECTION_URL);
    final String username = settings.get(HIBERNATE_CONNECTION_USERNAME);
    final String password = settings.get(HIBERNATE_CONNECTION_PASSWORD);

    return DriverManager.getConnection(jdbcUrl, username, password);
  }

  private MetadataImplementor buildMetadata(Map<String, String> settings) {

    final Map<String, Object> settings2 = Map.copyOf(settings);
    final StandardServiceRegistry registry = new StandardServiceRegistryBuilder().applySettings(settings2).build();
    final MetadataSources sources = addEntities(new MetadataSources(registry));

    return (MetadataImplementor) sources.getMetadataBuilder().build();
  }

  private MetadataSources addEntities(MetadataSources sources) {

    final ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);

    scanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));

    for (final String domainPackage : domainPackages) {
      for (final BeanDefinition beanDefinition : scanner.findCandidateComponents(domainPackage)) {
        sources.addAnnotatedClassName(beanDefinition.getBeanClassName());
      }
    }

    return sources;
  }

}
