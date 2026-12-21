package org.folio.spring.tenant.config;

import java.io.Serializable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tenant.async")
public class TenantAsyncConfig implements Serializable {

  private static final long serialVersionUID = 753242027818149L;

  /**
   * The tenant async core pool size.
   */
  private int corePoolSize;

  /**
   * The tenant async maximum pool size.
   */
  private int maxPoolSize;

  /**
   * The tenant async queue capacity.
   */
  private int queueCapacity;

  /**
   * The tenant async thread prefix name.
   *
   * This helps facilitate thread management using named threads with this prefix.
   */
  private String threadNamePrefix;

  /**
   * Initializer.
   */
  public TenantAsyncConfig() {

    corePoolSize = 10;
    maxPoolSize = 50;
    queueCapacity = 100;
    threadNamePrefix = "async_tenant_";
  }

  /**
   * Get the corePoolSize value.
   *
   * @return The value.
   */
  public Integer getCorePoolSize() {

    return corePoolSize;
  }

  /**
   * Get the maxPoolSize value.
   *
   * @return The value.
   */
  public int getMaxPoolSize() {

    return maxPoolSize;
  }

  /**
   * Get the queueCapacity value.
   *
   * @return The value.
   */
  public Integer getQueueCapacity() {

    return queueCapacity;
  }

  /**
   * Get the threadNamePrefix value.
   *
   * @return The value.
   */
  public String getThreadNamePrefix() {

    return threadNamePrefix;
  }

  /**
   * Set corePoolSize value.
   *
   * @param corePoolSize The new value.
   */
  public void setCorePoolSize(int corePoolSize) {

    this.corePoolSize = corePoolSize;
  }

  /**
   * Set maxPoolSize value.
   *
   * @param maxPoolSize The new value.
   */
  public void setMaxPoolSize(int maxPoolSize) {

    this.maxPoolSize = maxPoolSize;
  }

  /**
   * Set queueCapacity value.
   *
   * @param queueCapacity The new value.
   */
  public void setQueueCapacity(int queueCapacity) {

    this.queueCapacity = queueCapacity;
  }

  /**
   * Set threadNamePrefix value.
   *
   * @param threadNamePrefix The new value.
   */
  public void setThreadNamePrefix(String threadNamePrefix) {

    this.threadNamePrefix = threadNamePrefix;
  }

}
