package org.folio.spring.tenant.utility;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Provide helper utilities related to schemas.
 */
public class SchemaUtility {

  // Allow list of characters prevents SQL injection.
  private static final Pattern SCHEMA_REGEXP = Pattern.compile("[a-z0-9_]+");

  /**
   * Initializer.
   */
  private SchemaUtility() {
    // Utility classes must not be initialized.
  }

  /**
   * Build the schema for the given tenant and base schema name.
   *
   * @param tenant     The tenant name.
   * @param baseSchema The base schema name.
   *
   * @return The sanitized and verified combined schema name.
   */
  public static String buildSchema(String tenant, String baseSchema) {

    final String schemaName = String.format("%s_%s", tenant, baseSchema).replace("-", "_").toLowerCase(Locale.ROOT);

    validateSchema(schemaName);

    return schemaName;
  }

  /**
   * Validate the schema name, throwing an exception on invalid.
   *
   * @param schema The schema name.
   */
  public static void validateSchema(String schema) {

    if (!SCHEMA_REGEXP.matcher(schema).matches()) {
      throw new IllegalArgumentException(String.format("Illegal character in schema name '%s'.", schema));
    }
  }

}
