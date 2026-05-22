package com.xxl.job.admin.config;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.stereotype.Component;

/**
 * 多租户拦截器
 */
@Component
public class XxlJobTenantHandler implements TenantLineHandler {

  @Override
  public Expression getTenantId() {
    Integer tenantId = TenantContextHolder.getTenantId();
    if (tenantId != null) {
      return new LongValue(tenantId);
    }
    return null;
  }

  @Override
  public String getTenantIdColumn() {
    return "tenant_id";
  }

  @Override
  public boolean ignoreTable(String tableName) {
    if ("xxl_job_tenant".equals(tableName) || "xxl_job_registry".equals(tableName)) {
      return true;
    }
    if (TenantContextHolder.getTenantId() == null) {
      return true;
    }
    return false;
  }
}
