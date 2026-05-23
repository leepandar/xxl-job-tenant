package com.xxl.job.admin.controller.biz;

import com.xxl.job.admin.config.TenantContextHolder;
import com.xxl.job.admin.constant.Consts;
import com.xxl.job.admin.mapper.XxlJobTenantMapper;
import com.xxl.job.admin.mapper.XxlJobUserMapper;
import com.xxl.job.admin.model.XxlJobTenant;
import com.xxl.job.admin.model.XxlJobUser;
import com.xxl.sso.core.annotation.XxlSso;
import com.xxl.tool.core.CollectionTool;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.crypto.Sha256Tool;
import com.xxl.tool.response.PageModel;
import com.xxl.tool.response.Response;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/tenant")
public class TenantController {

    private static final Integer DEFAULT_TENANT_ID = 1;

    @Resource
    private XxlJobTenantMapper xxlJobTenantMapper;

    @Resource
    private XxlJobUserMapper xxlJobUserMapper;

    private Response<String> checkTenantPermission() {
        Integer currentTenantId = TenantContextHolder.getTenantId();
        if (currentTenantId == null || !DEFAULT_TENANT_ID.equals(currentTenantId)) {
            return Response.ofFail("只有默认租户可以访问租户管理");
        }
        return null;
    }

    @RequestMapping
    @XxlSso(role = Consts.ADMIN_ROLE)
    public String index(Model model) {
        Response<String> checkResult = checkTenantPermission();
        if (checkResult != null) {
            return "error";
        }
        return "biz/tenant.list";
    }

    @RequestMapping("/pageList")
    @ResponseBody
    @XxlSso(role = Consts.ADMIN_ROLE)
    public Response<PageModel<XxlJobTenant>> pageList(@RequestParam(required = false, defaultValue = "0") int offset,
                                                      @RequestParam(required = false, defaultValue = "10") int pagesize,
                                                      @RequestParam(required = false) String tenantCode,
                                                      @RequestParam(required = false) String tenantName,
                                                      @RequestParam(required = false, defaultValue = "-1") int status) {

        Response<String> checkResult = checkTenantPermission();
        if (checkResult != null) {
            return Response.ofFail(checkResult.getMsg());
        }

        List<XxlJobTenant> list = xxlJobTenantMapper.pageList(offset, pagesize, tenantCode, tenantName, status);
        int list_count = xxlJobTenantMapper.pageListCount(offset, pagesize, tenantCode, tenantName, status);

        PageModel<XxlJobTenant> pageModel = new PageModel<>();
        pageModel.setData(list);
        pageModel.setTotal(list_count);

        return Response.ofSuccess(pageModel);
    }

    @RequestMapping("/insert")
    @ResponseBody
    @XxlSso(role = Consts.ADMIN_ROLE)
    public Response<String> insert(XxlJobTenant xxlJobTenant) {

        Response<String> checkResult = checkTenantPermission();
        if (checkResult != null) {
            return checkResult;
        }

        if (StringTool.isBlank(xxlJobTenant.getTenantCode())) {
            return Response.ofFail("请输入租户编码");
        }
        xxlJobTenant.setTenantCode(xxlJobTenant.getTenantCode().trim());
        if (!(xxlJobTenant.getTenantCode().length() >= 2 && xxlJobTenant.getTenantCode().length() <= 64)) {
            return Response.ofFail("租户编码长度限制为2-64");
        }
        if (StringTool.isBlank(xxlJobTenant.getTenantName())) {
            return Response.ofFail("请输入租户名称");
        }
        xxlJobTenant.setTenantName(xxlJobTenant.getTenantName().trim());
        if (!(xxlJobTenant.getTenantName().length() >= 2 && xxlJobTenant.getTenantName().length() <= 128)) {
            return Response.ofFail("租户名称长度限制为2-128");
        }

        XxlJobTenant existTenant = xxlJobTenantMapper.loadByTenantCode(xxlJobTenant.getTenantCode());
        if (existTenant != null) {
            return Response.ofFail("租户编码重复");
        }

        xxlJobTenantMapper.save(xxlJobTenant);

        createDefaultAdminUser(xxlJobTenant.getId(), xxlJobTenant.getTenantCode());

        return Response.ofSuccess();
    }

    private void createDefaultAdminUser(Integer tenantId, String tenantCode) {
        String adminUsername = tenantCode + "_admin";
        String defaultPassword = Sha256Tool.sha256("123456");

        XxlJobUser adminUser = new XxlJobUser();
        adminUser.setTenantId(tenantId);
        adminUser.setUsername(adminUsername);
        adminUser.setPassword(defaultPassword);
        adminUser.setRole(1);
        adminUser.setPermission(null);

        Integer currentTenantId = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.setTenantId(tenantId);
            xxlJobUserMapper.save(adminUser);
        } finally {
            TenantContextHolder.setTenantId(currentTenantId);
        }
    }

    @RequestMapping("/update")
    @ResponseBody
    @XxlSso(role = Consts.ADMIN_ROLE)
    public Response<String> update(XxlJobTenant xxlJobTenant) {

        Response<String> checkResult = checkTenantPermission();
        if (checkResult != null) {
            return checkResult;
        }

        if (StringTool.isBlank(xxlJobTenant.getTenantName())) {
            return Response.ofFail("请输入租户名称");
        }
        xxlJobTenant.setTenantName(xxlJobTenant.getTenantName().trim());
        if (!(xxlJobTenant.getTenantName().length() >= 2 && xxlJobTenant.getTenantName().length() <= 128)) {
            return Response.ofFail("租户名称长度限制为2-128");
        }

        xxlJobTenantMapper.update(xxlJobTenant);
        return Response.ofSuccess();
    }

    @RequestMapping("/delete")
    @ResponseBody
    @XxlSso(role = Consts.ADMIN_ROLE)
    public Response<String> delete(@RequestParam("ids[]") List<Integer> ids) {

        Response<String> checkResult = checkTenantPermission();
        if (checkResult != null) {
            return checkResult;
        }

        if (CollectionTool.isEmpty(ids) || ids.size() != 1) {
            return Response.ofFail("请选择一条数据");
        }

        xxlJobTenantMapper.delete(ids.get(0));
        return Response.ofSuccess();
    }
}
