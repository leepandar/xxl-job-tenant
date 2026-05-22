package com.xxl.job.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxl.job.admin.model.XxlJobTenant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface XxlJobTenantMapper extends BaseMapper<XxlJobTenant> {

    public List<XxlJobTenant> pageList(@Param("offset") int offset,
                                       @Param("pagesize") int pagesize,
                                       @Param("tenantCode") String tenantCode,
                                       @Param("tenantName") String tenantName,
                                       @Param("status") int status);

    public int pageListCount(@Param("offset") int offset,
                             @Param("pagesize") int pagesize,
                             @Param("tenantCode") String tenantCode,
                             @Param("tenantName") String tenantName,
                             @Param("status") int status);

    public XxlJobTenant loadByTenantCode(@Param("tenantCode") String tenantCode);

    public XxlJobTenant loadById(@Param("id") int id);

    public int save(XxlJobTenant xxlJobTenant);

    public int update(XxlJobTenant xxlJobTenant);

    public int delete(@Param("id") int id);

    public List<XxlJobTenant> findAll();
}
