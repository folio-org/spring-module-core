package org.folio.spring.tenant.controller;

import static org.folio.spring.web.utility.RequestHeaderUtility.unsupportedAccept;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;

import java.io.IOException;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.folio.spring.tenant.interfaces.TenantProvisioner;
import org.folio.spring.tenant.model.request.TenantAttributes;
import org.folio.spring.tenant.service.SchemaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/_/tenant")
public class TenantController {

  private final DataSource dataSource;

  private final SchemaService schemaService;

  private final TenantProvisioner tenantProvisioner;

  /**
   * Initializer.
   *
   * @param dataSource        The data source.
   * @param schemaService     The schema service.
   * @param tenantProvisioner The tenant provisioner.
   */
  public TenantController(DataSource dataSource, SchemaService schemaService, TenantProvisioner tenantProvisioner) {

    this.dataSource = dataSource;
    this.schemaService = schemaService;
    this.tenantProvisioner = tenantProvisioner;
  }

  @PostMapping
  public ResponseEntity<String> create(
    @RequestBody @Validated TenantAttributes attributes,
    @RequestHeader(required = false) String accept
  ) throws SQLException, IOException {

    if (unsupportedAccept(accept, MediaType.TEXT_PLAIN)) {
      return ResponseEntity.status(406).build();
    }

    schemaService.createTenant(dataSource, tenantProvisioner);
    return new ResponseEntity<>("Success", CREATED);
  }

  @DeleteMapping
  public ResponseEntity<Void> delete(
    @RequestHeader(required = false) String accept
  ) throws SQLException {

    if (unsupportedAccept(accept, MediaType.TEXT_PLAIN)) {
      return ResponseEntity.status(406).build();
    }

    schemaService.deleteTenant(dataSource, tenantProvisioner);
    return new ResponseEntity<>(NO_CONTENT);
  }

}
