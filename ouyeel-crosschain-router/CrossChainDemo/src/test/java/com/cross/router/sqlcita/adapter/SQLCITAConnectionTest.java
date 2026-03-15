package com.cross.router.sqlcita.adapter;

import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.plugin.SQLCITAConnection;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.*;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.model.Evidence;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import com.ouyeel.bcp.cross.router.utils.DatetimeUtil;
import com.ouyeel.bcp.cross.router.utils.EvidenceUtil;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.*;

import static com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.TransformUtil.objectToByteArray;

/**
 * 测试 SQLCITA 插件
 */
public class SQLCITAConnectionTest {
    private SQLCITAConnection sqlcitaConnection;
    private static final String PRI_KEY = "a4854c8275531a63ef1625f4f4ee8fca9dfbaf1d4bf3274d26b8a896fa5737ee";
    private static final String PUB_KEY = "4c57de944a1c742e20a41296c0f2d3e5f02fc4b1bc312e3f3e51c83e3976a2742d227064d1b381686f706e3cded42515b038470f86efe44aecf15e069aab3583";

    private static final String CARBONTAG = "{\"ACCOUNTING_DATE_START\":\"2024-10-10\",\"DECLARATION_UNITY\":\"1000kg冷轧钢板和钢带（连退）\",\"REPORT_STUBS_BLOCKTIME\":\"2024-10-10T08:59:33\",\"ATTACHMENT_UID\":\"1952\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"DATA_STUBS_TXHASH_PJ\":\"\",\"DATA_REVIEWER\":\"技术委员会\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"TAG_HOLDER\":\"安阳钢铁股份有限公司\",\"CREATE_USER_UID\":\"1817803615368495104\",\"PRODUCTION_TYPE\":\"冷轧钢板和钢带（连退）\",\"DATA_STUBS_TXHASH\":\"\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"REMARK\":\"\",\"DELETE_TOKEN\":\"\",\"REPORT_STUBS_TXHASH\":\"0x43b93d5a08220bde4928e74537b1e5078362b66fc43efc21425a33ea261dacf9\",\"TYPE\":\"EPD\",\"PRODUCT_NAME\":\"冷轧钢板和钢带（连退）\",\"COVER_UID\":\"1951\",\"UID\":\"e4ecad6e99884529a35da9d2d7883d3b\",\"QR_CODE_ATTACHMENT_ID\":\"1954\",\"IS_DELETED\":\"0\",\"TENANT_UID\":\"10ce068925f646bd924bd96c9bd47619\",\"VERSION_NO\":\"0\",\"SYSTEM_BOUNDARY\":\"从摇篮到大门\",\"EXT_ID\":\"\",\"DELETE_USER_UID\":\"\",\"PRODUCTION_PROCESS\":\"001\",\"RELEASE_DATE\":\"2024-10-10\",\"CERTIFICATION_NUMBER\":\"LCGZ240808000004\",\"DATA_OPERATOR\":\"安阳钢铁股份有限公司\",\"UPDATE_TIME\":\"2024-11-06T13:19:31\",\"TAG_NO\":\"CISA-EPD-AYGT-20240057\",\"UPDATE_USER_UID\":\"\",\"PRODUCTION_PLACE\":\"安阳市高新区\",\"GWP100\":\"2.77t\",\"GWP100_UNIT\":\"CO₂-eq/t\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\",\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"DATA_SOURCE\":\"\",\"EFFECTIVE_DATE\":\"2027-09-22\",\"ID\":\"403\",\"CREATE_TIME\":\"2024-11-06T13:19:31\",\"TAG_STATUS\":\"0\"}";


    // // @Test
    public void testJSON() {
        String jsonStr = new String();
        try (FileReader reader = new FileReader("src/test/java/com/cross/router/sqlcita/adapter/CarbonTag.json")) {
            // 读取 JSON 文件内容为字符串
            jsonStr = new String(Files.readAllBytes(Paths.get("src/test/java/com/cross/router/sqlcita/adapter/CarbonTag.json")));
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(jsonStr.replace("\\\"", "\""));


    }

    SQLCITAConnectionTest() {
        testInit();
    }

    // // // // // @Test
    public void testInit() {
        Yaml yaml = new Yaml();
        String filePath = "src/main/resources/chains/cita.yml";
        try {
            // 读取 YAML 文件
            FileInputStream inputStream = new FileInputStream(filePath);
            Map<String, Object> data = yaml.load(inputStream);
            sqlcitaConnection = new SQLCITAConnection((Map<String, Object>) data.get("properties"));

        } catch (CrossChainRouterException CrossChainRouterException) {
            System.out.println(CrossChainRouterException.getCode() + "," + CrossChainRouterException.getMessage());
        } catch (IOException ioException) {
            System.out.println(ioException.getMessage());
        }
    }


    @Test
    public void testJDBCConn() throws SQLException {
        ConnConfig sqlcitaConfig = new ConnConfig(
                "172.23.166.117",
                "31010",
                "dasfaa",
                "root",
                "root"
        );

        ConnConfig mysqlConfig = new ConnConfig(
                "172.23.166.117",
                "3306",
                "dasfaa",
                "root",
                "root"
        );

        JdbcConn sqlcita = new JdbcConn(sqlcitaConfig);
        SqlRes sqlRes = sqlcita.sqlQuery("select 1;");
        // System.out.println(sqlRes.getRecords());

        JdbcConn mysql = new JdbcConn(mysqlConfig);
        SqlRes sqlRes2 = mysql.sqlQuery("select 1;");
        // System.out.println(sqlRes2.getRecords());
    }


    // // @Test
    public void testExecuteSQL() throws SQLException {
        String sql = "INSERT INTO carbon_tag_bd (SYSTEM_ID, REQUEST_SN, INVOKE_TIME, BUSINESS_ID, CALLBACK_URL, KEY_ID, ACCOUNT_ID,\n" +
                "                             DATA_INFO, SM4_KEY, SM4_IV, PRI_KEY, PUB_KEY, PUB_INFO)\n" +
                "VALUES ('10040oo02', 'request03y88', '2025-05-13 13:59:40', 'CISA-EPD-AYGT-202400570', 'CALLBACK_URL', 'KEY_ID',\n" +
                "        'ACCOUNT_ID', '', '3def184ad8f4755ff269862ea77393dd', '3def184ad8f4755ff269862ea77393dd',\n" +
                "        '1f96cb1cd908a193b0b4d7756e01f553163eca010deba6dd462cce80dadc807e',\n" +
                "        'ef0c7e1716c80ee662f9a10ed620c753cec411674c541fafcab3c8e01804ce931f1ef8921cb79ef2bc98d334ba948480774334f4fbcc073049f27aace7b136eb',\n" +
                "        '{\"BUSINESS_DATA\":{\"REPORT_STUBS_BLOCKTIME\":\"2024-10-10T08:59:33\",\"EFFECTIVE_DATE\":\"2027-09-22\",\"ACCOUNTING_DATE_START\":\"2024-10-10\",\"IS_DELETED\":\"0\",\"ATTACHMENT_UID\":\"1952\",\"CERTIFICATION_NUMBER\":\"LCGZ240808000004\",\"GWP100\":\"2.77t\",\"DATA_SOURCE\":\"\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"REPORT_STUBS_TXHASH\":\"0x43b93d5a08220bde4928e74537b1e5078362b66fc43efc21425a33ea261dacf9\",\"SYSTEM_BOUNDARY\":\"从摇篮到大门\",\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"PRODUCTION_TYPE\":\"冷轧钢板和钢带（连退）\",\"UPDATE_USER_UID\":\"\",\"DATA_OPERATOR\":\"安阳钢铁股份有限公司\",\"TENANT_UID\":\"10ce068925f646bd924bd96c9bd47619\",\"VERSION_NO\":\"0\",\"ID\":\"403\",\"CREATE_TIME\":\"2024-11-06T13:19:31\",\"REMARK\":\"\",\"TYPE\":\"EPD\",\"DELETE_TOKEN\":\"\",\"DATA_STUBS_TXHASH_PJ\":\"\",\"DATA_STUBS_TXHASH\":\"\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"COVER_UID\":\"1951\",\"TAG_HOLDER\":\"安阳钢铁股份有限公司\",\"EXT_ID\":\"\",\"GWP100_UNIT\":\"CO₂-eq/t\",\"DATA_REVIEWER\":\"技术委员会\",\"CREATE_USER_UID\":\"1817803615368495104\",\"TAG_NO\":\"CISA-EPD-AYGT-20240057\",\"TAG_STATUS\":\"0\",\"UPDATE_TIME\":\"2024-11-06T13:19:31\",\"PRODUCT_NAME\":\"冷轧钢板和钢带（连退）\",\"QR_CODE_ATTACHMENT_ID\":\"1954\",\"PRODUCTION_PROCESS\":\"001\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\",\"DECLARATION_UNITY\":\"1000kg冷轧钢板和钢带（连退）\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"UID\":\"e4ecad6e99884529a35da9d2d7883d3b\",\"RELEASE_DATE\":\"2024-10-10\",\"PRODUCTION_PLACE\":\"安阳市高新区\",\"DELETE_USER_UID\":\"\"}}');";
        executeSQL(sql);
    }

    // // // // @Test
    public void executeSQL(String sql) throws SQLException {
        // 切换 sqlcita版本
        ConnConfig sqlcitaConfig = new ConnConfig(
                "172.23.166.117",
                "33010",
                "dasfaa",
                "root",
                "qhx286118@QHX"
        );
        JdbcConn sqlcita = new JdbcConn(sqlcitaConfig);
        sqlcita.sqlUpdate(sql);
    }


    @Test
    public void testCreateTable() throws SQLException {
        String mysql_sql = SQLUtil.readSqlFromFile("src/test/java/com/cross/router/sqlcita/adapter/mysql-2.txt");
        String sql = SQLUtil.readSqlFromFile("src/test/java/com/cross/router/sqlcita/adapter/sqlcita-2.txt");

        JdbcConn mysql = new JdbcConn(new ConnConfig("123.56.0.32", "3306", "dasfaa", "root", "qhx286118@QHX"));

        // 注意起切换sqlcita版本
        // 33010
        // 31010
        JdbcConn sqlcita = new JdbcConn(new ConnConfig("172.23.166.117", "31010", "dasfaa", "root", "qhx286118@QHX"));

        try {
            sqlcita.sqlUpdate(sql);
        } catch (Exception e) {
            System.out.println("sqlcita create table error");
            e.printStackTrace();
        }

        try {
            mysql.sqlUpdate(mysql_sql);
        } catch (Exception e) {
            System.out.println("mysql create table error");
            e.printStackTrace();
        }
    }

    @Test
    public void testCreateEvidence() {

        Transaction transaction = new Transaction();

        transaction.setPath("cs.cita.BaoWu_Evidence");
        transaction.setMethod("sqlcita_create_evidence");

        Evidence evidence = EvidenceUtil.generateRandomEvidence();
//        evidence.setBusinessType("CarbonTag");
//        evidence.setBusinessData(getCarbonTagBusinessData());
        evidence.setBusinessId("123456789");

        evidence.setBusinessType("carbon_tag");
//        evidence.setBusinessType("carbon_tag");
        evidence.setBusinessData(CARBONTAG);

        transaction.setArgs(new String[]{evidence.getSystemId(), evidence.getRequestSn(), evidence.getBusinessType(), evidence.getBusinessId(), evidence.getRequestTime(), evidence.getBusinessData()});

        SQLCITATransaction sqlcitaTransaction = new SQLCITATransaction(transaction, PUB_KEY, PRI_KEY);
        byte[] data = objectToByteArray(sqlcitaTransaction);


        try {
            sqlcitaConnection.asyncSend(transaction.getPath(), TransactionConstant.Type.SEND_TRANSACTION, data, (errorCode, msg, responseData) -> {
                System.out.println("errorCode: " + errorCode + ", msg: " + msg + ", responseData: " + responseData);
            });
        } catch (Exception e) {
            // System.out.println(e.getMessage());
            e.printStackTrace();
        }

    }


    // // // // // // @Test
    public void testSyncEvidence() {
        Transaction transaction = new Transaction();
        transaction.setPath("cs.cita.BaoWu_Evidence");
        transaction.setMethod("sqlcita_sync_evidence");

        int cnt = 4;
        String[] args = new String[cnt * 6];
        for (int i = 0; i < cnt; i++) {
            Evidence evidence = EvidenceUtil.generateRandomEvidence();
            args[i * 6] = evidence.getSystemId();
            args[i * 6 + 1] = evidence.getRequestSn();
            args[i * 6 + 2] = "carbon_tag";
            args[i * 6 + 3] = evidence.getBusinessId();
            args[i * 6 + 4] = evidence.getRequestTime();
            args[i * 6 + 5] = CARBONTAG;
        }

        transaction.setArgs(args);

        SQLCITATransaction sqlcitaTransaction = new SQLCITATransaction(transaction, PUB_KEY, PRI_KEY);
        byte[] data = objectToByteArray(sqlcitaTransaction);
        try {
            sqlcitaConnection.syncEvidence(sqlcitaTransaction, (errorCode, msg, responseData) -> {
                // System.out.println("errorCode: " + errorCode + ", msg: " + msg + ", responseData: " + responseData);
            });
        } catch (Exception e) {
            // System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    @Test
    public void testQueryEvidence() {
        CallRequest callRequest = new CallRequest();
        callRequest.setPath("cs.cita.BaoWu_Evidence");
        callRequest.setMethod("sqlcita_query_evidence");
        // callRequest.setArgs(new String[]{"SYS_3835", "REQ_f0fe01b6", "CarbonTag"});
        callRequest.setArgs(new String[]{"SYS_1632", "REQ_5c34cf0e", "carbon_tag"});
        callRequest.setArgs(new String[]{"SYS_8210", "REQ_30b06e80", "carbon_tag_wrapped"});
        try {
            sqlcitaConnection.queryEvidence(callRequest, (errorCode, msg, responseData) -> {
                System.out.println("errorCode: " + errorCode + ", msg: " + msg + ", responseData: " + responseData);
            });
        } catch (Exception e) {
            // System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    // // // @Test
    public void testSubscribeNotification() {
        testInit();
        System.out.println(sqlcitaConnection);

        CallRequest callRequest = new CallRequest();
        callRequest.setPath("cs.cita.BaoWu_Evidence");
        callRequest.setMethod("sqlcita_subscribe_notification");
        // callRequest.setArgs(new String[]{"2025-04-28 00:00:00", "2025-04-29 22:00:00", "carbon_tag"});
        callRequest.setArgs(new String[]{"2025-04-28 21:19:05", "2025-04-28 21:31:37", "carbon_tag"});
        System.out.println(DatetimeUtil.getTimestamp("2025-04-28 21:19:05"));
        System.out.println(DatetimeUtil.getCurrentDatetime(1745875145000L));


        System.out.println(DatetimeUtil.getTimestamp("2025-04-28 21:31:37"));
        System.out.println("1745846770364");
        System.out.println(DatetimeUtil.getCurrentDatetime(1745846770364L));


        try {
            sqlcitaConnection.subscribeNotification(callRequest, (errorCode, msg, responseData) -> {
                System.out.println("errorCode: " + errorCode + ", msg: " + msg + ", responseData: " + responseData);
            });
        } catch (Exception e) {
            // System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }


    // // // // @Test
    void testGetBusinessData() {
        String steelBusinessData = getSteelBusinessData();
        System.out.println(steelBusinessData);


    }

    String getSteelBusinessData() {
        Random random = new Random();
        JSONObject json = new JSONObject();
        json.put("VIRTUAL_ID", random.nextInt());
        json.put("OPERATE_NAME", "江苏远扬管业股份有限公司");
        json.put("OPERATE_CODE", "Code" + random.nextInt());
        json.put("CERT_NO", "OY022022030200011" + random.nextInt());
        json.put("OPERATE_USER_CODE", "User" + random.nextInt());


        // System.out.println(json);

// 转义单引号和特殊字符
        String escapedJson = json.toString()
                .replace("'", "''").replace("\"", "\\\"");  // 转义单引号（针对SQL）
        // System.out.println(escapedJson);

        return escapedJson;
    }


    String getCarbonTagBusinessData() {
        String randomRequest = UUID.randomUUID().toString().replace("-", "");
        JSONObject json = new JSONObject();
        json.put("ACCOUNTING_DATE_END", DatetimeUtil.getCurrentDatetime());
        json.put("CERTIFICATION_AUTHORITY", "北京国金衡信认证有限公司");
        json.put("CERTIFICATION_LOGO_UID", "1953");
        json.put("CERTIFICATION_NUMBER", randomRequest);
        json.put("COMPANY_NAME", "安阳钢铁股份有限公司");
        json.put("CONSULT_UNIT", "欧冶云商股份有限公司");

        // System.out.println(json);

// 转义单引号和特殊字符
        // 转义单引号（针对SQL）
        // 转义双引号（可选，取决于JSON解析方式）
        return json.toString()
                .replace("'", "''")  // 转义单引号（针对SQL）
                .replace("\"", "\\\"");
    }


    public void testLoadYaml() throws FileNotFoundException {
        Yaml yaml = new Yaml();
        String filePath = "src/main/resources/chains/cita.yml";
        FileInputStream inputStream = new FileInputStream(filePath);
        Map<String, Object> data = yaml.load(inputStream);
        Map<String, Object> properties = (Map<String, Object>) data.get("properties");

        Map<String, EvidenceInfo> businessTypeMap = new HashMap<>();
        Map<String, LinkedHashMap<String, Object>> table_map = (Map<String, LinkedHashMap<String, Object>>) properties.get("map");
        // 如何读取配置类的属性
        for (String key : table_map.keySet()) {
            // System.out.println(key);
            LinkedHashMap<String, Object> value = table_map.get(key);
            for (String k : value.keySet()) {
                // System.out.println(k + ":" + value.get(k));
                // System.out.println(value.get(k).getClass());
            }
            EvidenceInfo evidenceInfo = new EvidenceInfo((String) value.get("tableName"), (List<String>) value.get("dataInfo"));
            businessTypeMap.put(key, evidenceInfo);
        }
        // System.out.println(businessTypeMap);

    }

}
