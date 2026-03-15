package com.ouyeel.bcp.cross.router.adapter.sqlcita.utils;

import java.util.ArrayList;
import java.util.List;


public class SqlRes {
    private final List<String> columns;
    private final List<List<String>> records;
    private String message;

    public SqlRes() {
        columns = new ArrayList<>();
        records = new ArrayList<>();
        message = null;
    }

    public SqlRes(List<String> columns, List<List<String>> records, String message) {
        this.columns = columns;
        this.records = records;
        this.message = message;
    }

    public SqlRes(String message) {
        this.columns = new ArrayList<>();
        this.records = new ArrayList<>();
        this.message = message;
    }

    public List<String> getColumns() {
        return columns;
    }

    public List<List<String>> getRecords() {
        return records;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "SqlRes{" +
                "columns=" + columns +
                ", records=" + records +
                ", message='" + message + '\'' +
                '}';
    }
}
