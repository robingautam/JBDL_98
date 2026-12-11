package org.gfg;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectManager {

    public static  Connection connection = null;

    private ConnectManager(){

    }

    public static Connection getConnection(String url, String user, String password) throws Exception{
        if (connection==null){
            connection = DriverManager.getConnection(url,user,password);
        }
        return connection;
    }
}
