package org.gfg;


import java.sql.*;

public class App
{
    public static void main( String[] args )
    {
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/jbdl98","root","System@1408");
            System.out.println("Connection is established");

            Statement statement = connection.createStatement();
//            int result = statement.executeUpdate("INSERT INTO student (id, name, email) VALUES (2,'Preeti','preeti@gmail.com')");
//
//            System.out.println("Rows Updated: "+result);

           ResultSet resultSet = statement.executeQuery("select * from student");

           while (resultSet.next()){
               int id = resultSet.getInt(1);
               String name = resultSet.getString(2);
               String email = resultSet.getString(3);

               Student student = new Student();
               student.setId(id);
               student.setName(name);
               student.setEmail(email);

               System.out.println(student);
           }
        }
        catch (SQLTimeoutException e){
            System.out.println("Connection is not established: SQLTimeoutException:" + e.getMessage());

        }
        catch (SQLException e){
            System.out.println("Connection is not established: SQLException: "+e.getMessage());
        }
    }
}
