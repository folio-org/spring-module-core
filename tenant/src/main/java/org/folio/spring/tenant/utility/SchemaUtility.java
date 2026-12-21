package org.folio.spring.tenant.utility;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Provide helper utilities related to schemas.
 */
public class SchemaUtility {

  // Allow list of characters prevents SQL injection.
  private static final Pattern SCHEMA_REGEXP = Pattern.compile("[a-zA-Z0-9_]+");

  /**
   * Initializer.
   */
  private SchemaUtility() {
    // Utility classes must not be initialized.
  }

  /**
   * Build the schema for the given tenant and base schema name.
   *
   * This validates the schema.
   *
   * @param tenant     The tenant name.
   * @param baseSchema The base schema name.
   *
   * @return The sanitized and verified combined schema name.
   */
  public static String buildSchema(String tenant, String baseSchema) {

    final String schemaName = normalizeSchema(String.format("%s_%s", tenant, baseSchema));

    validateSchema(schemaName);

    return schemaName;
  }

  /**
   * Normalize the given string for suppoted schema name.
   *
   * @param schema The schema name.
   * @return
   */
  public static String normalizeSchema(String schema) {

    return schema.replace("-", "_").toLowerCase(Locale.ROOT);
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
