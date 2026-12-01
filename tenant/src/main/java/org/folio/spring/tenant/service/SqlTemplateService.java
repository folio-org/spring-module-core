package org.folio.spring.tenant.service;

import java.util.Locale;
import org.folio.spring.tenant.config.SpringSqlInitConfig;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class SqlTemplateService {

  private static final String SCHEMA_IMPORT_INITIAL = "import/initial";
  private static final String SCHEMA_SELECT = "schema/select";
  private static final String SCHEMA = "schema";
  private static final String DOT = ".";

  private final SpringSqlInitConfig springSqlInitConfig;

  private final SpringTemplateEngine springTemplateEngine;

  /**
   * Initializer.
   *
   * @param springSqlInitConfig  The Spring SQL init config.
   * @param springTemplateEngine The Spring template engine.
   */
  SqlTemplateService(SpringSqlInitConfig springSqlInitConfig, SpringTemplateEngine springTemplateEngine) {

    this.springSqlInitConfig = springSqlInitConfig;
    this.springTemplateEngine = springTemplateEngine;
  }

  public String templateImportSql(String schema) {
    final String platform = springSqlInitConfig.getPlatform();

    return springTemplateEngine.process(SCHEMA_IMPORT_INITIAL + DOT + platform, createContext(SCHEMA, schema));
  }

  public String templateSelectSchemaSql(String schema) {
    final String platform = springSqlInitConfig.getPlatform();

    return springTemplateEngine.process(SCHEMA_SELECT + DOT + platform, createContext(SCHEMA, schema));
  }

  public String templateInitSql(String prefix, String name, Object model) {
    final String platform = springSqlInitConfig.getPlatform();

    return springTemplateEngine.process(prefix + DOT + platform, createContext(name, model));
  }

  public Context createContext(String modelName, Object model) {

    final Context ctx = new Context(Locale.getDefault());
    ctx.setVariable(modelName, model);

    return ctx;
  }

}
