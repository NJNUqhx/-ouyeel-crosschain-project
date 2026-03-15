package com.cross.router.sqlcita.adapter;

import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.ConnConfig;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.JdbcConn;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.SQLUtil;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.SqlRes;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

public class SQLCITACreateContractUtil {
    /**
     * 数据库连接测试
     *
     * @throws SQLException
     */
    @Test
    public void testJDBCConn() throws SQLException {
        ConnConfig sqlcitaConfig = new ConnConfig(
                "172.23.166.117",
                "32100",
                "dasfaa",
                "remote",
                "520@111zz"
        );

        ConnConfig mysqlConfig = new ConnConfig(
                "172.23.166.117",
                "3306",
                "dasfaa",
                "remote",
                "520@111zz"
        );

//        JdbcConn sqlcita = new JdbcConn(sqlcitaConfig);
//        SqlRes sqlRes = sqlcita.sqlQuery("select 1;");
//        System.out.println(sqlRes.getRecords());

        JdbcConn mysql = new JdbcConn(mysqlConfig);
        SqlRes sqlRes2 = mysql.sqlQuery("select 1;");
        System.out.println(sqlRes2.getRecords());
    }

    @Test
    public void createTable() throws SQLException {
        String mysql_sql = SQLUtil.readSqlFromFile("src/test/java/com/cross/router/sqlcita/adapter/mysql-4.txt");
        String sql = SQLUtil.readSqlFromFile("src/test/java/com/cross/router/sqlcita/adapter/sqlcita-4.txt");

        JdbcConn mysql = new JdbcConn(new ConnConfig("172.23.166.117", "3306", "dasfaa", "remote", "520@111zz"));

        // 注意起切换sqlcita版本
        // 33010
        // 31010
        JdbcConn sqlcita = new JdbcConn(new ConnConfig("172.23.166.117", "32100", "dasfaa", "remote", "520@111zz"));

        try {
            sqlcita.sqlUpdate(sql);
            System.out.println("sqlcita create table success");
        } catch (Exception e) {
            System.out.println("sqlcita create table error");
            e.printStackTrace();
        }

//        try {
//            mysql.sqlUpdate(mysql_sql);
//            System.out.println("mysql create table success");
//        } catch (Exception e) {
//            System.out.println("mysql create table error");
//            e.printStackTrace();
//        }
    }

    @Test
    public void dropTable() throws SQLException {
        String mysql_sql = "drop table steel_carbon;";
        String sql = "drop table steel_carbon;";

        JdbcConn mysql = new JdbcConn(new ConnConfig("172.23.166.117", "3306", "dasfaa", "remote", "520@111zz"));

        // 注意起切换sqlcita版本
        // 33010
        // 31010
        JdbcConn sqlcita = new JdbcConn(new ConnConfig("172.23.166.117", "32100", "dasfaa", "remote", "520@111zz"));

        try {
            sqlcita.sqlUpdate(sql);
            System.out.println("sqlcita drop table success");
        } catch (Exception e) {
            System.out.println("sqlcita drop table error");
            e.printStackTrace();
        }

    }
}
