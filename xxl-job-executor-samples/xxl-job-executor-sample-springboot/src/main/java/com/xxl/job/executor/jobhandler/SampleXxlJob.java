package com.xxl.job.executor.jobhandler;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.json.GsonTool;
import com.xxl.tool.http.HttpTool;
import com.xxl.tool.http.http.HttpResponse;
import com.xxl.tool.http.http.enums.ContentType;
import com.xxl.tool.http.http.enums.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * XxlJob开发示例（Bean模式）
 *
 * 开发步骤：
 *      1、任务开发：在Spring Bean实例中，开发Job方法；
 *      2、注解配置：为Job方法添加注解 "@XxlJob(value="自定义jobhandler名称", init = "JobHandler初始化方法", destroy = "JobHandler销毁方法")"，注解value值对应的是调度中心新建任务的JobHandler属性的值。
 *      3、执行日志：需要通过 "XxlJobHelper.log" 打印执行日志；
 *      4、任务结果：默认任务结果为 "成功" 状态，不需要主动设置；如有诉求，比如设置任务结果为失败，可以通过 "XxlJobHelper.handleFail/handleSuccess" 自主设置任务结果；
 *
 * @author xuxueli 2019-12-11 21:52:51
 */
@Component
public class SampleXxlJob {
    private static final Logger logger = LoggerFactory.getLogger(SampleXxlJob.class);


    /**
     * 1、简单任务示例（Bean模式）
     *
     * 获取租户编码的方式：
     * 1. 直接使用 XxlJobHelper.getTenantId() 获取租户ID（Integer类型）
     * 2. 如果需要租户编码（String类型），需要通过租户ID查询租户表获取
     */
    @XxlJob("demoJobHandler")
    public void demoJobHandler() throws Exception {
        XxlJobHelper.log("XXL-JOB, Hello World.");

        Integer tenantId = XxlJobHelper.getTenantId();
        XxlJobHelper.log("当前任务所属的租户ID: {}", tenantId);

        for (int i = 0; i < 5; i++) {
            XxlJobHelper.log("beat at:" + i);
            TimeUnit.SECONDS.sleep(2);
        }
    }


    /**
     * 微服务场景示例 - 在微服务中获取租户信息
     *
     * 在微服务环境中，通常会有自己的租户上下文管理机制。
     * 可以将 XxlJobHelper 获取的租户ID设置到微服务的租户上下文中，
     * 以便在 Service、Repository 等层级自动使用租户上下文。
     */
    @XxlJob("microserviceJobHandler")
    public void microserviceJobHandler() throws Exception {
        Integer tenantId = XxlJobHelper.getTenantId();
        XxlJobHelper.log("微服务任务获取到租户ID: {}", tenantId);

        if (tenantId != null) {
            // 方式1: 如果微服务有自己的租户上下文管理器，可以在这里设置
            // YourTenantContextHolder.setTenantId(tenantId);

            // 方式2: 直接在 JobHandler 中使用租户ID进行业务操作
            // 例如：查询该租户下的数据
            // List<YourData> dataList = yourService.queryByTenantId(tenantId);

            // 方式3: 如果需要租户编码（tenantCode），可以通过Feign调用Admin服务查询
            // TenantDTO tenant = tenantService.getTenantById(tenantId);
            // String tenantCode = tenant.getTenantCode();

            // 方式4: 通过 JobParam 获取租户编码（需要在调度任务时传递）
            String jobParam = XxlJobHelper.getJobParam();
            XxlJobHelper.log("任务参数: {}", jobParam);

            XxlJobHelper.log("成功获取租户信息，可以进行后续业务处理");
        } else {
            XxlJobHelper.log("未获取到租户ID，可能是系统任务或异常情况");
        }
    }


    /**
     * 微服务场景完整示例 - 查询租户信息
     *
     * 如果你的微服务需要完整的租户信息（tenantCode、tenantName等），
     * 建议在执行器中创建租户服务，通过Feign调用Admin服务获取。
     *
     * 示例代码：
     */
    public void completeMicroserviceExample() {
        // 1. 获取租户ID
        Integer tenantId = XxlJobHelper.getTenantId();
        if (tenantId == null) {
            XxlJobHelper.log("租户ID为空");
            return;
        }

        // 2. 方式A：通过 Feign 调用获取租户完整信息
        // TenantDTO tenantDTO = tenantFeignClient.getTenantById(tenantId);
        // String tenantCode = tenantDTO.getTenantCode();
        // String tenantName = tenantDTO.getTenantName();

        // 3. 方式B：如果在 JobParam 中传递了租户编码，直接解析
        // String jobParam = XxlJobHelper.getJobParam();
        // TenantParamDTO param = GsonTool.fromJson(jobParam, TenantParamDTO.class);
        // String tenantCode = param.getTenantCode();

        // 4. 使用租户编码进行业务操作
        // yourBusinessService.processByTenantCode(tenantCode);
    }


    /**
     * 2、分片广播任务
     */
    @XxlJob("shardingJobHandler")
    public void shardingJobHandler() throws Exception {

        // 分片参数
        int shardIndex = XxlJobHelper.getShardIndex();
        int shardTotal = XxlJobHelper.getShardTotal();

        XxlJobHelper.log("分片参数：当前分片序号 = {}, 总分片数 = {}", shardIndex, shardTotal);

        // 业务逻辑
        for (int i = 0; i < shardTotal; i++) {
            if (i == shardIndex) {
                XxlJobHelper.log("第 {} 片, 命中分片开始处理", i);
            } else {
                XxlJobHelper.log("第 {} 片, 忽略", i);
            }
        }

    }


    /**
     * 3、命令行任务
     *
     *  参数示例："ls -a" 或者 "pwd"
     */
    @XxlJob("commandJobHandler")
    public void commandJobHandler() throws Exception {
        String command = XxlJobHelper.getJobParam();
        int exitValue = -1;

        BufferedReader bufferedReader = null;
        try {
            // valid
            if (command==null || command.trim().length()==0) {
                XxlJobHelper.handleFail("command empty.");
                return;
            }

            // command split
            String[] commandArray = command.split(" ");

            // command process
            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command(commandArray);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();
            //Process process = Runtime.getRuntime().exec(command);

            BufferedInputStream bufferedInputStream = new BufferedInputStream(process.getInputStream());
            bufferedReader = new BufferedReader(new InputStreamReader(bufferedInputStream));

            // command log
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                XxlJobHelper.log(line);
            }

            // command exit
            process.waitFor();
            exitValue = process.exitValue();
        } catch (Exception e) {
            XxlJobHelper.log(e);
        } finally {
            if (bufferedReader != null) {
                bufferedReader.close();
            }
        }

        if (exitValue == 0) {
            // default success
        } else {
            XxlJobHelper.handleFail("command exit value("+exitValue+") is failed");
        }

    }


    /**
     * 4、跨平台Http任务
     *
     *  参数示例：
     *  <pre>
     *      // 1、简单示例：
     *      {
     *          "url": "http://www.baidu.com",
     *          "method": "get",
     *          "data": "hello world"
     *      }
     *
     *      // 2、完整参数示例：
     *      {
     *          "url": "http://www.baidu.com",
     *          "method": "POST",
     *          "contentType": "application/json",
     *          "headers": {
     *              "header01": "value01"
     *          },
     *          "cookies": {
     *              "cookie01": "value01"
     *          },
     *          "timeout": 3000,
     *          "data": "request body data",
     *          "form": {
     *              "key01": "value01"
     *          },
     *          "auth": "auth data"
     *      }
     *  </pre>
     */
    @XxlJob("httpJobHandler")
    public void httpJobHandler() throws Exception {

        // param data
        String param = XxlJobHelper.getJobParam();
        if (param==null || param.trim().isEmpty()) {
            XxlJobHelper.log("param["+ param +"] invalid.");

            XxlJobHelper.handleFail();
            return;
        }

        // param parse
        HttpJobParam httpJobParam = null;
        try {
            httpJobParam = GsonTool.fromJson(param, HttpJobParam.class);
        } catch (Exception e) {
            XxlJobHelper.log(new RuntimeException("HttpJobParam parse error", e));
            XxlJobHelper.handleFail();
            return;
        }

        // param valid
        if (httpJobParam == null) {
            XxlJobHelper.log("param parse fail.");
            XxlJobHelper.handleFail();
            return;
        }
        if (StringTool.isBlank(httpJobParam.getUrl())) {
            XxlJobHelper.log("url["+ httpJobParam.getUrl() +"] invalid.");
            XxlJobHelper.handleFail();
            return;
        }
        if (!isValidDomain(httpJobParam.getUrl())) {
            XxlJobHelper.log("url["+ httpJobParam.getUrl() +"] not allowed.");
            XxlJobHelper.handleFail();
            return;
        }
        Method method = Method.POST;
        if (StringTool.isNotBlank(httpJobParam.getMethod())) {
            Method methodParam = Method.valueOf(httpJobParam.getMethod().toUpperCase());
            if (methodParam == null) {
                XxlJobHelper.log("method["+ httpJobParam.getMethod() +"] invalid.");
                XxlJobHelper.handleFail();
                return;
            }
            method = methodParam;
        }
        ContentType contentType = ContentType.JSON;
        if (StringTool.isNotBlank(httpJobParam.getContentType())) {
            for (ContentType contentTypeParam : ContentType.values()) {
                if (contentTypeParam.getValue().equals(httpJobParam.getContentType())) {
                    contentType = contentTypeParam;
                    break;
                }
            }
        }
        if (httpJobParam.getTimeout() <= 0) {
            httpJobParam.setTimeout(3000);
        }

        // do request
        try {
            HttpResponse httpResponse = HttpTool.createRequest()
                    .url(httpJobParam.getUrl())
                    .method(method)
                    .contentType(contentType)
                    .header(httpJobParam.getHeaders())
                    .cookie(httpJobParam.getCookies())
                    .body(httpJobParam.getData())
                    .form(httpJobParam.getForm())
                    .auth(httpJobParam.getAuth())
                    .execute();

            XxlJobHelper.log("StatusCode: " + httpResponse.statusCode());
            XxlJobHelper.log("Response: <br>" + httpResponse.response());
        } catch (Exception e) {
            XxlJobHelper.log(e);
            XxlJobHelper.handleFail();
        }
    }

    /**
     * domain white-list, for httpJobHandler
     */
    private static Set<String> DOMAIN_WHITE_LIST = Set.of(
            "http://www.baidu.com",
            "http://cn.bing.com"
    );

    /**
     * valid if domain is in white-list
     */
    private boolean isValidDomain(String url) {
        if (url == null || DOMAIN_WHITE_LIST.isEmpty()) {
            return false;
        }
        for (String prefix : DOMAIN_WHITE_LIST) {
            if (url.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /*public static void main(String[] args) {
        HttpJobParam httpJobParam = new HttpJobParam();
        httpJobParam.setUrl("http://www.baidu.com");
        httpJobParam.setMethod(Method.POST.name());
        httpJobParam.setContentType(ContentType.JSON.getValue());
        httpJobParam.setHeaders(Map.of("header01", "value01"));
        httpJobParam.setCookies(Map.of("cookie01", "value01"));
        httpJobParam.setTimeout(3000);
        httpJobParam.setData("request body data");
        httpJobParam.setForm(Map.of("form01", "value01"));
        httpJobParam.setAuth("auth data");

        logger.info(GsonTool.toJson(httpJobParam));
    }*/

    /**
     * http job param
     */
    private static class HttpJobParam{
        private String url;                                     // 请求 Url
        private String method;                                  // Method
        private String contentType;                             // Content-Type
        private Map<String, String> headers;                    // 存储请求头
        private Map<String, String> cookies;                    // Cookie（需要格式转换）
        private int timeout;                                    // 请求超时时间
        private String data;                                    // 存储请求体
        private Map<String, String> form;                       // 存储表单数据
        private String auth;                                    // 鉴权信息

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public void setHeaders(Map<String, String> headers) {
            this.headers = headers;
        }

        public Map<String, String> getCookies() {
            return cookies;
        }

        public void setCookies(Map<String, String> cookies) {
            this.cookies = cookies;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }

        public Map<String, String> getForm() {
            return form;
        }

        public void setForm(Map<String, String> form) {
            this.form = form;
        }

        public String getAuth() {
            return auth;
        }

        public void setAuth(String auth) {
            this.auth = auth;
        }
    }

    /**
     * 5、生命周期任务示例：任务初始化与销毁时，支持自定义相关逻辑；
     */
    @XxlJob(value = "demoJobHandler2", init = "init", destroy = "destroy")
    public void demoJobHandler2() throws Exception {
        XxlJobHelper.log("XXL-JOB, Hello World.");
    }
    public void init(){
        logger.info("init");
    }
    public void destroy(){
        logger.info("destroy");
    }


}
