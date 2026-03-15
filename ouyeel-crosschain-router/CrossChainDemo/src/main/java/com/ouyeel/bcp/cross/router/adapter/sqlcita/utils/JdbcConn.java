package com.ouyeel.bcp.cross.router.adapter.sqlcita.utils;


import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcConn implements AutoCloseable {

    private final ConnConfig connConfig;
    private Connection connection;

    @Override
    public String toString() {
        return "JdbcConn{" +
                "connConfig=" + connConfig +
                ", connection=" + connection +
                '}';
    }

    public JdbcConn(ConnConfig connConfig) throws SQLException {
        this.connConfig = connConfig;

        String url = "jdbc:mysql://" +
                connConfig.getHost() + ":" +
                connConfig.getPort() + "/" +
                connConfig.getDatabase() +
                "?useSSL=false&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true";
        try {
            connection = DriverManager.getConnection(url, connConfig.getUser(), connConfig.getPassword());
        } catch (SQLException e) {
            throw e;
        }

    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {

            e.printStackTrace();
        }
    }

    public void sqlUpdate(String sql) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new CrossChainRouterException(Code.ADAPTER_SQLUPDATE_EXECUTE_ERROR.getCode(), e.getMessage());
        }
    }

    /**
     * sql 查询
     *
     * @param sql
     * @return
     */
    public SqlRes sqlQuery(String sql) {
        List<String> columns = new ArrayList<>();
        List<List<String>> records = new ArrayList<>();
        PreparedStatement preparedStatement;
        try {
            preparedStatement = connection.prepareStatement(sql);

            ResultSet resultSet = preparedStatement.executeQuery();

            assert resultSet != null;
            ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
            int columnCount = resultSetMetaData.getColumnCount();

            for (int i = 0; i < columnCount; ++i) {
                String columnName = resultSetMetaData.getColumnName(i + 1);
                columns.add(columnName);
            }

            while (resultSet.next()) {
                List<String> record = new ArrayList<String>();
                for (int i = 0; i < columnCount; ++i) {
                    record.add(resultSet.getString(i + 1));
                }
                records.add(record);
            }
            resultSet.close();
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ADAPTER_SQLQUERY_EXECUTE_ERROR.getCode(), e.getMessage());
        }

        return new SqlRes(columns, records, null);
    }
}
