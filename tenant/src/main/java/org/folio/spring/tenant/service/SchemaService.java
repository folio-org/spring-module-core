package org.folio.spring.tenant.service;

import static org.folio.spring.tenant.utility.SchemaUtility.buildSchema;
import static org.folio.spring.tenant.utility.SchemaUtility.validateSchema;
import static org.springframework.core.io.support.SpringFactoriesLoader.forDefaultResourceLocation;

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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.folio.spring.tenant.config.JpaPropertiesHibernateConfig;
import org.folio.spring.tenant.config.TenantConfig;
import org.folio.spring.tenant.enums.SchemaState;
import org.folio.spring.tenant.exception.TenantAlreadyExistsException;
import org.folio.spring.tenant.exception.TenantDoesNotExistsException;
import org.folio.spring.tenant.hibernate.HibernateTenantInit;
import org.folio.spring.tenant.interfaces.TenantProvisioner;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.spi.MetadataImplementor;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.hibernate.autoconfigure.HibernateProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.SpringFactoriesLoader.ArgumentResolver;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Service;

/**
 * Manage the schema.
 */
@Service
public class SchemaService {

  /**
   * The connection.driver_class setting.
   */
  public static final String CONNECTION_DRIVER_CLASS = "connection.driver_class";

  /**
   * The dialect setting.
   */
  public static final String DIALECT = "dialect";

  /**
   * The database-platform setting.
   */
  public static final String DATABASE_PLATFORM = "database-platform";

  /**
   * The hibernate.default_schema setting.
   */
  public static final String HIBERNATE_DEFAULT_SCHEMA = "hibernate.default_schema";

  /**
   * The hibernate.ddl-auto setting.
   */
  public static final String HIBERNATE_DDLAUTO = "hibernate.ddl-auto";

  /**
   * The hibernate.connection.url setting.
   */
  public static final String HIBERNATE_CONNECTION_URL = "hibernate.connection.url";

  /**
   * The hibernate.connection.driver_class setting.
   */
  public static final String HIBERNATE_CONNECTION_DRIVER_CLASS = "hibernate.connection.driver_class";

  /**
   * The hibernate.connection.username setting.
   */
  public static final String HIBERNATE_CONNECTION_USERNAME = "hibernate.connection.username";

  /**
   * The hibernate.connection.password setting.
   */
  public static final String HIBERNATE_CONNECTION_PASSWORD = "hibernate.connection.password";

  /**
   * The hibernate.hbm2ddl.auto setting.
   */
  public static final String HIBERNATE_HBM2DDL_AUTO = "hibernate.hbm2ddl.auto";

  /**
   * The hibernate.jdbc.lob.non_contextual_creation setting.
   */
  public static final String HIBERNATE_JDBC_LOB_NON_CONTEXTUAL_CREATION = "hibernate.jdbc.lob.non_contextual_creation";

  /**
   * The hibernate.open-in-view setting.
   */
  public static final String HIBERNATE_OPENINVIEW = "hibernate.open-in-view";

  /**
   * The hibernate.show-sql setting.
   */
  public static final String HIBERNATE_SHOWSQL = "hibernate.show-sql";

  /**
   * The selects schema exists query.
   */
  public static final String QUERY_SELECT_EXISTS_SCHEMA = "SELECT 1 FROM information_schema.schemata WHERE schema_name = ?";

  /**
   * The packages to scan string for the entity manager.
   */
  public static final String PACKAGES_TO_SCAN = "org.folio.rest";

  private static final Logger LOG = LoggerFactory.getLogger(SchemaService.class);

  private final ApplicationContext applicationContext;

  private final DataSourceProperties dataSourceProperties;

  private final List<String> domainPackages;

  private final HibernateProperties hibernateProperties;

  private final List<HibernateTenantInit> hibernateTenantInitializations;

  private final JpaProperties jpaProperties;

  private final JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig;

  private final List<TenantProvisioner> provisioners;

  private final ResourceLoader resourceLoader;

  private final ConcurrentHashMap<String, SchemaState> schemaStates;

  private final SqlTemplateService sqlTemplateService;

  private final TenantConfig tenantConfig;

  /**
   * Initializer.
   *
   * @param applicationContext             The application context.
   * @param dataSourceProperties           The data source properties.
   * @param hibernateProperties            The hibernate properties.
   * @param hibernateTenantInitializations The hibernate tenant initializations.
   * @param jpaProperties                  The JPA properties.
   * @param jpaPropertiesHibernateConfig   The JPA properties hibernate config.
   * @param resourceLoader                 The resource loader.
   * @param sqlTemplateService             The SQL template service.
   * @param tenantConfig                   The tenant configuration.
   */
  public SchemaService(
    ApplicationContext applicationContext, DataSourceProperties dataSourceProperties,
    HibernateProperties hibernateProperties, List<HibernateTenantInit> hibernateTenantInitializations,
    JpaProperties jpaProperties, JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig,
    ResourceLoader resourceLoader, SqlTemplateService sqlTemplateService, TenantConfig tenantConfig
  ) {

    this.applicationContext = applicationContext;
    this.dataSourceProperties = dataSourceProperties;
    this.hibernateProperties = hibernateProperties;
    this.hibernateTenantInitializations = hibernateTenantInitializations;
    this.jpaProperties = jpaProperties;
    this.jpaPropertiesHibernateConfig = jpaPropertiesHibernateConfig;
    this.resourceLoader = resourceLoader;
    this.sqlTemplateService = sqlTemplateService;
    this.tenantConfig = tenantConfig;

    domainPackages = new ArrayList<String>();
    provisioners = new ArrayList<>();
    schemaStates = new ConcurrentHashMap<>();

    System.out.print("\n\n\nDEBUG: initialized SchemaService.\n\n\n");
  }

  /**
   * Populate the provisioners after everything is loaded.
   *
   * @throws SQLException On error.
   */
  @EventListener(ContextRefreshedEvent.class)
  public void contextRefreshedEventInit() throws SQLException {
    System.out.print("\n\n\nDEBUG: calling contextRefreshedEventInit().\n\n\n");

    addDomainPackages();

    final String tenant = tenantConfig.getDefaultTenant();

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

    final String schema = buildSchema(tenant, baseSchema);

    if (tenantConfig.getInitializeTenants()) {
      LOG.debug("Initializing default tenant '{}' and schema '{}' from request into thread local storage for thread '{}'.", tenant, schema, Thread.currentThread().threadId());

      ThreadLocalStorage.setSchema(schema);
      ThreadLocalStorage.setTenant(tenant);

      try {
        initializeTenantSchema(tenant, schema);
      }
      finally {
        ThreadLocalStorage.removeSchema();
        ThreadLocalStorage.removeTenant();
      }
    } else {
      final Map<String, String> settings = getSettings();

      final SchemaState state;
      try (final Connection connection = getConnection(settings)) {
        if (schemaExists(connection, schema)) {
          state = SchemaState.EXISTS;
        } else {
          state = SchemaState.NONE;
        }
      }

      schemaStates.computeIfAbsent(tenant, key -> state);
    }

    handleProvisioning();
  }

  /**
   * Create the tenant schema.
   *
   * @throws SQLException On error.
   * @throws IOException  On error.
   */
  public void createTenant() throws SQLException, IOException {

    final Map<String, String> settings = getSettings();
    final String tenant = ThreadLocalStorage.getTenant();
    final String schema = ThreadLocalStorage.getSchema();

    try (final Connection connection = getConnection(settings)) {
      if (schemaExists(connection, schema)) {
        if (tenantConfig.getRecreateTenants()) {
          LOG.warn("Creating tenant '{}' over existing schema '{}' because re-create tenants is set to TRUE.", tenant, schema);
        } else {
          throw new TenantAlreadyExistsException(String.format("Tenant '%s' already exists.", tenant));
        }
      }

      final Iterator<TenantProvisioner> iter = provisioners.iterator();

      while (iter.hasNext()) {
        final TenantProvisioner tenantProvisioner = iter.next();

        LOG.debug("Operating provisioner, create tenant '{}': {}.", tenant, tenantProvisioner.getClass().getSimpleName());

        tenantProvisioner.createTenant(connection, tenant, schema);
      }
    }
  }

  /**
   * Delete the tenant schema.
   *
   * @throws SQLException On error.
   */
  public void deleteTenant() throws SQLException {

    final Map<String, String> settings = getSettings();
    final String tenant = ThreadLocalStorage.getTenant();
    final String schema = ThreadLocalStorage.getSchema();

    try (final Connection connection = getConnection(settings)) {
      if (!schemaExists(connection, schema)) {
        throw new TenantDoesNotExistsException(String.format("Tenant '%s' does not exist.", tenant));
      }

      final Iterator<TenantProvisioner> iter = provisioners.iterator();

      while (iter.hasNext()) {
        final TenantProvisioner tenantProvisioner = iter.next();

        LOG.debug("Operating provisioner, deleting tenant '{}': {}.", tenant, tenantProvisioner.getClass().getSimpleName());

        tenantProvisioner.deleteTenant(connection, tenant, schema);
      }
    }
  }

  /**
   * Remove the schema state for the given tenant, if it exists.
   *
   * This should only be done after deleting the schema.
   *
   * @param tenant The tenant name.
   */
  public void deleteTenentSchemaState(String tenant) {
    schemaStates.remove(tenant);
  }

  /**
   * Drop the schema.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @throws SQLException On error.
   */
  @SuppressWarnings("java:S2077") // Suppress "Make sure using dynamically formatted SQL query is safe here" false positive because schema is validated using the SchemaUtility.
  public void dropSchema(Connection connection, String schema) throws SQLException {
    validateSchema(schema);

    try (final Statement statement = connection.createStatement()) {
      statement.executeUpdate(String.format("DROP SCHEMA IF EXISTS %s CASCADE", schema));
    }
  }

  /**
   * Ensure that the given schema exists.
   *
   * @param schema The schema name.
   * @param tenant The tenant name.
   *
   * @throws SQLException On error.
   * @throws IOException  On error.
   */
  public void ensureSchemaExists(String schema, String tenant) throws SQLException, IOException {

    final Map<String, String> settings = getSettings();

    try (final Connection connection = getConnection(settings)) {
      if (!schemaExists(connection, schema)) {
        initializeSchema(connection, schema, tenant, settings);
      }
    }
  }

  /**
   * Conditionally initialize the schema for the given tenant.
   *
   * @param tenant The tenant name.
   * @param schema The schema name.
   */
  public void initializeTenantSchema(String tenant, String schema) {

    final Map<String, String> settings = getSettings();
    final SchemaState state = schemaStates.getOrDefault(tenant, SchemaState.NONE);

    if (SchemaState.BUILT.equals(state)) return;
    if (SchemaState.EXISTS.equals(state) && !tenantConfig.getRecreateTenants()) return;

    try (final Connection connection = getConnection(settings)) {

      if (schemaExists(connection, schema)) {
        if (tenantConfig.getRecreateTenants()) {
          if (schemaExists(connection, schema)) {
            dropSchema(connection, schema);
          }

          initializeSchema(connection, schema, tenant, settings);

          schemaStates.computeIfAbsent(tenant, key -> SchemaState.BUILT);
        } else {
          schemaStates.computeIfAbsent(tenant, key -> SchemaState.EXISTS);
        }
      } else {
        initializeSchema(connection, schema, tenant, settings);

        schemaStates.computeIfAbsent(tenant, key -> SchemaState.BUILT);
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Check if schema exists.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @return TRUE on exists, FALSE otherwise.
   *
   * @throws SQLException On error.
   */
  public boolean schemaExists(Connection connection, String schema) throws SQLException {

    try (final PreparedStatement statement = connection.prepareStatement(QUERY_SELECT_EXISTS_SCHEMA)) {
      statement.setString(1, schema);

      final ResultSet resultSet = statement.executeQuery();
      return resultSet.next();
    }
  }

  /**
   * Set the given schema state for the given tenant.
   *
   * @param tenant      The tenant name.
   * @param schemaState The schema state.
   */
  public void setTenantSchemaState(String tenant, SchemaState schemaState) {
    schemaStates.computeIfAbsent(tenant, key -> schemaState);
  }

  /**
   * Add the domain packages.
   */
  private void addDomainPackages() {

    domainPackages.add("org.folio.rest.model");
    for (String additionalDomainPackage : tenantConfig.getDomainPackages()) {
      domainPackages.add(additionalDomainPackage);
    }
  }

  /**
   * Add the entities.
   *
   * @param sources The meta data sources.
   *
   * @return The updated meta data sources.
   */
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

  /**
   * Build the meta data implementor.
   *
   * @param settings The settings.
   *
   * @return The meta data implementor.
   */
  private MetadataImplementor buildMetadata(Map<String, String> settings) {

    final Map<String, Object> settings2 = Map.copyOf(settings);
    final StandardServiceRegistry registry = new StandardServiceRegistryBuilder().applySettings(settings2).build();
    final MetadataSources sources = addEntities(new MetadataSources(registry));

    return (MetadataImplementor) sources.getMetadataBuilder().build();
  }

  /**
   * Create additonal schema.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @throws SQLException On error.
   * @throws IOException  On error.
   */
  private void createAdditionalSchema(Connection connection, String schema) throws SQLException, IOException {
    try (final Statement statement = connection.createStatement()) {
      statement.execute(sqlTemplateService.templateSelectSchemaSql(schema));

      for (final String path : tenantConfig.getSchemaScripts()) {
        System.out.print("\n\n\nDEBUG: tenantConfig.getSchemaScripts(): " + tenantConfig.getSchemaScripts() + "\n\n\n");
        final Resource resource = resourceLoader.getResource(path);

        final File script;
        if (resource.getURI().getScheme().equals("jar")) {
          script = File.createTempFile("schema", ".sql");
          script.deleteOnExit();
          IOUtils.copy(resource.getInputStream(), new FileOutputStream(script));
        } else {
          script = resource.getFile();
        }

        System.out.print("\n\n\nDEBUG: creating additional schema using file: " + script.getAbsolutePath() + "\n\n\n");

        statement.execute(FileUtils.readFileToString(script, StandardCharsets.UTF_8));
      }
    }
  }

  /**
   * Create the schema.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @throws SQLException On error.
   */
  private void createSchema(Connection connection, String schema) throws SQLException {
    try (final Statement statement = connection.createStatement()) {
      statement.execute(String.format("CREATE SCHEMA IF NOT EXISTS %s", schema));
    }
  }

  /**
   * Create the tables.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @throws SQLException On error.
   */
  private void createTables(Map<String, String> settings) {
    final MetadataImplementor metadata = buildMetadata(settings);
    final SchemaExport schemaExport = new SchemaExport();

    schemaExport.create(EnumSet.of(TargetType.DATABASE), metadata);
  }

  /**
   * Get the schema out of the configuration.
   *
   * @param settings The settings.
   *
   * @return The default schema.
   *
   * @throws SQLException On error.
   */
  private String getSchema(Map<String, String> settings) {
    return settings.get(HIBERNATE_DEFAULT_SCHEMA);
  }

  /**
   * Load the settings.
   *
   * @return The settings map.
   */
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

  /**
   * Get the connection from the driver manager.
   *
   * @param settings The settings.
   *
   * @return The new connection.
   *
   * @throws SQLException On error.
   */
  private Connection getConnection(Map<String, String> settings) throws SQLException {

    final String jdbcUrl = settings.get(HIBERNATE_CONNECTION_URL);
    final String username = settings.get(HIBERNATE_CONNECTION_USERNAME);
    final String password = settings.get(HIBERNATE_CONNECTION_PASSWORD);

    return DriverManager.getConnection(jdbcUrl, username, password);
  }

  /**
   * Handle provisioning.
   *
   * @throws SQLException On error.
   */
  private void handleProvisioning() throws SQLException {

    provisioners.clear();

    final List<TenantProvisioner> classes = forDefaultResourceLocation(getClass().getClassLoader())
      .load(
        TenantProvisioner.class,
        ArgumentResolver
          .of(ApplicationContext.class, applicationContext)
      );

    provisioners.addAll(classes);

    final String names = classes.stream()
      .map(tdp -> tdp.getClass().getSimpleName())
      .collect(Collectors.joining(", "));

    LOG.debug("Loaded {} provisioners: {}.", provisioners.size(), names);

    final Iterator<TenantProvisioner> iter = provisioners.iterator();

    while (iter.hasNext()) {
      final TenantProvisioner tenantProvisioner = iter.next();

      LOG.debug("Operating provisioner: {}.", tenantProvisioner.getClass().getSimpleName());

      tenantProvisioner.provision();
    }
  }

  /**
   * Initialize the schema.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   * @param tenant     The tenant name.
   * @param settings   The settings.
   *
   * @throws SQLException On error.
   * @throws IOException  On error.
   */
  private void initializeSchema(Connection connection, String schema, String tenant, Map<String, String> settings) throws SQLException, IOException {

    settings.put(HIBERNATE_DEFAULT_SCHEMA, schema);

    LOG.debug("Creating schema '{}' for tenant '{}'.", schema, tenant);

    System.out.print("\n\n\nDEBUG: tenantConfig.getSchemaScripts(): " + tenantConfig.getSchemaScripts() + "\n\n\n");

    createSchema(connection, schema);
    createTables(settings);
    createAdditionalSchema(connection, schema);
    initializeData(connection, schema);

    for (final HibernateTenantInit hibernateTenantInitialization : hibernateTenantInitializations) {
      hibernateTenantInitialization.initialize(connection, schema);
    }
  }

  /**
   * Initialize the data.
   *
   * @param connection The connection.
   * @param schema     The schema name.
   *
   * @throws SQLException On error.
   */
  private void initializeData(Connection connection, String schema) throws SQLException {
    try (final Statement statement = connection.createStatement()) {
      statement.execute(sqlTemplateService.templateImportSql(schema));
    }
  }

}
