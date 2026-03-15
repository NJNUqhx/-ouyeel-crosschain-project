package com.ouyeel.bcp.cross.evidence.utils;

public class TaskIdUtil {
    /**
     * 返回不包含应用前缀的任务ID
     * @param taskID
     * @return
     */
    public static String getTaskId(String taskID) {
        int index = taskID.lastIndexOf("task-");
        if (index > 0) {
            return taskID.substring(index + 5);
        }else {
            return taskID;
        }
    }

    public static void main(String[] args) {
        System.out.println(getTaskId("LAPTOP-GIH06R83172.23.165.1958099_task-hRGGnopuYuyrK0p27A82BuYrRo5S8Vv7PCMF6Ievnuo"));
    }
}
